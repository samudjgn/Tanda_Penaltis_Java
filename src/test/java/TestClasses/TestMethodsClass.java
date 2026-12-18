package TestClasses;

import dao.PlayerDAOImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public abstract class TestMethodsClass {

    public Connection connection;
    private static final String URL = "jdbc:mysql://localhost:3306/torneo_penaltis_test?rewriteBatchedStatements=true";
    private static final String USER = System.getenv("DB_TEST_USER");
    private static final String PASSWORD = System.getenv("DB_TEST_PASSWORD");

    @BeforeEach
    public void beforeTest() throws SQLException{
        Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
        connection.setAutoCommit(false);
        this.connection = connection;

    }

    @AfterEach
    public void afterTest() throws SQLException{
        if (!connection.isClosed()) {
            connection.rollback();
            connection.close();
        }
    }
}
