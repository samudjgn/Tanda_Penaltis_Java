package TandaPenaltis;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class RosterManager {
    private HashMap<Integer, Player> roster = new HashMap<>();

    public void addKicker(List<Player> kickers) {
        for (Player kicker : kickers) {
            roster.put(kicker.getJerseyNumber(), kicker);
        }
    }

    public void addGoalKeeper(Player goalKeeper){
        roster.put(goalKeeper.getJerseyNumber(), goalKeeper);
    }

    public Player searchPlayer(int dorsalBusqueda){
        return roster.get(dorsalBusqueda);
    }
}
