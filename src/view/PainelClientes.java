package view;

import dao.ClienteDAO;
import model.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Objects;

public class PainelClientes extends JPanel {

    private JTable tabelaClientes;
    private DefaultTableModel modeloTabelaClientes;
    private JTextField txtFiltroCliente;
    private final ClienteDAO clienteDao = new ClienteDAO();
    private final Runnable aoAtualizarCliente;

    public PainelClientes(Runnable aoAtualizarCliente) {
        this.aoAtualizarCliente = aoAtualizarCliente;
        inicializarUI();
        atualizarTabela("");
    }

    private void inicializarUI() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        // Barra superior de Consulta
        JPanel barraBusca = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtFiltroCliente = new JTextField(25);
        txtFiltroCliente.addActionListener(e -> atualizarTabela(txtFiltroCliente.getText().trim()));
        JButton btnPesquisar = new JButton("Consultar", EstiloUI.criarIconeLupa());
        JButton btnLimparBusca = new JButton("Mostrar Todos");

        btnPesquisar.addActionListener(e -> atualizarTabela(txtFiltroCliente.getText().trim()));
        btnLimparBusca.addActionListener(e -> {
            txtFiltroCliente.setText("");
            atualizarTabela("");
        });

        barraBusca.add(new JLabel("Buscar por Nome ou Telefone:"));
        barraBusca.add(txtFiltroCliente);
        barraBusca.add(btnPesquisar);
        barraBusca.add(btnLimparBusca);
        add(barraBusca, BorderLayout.NORTH);

        // Tabela de Clientes
        modeloTabelaClientes = new DefaultTableModel(new String[]{"ID", "Nome do Cliente", "Telefone / WhatsApp"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tabelaClientes = new JTable(modeloTabelaClientes);
        tabelaClientes.setRowHeight(28);
        tabelaClientes.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        tabelaClientes.getColumnModel().getColumn(0).setMinWidth(0);
        tabelaClientes.getColumnModel().getColumn(0).setMaxWidth(0);
        tabelaClientes.getColumnModel().getColumn(0).setWidth(0);

        add(new JScrollPane(tabelaClientes), BorderLayout.CENTER);

        // Barra inferior
        JPanel barraAcoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnEditar = new JButton("Editar Cliente");
        JButton btnExcluirCliente = new JButton("X Excluir Cliente");
        btnExcluirCliente.setForeground(new Color(239, 68, 68));

        btnEditar.addActionListener(e -> editarClienteSelecionado());
        btnExcluirCliente.addActionListener(e -> excluirClienteSelecionado());

        barraAcoes.add(btnEditar);
        barraAcoes.add(Box.createHorizontalStrut(15));
        barraAcoes.add(btnExcluirCliente);
        add(barraAcoes, BorderLayout.SOUTH);
    }

    public void atualizarTabela(String filtro) {
        try {
            modeloTabelaClientes.setRowCount(0);
            for (Cliente c : clienteDao.listar(filtro)) {
                modeloTabelaClientes.addRow(new Object[]{c.getId(), c.getNome(), c.getTelefone()});
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar clientes: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editarClienteSelecionado() {
        int linhaVisual = tabelaClientes.getSelectedRow();
        if (linhaVisual == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela para editar!");
            return;
        }
        int linha = tabelaClientes.convertRowIndexToModel(linhaVisual);

        int id = (int) modeloTabelaClientes.getValueAt(linha, 0);
        String nomeAtual = Objects.toString(modeloTabelaClientes.getValueAt(linha, 1), "");
        String telAtual = Objects.toString(modeloTabelaClientes.getValueAt(linha, 2), "");

        JTextField campoNome = new JTextField(nomeAtual);
        JTextField campoTelefone = new JTextField(telAtual);
        Object[] formulario = {
                "Nome do Cliente:", campoNome,
                "Telefone / WhatsApp:", campoTelefone
        };

        int opcao = JOptionPane.showConfirmDialog(this, formulario, "Editar Cliente", JOptionPane.OK_CANCEL_OPTION);
        if (opcao == JOptionPane.OK_OPTION) {
            String novoNome = campoNome.getText().trim();
            String novoTelefone = campoTelefone.getText().trim();
            if (novoNome.isEmpty() || novoTelefone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nome e telefone não podem ficar vazios!");
                return;
            }
            Cliente c = new Cliente();
            c.setId(id);
            c.setNome(novoNome);
            c.setTelefone(novoTelefone);

            try {
                clienteDao.atualizar(c);
                atualizarTabela(txtFiltroCliente.getText().trim());
                if (aoAtualizarCliente != null) {
                    aoAtualizarCliente.run();
                }
                JOptionPane.showMessageDialog(this, "Cliente atualizado com sucesso!");
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "Erro ao atualizar cliente: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void excluirClienteSelecionado() {
        int linhaVisual = tabelaClientes.getSelectedRow();
        if (linhaVisual == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela para excluir!");
            return;
        }
        int linha = tabelaClientes.convertRowIndexToModel(linhaVisual);

        String nomeCliente = Objects.toString(modeloTabelaClientes.getValueAt(linha, 1), "");
        int resposta = JOptionPane.showConfirmDialog(
                this,
                "Tem certeza que deseja excluir o cliente \"" + nomeCliente + "\"?\n(Isso também apagará os pedidos vinculados a ele no banco).",
                "Confirmar Exclusão",
                JOptionPane.YES_NO_OPTION
        );

        if (resposta == JOptionPane.YES_OPTION) {
            int id = (int) modeloTabelaClientes.getValueAt(linha, 0);
            try {
                clienteDao.excluir(id);
                atualizarTabela(txtFiltroCliente.getText().trim());
                if (aoAtualizarCliente != null) {
                    aoAtualizarCliente.run();
                }
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this, "Erro ao excluir cliente: " + ex.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}