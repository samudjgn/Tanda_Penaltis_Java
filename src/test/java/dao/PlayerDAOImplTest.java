package dao;

import dto.PlayerDTO;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.*;

import static org.junit.jupiter.api.Assertions.*;


public class PlayerDAOImplTest {

    private Connection connection;
    private PlayerDAOImpl playerDAO;
    private static final String URL = "jdbc:mysql://localhost:3306/torneo_penaltis_test";
    private static final String USER = System.getenv("DB_TEST_USER");
    private static final String PASSWORD = System.getenv("DB_TEST_PASSWORD");

    @BeforeEach
    public void setUp() throws SQLException {
        Connection connection = DriverManager.getConnection(URL, USER, PASSWORD);
        connection.setAutoCommit(false);
        this.connection = connection;
        playerDAO = new PlayerDAOImpl(connection);
    }

    @AfterEach
    public void tearDown() throws SQLException {
        if (!connection.isClosed()) {
            connection.rollback();
            connection.close();
        }
    }

    @Test
    void saveNormalPlayerTest() throws SQLException {
        PlayerDTO player = new PlayerDTO("Pepillo", 7, 92);
        int id = playerDAO.savePlayer(player);
        assertTrue(id > 0, "El id debe ser mayor que cero");
        try (PreparedStatement pstmt = connection.prepareStatement("SELECT * FROM Jugador WHERE id_jugador = ?")) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            assertTrue(rs.next(), "Debe existir una fila con el ID devuelto.");
            assertEquals(player.getPlayerName(), rs.getString("nombre_jugador"), "El nombre guardado debe ser igual al envíado");
            assertEquals(player.getJerseyNumber(), rs.getInt("dorsal_jugador"), "El dorsal guardado debe ser igual al envíado");
            assertEquals(player.getSkillLevel(), rs.getInt("habilidad_jugador"), "El numero guardado debe ser igual al envíado");
        }
    }

    @Test
    void saveCorrectlyPlayerNameWithDiaeresis() throws SQLException {
        PlayerDTO player = new PlayerDTO("Müller", 10, 91);
        int id = playerDAO.savePlayer(player);
        try(PreparedStatement pstmt = connection.prepareStatement("SELECT * FROM Jugador WHERE id_jugador = ?")){
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            assertTrue(rs.next(), "Debe existir una fila con el id devuelto");
            assertEquals(player.getPlayerName(), rs.getString("nombre_jugador"), "El nombre guardado debe ser igual al envíado");
        }
    }

    @Test
    void saveCorrectlyPlayerNameWithApostrophe() throws SQLException {
        PlayerDTO player = new PlayerDTO("D'Alessandro", 10, 91);
        int id = playerDAO.savePlayer(player);
        try(PreparedStatement pstmt = connection.prepareStatement("SELECT * FROM Jugador WHERE id_jugador = ?")){
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            assertTrue(rs.next(), "Debe existir una fila con el id devuelto");
            assertEquals(player.getPlayerName(), rs.getString("nombre_jugador"), "El nombre guardado debe ser igual al envíado");
        }
    }

    @Test
    void saveNamePlayerTooLong() {
        PlayerDTO player = new PlayerDTO("Papaastatotopuluscombinadoconmessiycristianoronaldoalavezconlagambetadeneymaryeltirodehaalandlamagiaderonaldoelfenomeono", 10, 91);
        assertThrows(SQLException.class, () -> playerDAO.savePlayer(player),
                "Un nombre más largo que la columna debe lanzar SQLException");
    }

    @Test
    void checkIfPlayerDAODontCommit() throws SQLException {
        PlayerDTO player = new PlayerDTO("Pepillo", 7, 92);
        int id = playerDAO.savePlayer(player);
        connection.rollback();
        try(PreparedStatement pstmt = connection.prepareStatement( "SELECT * FROM Jugador WHERE id_jugador = ?")){
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            assertFalse(rs.next(), "El commit no debe poder ser realizado por ninguna clase DAO.");
        }
    }

    @Test
    void checkIfDAODontCloseConnection() throws SQLException{
        PlayerDTO player = new PlayerDTO("Pepete", 5, 90);
        playerDAO.savePlayer(player);

            assertFalse(connection.isClosed(), "El DAO no debe poder cerrar la conexion");
    }

    @Test
    void checkIfWhenDAOReceivesAConnectionClosedThrowsException() throws SQLException{
        connection.close();
        PlayerDTO player = new PlayerDTO("pepote", 4, 89);
        assertThrows(SQLException.class, () -> playerDAO.savePlayer(player), "Clase DAO no puede recibir una conexion" +
                " ya cerrada.");
    }
}

























