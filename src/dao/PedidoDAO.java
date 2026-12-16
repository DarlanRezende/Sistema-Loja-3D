package dao;

import model.Pedido;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {

    public void salvarPedidoCompleto(String nomeCliente, String telefoneCliente, Pedido pedido) {
        String sqlBusca = "SELECT id FROM clientes WHERE telefone = ?";
        String sqlCliente = "INSERT INTO clientes (nome, telefone) VALUES (?, ?)";
        String sqlUltimoId = "SELECT last_insert_rowid()";
        String sqlPedido = "INSERT INTO pedidos (cliente_id, nome_peca, tipo_filamento, peso_gramas, tempo_horas, valor_total, status_producao, tag_financeira) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar()) {
            conn.setAutoCommit(false);

            try {
                int clienteId = 0;

                // 1. Verifica se o telefone já está cadastrado no banco
                try (PreparedStatement stmtBusca = conn.prepareStatement(sqlBusca)) {
                    stmtBusca.setString(1, telefoneCliente.trim());
                    try (ResultSet rsBusca = stmtBusca.executeQuery()) {
                        if (rsBusca.next()) {
                            clienteId = rsBusca.getInt("id");
                        }
                    }
                }

                // 2. Se não existe, insere o novo cliente e recupera o ID gerado pelo SQLite
                if (clienteId == 0) {
                    try (PreparedStatement stmtCli = conn.prepareStatement(sqlCliente)) {
                        stmtCli.setString(1, nomeCliente.trim());
                        stmtCli.setString(2, telefoneCliente.trim());
                        stmtCli.executeUpdate();
                    }

                    try (Statement stmtId = conn.createStatement();
                         ResultSet rsId = stmtId.executeQuery(sqlUltimoId)) {
                        if (rsId.next()) {
                            clienteId = rsId.getInt(1);
                        }
                    }
                }

                // 3. Salva o novo pedido vinculado ao ID do cliente
                try (PreparedStatement stmtPed = conn.prepareStatement(sqlPedido)) {
                    stmtPed.setInt(1, clienteId);
                    stmtPed.setString(2, pedido.getNomePeca());
                    stmtPed.setString(3, pedido.getTipoFilamento());
                    stmtPed.setDouble(4, pedido.getPesoGramas());
                    stmtPed.setDouble(5, pedido.getTempoHoras());
                    stmtPed.setBigDecimal(6, pedido.getValorTotal());
                    stmtPed.setString(7, pedido.getStatusProducao());
                    stmtPed.setString(8, pedido.getTagFinanceira());
                    stmtPed.executeUpdate();
                }

                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar pedido: " + e.getMessage(), e);
        }
    }

    public List<Pedido> listarTodos() {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT p.*, c.nome AS nome_cliente FROM pedidos p INNER JOIN clientes c ON p.cliente_id = c.id ORDER BY p.id DESC";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Pedido p = new Pedido();
                p.setId(rs.getInt("id"));
                p.setClienteId(rs.getInt("cliente_id"));
                p.setNomeCliente(rs.getString("nome_cliente"));
                p.setNomePeca(rs.getString("nome_peca"));
                p.setTipoFilamento(rs.getString("tipo_filamento"));
                p.setPesoGramas(rs.getDouble("peso_gramas"));
                p.setTempoHoras(rs.getDouble("tempo_horas"));
                p.setValorTotal(rs.getBigDecimal("valor_total"));
                p.setStatusProducao(rs.getString("status_producao"));
                p.setTagFinanceira(rs.getString("tag_financeira"));
                lista.add(p);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar pedidos: " + e.getMessage(), e);
        }
        return lista;
    }

    public void atualizarStatus(int idPedido, String novoStatus) {
        String sql = "UPDATE pedidos SET status_producao = ? WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, novoStatus);
            stmt.setInt(2, idPedido);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar status: " + e.getMessage(), e);
        }
    }

    public void atualizarTagFinanceira(int idPedido, String novaTag) {
        String sql = "UPDATE pedidos SET tag_financeira = ? WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, novaTag);
            stmt.setInt(2, idPedido);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar tag: " + e.getMessage(), e);
        }
    }

    public void excluir(int idPedido) {
        String sql = "DELETE FROM pedidos WHERE id = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idPedido);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir pedido: " + e.getMessage(), e);
        }
    }

    public String buscarNomeClientePorTelefone(String telefone) {
        String sql = "SELECT nome FROM clientes WHERE telefone = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, telefone);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("nome");
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar cliente: " + e.getMessage(), e);
        }
    }

    public List<String> buscarClientesPorNome(String nomeBusca) {
        List<String> resultados = new ArrayList<>();
        String sql = "SELECT nome, telefone FROM clientes WHERE nome LIKE ? ORDER BY nome ASC";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + nomeBusca + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String item = rs.getString("nome") + " | " + rs.getString("telefone");
                    resultados.add(item);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar clientes por nome: " + e.getMessage(), e);
        }
        return resultados;
    }
}
