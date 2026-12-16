package dao;

import model.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ClienteDAO {

    // 1. Listar todos ou filtrar por nome/telefone
    public List<Cliente> listar(String filtro) {
        List<Cliente> lista = new ArrayList<>();
        String termo = filtro == null ? "" : filtro.trim();
        String sql = "SELECT * FROM clientes WHERE nome LIKE ? OR telefone LIKE ? ORDER BY nome ASC";

        try (Connection conn = Conexao.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + termo + "%");
            stmt.setString(2, "%" + termo + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Cliente c = new Cliente();
                    c.setId(rs.getInt("id"));
                    c.setNome(Objects.toString(rs.getString("nome"), ""));
                    c.setTelefone(Objects.toString(rs.getString("telefone"), ""));
                    lista.add(c);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar clientes: " + e.getMessage(), e);
        }
        return lista;
    }

    // 2. Atualizar nome e telefone de um cliente
    public void atualizar(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente inválido.");
        }
        String nome = Objects.toString(cliente.getNome(), "").trim();
        String telefone = Objects.toString(cliente.getTelefone(), "").trim();
        if (nome.isEmpty() || telefone.isEmpty()) {
            throw new IllegalArgumentException("Nome e telefone do cliente são obrigatórios.");
        }

        String sqlDuplicado = "SELECT id FROM clientes WHERE telefone = ? AND id <> ?";
        String sql = "UPDATE clientes SET nome = ?, telefone = ? WHERE id = ?";
        try (Connection conn = Conexao.conectar()) {
            try (PreparedStatement stmtDup = conn.prepareStatement(sqlDuplicado)) {
                stmtDup.setString(1, telefone);
                stmtDup.setInt(2, cliente.getId());
                try (ResultSet rs = stmtDup.executeQuery()) {
                    if (rs.next()) {
                        throw new IllegalArgumentException("Já existe outro cliente cadastrado com esse telefone.");
                    }
                }
            }

            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, nome);
                stmt.setString(2, telefone);
                stmt.setInt(3, cliente.getId());
                int atualizados = stmt.executeUpdate();
                if (atualizados == 0) {
                    throw new RuntimeException("Cliente não encontrado para atualização.");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar cliente: " + e.getMessage(), e);
        }
    }

    // 3. Excluir cliente do banco (com transação e fechamento seguro para SQLite)
    public void excluir(int idCliente) {
        String sqlPedidos = "DELETE FROM pedidos WHERE cliente_id = ?";
        String sqlCliente = "DELETE FROM clientes WHERE id = ?";

        try (Connection conn = Conexao.conectar()) {
            conn.setAutoCommit(false);
            try (PreparedStatement stmtPed = conn.prepareStatement(sqlPedidos);
                 PreparedStatement stmtCli = conn.prepareStatement(sqlCliente)) {

                stmtPed.setInt(1, idCliente);
                stmtPed.executeUpdate();

                stmtCli.setInt(1, idCliente);
                stmtCli.executeUpdate();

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
            throw new RuntimeException("Erro ao excluir cliente: " + e.getMessage(), e);
        }
    }
}
