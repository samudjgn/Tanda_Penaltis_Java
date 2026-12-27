package service;

import TandaPenaltis.PenaltyShootoutRegister;
import TandaPenaltis.Player;
import dao.PlayerDAO;
import dao.ShootoutDAO;
import dao.ShootoutHistoryDAO;
import dao.SinglePenaltyDAO;
import dto.PlayerDTO;
import dto.ShootoutRegisterDTO;
import dto.ShootoutSummaryDTO;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class TandaService {
    private final DataSource dataSource;
    private final Function<Connection, PlayerDAO> playerDAOFactory;
    private final Function<Connection, ShootoutDAO> shootoutDAOFactory;
    private final Function<Connection, SinglePenaltyDAO> singlePenaltyDAOFactory;
    private final Function<Connection, ShootoutHistoryDAO> shootoutHistoryDAOFactory;

    public TandaService(DataSource dataSource, Function<Connection, PlayerDAO> playerDAOFactory,
                        Function<Connection, ShootoutDAO> shootoutDAOFactory,
                        Function<Connection, SinglePenaltyDAO> singlePenaltyDAOFactory,
                        Function<Connection, ShootoutHistoryDAO> shootoutHistoryDAOFactory
    ) {
        this.dataSource = dataSource;
        this.playerDAOFactory = playerDAOFactory;
        this.shootoutDAOFactory = shootoutDAOFactory;
        this.singlePenaltyDAOFactory = singlePenaltyDAOFactory;
        this.shootoutHistoryDAOFactory = shootoutHistoryDAOFactory;
    }

    public void saveMatchRegister(List<PenaltyShootoutRegister> shootoutRegister) throws SQLException{

        if(shootoutRegister == null || shootoutRegister.isEmpty()){
            throw new IllegalArgumentException("No debe estar la lista vacía");
        }

        try(Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try{
                PlayerDAO playerDAO = playerDAOFactory.apply(connection);

                ShootoutDAO shootoutDAO = shootoutDAOFactory.apply(connection);

                SinglePenaltyDAO singlePenaltyDAO = singlePenaltyDAOFactory.apply(connection);

                Player gk = shootoutRegister.getFirst().getGoalkeeper();

                PlayerDTO goalkeeperDto = toDTO(gk);

                int gkId = playerDAO.savePlayer(goalkeeperDto);

                int idShootout = shootoutDAO.saveShootout(gkId);

                List<ShootoutRegisterDTO> penaltyDetails = new ArrayList<>();

                for(PenaltyShootoutRegister record : shootoutRegister){
                    Player kicker = record.getKicker();
                    PlayerDTO kickerDto = toDTO(kicker);
                    int kickerId = playerDAO.savePlayer(kickerDto);
                    penaltyDetails.add(new ShootoutRegisterDTO(kickerId, record.getGoals(), record.getSaves()));
                }

                singlePenaltyDAO.savePenaltyDetails(idShootout, penaltyDetails);

                connection.commit();

            }catch(SQLException | RuntimeException e){
                try {
                    connection.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
                throw e;
            }
        }
    }

    private PlayerDTO toDTO(Player player){
        String nameP = player.getName();
        int dorsalP = player.getJerseyNumber();
        int levelSk = player.getSkillLevel();
        return new PlayerDTO(nameP, dorsalP, levelSk);
    }

    public List<ShootoutSummaryDTO> getMatchHistory() throws SQLException{
            try(Connection connection = dataSource.getConnection()){
                ShootoutHistoryDAO shootoutHistoryDAO = shootoutHistoryDAOFactory.apply(connection);

                List<ShootoutSummaryDTO> shootoutList = shootoutHistoryDAO.getShootoutHistory();

                return shootoutList;
            }
    }
}