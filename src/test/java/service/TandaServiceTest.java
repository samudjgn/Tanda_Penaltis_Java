package service;


import TandaPenaltis.Goalkeeper;
import TandaPenaltis.Kicker;
import TandaPenaltis.PenaltyShootoutRegister;
import dao.PlayerDAO;
import dao.ShootoutDAO;
import dao.ShootoutHistoryDAO;
import dao.SinglePenaltyDAO;
import dto.PlayerDTO;
import dto.ShootoutRegisterDTO;
import dto.ShootoutSummaryDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
public class TandaServiceTest {

    @Mock
    DataSource dataSource;
    @Mock
    PlayerDAO playerDAO;
    @Mock
    ShootoutDAO shootoutDAO;
    @Mock
    SinglePenaltyDAO singlePenaltyDAO;
    @Mock
    ShootoutHistoryDAO shootoutHistoryDAO;
    @Mock
    Connection connection;

    private TandaService service;

    @BeforeEach
    public void createService(){
        service = new TandaService(dataSource, connection -> playerDAO,
                connection -> shootoutDAO,
                connection -> singlePenaltyDAO,
              connection -> shootoutHistoryDAO);
    }

    @Test
            void nullListThrowsIllegalArgumentException() throws SQLException{

        assertThrows(IllegalArgumentException.class, () -> service.saveMatchRegister(null));

        verify(dataSource, never()).getConnection();
    }

    @Test
    void emptyListThrowsIllegalArgumentException() throws SQLException{
        List<PenaltyShootoutRegister> emptyList = new ArrayList<>();

        assertThrows(IllegalArgumentException.class, () -> service.saveMatchRegister(emptyList));

        verify(dataSource, never()).getConnection();
    }

    @Test
    void happyRoad()throws SQLException {
        Goalkeeper gk = new Goalkeeper("Buffon", 1, 92);
        Kicker kicker1 = new Kicker("CR7", 7, 94);
        Kicker kicker2 = new Kicker("LM10", 10, 93);

        List<PenaltyShootoutRegister> record = new ArrayList<>();

        PenaltyShootoutRegister penalty1 = new PenaltyShootoutRegister(kicker1, gk, 1, 0);
        PenaltyShootoutRegister penalty2 = new PenaltyShootoutRegister(kicker2, gk, 0, 1);
        record.add(penalty1);
        record.add(penalty2);
        List<ShootoutRegisterDTO> expectedDetails = new ArrayList<>();

        ShootoutRegisterDTO shot1 = new ShootoutRegisterDTO(20, 1, 0);
        ShootoutRegisterDTO shot2 = new ShootoutRegisterDTO(30, 0, 1);

        expectedDetails.add(shot1);
        expectedDetails.add(shot2);

        when(dataSource.getConnection()).thenReturn(connection);

        when(playerDAO.savePlayer(any(PlayerDTO.class))).thenReturn(10, 20, 30);

        when(shootoutDAO.saveShootout(10)).thenReturn(100);

        service.saveMatchRegister(record);

        InOrder order = inOrder(singlePenaltyDAO, connection);
        order.verify(singlePenaltyDAO).savePenaltyDetails(100, expectedDetails);
        order.verify(connection).commit();
        verify(connection).close();
        verify(playerDAO).savePlayer(new PlayerDTO("Buffon", 1, 92));
        verify(playerDAO).savePlayer(new PlayerDTO("CR7", 7, 94));
        verify(playerDAO).savePlayer(new PlayerDTO("LM10", 10, 93));
    }

    @Test
    void failureExceptionInShootoutDaoInsertion () throws SQLException{
            Goalkeeper gk = new Goalkeeper("Chingatownas", 1, 92);
            Kicker kicker1 = new Kicker("Frikitikitown", 10, 94);

            List<PenaltyShootoutRegister> record = new ArrayList<>();

            PenaltyShootoutRegister penalty1 = new PenaltyShootoutRegister(kicker1, gk, 1, 0);
            record.add(penalty1);

            when(dataSource.getConnection()).thenReturn(connection);

            when(playerDAO.savePlayer(any(PlayerDTO.class))).thenReturn(1, 2);

            when(shootoutDAO.saveShootout(1)).thenThrow(new SQLException());

            assertThrows(SQLException.class, () -> service.saveMatchRegister(record));

            InOrder order = inOrder(connection);
            order.verify(connection).rollback();
            order.verify(connection).close();
            verifyNoInteractions(singlePenaltyDAO);
    }

    @Test
    void failureExceptionInSinglePenaltyDaoInsertion() throws SQLException{
        Goalkeeper gk = new Goalkeeper("Chingatownas", 1, 92);
        Kicker kicker1 = new Kicker("Frikitikitown", 10, 94);

        List<PenaltyShootoutRegister> record = new ArrayList<>();

        PenaltyShootoutRegister penalty1 = new PenaltyShootoutRegister(kicker1, gk, 1, 0);
        record.add(penalty1);

        when(dataSource.getConnection()).thenReturn(connection);

        when(playerDAO.savePlayer(any(PlayerDTO.class))).thenReturn(1, 2);

        when(shootoutDAO.saveShootout(1)).thenReturn(100);

        doThrow(new IllegalArgumentException())
                .when(singlePenaltyDAO).savePenaltyDetails(anyInt(), anyList());

        assertThrows(IllegalArgumentException.class, () -> service.saveMatchRegister(record));

        InOrder order = inOrder(connection);
        order.verify(connection).rollback();
        order.verify(connection).close();
        verify(connection, never()).commit();
    }

    @Test
    void happyRoadShootoutHistory() throws SQLException{
        List<ShootoutSummaryDTO> expected = new ArrayList<>();
        when(dataSource.getConnection()).thenReturn(connection);
        when(shootoutHistoryDAO.getShootoutHistory()).thenReturn(expected);
        List<ShootoutSummaryDTO> result = service.getMatchHistory();
        assertSame(expected, result);
        verify(connection).close();
    }

    @Test
    void failureExceptionInHistoryCall() throws SQLException{
        when(dataSource.getConnection()).thenReturn(connection);
        when(shootoutHistoryDAO.getShootoutHistory()).thenThrow(new SQLException());
        assertThrows(SQLException.class, () -> service.getMatchHistory());
        verify(connection).close();
    }
}
