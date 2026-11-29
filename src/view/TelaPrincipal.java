package view;

import dao.PedidoDAO;
import model.CalculadoraPreco;
import model.Pedido;



import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.MessageFormat;
import dao.ClienteDAO;
import model.Cliente;


public class TelaPrincipal extends JFrame {

    private JTextField txtCliente, txtTelefone, txtPeca, txtPeso, txtTempo, txtPrecoKg, txtTarifaLuz, txtLucro;
    private JComboBox<String> cbFilamento, cbStatus, cbTag;
    private JLabel lblValorFinal;
    private JTable tabelaPedidos;
    private DefaultTableModel modeloTabela;
    private BigDecimal valorCalculadoAtual = BigDecimal.ZERO;
    private PedidoDAO dao = new PedidoDAO();
    private JTable tabelaClientes;
    private DefaultTableModel modeloTabelaClientes;
    private JTextField txtFiltroCliente;
    private ClienteDAO clienteDao = new ClienteDAO();

    public TelaPrincipal() {
        setTitle("Sistema de Precificação e Encomendas 3D");
        setSize(940, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("1. Novo Orçamento & Pedido", criarPainelCadastro());
        abas.addTab("2. Painel de Produção", criarPainelProducao());

        add(abas);
        atualizarTabela();

        abas.addTab("3. Clientes Cadastrados", criarPainelClientes());
        atualizarTabelaClientes("");
    }

    private JPanel criarPainelCadastro() {
        JPanel painel = new JPanel(new GridLayout(11, 2, 10, 8));
        painel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        txtCliente = new JTextField();
        txtTelefone = new JTextField();
        txtPeca = new JTextField();
        cbFilamento = new JComboBox<>(new String[]{"PLA", "PETG", "ABS", "TPU"});
        txtPeso = new JTextField();
        txtTempo = new JTextField();
        txtPrecoKg = new JTextField("110.00");
        txtTarifaLuz = new JTextField("0.85");
        txtLucro = new JTextField("215");
        lblValorFinal = new JLabel("R$ 0.00");
        lblValorFinal.setFont(new Font("Arial", Font.BOLD, 16));
        lblValorFinal.setForeground(new Color(0, 128, 0));

        // Painel para juntar o campo Nome + Botão Buscar na mesma célula
        JPanel painelNome = new JPanel(new BorderLayout(5, 0));
        JButton btnBuscarNome = new JButton("🔍 Buscar");
        btnBuscarNome.addActionListener(e -> buscarClientePorNome());

        painelNome.add(txtCliente, BorderLayout.CENTER);
        painelNome.add(btnBuscarNome, BorderLayout.EAST);

        painel.add(new JLabel("Nome do Cliente:"));
        painel.add(painelNome);
        painel.add(new JLabel("Telefone / WhatsApp:")); painel.add(txtTelefone);
        painel.add(new JLabel("Nome da Peça 3D:")); painel.add(txtPeca);
        painel.add(new JLabel("Tipo de Filamento:")); painel.add(cbFilamento);
        painel.add(new JLabel("Peso da Peça (gramas):")); painel.add(txtPeso);
        painel.add(new JLabel("Tempo de Impressão (horas):")); painel.add(txtTempo);
        painel.add(new JLabel("Preço do Kg do Filamento (R$):")); painel.add(txtPrecoKg);
        painel.add(new JLabel("Tarifa de Energia (R$/kWh):")); painel.add(txtTarifaLuz);
        painel.add(new JLabel("Margem de Lucro (%):")); painel.add(txtLucro);
        painel.add(new JLabel("PREÇO FINAL CALCULADO:")); painel.add(lblValorFinal);

        JButton btnCalcular = new JButton("Calcular Orçamento");
        JButton btnSalvar = new JButton("Salvar Encomenda");

        btnCalcular.addActionListener(e -> calcular());
        btnSalvar.addActionListener(e -> salvar());

        painel.add(btnCalcular);
        painel.add(btnSalvar);

        return painel;
    }

    private JPanel criarPainelProducao() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modeloTabela = new DefaultTableModel(
                new String[]{"ID", "Cliente", "Peça", "Filamento", "Peso (g)", "Valor (R$)", "Status", "Financeiro"}, 0
        );
        tabelaPedidos = new JTable(modeloTabela);
        tabelaPedidos.getColumnModel().getColumn(0).setMinWidth(0);
        tabelaPedidos.getColumnModel().getColumn(0).setMaxWidth(0);
        tabelaPedidos.getColumnModel().getColumn(0).setWidth(0);

        painel.add(new JScrollPane(tabelaPedidos), BorderLayout.CENTER);

        JPanel barraAcoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        cbStatus = new JComboBox<>(new String[]{"Confirmado", "Em Fabricação", "Finalizado", "Entregue"});
        JButton btnMudarStatus = new JButton("Atualizar Status");

        cbTag = new JComboBox<>(new String[]{"Aguardando Pagamento", "Pago 50%", "Pago Antecipado", "Pago na Entrega"});
        JButton btnMudarTag = new JButton("Atualizar Pagamento");

        btnMudarStatus.addActionListener(e -> alterarStatusSelecionado());
        btnMudarTag.addActionListener(e -> alterarTagSelecionada());

        barraAcoes.add(new JLabel("Status:"));
        barraAcoes.add(cbStatus);
        barraAcoes.add(btnMudarStatus);
        barraAcoes.add(Box.createHorizontalStrut(15));
        barraAcoes.add(new JLabel("Tag:"));
        barraAcoes.add(cbTag);
        barraAcoes.add(btnMudarTag);
        JButton btnExcluir = new JButton("X Excluir");
        btnExcluir.setForeground(Color.RED);
        btnExcluir.addActionListener(e -> excluirPedidoSelecionado());

        barraAcoes.add(Box.createHorizontalStrut(15));
        barraAcoes.add(btnExcluir);
        JButton btnImprimir = new JButton("Imprimir");
        btnImprimir.addActionListener(e -> imprimirTabela());

        barraAcoes.add(Box.createHorizontalStrut(10));
        barraAcoes.add(btnImprimir);

        painel.add(barraAcoes, BorderLayout.SOUTH);
        return painel;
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
        txtPeso.setText(""); txtTempo.setText(""); lblValorFinal.setText("R$ 0.00");
        atualizarTabela();
    }

    private void atualizarTabela() {
        modeloTabela.setRowCount(0);
        for (Pedido p : dao.listarTodos()) {
            modeloTabela.addRow(new Object[]{
                    p.getId(), p.getNomeCliente(), p.getNomePeca(), p.getTipoFilamento(),
                    p.getPesoGramas(), p.getValorTotal(), p.getStatusProducao(), p.getTagFinanceira()
            });
        }
    }

    private void alterarStatusSelecionado() {
        int linha = tabelaPedidos.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido na tabela primeiro!");
            return;
        }
        int idPedido = (int) modeloTabela.getValueAt(linha, 0);
        dao.atualizarStatus(idPedido, cbStatus.getSelectedItem().toString());
        atualizarTabela();
    }

    private void alterarTagSelecionada() {
        int linha = tabelaPedidos.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido na tabela primeiro!");
            return;
        }
        int idPedido = (int) modeloTabela.getValueAt(linha, 0);
        dao.atualizarTagFinanceira(idPedido, cbTag.getSelectedItem().toString());
        atualizarTabela();
    }
    private void excluirPedidoSelecionado() {
        int linha = tabelaPedidos.getSelectedRow();

        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido na tabela primeiro!");
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza que deseja excluir o pedido?",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION
        );

        if (resposta == JOptionPane.YES_OPTION) {
            int idPedido = (int) modeloTabela.getValueAt(linha, 0);
            dao.excluir(idPedido);
            atualizarTabela();
        }
    }
    private void imprimirTabela() {
        try {
            MessageFormat cabecalho = new MessageFormat("Relatório de Pedidos");
            MessageFormat rodape = new MessageFormat("Página {0}");

            boolean imprimiu = tabelaPedidos.print(
                    JTable.PrintMode.FIT_WIDTH,
                    cabecalho,
                    rodape
            );

            if (imprimiu) {
                JOptionPane.showMessageDialog(this, "Impressão enviada com sucesso!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao tentar imprimir: " + ex.getMessage());
        }
    }
    private void buscarClientePorNome() {
        String nomeDigitado = txtCliente.getText().trim();

        // Busca no banco (se estiver vazio, o LIKE '%%' lista todos os clientes cadastrados!)
        java.util.List<String> encontrados = dao.buscarClientesPorNome(nomeDigitado);

        if (encontrados.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nenhum cliente encontrado com esse nome.");
            return;
        }

        String escolhido = null;

        if (encontrados.size() == 1) {
            // Se achou apenas 1 cliente, já seleciona ele direto
            escolhido = encontrados.get(0);
        } else {
            // Se achou vários (ou se você clicou na lupa com o campo vazio), abre uma caixinha para escolher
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

        // Separa o texto "Nome | Telefone" e preenche os dois campos na tela
        if (escolhido != null) {
            String[] partes = escolhido.split(" \\| ");
            txtCliente.setText(partes[0]);
            txtTelefone.setText(partes[1]);
        }
    }
    private JPanel criarPainelClientes() {
        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Barra superior de Consulta
        JPanel barraBusca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtFiltroCliente = new JTextField(25);
        JButton btnPesquisar = new JButton("🔍 Consultar");
        JButton btnLimparBusca = new JButton("Mostrar Todos");

        btnPesquisar.addActionListener(e -> atualizarTabelaClientes(txtFiltroCliente.getText().trim()));
        btnLimparBusca.addActionListener(e -> {
            txtFiltroCliente.setText("");
            atualizarTabelaClientes("");
        });

        barraBusca.add(new JLabel("Buscar por Nome ou Telefone:"));
        barraBusca.add(txtFiltroCliente);
        barraBusca.add(btnPesquisar);
        barraBusca.add(btnLimparBusca);
        painel.add(barraBusca, BorderLayout.NORTH);

        // Tabela de Clientes (escondendo a coluna ID igual fizemos nos pedidos)
        modeloTabelaClientes = new DefaultTableModel(new String[]{"ID", "Nome do Cliente", "Telefone / WhatsApp"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tabelaClientes = new JTable(modeloTabelaClientes);
        tabelaClientes.getColumnModel().getColumn(0).setMinWidth(0);
        tabelaClientes.getColumnModel().getColumn(0).setMaxWidth(0);
        tabelaClientes.getColumnModel().getColumn(0).setWidth(0);

        painel.add(new JScrollPane(tabelaClientes), BorderLayout.CENTER);

        // Barra inferior de Edição e Exclusão
        JPanel barraAcoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnEditar = new JButton("Editar Cliente");
        JButton btnExcluirCliente = new JButton("X Excluir Cliente");
        btnExcluirCliente.setForeground(Color.RED);

        btnEditar.addActionListener(e -> editarClienteSelecionado());
        btnExcluirCliente.addActionListener(e -> excluirClienteSelecionado());

        barraAcoes.add(btnEditar);
        barraAcoes.add(Box.createHorizontalStrut(15));
        barraAcoes.add(btnExcluirCliente);
        painel.add(barraAcoes, BorderLayout.SOUTH);

        return painel;
    }

    private void atualizarTabelaClientes(String filtro) {
        modeloTabelaClientes.setRowCount(0);
        for (Cliente c : clienteDao.listar(filtro)) {
            modeloTabelaClientes.addRow(new Object[]{c.getId(), c.getNome(), c.getTelefone()});
        }
    }

    private void editarClienteSelecionado() {
        int linha = tabelaClientes.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela para editar!");
            return;
        }

        int id = (int) modeloTabelaClientes.getValueAt(linha, 0);
        String nomeAtual = modeloTabelaClientes.getValueAt(linha, 1).toString();
        String telAtual = modeloTabelaClientes.getValueAt(linha, 2).toString();

        JTextField campoNome = new JTextField(nomeAtual);
        JTextField campoTelefone = new JTextField(telAtual);
        Object[] formulario = {
                "Nome do Cliente:", campoNome,
                "Telefone / WhatsApp:", campoTelefone
        };

        int opcao = JOptionPane.showConfirmDialog(this, formulario, "Editar Cliente", JOptionPane.OK_CANCEL_OPTION);
        if (opcao == JOptionPane.OK_OPTION) {
            if (campoNome.getText().trim().isEmpty() || campoTelefone.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nome e telefone não podem ficar vazios!");
                return;
            }
            Cliente c = new Cliente();
            c.setId(id);
            c.setNome(campoNome.getText());
            c.setTelefone(campoTelefone.getText());

            clienteDao.atualizar(c);
            atualizarTabelaClientes(txtFiltroCliente.getText().trim());
            atualizarTabela(); // Atualiza também o nome do cliente na aba de pedidos!
            JOptionPane.showMessageDialog(this, "Cliente atualizado com sucesso!");
        }
    }

    private void excluirClienteSelecionado() {
        int linha = tabelaClientes.getSelectedRow();
        if (linha == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela para excluir!");
            return;
        }

        String nomeCliente = modeloTabelaClientes.getValueAt(linha, 1).toString();
        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza que deseja excluir o cliente \"" + nomeCliente + "\"?\n(Isso também apagará os pedidos vinculados a ele no banco).",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION
        );

        if (resposta == JOptionPane.YES_OPTION) {
            int id = (int) modeloTabelaClientes.getValueAt(linha, 0);
            clienteDao.excluir(id);
            atualizarTabelaClientes(txtFiltroCliente.getText().trim());
            atualizarTabela();
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TelaPrincipal().setVisible(true));
    }
}