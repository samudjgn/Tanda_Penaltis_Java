package dao;

import TestClasses.TestMethodsClass;
import dto.PlayerDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.sql.*;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

public class ShootoutDAOImplTest extends TestMethodsClass {

    private ShootoutDAOImpl shootoutDAO;
    private PlayerDAOImpl playerDAO;

    @BeforeEach
    public void createDAO(){
        shootoutDAO = new ShootoutDAOImpl(connection);
        playerDAO = new PlayerDAOImpl(connection);
    }

    @Test
    void saveGoalkeeperId() throws SQLException {
        PlayerDTO gk = new PlayerDTO("Pepardo", 4, 90);
        int id_gk = playerDAO.savePlayer(gk);
        int id_shootout = shootoutDAO.saveShootout(id_gk);

        assertTrue(id_shootout >0, "El id de la tanda debe ser mayor que cero.");

        try(PreparedStatement pstmt = connection.prepareStatement("SELECT * FROM Tanda WHERE id_tanda = ?")){
            pstmt.setInt(1, id_shootout);
            ResultSet rs = pstmt.executeQuery();

            assertTrue(rs.next(), "Debe existir una fila con el id de la tanda devuelto");
            assertEquals(id_gk, rs.getInt("id_arquero"), "El id_gk del arquero guardado debe ser igual al envíado");
        }
    }

    @Test
    void receiveNonExistentId(){
        int id_gk = -1;
            assertThrows(SQLIntegrityConstraintViolationException.class, () -> shootoutDAO.saveShootout(id_gk), "Inválido, " +
                    "id recibido es inexistente.");
    }

    @Test
    void chefIfDateIsSavedCorrectly() throws SQLException {
        PlayerDTO gk = new PlayerDTO("Pepardo", 4, 90);
        int id_gk = playerDAO.savePlayer(gk);
        int id_shootout = shootoutDAO.saveShootout(id_gk);

        try(PreparedStatement pstmt = connection.prepareStatement("SELECT * FROM Tanda WHERE id_tanda = ?")){
            pstmt.setInt(1, id_shootout);
            ResultSet rs = pstmt.executeQuery();
            assertTrue(rs.next(), "Debe existir una fila con el id devuelto");
            assertNotNull(rs.getTimestamp("fecha"), "El valor de la fecha no puede ser nulo");
        }
    }

    @Test
    void checkIfWithTwoOrMoreShootoutDAODontBreak() throws SQLException{
        PlayerDTO gk = new PlayerDTO("Pepiti", 1, 90);
        int id_gk = playerDAO.savePlayer(gk);
        int id_shootout = shootoutDAO.saveShootout(id_gk);
        int id_shootout2 = shootoutDAO.saveShootout(id_gk);

        assertTrue(id_shootout > 0 && id_shootout2 > 0, "El ID de las tandas debe ser mayor que cero");
        try(PreparedStatement pstmt = connection.prepareStatement("SELECT COUNT(*) AS total FROM Tanda WHERE id_arquero = ?")){
            pstmt.setInt(1, id_gk);

            assertTrue(id_shootout != id_shootout2, "El id de la tanda debe ser diferente al de la siguiente");
            ResultSet rs = pstmt.executeQuery();

            rs.next();
            assertEquals(2, rs.getInt("total"),"El numero de tandas debe ser igual al numero de tandas insertadas" );
        }
    }


    @Test
    void checkIfShootoutDAODontCommit() throws SQLException {
        PlayerDTO player = new PlayerDTO("Pepillo", 7, 92);
        int id_gk = playerDAO.savePlayer(player);
        shootoutDAO.saveShootout(id_gk);
        connection.rollback();
        try(PreparedStatement pstmt = connection.prepareStatement( "SELECT * FROM Jugador WHERE id_jugador = ?")){
            pstmt.setInt(1, id_gk);
            ResultSet rs = pstmt.executeQuery();
            assertFalse(rs.next(), "El commit no debe poder ser realizado por ninguna clase DAO.");
        }
    }

    @Test
    void checkIfDAODontCloseConnection() throws SQLException{
        PlayerDTO player = new PlayerDTO("Pepete", 5, 90);
        int id_gk = playerDAO.savePlayer(player);
        shootoutDAO.saveShootout(id_gk);

        assertFalse(connection.isClosed(), "El DAO no debe poder cerrar la conexion");
    }

    @Test
    void checkIfWhenDAOReceivesAConnectionClosedThrowsException() throws SQLException{
        PlayerDTO player = new PlayerDTO("pepote", 4, 89);
        int id_gk = playerDAO.savePlayer(player);
        connection.close();

        assertThrows(SQLException.class, () -> shootoutDAO.saveShootout(id_gk), "Clase DAO no puede recibir una conexion" +
                " ya cerrada.");
    }
}
