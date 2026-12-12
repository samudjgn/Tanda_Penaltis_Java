package dao;

import dto.PlayerDTO;

import java.sql.SQLException;

public interface ShootoutDAO {

    //Recibe el id del arquero, devuelve el id de la tanda y lanza la excepción si por error recibe ID de jugador inexistente
    int saveShootout(int goalkeeperId) throws SQLException;
    }
