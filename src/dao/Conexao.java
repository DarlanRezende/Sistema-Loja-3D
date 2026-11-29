package dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class Conexao {

    public static Connection conectar() throws SQLException {
        try {
            Properties props = getProperties();

            String url = props.getProperty("base.url");
            String usuario = props.getProperty("base.user");
            String senha = props.getProperty("base.password");

            return DriverManager.getConnection(url, usuario, senha);

        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler o arquivo connection.properties: " + e.getMessage(), e);
        }
    }

    private static Properties getProperties() throws IOException {
        Properties props = new Properties();
        InputStream arquivo = Conexao.class.getResourceAsStream("/connection.properties");

        if (arquivo == null) {
            throw new IOException("Arquivo connection.properties não encontrado dentro de src!");
        }

        props.load(arquivo);
        return props;
    }
}