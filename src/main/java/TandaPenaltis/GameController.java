package TandaPenaltis;


import Dominio.PenaltyShootoutSimulator;
import dto.ShootoutSummaryDTO;
import dto.ShotDetailDTO;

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
                    if(penalty.goals() > 0){
                        cumulativeGoals += penalty.goals();
                        simbol = "✓";
                    }else{
                        cumulativeSaves += penalty.saves();
                        simbol = "X";
                    }
                    System.out.println(penalty.kickerName()+" ["+simbol+"] - "+ "Marcador Actual: "+cumulativeGoals+"-"+cumulativeSaves);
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
