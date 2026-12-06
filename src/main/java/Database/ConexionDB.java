package Database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    private static final String URL = "jdbc:mysql://localhost:3306/torneo_penaltis";
    private static final String USER = "samu_db";
    private static final String PASSWORD = "my_password";

    public static Connection getConnection() throws SQLException {
        Connection connection = null;

        connection = DriverManager.getConnection(URL, USER, PASSWORD);

            System.out.println("¡Conexión exitosa a la base de datos de tu torneo!");

        return connection;
    }

    }

