package view;

import dao.PedidoDAO;
import model.CalculadoraPreco;
import model.Cliente;
import model.Pedido;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

public class PainelOrcamento extends JPanel {

    private JTextField txtCliente, txtTelefone, txtPeca, txtPeso, txtTempo;
    private JComboBox<String> cmbUnidadeTempo;
    private JTextField txtPrecoKg, txtTarifaLuz, txtCustoHoraMaquina, txtLucro;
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
        txtCustoHoraMaquina = new JTextField("2.00");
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

        // Linha 0: Nome da Peça 3D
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
        JLabel lblTempo = new JLabel("Tempo:", SwingConstants.RIGHT);
        lblTempo.setFont(fonteLabel);
        subTempo.add(lblTempo, BorderLayout.CENTER);
        linhaMetricas.add(subTempo);

        // Campo de tempo + seletor (Horas / Minutos)
        cmbUnidadeTempo = new JComboBox<>(new String[]{"Horas", "Minutos"});
        cmbUnidadeTempo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbUnidadeTempo.setPreferredSize(new Dimension(92, txtTempo.getPreferredSize().height));
        cmbUnidadeTempo.addActionListener(e -> {
            if (!txtPeso.getText().trim().isEmpty() && !txtTempo.getText().trim().isEmpty()) {
                calcular();
            }
        });

        JPanel painelTempo = new JPanel(new BorderLayout(6, 0));
        painelTempo.setOpaque(false);
        painelTempo.add(txtTempo, BorderLayout.CENTER);
        painelTempo.add(cmbUnidadeTempo, BorderLayout.EAST);

        linhaMetricas.add(painelTempo);

        gbc2.gridx = 1; gbc2.gridy = 2; gbc2.weightx = 0.75;
        cardImpressao.add(linhaMetricas, gbc2);

        colunaCards.add(cardCliente);
        colunaCards.add(cardImpressao);

        // CARD 3 (RODAPÉ): Resumo Financeiro & Ações
        JPanel cardRodape = new JPanel(new BorderLayout(15, 0));
        cardRodape.putClientProperty("FlatLaf.style", "arc: 14; background: lighten($Panel.background, 6%)");
        cardRodape.setBorder(BorderFactory.createCompoundBorder(
                EstiloUI.criarBordaDinamica(),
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
        String custoHoraAnterior = txtCustoHoraMaquina.getText();
        String lucroAnterior = txtLucro.getText();

        Object[] camposAvancados = {
                "Preço Kg do Filamento (R$):", txtPrecoKg,
                "Tarifa de Energia (R$/kWh):", txtTarifaLuz,
                "Custo/Hora da Máquina (R$):", txtCustoHoraMaquina,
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
            try {
                double precoKg = parseDoubleCampo(txtPrecoKg, "Preço Kg do Filamento");
                double tarifa = parseDoubleCampo(txtTarifaLuz, "Tarifa de Energia");
                double custoHora = parseDoubleCampo(txtCustoHoraMaquina, "Custo/Hora da Máquina");
                double lucro = parseDoubleCampo(txtLucro, "Margem de Lucro");
                if (precoKg < 0 || tarifa < 0 || custoHora < 0 || lucro < 0) {
                    throw new IllegalArgumentException("Os valores das opções avançadas não podem ser negativos.");
                }
            } catch (IllegalArgumentException ex) {
                txtPrecoKg.setText(precoKgAnterior);
                txtTarifaLuz.setText(tarifaAnterior);
                txtCustoHoraMaquina.setText(custoHoraAnterior);
                txtLucro.setText(lucroAnterior);
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Valores Inválidos", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!txtPeso.getText().trim().isEmpty() && !txtTempo.getText().trim().isEmpty()) {
                calcular();
            }
        } else {
            txtPrecoKg.setText(precoKgAnterior);
            txtTarifaLuz.setText(tarifaAnterior);
            txtCustoHoraMaquina.setText(custoHoraAnterior);
            txtLucro.setText(lucroAnterior);
        }
    }

    private double parseDoubleCampo(JTextField campo, String nomeCampo) {
        String texto = campo.getText().trim().replace(",", ".");
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Preencha o campo \"" + nomeCampo + "\"!");
        }
        try {
            double valor = Double.parseDouble(texto);
            if (Double.isNaN(valor) || Double.isInfinite(valor)) {
                throw new IllegalArgumentException("O campo \"" + nomeCampo + "\" deve conter um número válido.");
            }
            return valor;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("O campo \"" + nomeCampo + "\" deve conter apenas números válidos.");
        }
    }

    private double parseTempoEmHoras() {
        boolean emMinutos = "Minutos".equals(cmbUnidadeTempo.getSelectedItem());
        String rotulo = emMinutos ? "Tempo (minutos)" : "Tempo (horas)";
        double valor = parseDoubleCampo(txtTempo, rotulo);
        return emMinutos ? valor / 60.0 : valor;
    }

    private boolean calcular() {
        try {
            double peso = parseDoubleCampo(txtPeso, "Peso da Peça (g)");
            double tempoHoras = parseTempoEmHoras();
            double precoKg = parseDoubleCampo(txtPrecoKg, "Preço Kg do Filamento");
            double tarifa = parseDoubleCampo(txtTarifaLuz, "Tarifa de Energia");
            double custoHora = parseDoubleCampo(txtCustoHoraMaquina, "Custo/Hora da Máquina");
            double lucro = parseDoubleCampo(txtLucro, "Margem de Lucro");

            valorCalculadoAtual = CalculadoraPreco.calcularPrecoFinal(
                    peso, tempoHoras, precoKg, tarifa, custoHora, lucro);
            lblValorFinal.setText("R$ " + valorCalculadoAtual);

            BigDecimal custoProducao = CalculadoraPreco.calcularCustoProducao(
                    peso, tempoHoras, precoKg, tarifa, custoHora);
            lblCustoProducao.setText("(Custo: R$ " + custoProducao + ")");
            return true;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Dados Inválidos", JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }

    private void salvar() {
        String nomeCliente = txtCliente.getText().trim();
        String telefone = txtTelefone.getText().trim();
        String nomePeca = txtPeca.getText().trim();

        if (nomeCliente.isEmpty() || telefone.isEmpty() || nomePeca.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Preencha o nome do cliente, o telefone e o nome da peça!");
            return;
        }
        if (!calcular()) {
            return;
        }

        Pedido p = new Pedido();
        p.setNomePeca(nomePeca);
        p.setTipoFilamento(Objects.toString(cbFilamento.getSelectedItem(), "PLA"));
        p.setPesoGramas(parseDoubleCampo(txtPeso, "Peso da Peça (g)"));
        p.setTempoHoras(parseTempoEmHoras());
        p.setValorTotal(valorCalculadoAtual);

        try {
            dao.salvarPedidoCompleto(nomeCliente, telefone, p);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar encomenda: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JOptionPane.showMessageDialog(this, "Encomenda salva com sucesso!");

        txtCliente.setText(""); txtTelefone.setText(""); txtPeca.setText("");
        txtPeso.setText(""); txtTempo.setText("");
        valorCalculadoAtual = BigDecimal.ZERO;
        lblValorFinal.setText("R$ 0.00");
        lblCustoProducao.setText("(Custo: R$ 0.00)");

        if (aoSalvarPedido != null) {
            aoSalvarPedido.run();
        }
    }

    private void buscarClientePorNome() {
        String nomeDigitado = txtCliente.getText().trim();
        List<Cliente> encontrados;
        try {
            encontrados = dao.buscarClientesDetalhadoPorNome(nomeDigitado);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao buscar clientes: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (encontrados.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum cliente encontrado com esse nome.");
            return;
        }

        Cliente escolhido;
        if (encontrados.size() == 1) {
            escolhido = encontrados.get(0);
        } else {
            OpcaoCliente[] opcoes = encontrados.stream().map(OpcaoCliente::new).toArray(OpcaoCliente[]::new);
            OpcaoCliente selecionado = (OpcaoCliente) JOptionPane.showInputDialog(
                    this,
                    "Selecione o cliente encontrado:",
                    "Clientes Disponíveis",
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    opcoes,
                    opcoes[0]
            );
            escolhido = selecionado != null ? selecionado.cliente : null;
        }

        if (escolhido != null) {
            txtCliente.setText(Objects.toString(escolhido.getNome(), ""));
            txtTelefone.setText(Objects.toString(escolhido.getTelefone(), ""));
        }
    }

    private static class OpcaoCliente {
        private final Cliente cliente;

        private OpcaoCliente(Cliente cliente) {
            this.cliente = cliente;
        }

        @Override
        public String toString() {
            String nome = Objects.toString(cliente.getNome(), "");
            String telefone = Objects.toString(cliente.getTelefone(), "").trim();
            return telefone.isEmpty() ? nome + " (sem telefone)" : nome + " | " + telefone;
        }
    }
}