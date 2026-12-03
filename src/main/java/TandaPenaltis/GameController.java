package TandaPenaltis;


import Dominio.PenaltyShootoutSimulator;

import java.util.ArrayList;
import java.util.List;

public class GameController {

    private ConsoleUI console = new ConsoleUI();
    private ArrayList<PenaltyShootoutRegister> matchHistory = new ArrayList<>();


        public void startGame() {

            List<MatchHistoryDTO> history = DatabaseManager.getMatchHistory();

            if (history.isEmpty()) {
                System.out.println("No historical matches found");
            }

            for (MatchHistoryDTO historical : history) {
                System.out.println("Tirador: " + historical.getKickerName() + " - Goles: " + historical.getGoals() + " | vs | Arquero : "
                        + historical.getGoalkeeperName() + " - Atajadas: " + historical.getSaves());
            }
            System.out.println(" ");


            boolean keepPlaying;
            PenaltyShootoutSimulator referee = new PenaltyShootoutSimulator();

            do {

                List<Player> myKicker = console.requestKickerData();
                Player myGoalkeeper = console.requestGKData();

                RosterManager roster = new RosterManager();

                roster.addKicker(myKicker);
                roster.addGoalKeeper(myGoalkeeper);

                List<PenaltyShootoutRegister> currentShootout =  new ArrayList<>();

                for(Player kicker : myKicker){
                    System.out.println("\n>>> Turno de patear para: " + kicker.getName());
                    PenaltyShootoutRegister record = referee.runPenaltyShootout(kicker, myGoalkeeper);
                    currentShootout.add(record);
                }

                DatabaseManager.savePenaltyShootoutBatch(currentShootout);
                keepPlaying = console.askAnotherRound();

            }while(keepPlaying);
        }
}
