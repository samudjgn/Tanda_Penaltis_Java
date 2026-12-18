package dao;

import TestClasses.TestMethodsClass;
import dto.PlayerDTO;
import dto.ShootoutRegisterDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
        ShootoutRegisterDTO penalty3 = new ShootoutRegisterDTO(id_kicker3, 0, 0);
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
    void receivesEmptyList() throws SQLException{
        PlayerDTO gk = new PlayerDTO("Neuer", 1, 93);
        int id_gk = playerDAO.savePlayer(gk);
        int id_shootout = shootoutDAO.saveShootout(id_gk);
        List<ShootoutRegisterDTO> details = new ArrayList<>();

        assertThrows(IllegalArgumentException.class, () ->singlepenaltyDAO.savePenaltyDetails(id_shootout, details), "ola" );

    }
}
