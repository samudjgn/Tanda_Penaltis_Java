package dao;

import TestClasses.TestMethodsClass;
import dto.PlayerDTO;
import dto.ShootoutRegisterDTO;
import dto.ShootoutSummaryDTO;
import dto.ShotDetailDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ShootoutHistoryDAOImplTest extends TestMethodsClass {

    private PlayerDAO playerDAO;
    private ShootoutDAO shootoutDAO;
    private SinglePenaltyDAO singlePenaltyDAO;
    private ShootoutHistoryDAO shootoutHistoryDAO;

    @BeforeEach
    public void createDAO() throws SQLException{
        playerDAO = new PlayerDAOImpl(connection);
        shootoutDAO = new ShootoutDAOImpl(connection);
        singlePenaltyDAO = new SinglePenaltyDAOImpl(connection);
        shootoutHistoryDAO = new ShootoutHistoryDAOImpl(connection);
    }

    @Test
    void queryWithDBEmpty() throws SQLException {
        List<ShootoutSummaryDTO> history = shootoutHistoryDAO.getShootoutHistory();
        assertNotNull(history, "La lista no puede ser nula");
        assertTrue(history.isEmpty(), "Lista vacía debe ser notificada");
    }

    @Test
    void queryNormalDB() throws SQLException {
        PlayerDTO gk = new PlayerDTO("chaketin", 1, 93);
        PlayerDTO kicker1 = new PlayerDTO("chaketon", 7, 95);
        PlayerDTO kicker2 = new PlayerDTO("chaketun", 10, 94);
        PlayerDTO kicker3 = new PlayerDTO("chaketan", 11, 93);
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
        singlePenaltyDAO.savePenaltyDetails(id_shootout, details);

        List<ShootoutSummaryDTO> history = shootoutHistoryDAO.getShootoutHistory();

        assertEquals(1, history.size(), "El tamaño de la lista de tandas debe ser igual a la cantidad consultada");

        ShootoutSummaryDTO summary = history.getFirst();

        assertEquals(id_shootout, summary.getShootoutId(), "El id de tanda debe ser igual al consultado");
        assertEquals(gk.name(), summary.getGoalkeeperName(), "El nombre del arquero debe ser igual al consultado");
        assertEquals(3, summary.getShots().size(), "La cantidad de tiros debe ser igual a la consultada");

        List<ShotDetailDTO> shots = summary.getShots();

        assertEquals(kicker1.name(), shots.get(0).kickerName(), "El nombre del tirador deben ser igual a los consultados en lA BD");
        assertEquals(kicker2.name(), shots.get(1).kickerName(), "El nombre del tirador deben ser igual a los consultados en lA BD");
        assertEquals(kicker3.name(), shots.get(2).kickerName(), "El nombre del tirador deben ser igual a los consultados en lA BD");
        assertEquals(penalty1.goals(), shots.get(0).goals(), "Los goles deben ser igual a los consultados en lA BD");
        assertEquals(penalty2.goals(), shots.get(1).goals(), "Los goles deben ser igual a los consultados en lA BD");
        assertEquals(penalty3.goals(), shots.get(2).goals(),  "Los goles deben ser igual a los consultados en lA BD");
        assertEquals(penalty1.saves(), shots.get(0).saves(), "Las atajadas deben ser igual a las consultadas en la BD");
        assertEquals(penalty2.saves(), shots.get(1).saves(),  "Las atajadas deben ser igual a las consultadas en la BD");
        assertEquals(penalty3.saves(), shots.get(2).saves(),  "Las atajadas deben ser igual a las consultadas en la BD");
        }
    }

