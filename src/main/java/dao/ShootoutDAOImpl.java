package dao;

import TandaPenaltis.Player;
import java.sql.*;

public class ShootoutDAOImpl implements ShootoutDAO{

    private final Connection connection;

    public ShootoutDAOImpl(Connection connection){
        this.connection = connection;
    }

    @Override
    public int saveShootout(int goalkeeperId) throws SQLException {
        String sql = "INSERT INTO Tanda (id_arquero) VALUES (?)";

        int idTandaGenerado = -1;
        try(PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            pstmt.setInt(1, goalkeeperId);
            pstmt.executeUpdate();
            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    idTandaGenerado = rs.getInt(1);
                }
            }
        }

        if (idTandaGenerado == -1) {
            throw new SQLException("No se pudo generar el ID para la tanda.");
        }

        return idTandaGenerado;
    }
}
