package dao;

import dto.PlayerDTO;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Connection;

public class PlayerDAOImpl implements PlayerDAO {

    private final Connection connection;

    public PlayerDAOImpl(Connection connection) {
        this.connection = connection;
    }

    @Override
    public int savePlayer(PlayerDTO player) throws SQLException{
        String sql = "INSERT INTO Jugador (nombre_jugador, dorsal_jugador, habilidad_jugador) VALUES (?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, player.getPlayerName());
            pstmt.setInt(2, player.getJerseyNumber());
            pstmt.setInt(3, player.getSkillLevel());

            int insertedRows = pstmt.executeUpdate();

            if (insertedRows > 0) {
                try (java.sql.ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int generatedId = rs.getInt(1);
                        return generatedId;
                    }
                }
            }

        }

        throw new SQLException("No se pudo obtener el ID autogenerado para el jugador.");
    }


}
