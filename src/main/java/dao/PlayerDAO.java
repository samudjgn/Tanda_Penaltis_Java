package dao;

import dto.PlayerDTO;
import java.sql.SQLException;

    public interface PlayerDAO {

        //Recibe al jugador mediante del DTO, devuelve el id del jugador y lanza la excepción correspondiente
        int savePlayer(PlayerDTO Player) throws SQLException;

    }
