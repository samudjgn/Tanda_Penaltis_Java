package dao;

import TestClasses.TestMethodsClass;
import dto.PlayerDTO;
import dto.ShootoutRegisterDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class SinglePenaltyDAOImplTest extends TestMethodsClass {

    private PlayerDAO playerDAO;
    private ShootoutDAO shootoutDAO;
    private SinglePenaltyDAO singlepenaltyDAO;

    @BeforeEach
    public void createDAO(){
        playerDAO = new PlayerDAOImpl(connection);
        shootoutDAO = new ShootoutDAOImpl(connection);
        singlepenaltyDAO = new SinglePenaltyDAOImpl(connection);
    }

    @Test
    void saveNormalSinglePenalty() throws SQLException {
        PlayerDTO gk = new PlayerDTO("Neuer", 1, 93);
        PlayerDTO kicker1 = new PlayerDTO("CR7", 7, 95);
        PlayerDTO kicker2 = new PlayerDTO("Messi", 10, 94);
        PlayerDTO kicker3 = new PlayerDTO("Neymar", 11, 93);
        int id_gk = playerDAO.savePlayer(gk);
        List<ShootoutRegisterDTO> details = new ArrayList<>();
        int id_kicker1 = playerDAO.savePlayer(kicker1);
        int id_kicker2 = playerDAO.savePlayer(kicker2);
        int id_kicker3 = playerDAO.savePlayer(kicker3);
        int id_shootout = shootoutDAO.saveShootout(id_gk);
        ShootoutRegisterDTO penalty1 = new ShootoutRegisterDTO(id_kicker1, 1, 0);
        ShootoutRegisterDTO penalty2 = new ShootoutRegisterDTO(id_kicker2, 0, 1);
        ShootoutRegisterDTO penalty3 = new ShootoutRegisterDTO(id_kicker3, 1, 0);
        details.add(penalty1);
        details.add(penalty2);
        details.add(penalty3);
        singlepenaltyDAO.savePenaltyDetails(id_shootout, details);

        try(PreparedStatement pstmt = connection.prepareStatement("SELECT * FROM Detalle_Penalti WHERE id_tanda = ? ORDER BY id_penalti")){
            pstmt.setInt(1, id_shootout);

            ResultSet rs = pstmt.executeQuery();
            for(ShootoutRegisterDTO penalties : details){
                assertTrue(rs.next(), "No hay elementos guardados en la lista de penaltis");
                assertEquals(penalties.kickerId(), rs.getInt("id_tirador"), "El id del tirador debe ser igual al id recibido");
                assertEquals(penalties.goals(), rs.getInt("goles"), "Los goles guardados deben ser igual a los goles recibidos");
                assertEquals(penalties.saves(), rs.getInt("atajadas"), "Las atajadas guardadas deben ser igual a las atajadas recibidas");
            }
            assertFalse(rs.next(), "No debe haber más filas de las que se guardaron.");
        }
    }

    @Test
    void emptyListThrowsIllegalArgumentException() throws SQLException{
        PlayerDTO gk = new PlayerDTO("Cech", 1, 92);
        int id_gk = playerDAO.savePlayer(gk);
        int id_shootout = shootoutDAO.saveShootout(id_gk);
        List<ShootoutRegisterDTO> details = new ArrayList<>();

        assertThrows(IllegalArgumentException.class, () ->singlepenaltyDAO.savePenaltyDetails(id_shootout, details), "El método no puede recibir listas vacías" );
    }

    @Test
    void nullListThrowsIllegalArgumentException() throws SQLException{
        PlayerDTO gk = new PlayerDTO("Kaká", 8, 93);
        int id_gk = playerDAO.savePlayer(gk);
        int id_shootout = shootoutDAO.saveShootout(id_gk);

        assertThrows(IllegalArgumentException.class, () ->singlepenaltyDAO.savePenaltyDetails(id_shootout, null), "El método no puede recibir listas nulas" );
    }

    @Test
    void invalidDataInTheMiddleOfInsertion()  throws SQLException {
        PlayerDTO gk = new PlayerDTO("Casillas", 1, 92);
        PlayerDTO kicker1 = new PlayerDTO("Zlatan", 9, 91);
        PlayerDTO kicker2 = new PlayerDTO("Shev", 21, 90);
        int idGk = playerDAO.savePlayer(gk);
        int idKicker1 = playerDAO.savePlayer(kicker1);
        int idKicker2 = playerDAO.savePlayer(kicker2);
        int idKicker3 = -1;
        int idshootout = shootoutDAO.saveShootout(idGk);
        List<ShootoutRegisterDTO> details = new ArrayList<>();
        ShootoutRegisterDTO penalty1 = new ShootoutRegisterDTO(idKicker1,1, 0);
        ShootoutRegisterDTO penalty2 = new ShootoutRegisterDTO(idKicker2,0, 1);
        ShootoutRegisterDTO penalty3 = new ShootoutRegisterDTO(idKicker3,0, 1);
        details.add(penalty1);
        details.add(penalty2);
        details.add(penalty3);
        assertThrows(BatchUpdateException.class, ()-> singlepenaltyDAO.savePenaltyDetails(idshootout, details), "Un tirador inexistente en " +
                "medio del lote debe lanzar la excepción de integridad");
        connection.rollback();

        try(PreparedStatement pstmt = connection.prepareStatement("SELECT COUNT(*) AS total FROM Detalle_Penalti WHERE id_tanda = ?")){
            pstmt.setInt(1, idshootout);
            ResultSet rs = pstmt.executeQuery();
            assertTrue(rs.next(), "No hay elementos guardados en la lista de penaltis");
            assertEquals(0, rs.getInt("total"), "Con id de jugador inexistente no se deben haber guardado los datos");
        }
    }

    @Test
    void invalidAmountOfStatsCase1() throws SQLException{
        PlayerDTO gk = new PlayerDTO("AbraCadabra", 1, 92);
        PlayerDTO kicker1 = new PlayerDTO("WingardumLeviosa", 9, 91);
        int idGk = playerDAO.savePlayer(gk);
        int idKicker1 = playerDAO.savePlayer(kicker1);
        int idshootout = shootoutDAO.saveShootout(idGk);
        List<ShootoutRegisterDTO> details = new ArrayList<>();
        ShootoutRegisterDTO penalty1 = new ShootoutRegisterDTO(idKicker1,1, 1);
        details.add(penalty1);
        assertThrows(BatchUpdateException.class, ()-> singlepenaltyDAO.savePenaltyDetails(idshootout, details), "Una cantidad de goles o atajadas inválida " +
                "debe lanzar la excepción de integridad");
    }

    @Test
    void invalidAmountOfStatsCase2() throws SQLException{
        PlayerDTO gk = new PlayerDTO("Ousiohsi", 1, 92);
        PlayerDTO kicker1 = new PlayerDTO("Nojodaque", 9, 91);
        int idGk = playerDAO.savePlayer(gk);
        int idKicker1 = playerDAO.savePlayer(kicker1);
        int idshootout = shootoutDAO.saveShootout(idGk);
        List<ShootoutRegisterDTO> details = new ArrayList<>();
        ShootoutRegisterDTO penalty1 = new ShootoutRegisterDTO(idKicker1,0, 0);
        details.add(penalty1);
        assertThrows(BatchUpdateException.class, ()-> singlepenaltyDAO.savePenaltyDetails(idshootout, details), "Una cantidad de goles o atajadas inválida " +
                "debe lanzar la excepción de integridad");
    }

    @Test
    void invalidAmountOfStatsCase3() throws SQLException{
        PlayerDTO gk = new PlayerDTO("Diomedes Díaz", 1, 92);
        PlayerDTO kicker1 = new PlayerDTO("Rafael Orozco", 9, 91);
        int idGk = playerDAO.savePlayer(gk);
        int idKicker1 = playerDAO.savePlayer(kicker1);
        int idshootout = shootoutDAO.saveShootout(idGk);
        List<ShootoutRegisterDTO> details = new ArrayList<>();
        ShootoutRegisterDTO penalty1 = new ShootoutRegisterDTO(idKicker1,2, -1);
        details.add(penalty1);
        assertThrows(BatchUpdateException.class, ()-> singlepenaltyDAO.savePenaltyDetails(idshootout, details), "Una cantidad de goles o atajadas inválida " +
                "debe lanzar la excepción de integridad");
    }

    @Test
    void invalidIdShootoutReceived()  throws SQLException {
        PlayerDTO kicker1 = new PlayerDTO("Abila", 9, 80);
        PlayerDTO kicker2 = new PlayerDTO("Benedetto", 24, 82);
        PlayerDTO kicker3 = new PlayerDTO("Maravilla", 17, 81);
        int idKicker1 = playerDAO.savePlayer(kicker1);
        int idKicker2 = playerDAO.savePlayer(kicker2);
        int idKicker3 = playerDAO.savePlayer(kicker3);
        int idshootout = -1;
        List<ShootoutRegisterDTO> details = new ArrayList<>();
        ShootoutRegisterDTO penalty1 = new ShootoutRegisterDTO(idKicker1,1, 0);
        ShootoutRegisterDTO penalty2 = new ShootoutRegisterDTO(idKicker2,0, 1);
        ShootoutRegisterDTO penalty3 = new ShootoutRegisterDTO(idKicker3,0, 1);
        details.add(penalty1);
        details.add(penalty2);
        details.add(penalty3);
        assertThrows(BatchUpdateException.class, ()-> singlepenaltyDAO.savePenaltyDetails(idshootout, details), "Un id de tanda inexistente " +
                "recibido debe lanzar la excepción de integridad");
    }

    @Test
    void checkIfSinglePenaltyDAODontCommit() throws SQLException {
        PlayerDTO gk = new PlayerDTO("Pepillo", 1, 92);
        PlayerDTO kicker = new PlayerDTO("Pepolla", 9, 90);
        int id_gk = playerDAO.savePlayer(gk);
        int idKicker = playerDAO.savePlayer(kicker);
        int idShootout = shootoutDAO.saveShootout(id_gk);
        List<ShootoutRegisterDTO> details = new ArrayList<>();
        ShootoutRegisterDTO penalti = new ShootoutRegisterDTO(idKicker, 1, 0);
        details.add(penalti);
        singlepenaltyDAO.savePenaltyDetails(idShootout, details);
        connection.rollback();
        try(PreparedStatement pstmt = connection.prepareStatement( "SELECT * FROM Detalle_Penalti WHERE id_tanda = ?")){
            pstmt.setInt(1, idShootout);
            ResultSet rs = pstmt.executeQuery();
            assertFalse(rs.next(), "El commit no debe poder ser realizado por ninguna clase DAO.");
        }
    }

    @Test
    void checkIfDAODontCloseConnection() throws SQLException{
        PlayerDTO gk = new PlayerDTO("Rocky", 1, 93);
        PlayerDTO kicker = new PlayerDTO("Rocka", 9, 89);
        int id_gk = playerDAO.savePlayer(gk);
        int idKicker = playerDAO.savePlayer(kicker);
        int idShootout = shootoutDAO.saveShootout(id_gk);
        List<ShootoutRegisterDTO> details = new ArrayList<>();
        ShootoutRegisterDTO penalti = new ShootoutRegisterDTO(idKicker, 1, 0);
        details.add(penalti);
        singlepenaltyDAO.savePenaltyDetails(idShootout, details);

        assertFalse(connection.isClosed(), "El DAO no debe poder cerrar la conexion");
    }

    @Test
    void checkIfWhenDAOReceivesAConnectionClosedThrowsException() throws SQLException{
        PlayerDTO gk = new PlayerDTO("Pelelo", 1, 90);
        PlayerDTO kicker = new PlayerDTO("Pelele", 9, 86);
        int id_gk = playerDAO.savePlayer(gk);
        int idKicker = playerDAO.savePlayer(kicker);
        int idShootout = shootoutDAO.saveShootout(id_gk);
        List<ShootoutRegisterDTO> details = new ArrayList<>();
        ShootoutRegisterDTO penalti = new ShootoutRegisterDTO(idKicker, 1, 0);
        details.add(penalti);
        connection.close();

        assertThrows(SQLException.class, () -> singlepenaltyDAO.savePenaltyDetails(idShootout, details), "Clase DAO no puede recibir una conexion" +
                " ya cerrada.");
    }
}
