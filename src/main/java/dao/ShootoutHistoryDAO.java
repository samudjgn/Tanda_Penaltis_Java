package dao;

import dto.ShootoutSummaryDTO;
import java.sql.SQLException;
import java.util.List;

public interface ShootoutHistoryDAO {

    //El metodo no recibe nada, devuelve los datos de ShootoutSummary que dentro tienen los de ShotDetail. Y lanza una SQlException
    //si llega a ocurrir un error referente a la base de datos. Si se se consulta lista vacía debe retornar una lista vacía (null)
    // "La lista está vacía". El orden de datos mostrados es por id_tanda (ascendente).
    List<ShootoutSummaryDTO> getShootoutHistory() throws SQLException;
}
