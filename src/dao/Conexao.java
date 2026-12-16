package dao;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Conexao {

    private static final String PASTA_DADOS = System.getProperty("user.home") + File.separator + ".sistemaloja3d";
    private static final String URL_SQLITE = "jdbc:sqlite:" + PASTA_DADOS + File.separator + "loja3d.db";

    public static Connection conectar() throws SQLException {
        // Garante que a pasta de dados exista no computador do usuário
        File diretorio = new File(PASTA_DADOS);
        if (!diretorio.exists()) {
            diretorio.mkdirs();
        }

        Connection conn = DriverManager.getConnection(URL_SQLITE);

        // Ativa o suporte a chaves estrangeiras (CASCADE) no SQLite
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }

        inicializarTabelas(conn);
        return conn;
    }

    private static void inicializarTabelas(Connection conn) throws SQLException {
        String sqlClientes = """
                CREATE TABLE IF NOT EXISTS clientes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL,
                    telefone TEXT
                );
                """;

        String sqlPedidos = """
                CREATE TABLE IF NOT EXISTS pedidos (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    cliente_id INTEGER NOT NULL,
                    nome_peca TEXT NOT NULL,
                    tipo_filamento TEXT NOT NULL,
                    peso_gramas REAL NOT NULL,
                    tempo_horas REAL NOT NULL,
                    valor_total REAL NOT NULL,
                    status_producao TEXT DEFAULT 'Confirmado',
                    tag_financeira TEXT DEFAULT 'Aguardando Pagamento',
                    FOREIGN KEY (cliente_id) REFERENCES clientes(id) ON DELETE CASCADE
                );
                """;

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sqlClientes);
            stmt.execute(sqlPedidos);
        }
    }
}