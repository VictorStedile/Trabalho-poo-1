package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

public class Conexao {
    public static Connection conectar() throws SQLException {
        Properties config = new Properties();
        try (InputStreamReader arquivo = new InputStreamReader(new FileInputStream("db.properties"), StandardCharsets.UTF_8)) {
            config.load(arquivo);
        } catch (IOException e) {
            throw new SQLException("Não foi possível ler db.properties na pasta do projeto.", e);
        }
        String url = config.getProperty("url");
        String usuario = config.getProperty("usuario");
        String senha = config.getProperty("senha");
        return DriverManager.getConnection(url, usuario, senha);
    }
}
