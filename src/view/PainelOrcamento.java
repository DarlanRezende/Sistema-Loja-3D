package view;

import dao.PedidoDAO;
import model.CalculadoraPreco;
import model.Pedido;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class PainelOrcamento extends JPanel {

    private JTextField txtCliente, txtTelefone, txtPeca, txtPeso, txtTempo;
    private JTextField txtPrecoKg, txtTarifaLuz, txtLucro;
    private JComboBox<String> cbFilamento;
    private JLabel lblValorFinal, lblCustoProducao;

    private BigDecimal valorCalculadoAtual = BigDecimal.ZERO;
    private final PedidoDAO dao = new PedidoDAO();
    private final Runnable aoSalvarPedido;

    public PainelOrcamento(Runnable aoSalvarPedido) {
        this.aoSalvarPedido = aoSalvarPedido;
        inicializarUI();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(15, 18, 15, 18));

        Font fonteCampo = new Font("Segoe UI", Font.PLAIN, 14);
        Font fonteLabel = new Font("Segoe UI", Font.PLAIN, 13);

        txtCliente = new JTextField(); txtCliente.setFont(fonteCampo);
        txtTelefone = new JTextField(); txtTelefone.setFont(fonteCampo);
        txtPeca = new JTextField(); txtPeca.setFont(fonteCampo);
        cbFilamento = new JComboBox<>(new String[]{"PLA", "PETG", "ABS", "TPU"}); cbFilamento.setFont(fonteCampo);
        txtPeso = new JTextField(); txtPeso.setFont(fonteCampo);
        txtPeso.addActionListener(e -> calcular());
        txtTempo = new JTextField(); txtTempo.setFont(fonteCampo);
        txtTempo.addActionListener(e -> calcular());

        // Campos ocultos das Opções Avançadas
        txtPrecoKg = new JTextField("110.00");
        txtTarifaLuz = new JTextField("0.84");
        txtLucro = new JTextField("200");

        JPanel colunaCards = new JPanel(new GridLayout(2, 1, 0, 12));

        // CARD 1: Dados do Cliente & Peça
        JPanel cardCliente = EstiloUI.criarCard("Dados do Cliente");
        cardCliente.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.25;
        JLabel lblCli = new JLabel("Nome do Cliente:"); lblCli.setFont(fonteLabel);
        cardCliente.add(lblCli, gbc);

        JPanel painelNome = new JPanel(new BorderLayout(6, 0));
        painelNome.setOpaque(false);
        JButton btnBuscarNome = new JButton("Buscar", EstiloUI.criarIconeLupa());
        btnBuscarNome.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnBuscarNome.addActionListener(e -> buscarClientePorNome());
        painelNome.add(txtCliente, BorderLayout.CENTER);
        painelNome.add(btnBuscarNome, BorderLayout.EAST);

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 0.75;
        cardCliente.add(painelNome, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.25;
        JLabel lblTel = new JLabel("Telefone / WhatsApp:"); lblTel.setFont(fonteLabel);
        cardCliente.add(lblTel, gbc);

        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0.75;
        cardCliente.add(txtTelefone, gbc);


        // CARD 2: Parâmetros de Impressão
        JPanel cardImpressao = EstiloUI.criarCard("Parâmetros de Impressão");
        cardImpressao.setLayout(new GridBagLayout());
        GridBagConstraints gbc2 = new GridBagConstraints();
        gbc2.insets = new Insets(6, 6, 6, 6);
        gbc2.fill = GridBagConstraints.HORIZONTAL;

        // Linha 0: Nome da Peça 3D (movido para cá)
        gbc2.gridx = 0; gbc2.gridy = 0; gbc2.weightx = 0.25;
        JLabel lblPec = new JLabel("Nome da Peça 3D:"); lblPec.setFont(fonteLabel);
        cardImpressao.add(lblPec, gbc2);

        gbc2.gridx = 1; gbc2.gridy = 0; gbc2.weightx = 0.75;
        cardImpressao.add(txtPeca, gbc2);

        // Linha 1: Tipo de Filamento + Botão Opções Avançadas
        gbc2.gridx = 0; gbc2.gridy = 1; gbc2.weightx = 0.25;
        JLabel lblFil = new JLabel("Tipo de Filamento:"); lblFil.setFont(fonteLabel);
        cardImpressao.add(lblFil, gbc2);

        JPanel linhaFilamento = new JPanel(new BorderLayout(10, 0));
        linhaFilamento.setOpaque(false);
        linhaFilamento.add(cbFilamento, BorderLayout.CENTER);

        JButton btnAvancado = new JButton("Opções Avançadas", EstiloUI.criarIconeEngrenagem());
        btnAvancado.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btnAvancado.addActionListener(e -> abrirOpcoesAvancadas());
        linhaFilamento.add(btnAvancado, BorderLayout.EAST);

        gbc2.gridx = 1; gbc2.gridy = 1; gbc2.weightx = 0.75;
        cardImpressao.add(linhaFilamento, gbc2);

        // Linha 2: Peso e Tempo
        gbc2.gridx = 0; gbc2.gridy = 2; gbc2.weightx = 0.25;
        JLabel lblPeso = new JLabel("Peso da Peça (g):"); lblPeso.setFont(fonteLabel);
        cardImpressao.add(lblPeso, gbc2);

        JPanel linhaMetricas = new JPanel(new GridLayout(1, 3, 12, 0));
        linhaMetricas.setOpaque(false);
        linhaMetricas.add(txtPeso);

        JPanel subTempo = new JPanel(new BorderLayout(8, 0));
        subTempo.setOpaque(false);
        JLabel lblTempo = new JLabel("Tempo (horas):", SwingConstants.RIGHT);
        lblTempo.setFont(fonteLabel);
        subTempo.add(lblTempo, BorderLayout.CENTER);
        linhaMetricas.add(subTempo);
        linhaMetricas.add(txtTempo);

        gbc2.gridx = 1; gbc2.gridy = 2; gbc2.weightx = 0.75;
        cardImpressao.add(linhaMetricas, gbc2);

        colunaCards.add(cardCliente);
        colunaCards.add(cardImpressao);

        // CARD 3 (RODAPÉ): Resumo Financeiro & Ações
        JPanel cardRodape = new JPanel(new BorderLayout(15, 0));
        cardRodape.putClientProperty("FlatLaf.style", "arc: 14; background: lighten($Panel.background, 6%)");
        cardRodape.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true),
                BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JPanel painelValores = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 2));
        painelValores.setOpaque(false);

        JLabel lblTituloPreco = new JLabel("PREÇO FINAL:");
        lblTituloPreco.setFont(new Font("Segoe UI", Font.BOLD, 20));

        lblValorFinal = new JLabel("R$ 0.00");
        lblValorFinal.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblValorFinal.setForeground(new Color(34, 197, 94));

        lblCustoProducao = new JLabel("(Custo: R$ 0.00)");
        lblCustoProducao.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblCustoProducao.setForeground(new Color(248, 113, 113));

        painelValores.add(lblTituloPreco);
        painelValores.add(lblValorFinal);
        painelValores.add(lblCustoProducao);

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 2));
        painelBotoes.setOpaque(false);

        JButton btnCalcular = new JButton("Calcular Orçamento");
        btnCalcular.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnCalcular.setPreferredSize(new Dimension(165, 38));

        JButton btnSalvar = new JButton("Salvar Encomenda");
        btnSalvar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSalvar.setPreferredSize(new Dimension(165, 38));
        btnSalvar.setBackground(new Color(37, 99, 235));
        btnSalvar.setForeground(Color.WHITE);

        btnCalcular.addActionListener(e -> calcular());
        btnSalvar.addActionListener(e -> salvar());

        painelBotoes.add(btnCalcular);
        painelBotoes.add(btnSalvar);

        cardRodape.add(painelValores, BorderLayout.WEST);
        cardRodape.add(painelBotoes, BorderLayout.EAST);

        add(colunaCards, BorderLayout.CENTER);
        add(cardRodape, BorderLayout.SOUTH);
    }

    private void abrirOpcoesAvancadas() {
        String precoKgAnterior = txtPrecoKg.getText();
        String tarifaAnterior = txtTarifaLuz.getText();
        String lucroAnterior = txtLucro.getText();

        Object[] camposAvancados = {
                "Preço Kg do Filamento (R$):", txtPrecoKg,
                "Tarifa de Energia (R$/kWh):", txtTarifaLuz,
                "Margem de Lucro (%):", txtLucro
        };

        int opcao = JOptionPane.showConfirmDialog(
                this,
                camposAvancados,
                "Opções Avançadas de Precificação",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (opcao == JOptionPane.OK_OPTION) {
            if (!txtPeso.getText().trim().isEmpty() && !txtTempo.getText().trim().isEmpty()) {
                calcular();
            }
        } else {
            txtPrecoKg.setText(precoKgAnterior);
            txtTarifaLuz.setText(tarifaAnterior);
            txtLucro.setText(lucroAnterior);
        }
    }

    private void calcular() {
        try {
            double peso = Double.parseDouble(txtPeso.getText().replace(",", "."));
            double tempo = Double.parseDouble(txtTempo.getText().replace(",", "."));
            double precoKg = Double.parseDouble(txtPrecoKg.getText().replace(",", "."));
            double tarifa = Double.parseDouble(txtTarifaLuz.getText().replace(",", "."));
            double lucro = Double.parseDouble(txtLucro.getText().replace(",", "."));

            valorCalculadoAtual = CalculadoraPreco.calcularPrecoFinal(peso, tempo, precoKg, tarifa, lucro);
            lblValorFinal.setText("R$ " + valorCalculadoAtual);

            BigDecimal custoProducao = CalculadoraPreco.calcularCustoProducao(peso, tempo, precoKg, tarifa);
            lblCustoProducao.setText("(Custo: R$ " + custoProducao + ")");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Preencha peso, tempo e valores apenas com números!");
        }
    }

    private void salvar() {
        if (txtCliente.getText().isEmpty() || txtPeca.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha o nome do cliente e da peça!");
            return;
        }
        calcular();

        Pedido p = new Pedido();
        p.setNomePeca(txtPeca.getText());
        p.setTipoFilamento(cbFilamento.getSelectedItem().toString());
        p.setPesoGramas(Double.parseDouble(txtPeso.getText().replace(",", ".")));
        p.setTempoHoras(Double.parseDouble(txtTempo.getText().replace(",", ".")));
        p.setValorTotal(valorCalculadoAtual);

        dao.salvarPedidoCompleto(txtCliente.getText(), txtTelefone.getText(), p);
        JOptionPane.showMessageDialog(this, "Encomenda salva com sucesso!");

        txtCliente.setText(""); txtTelefone.setText(""); txtPeca.setText("");
        txtPeso.setText(""); txtTempo.setText("");
        lblValorFinal.setText("R$ 0.00");
        lblCustoProducao.setText("(Custo: R$ 0.00)");

        if (aoSalvarPedido != null) {
            aoSalvarPedido.run();
        }
    }

    private void buscarClientePorNome() {
        String nomeDigitado = txtCliente.getText().trim();
        List<String> encontrados = dao.buscarClientesPorNome(nomeDigitado);

        if (encontrados.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum cliente encontrado com esse nome.");
            return;
        }

        String escolhido;
        if (encontrados.size() == 1) {
            escolhido = encontrados.get(0);
        } else {
            Object[] opcoes = encontrados.toArray();
            escolhido = (String) JOptionPane.showInputDialog(
                    this,
                    "Selecione o cliente encontrado:",
                    "Clientes Disponíveis",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    opcoes,
                    opcoes[0]
            );
        }

        if (escolhido != null) {
            String[] partes = escolhido.split(" \\| ");
            txtCliente.setText(partes[0]);
            txtTelefone.setText(partes[1]);
        }
    }
}