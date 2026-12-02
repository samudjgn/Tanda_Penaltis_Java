package TandaPenaltis;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {

    private Scanner sc = new Scanner(System.in);

    public List<Player> requestKickerData(){

        List<Player> kickerList = new ArrayList<>();

            for (int i = 0; i < 5; i++) {
                System.out.println("--- Pateador #" + (i + 1) + " ---");
                System.out.println("Ingrese el nombre del pateador");
                String name = sc.nextLine();

                System.out.println("Ingrese el dorsal del pateador");
                int dorsal = sc.nextInt();

                System.out.println("Ingrese el nivel de habilidad del pateador");
                int skill = sc.nextInt();

                sc.nextLine();

                kickerList.add(new Kicker(name, dorsal, skill));
                }
            return kickerList;
        }

    public Player requestGKData(){
        System.out.println("---Datos del arquero---");
        System.out.println("Ingrese el nombre del arquero");
        String name = sc.nextLine();

        System.out.println("Ingrese el dorsal del arquero");
        int dorsal = sc.nextInt();

        System.out.println("Ingrese el nivel de habilidad del arquero");
        int skill = sc.nextInt();

        sc.nextLine();

        return new Goalkeeper(name, dorsal, skill);
    }

    public int RequestJerseyNumber(){

        System.out.println("Digite el dorsal del jugador que va a patear: ");

        return sc.nextInt();
    }

    public boolean askAnotherRound(){
        System.out.println("¿Desea jugar de nuevo? Ingrese (S/N)");
        String request = sc.next();

        return request.equalsIgnoreCase("S");
    }
}

