package TandaPenaltis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import Database.ConexionDB;

public class DatabaseManager {

    public static void savePenaltyShootoutBatch(List<PenaltyShootoutRegister> shootoutList) {
        String sql = "INSERT INTO Historial_Tanda (id_tirador, id_arquero, goles, atajadas) VALUES (?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(sql)) {

            conexion.setAutoCommit(false);
            try {

                if (!shootoutList.isEmpty()) {
                    savePlayer(shootoutList.get(0).getGoalkeeper(), conexion);
                }

                for (PenaltyShootoutRegister record : shootoutList) {
                    savePlayer(record.getKicker(), conexion);
                    pstmt.setInt(1, record.getKicker().getDbId());
                    pstmt.setInt(2, record.getGoalkeeper().getDbId());
                    pstmt.setInt(3, record.getGoals());
                    pstmt.setInt(4, record.getSaves());
                    pstmt.addBatch();
                }
                pstmt.executeBatch();
                conexion.commit();
                System.out.println("¡Tanda de 5 penaltis guardada exitosamente en batch!");

            }catch (SQLException e) {
                try{
                    conexion.rollback();
                } catch (SQLException ex) {
                    e.addSuppressed(ex);
                }
                throw e;
            }
        } catch (SQLException e) {
            System.out.println("Error al insertar datos: " + e.getMessage());
        }
    }

    public static void savePlayer(Player player, Connection conexion) throws SQLException {
        String sql = "INSERT INTO Jugador (nombre_jugador, dorsal_jugador, habilidad_jugador) VALUES (?, ?, ?)";

        // Le agregamos Statement.RETURN_GENERATED_KEYS al final
        try (PreparedStatement pstmt = conexion.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, player.getName());
            pstmt.setInt(2, player.getJerseyNumber());
            pstmt.setInt(3, player.getSkillLevel());

            int insertedRows = pstmt.executeUpdate();

            if (insertedRows > 0) {
                try (java.sql.ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int idGenerado = rs.getInt(1);
                        player.setDbId(idGenerado);
                        System.out.println("¡" + player.getName() + " guardado con el ID " + idGenerado + "!");
                    }
                }
            }

        }
    }


    public static List<MatchHistoryDTO> getMatchHistory() {
        String sql = "SELECT t.nombre_jugador AS nombre_tirador, h.goles, a.nombre_jugador AS nombre_arquero, h.atajadas " +
                "FROM Historial_Tanda AS h " +
                "INNER JOIN Jugador AS t ON h.id_tirador = t.id_jugador " +
                "INNER JOIN Jugador AS a ON h.id_arquero = a.id_jugador;";

        ArrayList<MatchHistoryDTO> history = new ArrayList<>();
        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(sql)) {

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String kickerName = rs.getString("nombre_tirador");
                int goals = rs.getInt("goles");
                String gkName = rs.getString("nombre_arquero");
                int saves = rs.getInt("atajadas");

                history.add(new MatchHistoryDTO(kickerName, gkName, goals, saves));
            }
            System.out.println("-------------------------------------\n");
        } catch (SQLException e) {
            System.out.println("No se pudo leer los datos de la tanda. Detalle: " + e.getMessage());
        }
        return history;
    }
}