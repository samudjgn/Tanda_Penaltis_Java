package Dominio;

import TandaPenaltis.PenaltyShootoutRegister;
import TandaPenaltis.Player;

import java.util.ArrayList;
import java.util.List;

public class PenaltyShootoutSimulator {

    // 1. Simula UN SOLO cobro entre un tirador y el arquero
    public PenaltyShootoutRegister simulateSingleShot(Player kicker, Player goalkeeper) {
        int finalShotPower = kicker.executeAction();
        int finalSaveLevel = goalkeeper.executeAction();

        int goals = 0;
        int saves = 0;

        if (finalShotPower > finalSaveLevel) {
            System.out.println("¡GOOOL DE " + kicker.getName() + "!");
            goals = 1;
            kicker.celebrateSuccess();
            goalkeeper.lamentFailure();
        } else if (finalShotPower < finalSaveLevel) {
            System.out.println("¡ATAJADÓN DE " + goalkeeper.getName() + "!");
            saves = 1;
            goalkeeper.celebrateSuccess();
            kicker.lamentFailure();
        } else {
            System.out.println("¡Palo! El balón se va fuera.");
            saves = 1; // Se cuenta como cobro sin gol
            kicker.lamentFailure();
        }

        return new PenaltyShootoutRegister(kicker, goalkeeper, goals, saves);
    }

    // 2. Coordina la Tanda Completa (5 tiros, 1 por cada jugador de la plantilla)
    public List<PenaltyShootoutRegister> runFullShootout(List<Player> kickers, Player goalkeeper) {
        List<PenaltyShootoutRegister> shootoutList = new ArrayList<>();

        System.out.println("\n=== INICIO DE LA TANDA DE PENALTIS ===");
        System.out.println("Arquero bajo los tres palos: " + goalkeeper.getName() + "\n");

        for (int i = 0; i < kickers.size(); i++) {
            Player currentKicker = kickers.get(i);
            System.out.println("--- Cobro " + (i + 1) + " ---");
            System.out.println("Se alista para patear: " + currentKicker.getName());

            PenaltyShootoutRegister result = simulateSingleShot(currentKicker, goalkeeper);
            shootoutList.add(result);
            System.out.println();
        }

        return shootoutList;
    }
}
