package dao;

import dto.ShootoutRegisterDTO;

import java.sql.SQLException;
import java.util.List;

public interface SinglePenaltyDAO {
    //Se recibe el ID de la tanda y la lista delos dato de penaltis, se guardan los datos correspondientes a sql, y tiramos
    // excepcion en caso de que recibamos lista vacía (IllegalArgumentException). El rollback lo hace el servicio. Siempre.
    void savePenaltyDetails(int idShootout, List<ShootoutRegisterDTO> penaltyDetails) throws SQLException;
}
