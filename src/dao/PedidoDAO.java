package dao;

import model.Cliente;
import model.Pedido;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PedidoDAO {

    public void salvarPedidoCompleto(String nomeCliente, String telefoneCliente, Pedido pedido) {
        String nomeLimpo = Objects.toString(nomeCliente, "").trim();
        String telefoneLimpo = Objects.toString(telefoneCliente, "").trim();
        if (nomeLimpo.isEmpty() || telefoneLimpo.isEmpty()) {
            throw new IllegalArgumentException("Nome e telefone do cliente são obrigatórios.");
        }
        if (pedido == null) {
            throw new IllegalArgumentException("Pedido inválido.");
        }
        String nomePeca = Objects.toString(pedido.getNomePeca(), "").trim();
        String tipoFilamento = Objects.toString(pedido.getTipoFilamento(), "").trim();
        if (nomePeca.isEmpty() || tipoFilamento.isEmpty()) {
            throw new IllegalArgumentException("Nome da peça e tipo de filamento são obrigatórios.");
        }
        if (pedido.getValorTotal() == null) {
            throw new IllegalArgumentException("O valor total do pedido não pode ser nulo.");
        }

        String sqlBusca = "SELECT id FROM clientes WHERE telefone = ?";
        String sqlCliente = "INSERT INTO clientes (nome, telefone) VALUES (?, ?)";
        String sqlPedido = "INSERT INTO pedidos (cliente_id, nome_peca, tipo_filamento, peso_gramas, tempo_horas, valor_total, status_producao, tag_financeira) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Conexao.conectar()) {
            conn.setAutoCommit(false);

            try {
                int clienteId = 0;

                // 1. Verifica se o telefone já está cadastrado no banco
                try (PreparedStatement stmtBusca = conn.prepareStatement(sqlBusca)) {
                    stmtBusca.setString(1, telefoneLimpo);
                    try (ResultSet rsBusca = stmtBusca.executeQuery()) {
                        if (rsBusca.next()) {
                            clienteId = rsBusca.getInt("id");
                        }
                    }
                }

                // 2. Se não existe, insere o novo cliente e recupera o ID gerado pelo SQLite
                if (clienteId == 0) {
                    try (PreparedStatement stmtCli = conn.prepareStatement(sqlCliente, Statement.RETURN_GENERATED_KEYS)) {
                        stmtCli.setString(1, nomeLimpo);
                        stmtCli.setString(2, telefoneLimpo);
                        stmtCli.executeUpdate();
                        try (ResultSet rsId = stmtCli.getGeneratedKeys()) {
                            if (rsId.next()) {
                                clienteId = rsId.getInt(1);
                            }
                        }
                    }
                    if (clienteId <= 0) {
                        throw new SQLException("Não foi possível obter o ID do cliente inserido.");
                    }
                }

                // 3. Salva o novo pedido vinculado ao ID do cliente
                try (PreparedStatement stmtPed = conn.prepareStatement(sqlPedido)) {
                    stmtPed.setInt(1, clienteId);
                    stmtPed.setString(2, nomePeca);
                    stmtPed.setString(3, tipoFilamento);
                    stmtPed.setDouble(4, pedido.getPesoGramas());
                    stmtPed.setDouble(5, pedido.getTempoHoras());
                    stmtPed.setBigDecimal(6, pedido.getValorTotal().setScale(2, RoundingMode.HALF_UP));
                    stmtPed.setString(7, Objects.toString(pedido.getStatusProducao(), "Confirmado"));
                    stmtPed.setString(8, Objects.toString(pedido.getTagFinanceira(), "Aguardando Pagamento"));
                    stmtPed.executeUpdate();
                }

                conn.commit();
            } catch (SQLException | RuntimeException ex) {
                try {
                    conn.rollback();
                } catch (SQLException rbEx) {
                    ex.addSuppressed(rbEx);
                }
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
                p.setNomeCliente(Objects.toString(rs.getString("nome_cliente"), ""));
                p.setNomePeca(Objects.toString(rs.getString("nome_peca"), ""));
                p.setTipoFilamento(Objects.toString(rs.getString("tipo_filamento"), ""));
                p.setPesoGramas(rs.getDouble("peso_gramas"));
                p.setTempoHoras(rs.getDouble("tempo_horas"));
                BigDecimal valorTotal = rs.getBigDecimal("valor_total");
                p.setValorTotal(valorTotal != null ? valorTotal.setScale(2, RoundingMode.HALF_UP) : BigDecimal.ZERO);
                p.setStatusProducao(Objects.toString(rs.getString("status_producao"), "Confirmado"));
                p.setTagFinanceira(Objects.toString(rs.getString("tag_financeira"), "Aguardando Pagamento"));
                lista.add(p);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar pedidos: " + e.getMessage(), e);
        }
        return lista;
    }

    public void atualizarStatus(int idPedido, String novoStatus) {
        atualizarCampoPedido("UPDATE pedidos SET status_producao = ? WHERE id = ?", novoStatus, idPedido, "status");
    }

    public void atualizarTagFinanceira(int idPedido, String novaTag) {
        atualizarCampoPedido("UPDATE pedidos SET tag_financeira = ? WHERE id = ?", novaTag, idPedido, "tag");
    }

    private void atualizarCampoPedido(String sql, String novoValor, int idPedido, String nomeCampo) {
        if (novoValor == null || novoValor.trim().isEmpty()) {
            throw new IllegalArgumentException("Valor inválido para " + nomeCampo + ".");
        }
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, novoValor.trim());
            stmt.setInt(2, idPedido);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar " + nomeCampo + ": " + e.getMessage(), e);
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
        if (telefone == null || telefone.trim().isEmpty()) {
            return null;
        }
        String sql = "SELECT nome FROM clientes WHERE telefone = ?";
        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, telefone.trim());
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
        for (Cliente c : buscarClientesDetalhadoPorNome(nomeBusca)) {
            resultados.add(c.getNome() + " | " + c.getTelefone());
        }
        return resultados;
    }

    public List<Cliente> buscarClientesDetalhadoPorNome(String nomeBusca) {
        List<Cliente> resultados = new ArrayList<>();
        String termo = nomeBusca == null ? "" : nomeBusca.trim();
        String sql = "SELECT id, nome, telefone FROM clientes WHERE nome LIKE ? ORDER BY nome ASC";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + termo + "%");
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Cliente c = new Cliente();
                    c.setId(rs.getInt("id"));
                    c.setNome(Objects.toString(rs.getString("nome"), ""));
                    c.setTelefone(Objects.toString(rs.getString("telefone"), ""));
                    resultados.add(c);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar clientes por nome: " + e.getMessage(), e);
        }
        return resultados;
    }
}
