package util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Atualizador {

    // Versão
    public static final String VERSAO_ATUAL = carregarVersao();

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .followRedirects(HttpClient.Redirect.ALWAYS)
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static String carregarVersao() {
        try (InputStream is = Atualizador.class.getResourceAsStream("/versao.properties")) {
            if (is != null) {
                java.util.Properties props = new java.util.Properties();
                props.load(is);
                String versao = props.getProperty("versao", "1.0.0").trim();
                if (!versao.isEmpty()) {
                    return versao;
                }
            } else {
                System.err.println("Aviso: arquivo versao.properties não encontrado; usando versão padrão 1.0.0.");
            }
        } catch (Exception e) {
            System.err.println("Erro ao ler versao.properties: " + e.getMessage());
        }
        return "1.0.0";
    }


    // User e repositório
    private static final String GITHUB_API_LATEST =
            "https://api.github.com/repos/DarlanRezende/Sistema-Loja-3D/releases/latest";


    public static void verificarEmSegundoPlano(Component janelaPai) {
        new SwingWorker<String[], Void>() {
            @Override
            protected String[] doInBackground() {
                try {
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(GITHUB_API_LATEST))
                            .timeout(Duration.ofSeconds(15))
                            .header("Accept", "application/vnd.github+json")
                            .GET()
                            .build();

                    HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
                    if (response.statusCode() != 200) return null;

                    String json = response.body();
                    String tagVersao = extrairCampoJson(json, "\"tag_name\"\\s*:\\s*\"([^\"]+)\"");
                    String urlExe = extrairCampoJson(json, "\"browser_download_url\"\\s*:\\s*\"([^\"]+\\.exe)\"");

                    if (tagVersao != null && urlExe != null) {
                        String versaoRemota = extrairVersaoNumerica(tagVersao);
                        if (!versaoRemota.isEmpty() && ehVersaoMaisNova(versaoRemota, VERSAO_ATUAL)) {
                            return new String[]{versaoRemota, urlExe};
                        }
                    }
                } catch (Exception ex) {
                    // Sem internet, timeout ou repositório sem releases: segue normalmente
                    System.err.println("Verificação de atualização indisponível: " + ex.getMessage());
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    String[] dadosAtualizacao = get();
                    if (dadosAtualizacao != null) {
                        String novaVersao = dadosAtualizacao[0];
                        String urlDownload = dadosAtualizacao[1];

                        int escolha = JOptionPane.showConfirmDialog(
                                janelaPai,
                                "Uma nova versão (v" + novaVersao + ") está disponível!\n" +
                                        "Você está usando a v" + VERSAO_ATUAL + ".\n\n" +
                                        "Deseja baixar e atualizar agora?",
                                "Atualização Disponível",
                                JOptionPane.YES_NO_OPTION,
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        if (escolha == JOptionPane.YES_OPTION) {
                            baixarEInstalar(janelaPai, urlDownload, novaVersao);
                        }
                    }
                } catch (Exception ex) {
                    System.err.println("Erro ao processar verificação de atualização: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private static void baixarEInstalar(Component janelaPai, String urlDownload, String novaVersao) {
        Window janelaDona = janelaPai instanceof Window w
                ? w
                : (janelaPai != null ? SwingUtilities.getWindowAncestor(janelaPai) : null);

        JDialog dialogoProgresso = new JDialog(
                janelaDona,
                "Baixando Atualização...",
                Dialog.ModalityType.APPLICATION_MODAL
        );
        dialogoProgresso.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);

        JProgressBar barra = new JProgressBar();
        barra.setIndeterminate(true);
        barra.setStringPainted(true);
        barra.setString("Baixando versão " + novaVersao + "...");

        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        painel.add(new JLabel("Aguarde enquanto o instalador é baixado:"), BorderLayout.NORTH);
        painel.add(barra, BorderLayout.CENTER);

        dialogoProgresso.add(painel);
        dialogoProgresso.setSize(340, 120);
        dialogoProgresso.setLocationRelativeTo(janelaPai);

        SwingWorker<File, Void> worker = new SwingWorker<File, Void>() {
            @Override
            protected File doInBackground() throws Exception {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(urlDownload))
                        .timeout(Duration.ofMinutes(2))
                        .GET()
                        .build();

                Path destino = Path.of(System.getProperty("java.io.tmpdir"), "Setup_Loja3D_v" + novaVersao + ".exe");
                Path destinoTemp = Path.of(System.getProperty("java.io.tmpdir"), "Setup_Loja3D_v" + novaVersao + ".exe.part");

                HttpResponse<InputStream> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofInputStream());

                try (InputStream in = response.body()) {
                    if (response.statusCode() != 200) {
                        throw new IOException("Servidor retornou status HTTP " + response.statusCode() + " ao baixar o instalador.");
                    }
                    Files.copy(in, destinoTemp, StandardCopyOption.REPLACE_EXISTING);
                } catch (Exception ex) {
                    Files.deleteIfExists(destinoTemp);
                    throw ex;
                }

                if (isCancelled()) {
                    Files.deleteIfExists(destinoTemp);
                    return null;
                }

                Files.move(destinoTemp, destino, StandardCopyOption.REPLACE_EXISTING);
                return destino.toFile();
            }

            @Override
            protected void done() {
                dialogoProgresso.dispose();
                if (isCancelled()) {
                    return;
                }
                try {
                    File instalador = get();
                    if (instalador == null || !instalador.exists()) {
                        return;
                    }
                    // Executa o novo instalador e fecha o app atual para liberar os arquivos
                    new ProcessBuilder(
                            instalador.getAbsolutePath(),
                            "/SILENT",
                            "/SUPPRESSMSGBOXES",
                            "/NORESTART"
                    ).start();

                    System.exit(0);

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            janelaPai,
                            "Falha ao baixar a atualização: " + ex.getMessage(),
                            "Erro na Atualização",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        dialogoProgresso.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                worker.cancel(true);
                dialogoProgresso.dispose();
            }
        });

        worker.execute();
        dialogoProgresso.setVisible(true);
    }

    private static String extrairCampoJson(String json, String regex) {
        Matcher matcher = Pattern.compile(regex).matcher(json);
        return matcher.find() ? matcher.group(1) : null;
    }

    private static String extrairVersaoNumerica(String tagVersao) {
        if (tagVersao == null) {
            return "";
        }
        Matcher matcher = Pattern.compile("(\\d+(?:\\.\\d+)*)").matcher(tagVersao.trim());
        return matcher.find() ? matcher.group(1) : "";
    }

    private static boolean ehVersaoMaisNova(String remota, String local) {
        String remotaLimpa = extrairVersaoNumerica(remota);
        String localLimpa = extrairVersaoNumerica(local);
        if (remotaLimpa.isEmpty() || localLimpa.isEmpty()) {
            return false;
        }
        String[] r = remotaLimpa.split("\\.");
        String[] l = localLimpa.split("\\.");
        int max = Math.max(r.length, l.length);
        for (int i = 0; i < max; i++) {
            int numR = i < r.length ? parseParteVersao(r[i]) : 0;
            int numL = i < l.length ? parseParteVersao(l[i]) : 0;
            if (numR > numL) return true;
            if (numR < numL) return false;
        }
        return false;
    }

    private static int parseParteVersao(String parte) {
        if (parte == null || parte.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(parte);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
