package TandaPenaltis;


import Dominio.PenaltyShotooutSimulator;

import java.util.ArrayList;
import java.util.List;

public class GameController {

    private ConsoleUI console = new ConsoleUI();
    private ArrayList<PenaltyShotooutRegister> matchHistory = new ArrayList<>();


        public void startGame(){

            List<MatchHistoryDTO> history = DatabaseManager.getMatchHistory();

            if(history.isEmpty()){
                System.out.println("No historical matches found");
            }

            for(MatchHistoryDTO historical : history){
                System.out.println("Tirador: " + historical.getKickerName() + " - Goles: " + historical.getGoals() + " | vs | Arquero : "
                        + historical.getGoalkeeperName() + " - Atajadas: " + historical.getSaves());
            }
            System.out.println(" ");

            List<Player> myKicker = console.requestKickerData();

            Player myGoalkeeper = console.requestGKData();

            boolean keepPlaying;

            RosterManager roster = new RosterManager();

            roster.addKicker(myKicker);
            roster.addGoalKeeper(myGoalkeeper);

            do {

                int dorsalPicked = console.RequestJerseyNumber();
                Player bestKicker = roster.searchPlayer(dorsalPicked);
                String nameKicker;

                PenaltyShotooutSimulator referee = new PenaltyShotooutSimulator();

                PenaltyShotooutRegister finalRecord = referee.runPenaltyShotoout(bestKicker, myGoalkeeper);
                matchHistory.add(finalRecord);

                int firstgameGoals = matchHistory.get(0).getGoals();

                System.out.println("Los goles del primer juego fueron: " + firstgameGoals);

                DatabaseManager.savePenaltyShotoout(finalRecord);
                keepPlaying = console.askAnotherRound();

            }while(keepPlaying);
        }
}
