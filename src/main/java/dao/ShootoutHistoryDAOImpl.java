package dao;

import dto.ShootoutSummaryDTO;
import dto.ShotDetailDTO;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ShootoutHistoryDAOImpl implements ShootoutHistoryDAO {

    private final Connection connection;

    public ShootoutHistoryDAOImpl (Connection connection){
        this.connection = connection;
    }

    @Override
    public List<ShootoutSummaryDTO> getShootoutHistory() throws SQLException {
        String sql = "SELECT t.id_tanda, a.nombre_jugador AS nombre_arquero, " +
                "p.nombre_jugador AS nombre_tirador, d.goles, d.atajadas " +
                "FROM Tanda t " +
                "INNER JOIN Jugador a ON t.id_arquero = a.id_jugador " +
                "INNER JOIN Detalle_Penalti d ON t.id_tanda = d.id_tanda " +
                "INNER JOIN Jugador p ON d.id_tirador = p.id_jugador " +
                "ORDER BY t.id_tanda ASC, d.id_penalti ASC;";

        List<ShootoutSummaryDTO> history = new ArrayList<>();

        try(PreparedStatement pstmt = connection.prepareStatement(sql);
        ResultSet rs = pstmt.executeQuery()){


            ShootoutSummaryDTO currentSummary = null;

            while(rs.next()){
                int shootoutId = rs.getInt("id_tanda");
                String gkName = rs.getString("nombre_arquero");
                String kickerName = rs.getString("nombre_tirador");
                int goals = rs.getInt("goles");
                int saves = rs.getInt("atajadas");

                if (currentSummary == null || currentSummary.getShootoutId() != shootoutId) {
                    currentSummary = new ShootoutSummaryDTO(shootoutId, gkName);
                    history.add(currentSummary);
                }

                currentSummary.addShot(new ShotDetailDTO(kickerName, goals, saves));
            }
        }
        return history;
    }
}
