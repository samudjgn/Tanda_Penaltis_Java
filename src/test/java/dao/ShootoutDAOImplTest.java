package dao;

import TestClasses.TestMethodsClass;
import dto.PlayerDTO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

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
        PlayerDTO gk = new PlayerDTO("Pepardo", 4, 90, 1);
        int id = playerDAO.savePlayer(gk);
        int tanda = shootoutDAO.saveShootout(id);

        assertTrue(tanda>0, "El id de la tanda no fue guardado correctamente.");

        try(PreparedStatement pstmt = connection.prepareStatement("SELECT * FROM Tanda WHERE id_arquero = ?")){
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            assertTrue(rs.next(), "Debe existir una fila con el id devuelto");
            assertEquals(id, rs.getInt("id_arquero"), "El id del arquero guardado debe ser igual al envíado");
        }
    }




    @Test
    void checkIfPlayerDAODontCommit() throws SQLException {
        PlayerDTO player = new PlayerDTO("Pepillo", 7, 92,1 );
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
        PlayerDTO player = new PlayerDTO("Pepete", 5, 90, 1);
        playerDAO.savePlayer(player);

        assertFalse(connection.isClosed(), "El DAO no debe poder cerrar la conexion");
    }

    @Test
    void checkIfWhenDAOReceivesAConnectionClosedThrowsException() throws SQLException{
        connection.close();
        PlayerDTO player = new PlayerDTO("pepote", 4, 89, 1);
        assertThrows(SQLException.class, () -> playerDAO.savePlayer(player), "Clase DAO no puede recibir una conexion" +
                " ya cerrada.");
    }

}
