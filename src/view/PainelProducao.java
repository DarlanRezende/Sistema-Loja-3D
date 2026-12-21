package view;

import dao.PedidoDAO;
import model.Pedido;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.math.BigDecimal;
import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public class PainelProducao extends JPanel {

    private JTable tabelaPedidos;
    private DefaultTableModel modeloTabela;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField txtBusca;
    private JComboBox<String> cbFiltroStatus;
    private final PedidoDAO dao = new PedidoDAO();

    public PainelProducao() {
        inicializarUI();
        atualizarTabela();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        // =========================================================================
        // 1. BARRA SUPERIOR DE FILTRO E BUSCA
        // =========================================================================
        JPanel barraFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        Font fonteFiltro = new Font("Segoe UI", Font.PLAIN, 13);

        JLabel lblBuscar = new JLabel("Buscar (Cliente ou Peça):");
        lblBuscar.setFont(fonteFiltro);

        txtBusca = new JTextField(22);
        txtBusca.setFont(fonteFiltro);
        txtBusca.putClientProperty("JTextField.placeholderText", "Digite para filtrar...");

        JLabel lblStatus = new JLabel("Status:");
        lblStatus.setFont(fonteFiltro);

        cbFiltroStatus = new JComboBox<>(
                new String[]{"Todos", "Confirmado", "Em Fabricação", "Finalizado", "Entregue"}
        );
        cbFiltroStatus.setFont(fonteFiltro);

        JButton btnLimpar = new JButton("Limpar");
        btnLimpar.setFont(fonteFiltro);

        // Eventos para filtrar instantaneamente ao digitar ou trocar o Status
        txtBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void removeUpdate(DocumentEvent e) { aplicarFiltros(); }
            @Override public void changedUpdate(DocumentEvent e) { aplicarFiltros(); }
        });

        cbFiltroStatus.addActionListener(e -> aplicarFiltros());

        btnLimpar.addActionListener(e -> {
            txtBusca.setText("");
            cbFiltroStatus.setSelectedIndex(0);
            aplicarFiltros();
        });

        barraFiltro.add(lblBuscar);
        barraFiltro.add(txtBusca);
        barraFiltro.add(Box.createHorizontalStrut(8));
        barraFiltro.add(lblStatus);
        barraFiltro.add(cbFiltroStatus);
        barraFiltro.add(btnLimpar);

        add(barraFiltro, BorderLayout.NORTH);

        // =========================================================================
        // 2. TABELA DE PEDIDOS + SORTER
        // =========================================================================
        modeloTabela = new DefaultTableModel(
                new String[]{"ID", "Cliente", "Peça", "Filamento", "Peso (g)", "Valor (R$)", "Status", "Financeiro"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6 || column == 7;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return switch (columnIndex) {
                    case 0 -> Integer.class;
                    case 4 -> Double.class;
                    case 5 -> BigDecimal.class;
                    default -> String.class;
                };
            }
        };

        tabelaPedidos = new JTable(modeloTabela);
        tabelaPedidos.setRowHeight(30);
        tabelaPedidos.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabelaPedidos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabelaPedidos.setShowHorizontalLines(true);

        // Vincula o ordenador/filtro à tabela
        sorter = new TableRowSorter<>(modeloTabela);
        tabelaPedidos.setRowSorter(sorter);

        // Oculta coluna ID
        tabelaPedidos.getColumnModel().getColumn(0).setMinWidth(0);
        tabelaPedidos.getColumnModel().getColumn(0).setMaxWidth(0);
        tabelaPedidos.getColumnModel().getColumn(0).setWidth(0);

        // Combos inline com 1 clique para abrir
        JComboBox<String> comboStatus = new JComboBox<>(
                new String[]{"Confirmado", "Em Fabricação", "Finalizado", "Entregue"}
        );
        JComboBox<String> comboTag = new JComboBox<>(
                new String[]{"Aguardando Pagamento", "Pago 50%", "Pago Antecipado", "Pago na Entrega"}
        );

        DefaultCellEditor editorStatus = new DefaultCellEditor(comboStatus);
        editorStatus.setClickCountToStart(1);
        tabelaPedidos.getColumnModel().getColumn(6).setCellEditor(editorStatus);

        DefaultCellEditor editorTag = new DefaultCellEditor(comboTag);
        editorTag.setClickCountToStart(1);
        tabelaPedidos.getColumnModel().getColumn(7).setCellEditor(editorTag);

        // Renderizador com cores semânticas + setinha (▾) apenas na linha selecionada
        TableCellRenderer renderizadorSeta = (table, value, isSelected, hasFocus, row, column) -> {
            JPanel celula = new JPanel(new BorderLayout(5, 0));
            celula.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

            String texto = value != null ? value.toString() : "";
            JLabel lblTexto = new JLabel(texto);
            lblTexto.setFont(new Font("Segoe UI", Font.BOLD, 13));

            if (isSelected) {
                celula.setBackground(table.getSelectionBackground());
                lblTexto.setForeground(table.getSelectionForeground());

                JLabel lblSeta = new JLabel("▾");
                lblSeta.setForeground(table.getSelectionForeground());
                celula.add(lblSeta, BorderLayout.EAST);
            } else {
                celula.setBackground(table.getBackground());
                lblTexto.setForeground(obterCorStatus(texto));
            }

            celula.add(lblTexto, BorderLayout.CENTER);
            return celula;
        };

        tabelaPedidos.getColumnModel().getColumn(6).setCellRenderer(renderizadorSeta);
        tabelaPedidos.getColumnModel().getColumn(7).setCellRenderer(renderizadorSeta);

        // Salva automaticamente no SQLite ao trocar a opção
        modeloTabela.addTableModelListener(e -> {
            if (e.getType() == TableModelEvent.UPDATE) {
                int linhaModelo = e.getFirstRow();
                int coluna = e.getColumn();
                if (linhaModelo >= 0 && (coluna == 6 || coluna == 7)) {
                    int idPedido = (int) modeloTabela.getValueAt(linhaModelo, 0);
                    String novoValor = Objects.toString(modeloTabela.getValueAt(linhaModelo, coluna), "").trim();
                    if (novoValor.isEmpty()) {
                        return;
                    }

                    try {
                        if (coluna == 6) {
                            dao.atualizarStatus(idPedido, novoValor);
                        } else {
                            dao.atualizarTagFinanceira(idPedido, novoValor);
                        }
                    } catch (RuntimeException ex) {
                        JOptionPane.showMessageDialog(this, "Erro ao atualizar pedido: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
                        SwingUtilities.invokeLater(this::atualizarTabela);
                    }
                }
            }
        });

        add(new JScrollPane(tabelaPedidos), BorderLayout.CENTER);

        // =========================================================================
        // 3. BARRA INFERIOR DE AÇÕES
        // =========================================================================
        JPanel barraAcoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        JButton btnExcluir = new JButton("X Excluir");
        btnExcluir.setForeground(new Color(255, 82, 82));
        btnExcluir.addActionListener(e -> excluirPedidoSelecionado());

        JButton btnImprimir = new JButton("Imprimir");
        btnImprimir.addActionListener(e -> imprimirTabela());


        barraAcoes.add(btnExcluir);
        barraAcoes.add(Box.createHorizontalStrut(10));
        barraAcoes.add(btnImprimir);

        add(barraAcoes, BorderLayout.SOUTH);
    }

    private void aplicarFiltros() {
        List<RowFilter<Object, Object>> filtros = new ArrayList<>();

        // 1. Filtro por texto nas colunas Cliente (1) ou Peça (2), ignorando maiúsculas/minúsculas
        String texto = txtBusca.getText().trim();
        if (!texto.isEmpty()) {
            filtros.add(RowFilter.regexFilter("(?i)" + Pattern.quote(texto), 1, 2));
        }

        // 2. Filtro exato na coluna Status (6)
        String statusSelecionado = Objects.toString(cbFiltroStatus.getSelectedItem(), "Todos");
        if (!statusSelecionado.equals("Todos")) {
            filtros.add(RowFilter.regexFilter("^" + Pattern.quote(statusSelecionado) + "$", 6));
        }

        if (filtros.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.andFilter(filtros));
        }
    }

    public void atualizarTabela() {
        if (tabelaPedidos != null && tabelaPedidos.isEditing()) {
            tabelaPedidos.getCellEditor().stopCellEditing();
        }
        try {
            modeloTabela.setRowCount(0);
            for (Pedido p : dao.listarTodos()) {
                modeloTabela.addRow(new Object[]{
                        p.getId(), p.getNomeCliente(), p.getNomePeca(), p.getTipoFilamento(),
                        p.getPesoGramas(), p.getValorTotal(), p.getStatusProducao(), p.getTagFinanceira()
                });
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar pedidos: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirPedidoSelecionado() {
        int linhaVisual = tabelaPedidos.getSelectedRow();
        if (linhaVisual == -1) {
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
            // Converte o índice visual (filtrado) para o índice real do modelo
            int linhaModelo = tabelaPedidos.convertRowIndexToModel(linhaVisual);
            int idPedido = (int) modeloTabela.getValueAt(linhaModelo, 0);
            try {
                dao.excluir(idPedido);
                atualizarTabela();
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "Erro ao excluir pedido: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void imprimirTabela() {
        if (tabelaPedidos.isEditing()) {
            tabelaPedidos.getCellEditor().stopCellEditing();
        }
        try {
            MessageFormat cabecalho = new MessageFormat("Relatório de Pedidos");
            MessageFormat rodape = new MessageFormat("Página {0}");

            boolean imprimiu = tabelaPedidos.print(JTable.PrintMode.FIT_WIDTH, cabecalho, rodape);
            if (imprimiu) {
                JOptionPane.showMessageDialog(this, "Impressão enviada com sucesso!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erro ao tentar imprimir: " + ex.getMessage());
        }
    }

    private Color obterCorStatus(String status) {
        if (status == null) {
            Color padrao = UIManager.getColor("Table.foreground");
            return padrao != null ? padrao : Color.BLACK;
        }
        boolean escuro = EstiloUI.isTemaEscuro();
        return switch (status) {
            case "Finalizado", "Entregue", "Pago Antecipado", "Pago na Entrega" ->
                    escuro ? new Color(74, 222, 128) : new Color(22, 163, 74); // Verde
            case "Em Fabricação", "Pago 50%" ->
                    escuro ? new Color(251, 191, 36) : new Color(217, 119, 6); // Âmbar
            case "Aguardando Pagamento" ->
                    escuro ? new Color(248, 113, 113) : new Color(220, 38, 38); // Vermelho
            case "Confirmado" ->
                    escuro ? new Color(56, 189, 248) : new Color(2, 132, 199); // Azul
            default -> {
                Color padrao = UIManager.getColor("Table.foreground");
                yield padrao != null ? padrao : Color.BLACK;
            }
        };
    }
}