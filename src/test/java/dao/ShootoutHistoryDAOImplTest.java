package dao;

import TestClasses.TestMethodsClass;
import dto.PlayerDTO;
import dto.ShootoutRegisterDTO;
import dto.ShootoutSummaryDTO;
import dto.ShotDetailDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ShootoutHistoryDAOImplTest extends TestMethodsClass {

    private PlayerDAO playerDAO;
    private ShootoutDAO shootoutDAO;
    private SinglePenaltyDAO singlePenaltyDAO;
    private ShootoutHistoryDAO shootoutHistoryDAO;

    private int savePlayer(PlayerDTO player, String label) throws SQLException {
        try {
            int id = playerDAO.savePlayer(player);

            assertTrue(id > 0,
                    "[" + label + "] ID inválido para jugador: " + player.name());

            return id;

        } catch (SQLException e) {
            throw new SQLException(
                    "[" + label + "] Error guardando jugador: " + player.name(), e);
        }
    }

    private void assertShotDetails(
            String expectedKickerName,
            ShootoutRegisterDTO expectedShot,
            ShotDetailDTO actualShot,
            String label) {

        assertNotNull(actualShot,
                "[" + label + "] El DAO no devolvió el tiro");

        assertEquals(expectedKickerName, actualShot.kickerName(),
                "[" + label + "] Nombre del pateador incorrecto");

        assertEquals(expectedShot.goals(), actualShot.goals(),
                "[" + label + "] Cantidad de goles incorrecta");

        assertEquals(expectedShot.saves(), actualShot.saves(),
                "[" + label + "] Cantidad de atajadas incorrecta");
    }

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
        assertTrue(history.isEmpty(), "Si no hay datos en la base de datos debe devolver lista vacía");
    }

    @Test
    void queryNormalDB() throws SQLException {
        PlayerDTO gk = new PlayerDTO("chaketin", 1, 93);
        PlayerDTO kicker1 = new PlayerDTO("chaketon", 7, 95);
        PlayerDTO kicker2 = new PlayerDTO("chaketun", 10, 94);
        PlayerDTO kicker3 = new PlayerDTO("chaketan", 11, 93);
        List<ShootoutRegisterDTO> details = new ArrayList<>();
        int id_gk = savePlayer(gk, "queryNormalDB / goalkeeper");
        int id_kicker1 = savePlayer(kicker1, "queryNormalDB / kicker1");
        int id_kicker2 = savePlayer(kicker2, "queryNormalDB / kicker2");
        int id_kicker3 = savePlayer(kicker3, "queryNormalDB / kicker3");
        int id_shootout = shootoutDAO.saveShootout(id_gk);
        ShootoutRegisterDTO penalty1 = new ShootoutRegisterDTO(id_kicker1, 5, 2);
        ShootoutRegisterDTO penalty2 = new ShootoutRegisterDTO(id_kicker2, 3, 7);
        ShootoutRegisterDTO penalty3 = new ShootoutRegisterDTO(id_kicker3, 6, 9);
        details.add(penalty1);
        details.add(penalty2);
        details.add(penalty3);
        singlePenaltyDAO.savePenaltyDetails(id_shootout, details);

        List<ShootoutSummaryDTO> history = shootoutHistoryDAO.getShootoutHistory();

        assertEquals(1, history.size(), "El tamaño de la lista de tandas debe ser igual a la cantidad consultada");

        ShootoutSummaryDTO summary = history.getFirst();

        assertEquals(id_shootout, summary.getShootoutId(), "El id de tanda debe ser igual al consultado");
        assertEquals(gk.name(), summary.getGoalkeeperName(), "El nombre del arquero debe ser igual al consultado");

        List<ShotDetailDTO> shots = summary.getShots();
        assertEquals(3, shots.size(), "Cantidad de tiros incorrecta");
        assertShotDetails(
                kicker1.name(), penalty1, shots.get(0),
                "queryNormalDB / shootout1 / tiro1"
        );

        assertShotDetails(
                kicker2.name(), penalty2, shots.get(1),
                "queryNormalDB / shootout1 / tiro2"
        );

        assertShotDetails(
                kicker3.name(), penalty3, shots.get(2),
                "queryNormalDB / shootout1 / tiro3"
        );
        }

        @Test
        void queryShootoutWithoutShot() throws SQLException{
            PlayerDTO gk = new PlayerDTO("ohsi", 1, 93);
            PlayerDTO kicker1 = new PlayerDTO("ohno", 7, 95);
            PlayerDTO kicker2 = new PlayerDTO("ohye", 10, 94);
            PlayerDTO kicker3 = new PlayerDTO("ohka", 11, 93);
            List<ShootoutRegisterDTO> details = new ArrayList<>();
            int id_gk = savePlayer(gk, "queryShootoutWithoutShot / goalkeeper");
            int id_kicker1 = savePlayer(kicker1, "queryShootoutWithoutShot / kicker1");
            int id_kicker2 = savePlayer(kicker2, "queryShootoutWithoutShot / kicker2");
            int id_kicker3 = savePlayer(kicker3, "queryShootoutWithoutShot / kicker3");
            shootoutDAO.saveShootout(id_gk);
            int id_shootout2 = shootoutDAO.saveShootout(id_gk);
            ShootoutRegisterDTO penalty1 = new ShootoutRegisterDTO(id_kicker1, 5, 9);
            ShootoutRegisterDTO penalty2 = new ShootoutRegisterDTO(id_kicker2, 2, 4);
            ShootoutRegisterDTO penalty3 = new ShootoutRegisterDTO(id_kicker3, 3, 6);
            details.add(penalty1);
            details.add(penalty2);
            details.add(penalty3);

            singlePenaltyDAO.savePenaltyDetails(id_shootout2, details);

            List<ShootoutSummaryDTO> history = shootoutHistoryDAO.getShootoutHistory();

            assertEquals(1, history.size(), "La lista debe tener solo tandas que hallan tenido tiros");

            ShootoutSummaryDTO summary = history.getFirst();

            assertEquals(id_shootout2, summary.getShootoutId(), "El id de tanda debe ser igual al consultado");
            assertEquals(gk.name(), summary.getGoalkeeperName(), "El nombre del arquero debe ser igual al consultado");

            List<ShotDetailDTO> shots = summary.getShots();
            assertEquals(3, shots.size(), "Cantidad de tiros incorrecta");

            assertShotDetails(
                    kicker1.name(), penalty1, shots.get(0),
                    "queryShootoutWithoutShot / shootout2 / tiro1"
            );

            assertShotDetails(
                    kicker2.name(), penalty2, shots.get(1),
                    "queryShootoutWithoutShot / shootout2 / tiro2"
            );

            assertShotDetails(
                    kicker3.name(), penalty3, shots.get(2),
                    "queryShootoutWithoutShot / shootout2 / tiro3"
            );
        }

    @Test
    void twoDifferentShootouts() throws SQLException {
        PlayerDTO gk = new PlayerDTO("lolito", 1, 93);
        PlayerDTO gk2 = new PlayerDTO("lolota", 1, 94);
        PlayerDTO kicker1 = new PlayerDTO("lolete", 6, 95);
        PlayerDTO kicker2 = new PlayerDTO("lolazo", 5, 94);
        PlayerDTO kicker3 = new PlayerDTO("lolardo", 14, 84);
        PlayerDTO kicker4 = new PlayerDTO("lolinho", 12, 99);
        List<ShootoutRegisterDTO> details = new ArrayList<>();
        List<ShootoutRegisterDTO> details2 = new ArrayList<>();
        int id_gk = savePlayer(gk, "twoDifferentShootouts / goalkeeper1");
        int id_gk2 = savePlayer(gk2, "twoDifferentShootouts / goalkeeper2");
        int id_kicker1 = savePlayer(kicker1, "twoDifferentShootouts / kicker1");
        int id_kicker2 = savePlayer(kicker2, "twoDifferentShootouts / kicker2");
        int id_kicker3 = savePlayer(kicker3, "twoDifferentShootouts / kicker3");
        int id_kicker4 = savePlayer(kicker4, "twoDifferentShootouts / kicker4");
        int id_shootout = shootoutDAO.saveShootout(id_gk);
        int id_shootout2 = shootoutDAO.saveShootout(id_gk2);
        ShootoutRegisterDTO penalty1 = new ShootoutRegisterDTO(id_kicker1, 5, 7);
        ShootoutRegisterDTO penalty2 = new ShootoutRegisterDTO(id_kicker2, 3, 6);
        ShootoutRegisterDTO penalty3 = new ShootoutRegisterDTO(id_kicker3, 2, 4);
        ShootoutRegisterDTO penalty4 = new ShootoutRegisterDTO(id_kicker4,1, 8);
        details.add(penalty1);
        details.add(penalty2);
        details2.add(penalty3);
        details2.add(penalty4);
        singlePenaltyDAO.savePenaltyDetails(id_shootout, details);
        singlePenaltyDAO.savePenaltyDetails(id_shootout2, details2);

        List<ShootoutSummaryDTO> history = shootoutHistoryDAO.getShootoutHistory();
        ShootoutSummaryDTO shootout1 = history.getFirst();
        ShootoutSummaryDTO shootout2 = history.get(1);
        List<ShotDetailDTO> shots1 = shootout1.getShots();
        List<ShotDetailDTO> shots2 = shootout2.getShots();
        assertEquals(2, shots1.size(), "Cantidad de tiros incorrecta");
        assertEquals(2, history.size(), "El numero de datos consultados debe ser igual al guardado");
        assertEquals(id_shootout, shootout1.getShootoutId(), "El primer id de tanda debe ser igual al guardado");
        assertEquals(id_shootout2, shootout2.getShootoutId(), "El segundo id de tanda debe ser igual al guardado");
        assertNotEquals(id_shootout, id_shootout2, "Los id de las tandas guardadas deben ser distintos del otro");
        assertEquals(gk.name(), shootout1.getGoalkeeperName(), "El nombre del arquero uno debe ser consecuente al guardado");
        assertEquals(gk2.name(), shootout2.getGoalkeeperName(), "El nombre del arquero dos debe ser consecuente al guardado");
        assertEquals(2, shootout1.getShots().size(), "La cantidad de tiros de la tanda 1 debe ser igual a la guardada");
        assertEquals(2, shootout2.getShots().size(), "La cantidad de tiros de la tanda 2 debe ser igual a la guardada");

        assertShotDetails(kicker1.name(), penalty1, shots1.get(0), "twoDifferentShootouts / shootout1 / tiro1");

        assertShotDetails(kicker2.name(), penalty2, shots1.get(1), "twoDifferentShootouts / shootout1 / tiro2");

        assertShotDetails(kicker3.name(), penalty3, shots2.get(0), "twoDifferentShootouts / shootout2 / tiro1");

        assertShotDetails(kicker4.name(), penalty4, shots2.get(1), "twoDifferentShootouts / shootout2 / tiro2");
    }


    @Test
    void checkIfDAODontCloseConnection() throws SQLException{
        PlayerDTO gk = new PlayerDTO("OuyeaBrouda", 1, 93);
        PlayerDTO kicker = new PlayerDTO("NoseaTounta", 9, 89);
        int id_gk = playerDAO.savePlayer(gk);
        int idKicker = playerDAO.savePlayer(kicker);
        int idShootout = shootoutDAO.saveShootout(id_gk);
        List<ShootoutRegisterDTO> details = new ArrayList<>();
        ShootoutRegisterDTO penalti = new ShootoutRegisterDTO(idKicker, 1, 0);
        details.add(penalti);
        singlePenaltyDAO.savePenaltyDetails(idShootout, details);
        shootoutHistoryDAO.getShootoutHistory();

        assertFalse(connection.isClosed(), "El DAO no debe poder cerrar la conexion");
    }

    @Test
    void checkIfWhenDAOReceivesAConnectionClosedThrowsException() throws SQLException{
        PlayerDTO gk = new PlayerDTO("Chingatown", 1, 90);
        PlayerDTO kicker = new PlayerDTO("Frikitown", 9, 86);
        int id_gk = playerDAO.savePlayer(gk);
        int idKicker = savePlayer(kicker, "checkIfWhenDAOReceivesAConnectionClosedThrowsException / kicker");
        int idShootout = shootoutDAO.saveShootout(id_gk);
        List<ShootoutRegisterDTO> details = new ArrayList<>();
        ShootoutRegisterDTO penalti = new ShootoutRegisterDTO(idKicker, 1, 0);
        details.add(penalti);
        singlePenaltyDAO.savePenaltyDetails(idShootout, details);
        connection.close();

        assertThrows(SQLException.class, () -> shootoutHistoryDAO.getShootoutHistory(), "Clase DAO no puede recibir una conexion" +
                " ya cerrada.");
    }
    }

