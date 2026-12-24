package TandaPenaltis;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import database.ConexionDB;
import dto.ShootoutSummaryDTO;
import dto.ShotDetailDTO;

public class DatabaseManager {

    public static void savePenaltyShootoutBatch(List<PenaltyShootoutRegister> shootoutList) {
        String sqlTanda = "INSERT INTO Tanda (id_arquero) VALUES (?)";
        String sqlDetalle = "INSERT INTO Detalle_Penalti (id_tanda, id_tirador, goles, atajadas) VALUES (?, ?, ?, ?)";

        try (Connection conexion = ConexionDB.getConnection()) {

            conexion.setAutoCommit(false);
            try {

                Player goalkeeper = shootoutList.getFirst().getGoalkeeper();
                savePlayer(goalkeeper, conexion);

                int idTandaGenerado = -1;
                try(PreparedStatement pstmtTanda = conexion.prepareStatement(sqlTanda, Statement.RETURN_GENERATED_KEYS)) {
                    pstmtTanda.setInt(1, goalkeeper.getDbId());
                    pstmtTanda.executeUpdate();
                    try (ResultSet rs = pstmtTanda.getGeneratedKeys()) {
                        if (rs.next()) {
                            idTandaGenerado = rs.getInt(1);
                        }
                    }
                }

                if (idTandaGenerado == -1) {
                    throw new SQLException("No se pudo generar el ID para la tanda.");
                }

                try(PreparedStatement pstmtDetalle = conexion.prepareStatement(sqlDetalle)) {
                    for (PenaltyShootoutRegister record : shootoutList) {
                        savePlayer(record.getKicker(), conexion);
                        pstmtDetalle.setInt(1, idTandaGenerado);
                        pstmtDetalle.setInt(2, record.getKicker().getDbId());
                        pstmtDetalle.setInt(3, record.getGoals());
                        pstmtDetalle.setInt(4, record.getSaves());
                        pstmtDetalle.addBatch();
                    }
                    pstmtDetalle.executeBatch();
                }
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

    public static List<ShootoutSummaryDTO> getShootoutHistory() {
        String sql = "SELECT t.id_tanda, a.nombre_jugador AS nombre_arquero, " +
                "p.nombre_jugador AS nombre_tirador, d.goles, d.atajadas " +
                "FROM Tanda t " +
                "INNER JOIN Jugador a ON t.id_arquero = a.id_jugador " +
                "INNER JOIN Detalle_Penalti d ON t.id_tanda = d.id_tanda " +
                "INNER JOIN Jugador p ON d.id_tirador = p.id_jugador " +
                "ORDER BY t.id_tanda ASC, d.id_penalti ASC;";

        List<ShootoutSummaryDTO> history = new ArrayList<>();

        try (Connection conexion = ConexionDB.getConnection();
             PreparedStatement pstmt = conexion.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            ShootoutSummaryDTO currentSummary = null;

            while (rs.next()) {
                int idTanda = rs.getInt("id_tanda");
                String goalkeeperName = rs.getString("nombre_arquero");
                String kickerName = rs.getString("nombre_tirador");
                int goals = rs.getInt("goles");
                int saves = rs.getInt("atajadas");

                // Si cambiamos de tanda (o es la primera fila), creamos un nuevo DTO Maestro
                if (currentSummary == null || currentSummary.getShootoutId() != idTanda) {
                    currentSummary = new ShootoutSummaryDTO(idTanda, goalkeeperName);
                    history.add(currentSummary);
                }

                // Agregamos el tiro individual a la lista de la tanda actual
                currentSummary.addShot(new ShotDetailDTO(kickerName, goals, saves));
            }

        } catch (SQLException e) {
            System.out.println("Error al leer el historial de tandas: " + e.getMessage());
        }
        return history;
    }
}