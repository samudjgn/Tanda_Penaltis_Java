package dao;

import dto.ShootoutRegisterDTO;

import java.sql.*;
import java.sql.PreparedStatement;
import java.util.List;

public class SinglePenaltyDAOImpl implements SinglePenaltyDAO{

    private final Connection connection;

    public SinglePenaltyDAOImpl(Connection connection){
        this.connection = connection;
    }

    @Override
    public void savePenaltyDetails(int idShootout, List<ShootoutRegisterDTO> penaltyDetails) throws SQLException{

        if (penaltyDetails  == null || penaltyDetails.isEmpty()){
            throw new IllegalArgumentException("La lista no puede estar vacía");
        }

        String sql = "INSERT INTO Detalle_Penalti (id_tanda, id_tirador, goles, atajadas) VALUES (?, ?, ?, ?)";

        try(PreparedStatement pstmt = connection.prepareStatement(sql)){
            for (ShootoutRegisterDTO detail : penaltyDetails) {
                pstmt.setInt(1, idShootout);
                pstmt.setInt(2, detail.kickerId());
                pstmt.setInt(3, detail.goals());
                pstmt.setInt(4, detail.saves());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        }
    }
}
