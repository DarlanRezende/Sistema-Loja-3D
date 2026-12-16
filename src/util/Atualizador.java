package util;

import javax.swing.*;
        import java.awt.*;
        import java.io.File;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Atualizador {

    // Versão
    public static final String VERSAO_ATUAL = carregarVersao();

    private static String carregarVersao() {
        try (InputStream is = Atualizador.class.getResourceAsStream("/versao.properties")) {
            if (is != null) {
                java.util.Properties props = new java.util.Properties();
                props.load(is);
                return props.getProperty("versao", "1.0.0").trim();
            }
        } catch (Exception e) {
            e.printStackTrace();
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
                    HttpClient client = HttpClient.newBuilder()
                            .followRedirects(HttpClient.Redirect.ALWAYS)
                            .build();

                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create(GITHUB_API_LATEST))
                            .header("Accept", "application/vnd.github+json")
                            .GET()
                            .build();

                    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                    if (response.statusCode() != 200) return null;

                    String json = response.body();
                    String tagVersao = extrairCampoJson(json, "\"tag_name\"\\s*:\\s*\"([^\"]+)\"");
                    String urlExe = extrairCampoJson(json, "\"browser_download_url\"\\s*:\\s*\"([^\"]+\\.exe)\"");

                    if (tagVersao != null && urlExe != null) {
                        String versaoRemota = tagVersao.replaceAll("[^0-9.]", "");
                        if (ehVersaoMaisNova(versaoRemota, VERSAO_ATUAL)) {
                            return new String[]{versaoRemota, urlExe};
                        }
                    }
                } catch (Exception ignored) {
                    // Sem internet ou repositório ainda sem releases: segue normalmente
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
                } catch (Exception ignored) {
                }
            }
        }.execute();
    }

    private static void baixarEInstalar(Component janelaPai, String urlDownload, String novaVersao) {
        JDialog dialogoProgresso = new JDialog(
                SwingUtilities.getWindowAncestor(janelaPai),
                "Baixando Atualização...",
                Dialog.ModalityType.APPLICATION_MODAL
        );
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

        new SwingWorker<File, Void>() {
            @Override
            protected File doInBackground() throws Exception {
                HttpClient client = HttpClient.newBuilder()
                        .followRedirects(HttpClient.Redirect.ALWAYS)
                        .build();

                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(urlDownload))
                        .GET()
                        .build();

                Path destino = Path.of(System.getProperty("java.io.tmpdir"), "Setup_Loja3D_v" + novaVersao + ".exe");
                HttpResponse<InputStream> response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());

                try (InputStream in = response.body()) {
                    Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
                }
                return destino.toFile();
            }

            @Override
            protected void done() {
                dialogoProgresso.dispose();
                try {
                    File instalador = get();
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
        }.execute();

        dialogoProgresso.setVisible(true);
    }

    private static String extrairCampoJson(String json, String regex) {
        Matcher matcher = Pattern.compile(regex).matcher(json);
        return matcher.find() ? matcher.group(1) : null;
    }

    private static boolean ehVersaoMaisNova(String remota, String local) {
        String[] r = remota.split("\\.");
        String[] l = local.split("\\.");
        int max = Math.max(r.length, l.length);
        for (int i = 0; i < max; i++) {
            int numR = i < r.length ? Integer.parseInt(r[i]) : 0;
            int numL = i < l.length ? Integer.parseInt(l[i]) : 0;
            if (numR > numL) return true;
            if (numR < numL) return false;
        }
        return false;
    }
}
