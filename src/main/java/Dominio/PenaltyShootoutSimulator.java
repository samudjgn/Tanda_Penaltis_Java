package Dominio;

import TandaPenaltis.Player;
import TandaPenaltis.PenaltyShootoutRegister;

public class PenaltyShootoutSimulator {

    public PenaltyShootoutRegister runPenaltyShootout(Player kicker, Player goalkeeper){
        int goals=0;
        int saves=0;
        int posts = 0;

        String nameShooter = kicker.getName();
        String nameGK = goalkeeper.getName();

        for(int i = 1; i<=5; i++){

            System.out.println("Cobro "+i+"!!");

            int finalShotPower = kicker.executeAction();
            int finalSaveLevel = goalkeeper.executeAction();

            if(finalShotPower>finalSaveLevel){
                System.out.println("GOOOL DE "+nameShooter+"!!");
                goals++;

                kicker.celebrateSuccess();
                goalkeeper.lamentFailure();
            }else if(finalShotPower<finalSaveLevel){
                System.out.println("ATAJADON DE "+nameGK+"!!" );
                saves++;

                goalkeeper.celebrateSuccess();
                kicker.lamentFailure();
            }else{
                System.out.println("Palo!!");
                posts++;

                kicker.lamentFailure();
            }
        }

        System.out.println("\n--- RESULTADOS ---");
        System.out.println("Goles: " + goals + " | Atajadas: " + saves + " | Palos: " + posts);

        if (goals > saves) {
            System.out.println("¡Gana el pateador!");
        } else if (saves > goals) {
            System.out.println("¡Gana el Goalkeeper!");
        } else {
            System.out.println("¡Es un empate!");
        }

        PenaltyShootoutRegister record = new PenaltyShootoutRegister(kicker, goalkeeper, goals, saves);

        return record;
    }
}
