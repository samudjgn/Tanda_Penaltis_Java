
package TandaPenaltis;

import dao.*;
import database.ConexionDB;
import service.TandaService;

/**
 *
 * @author samuito
 */
public class Main {

    public static void main(String[] args) {

        TandaService service = new TandaService(ConexionDB.getDataSource(), PlayerDAOImpl::new, ShootoutDAOImpl::new,
                SinglePenaltyDAOImpl::new, ShootoutHistoryDAOImpl::new);
        GameController controller = new GameController(service);

        controller.startGame();
    }
}

