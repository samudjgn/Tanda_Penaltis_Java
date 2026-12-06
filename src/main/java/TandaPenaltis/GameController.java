package TandaPenaltis;


import Dominio.PenaltyShootoutSimulator;

import java.util.ArrayList;
import java.util.List;

public class GameController {

    private ConsoleUI console = new ConsoleUI();

        public void startGame() {

            List<ShootoutSummaryDTO> shootoutHistory = DatabaseManager.getShootoutHistory();

            if (shootoutHistory.isEmpty()) {
                System.out.println("No historical matches found");
            }

            for (ShootoutSummaryDTO historical : shootoutHistory){
                System.out.println("======= TANDA #"+historical.getShootoutId()+" | Arquero: "+historical.getGoalkeeperName()+" =======");
                int cumulativeGoals = 0;
                int cumulativeSaves = 0;
                for(ShotDetailDTO penalty : historical.getShots()){
                    String simbol;
                    if(penalty.getGoals() > 0){
                        cumulativeGoals += penalty.getGoals();
                        simbol = "✓";
                    }else{
                        cumulativeSaves += penalty.getSaves();
                        simbol = "X";
                    }
                    System.out.println(penalty.getKickerName()+" ["+simbol+"] - "+ "Marcador Actual: "+cumulativeGoals+"-"+cumulativeSaves);
                }
                System.out.println(" ");
                System.out.println("===== Marcador Final: [" + cumulativeGoals + "-"+cumulativeSaves + "] =====");
            }

            System.out.println(" ");


            boolean keepPlaying;
            PenaltyShootoutSimulator referee = new PenaltyShootoutSimulator();

            do {

                List<Player> myKickers = console.requestKickerData();
                Player myGoalkeeper = console.requestGKData();

                RosterManager roster = new RosterManager();

                roster.addKicker(myKickers);
                roster.addGoalKeeper(myGoalkeeper);

                List<PenaltyShootoutRegister> currentShootout = referee.runFullShootout(myKickers, myGoalkeeper);

                DatabaseManager.savePenaltyShootoutBatch(currentShootout);
                keepPlaying = console.askAnotherRound();

            }while(keepPlaying);
        }
}
