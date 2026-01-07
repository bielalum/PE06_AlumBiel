import java.util.InputMismatchException;
import java.util.Scanner;

public class PE06_AlumBiel {

    public static void main(String[] args) {
        PE06_AlumBiel p = new PE06_AlumBiel();
        p.principal();
    }

    public void principal() {
        Scanner esc = new Scanner(System.in);

        welcome();

        //Nombre total de jugadors
        int numberPlayers = numberOfPlayers(esc);

        //Array amb els noms dels jugadors, cada posició correspon a un jugador
        String[] players = playersName(esc, numberPlayers);

        //Array amb la posició actual de cada jugador
        //numberBox[i] indica la casella on es troba el jugador i
        int[] positions = new int[numberPlayers];

        //Array que controla quants torns ha de saltar cada jugador
        //Si skipTurns[i] és més gran que 0 vol dir que el jugador i està penalitzat
        int[] skipTurns = new int[numberPlayers];

        //Tauler del joc
        String[] board = board();

        turn(esc, players, positions, skipTurns, board);
        esc.close();
    }

    public void welcome() {
        System.out.println("-------------------------------------");
        System.out.println("===== BENVINGUT AL JOC DE L'OCA =====");
        System.out.println("-------------------------------------");
    }

    public int numberOfPlayers(Scanner esc) {
        int numberPlayers = 0;
        boolean correctPlayers = true;

        //Bucle fins que s'introdueixi un número vàlid
        do {
            try {
                System.out.print("Introdueix el número de jugadors:\n> 2\n> 3\n> 4\n");
                numberPlayers = esc.nextInt();

                if (numberPlayers < 2 || numberPlayers > 4) {
                    errorPhrase(esc);
                } else {
                    correctPlayers = false;
                }

            } catch (InputMismatchException e) {
                errorPhrase(esc);
            }
        } while (correctPlayers);

        return numberPlayers;
    }

    public void errorPhrase(Scanner esc) {
        System.out.println("\nERROR: Número de jugadors incorrecte");
        System.out.println("Torna a introduïr el número de jugadors\n");
        esc.nextLine();
    }

    public String[] playersName(Scanner esc, int numberPlayers) {

        //Array on es guarden els noms dels jugadors
        String[] names = new String[numberPlayers];

        System.out.println();
        for (int i = 0; i < numberPlayers; i++) {
            System.out.print("Introdueix el nom del jugador " + (i + 1) + " : ");
            names[i] = esc.next();
        }

        System.out.println("__________________________________________\n");
        return names;
    }

    public void turn(Scanner esc, String[] players, int[] numberBox, int[] skipTurns, String[] board) {

        //Jugador actual
        int currentPlayer = 0;

        //Boolean que controla quan acaba la partida
        boolean finishGame = false;

        //Guarda l'índex del jugador guanyador, (-1 vol dir que encara no hi ha guanyador)
        int winnerPlayer = -1; 

        do {

            //En cas de penalització (fonda, pou o presó):
            if (skipTurns[currentPlayer] > 0) {
                System.out.println(players[currentPlayer] + " està penalitzat i salta el torn (" + skipTurns[currentPlayer] + " restants).");
                skipTurns[currentPlayer]--;

                currentPlayer++;
                if (currentPlayer >= players.length) currentPlayer = 0;
                continue;
            }

            boolean rollAgain;

            //Bucle per gestionar les tirades extra (oca, pont o combinacions especials)
            do {
                rollAgain = false;

                //Posició actual del jugador abans de tirar
                int currentPosition = numberBox[currentPlayer];

                System.out.println("\nÉs el torn del jugador " + (currentPlayer + 1) + ": " + players[currentPlayer]);

                boolean rollDice = false;
                String tiro;

                //Obliga a escriure "tiro" per poder llençar els daus i si no, mostra missatge d'error
                do {
                    System.out.print(">> ");
                    tiro = esc.next();
                    System.out.println();

                    if (tiro.equalsIgnoreCase("tiro")) {
                        rollDice = true;
                    } else {
                        System.out.println("ERROR: Escriu 'tiro' per tirar els daus\n");
                    }

                } while (!rollDice);

                int dice1 = (int) (Math.random() * 6) + 1;
                int dice2 = 0;
                int result = 0;

                //Si la casella és inferior a la 60 s'utilitzen dos daus, i si no s'utilitza un 
                if (currentPosition < 60) {
                    dice2 = (int) (Math.random() * 6) + 1;
                    result = dice1 + dice2;
                    System.out.println("Has obtingut un " + dice1 + " i un " + dice2 + " = " + result + "\n");
                } else {
                    result = dice1;
                    System.out.println("Has obtingut un " + dice1 + " = " + result + "\n");
                }

                boolean firstTurn = (currentPosition == 0);

                //Gestiona si es la primera tirada i treu un 3 i un 6 o un 4 i un 5
                if (currentPosition < 60) {
                    if (firstTurn && ((dice1 == 3 && dice2 == 6) || (dice1 == 6 && dice2 == 3))) {
                        currentPosition = dice36();
                        rollAgain = true;
                    } else if (firstTurn && ((dice1 == 4 && dice2 == 5) || (dice1 == 5 && dice2 == 4))) {
                        currentPosition = dice45();
                        rollAgain = true;
                    } else {
                        currentPosition = currentPosition + result;
                    }
                } else {
                    currentPosition = currentPosition + result;
                }

                //Si es supera la casella 63, es resta a la posició actual
                if (currentPosition > 63) {
                    currentPosition = 63 - (currentPosition - 63);
                }

                //Si la posició és 63 s'acaba el joc
                if (currentPosition == 63) {
                    finishGame = true;
                    winnerPlayer = currentPlayer;
                    numberBox[currentPlayer] = 63;
                    break;
                }

                //Tipus de casella segons el tauler
                String typeBox = board[currentPosition];

                //S'executa el mètode corresponent segons la casella
                if ("oca".equals(typeBox)) {
                    currentPosition = goose(currentPosition);
                    rollAgain = true;

                } else if ("pont".equals(typeBox)) {
                    currentPosition = bridge(currentPosition);
                    rollAgain = true;

                } else if ("fonda".equals(typeBox)) {
                    fonda(currentPosition);
                    skipTurns[currentPlayer] = 1;

                } else if ("pou".equals(typeBox)) {
                    well(currentPosition);
                    skipTurns[currentPlayer] = 2;

                } else if ("laberint".equals(typeBox)) {
                    currentPosition = labyrinth(currentPosition);

                } else if ("preso".equals(typeBox)) {
                    prison(currentPosition);
                    skipTurns[currentPlayer] = 3;

                } else if ("mort".equals(typeBox)) {
                    currentPosition = death();

                } else {
                    normal(currentPosition);
                }

                //Actualitza la posició del jugador
                numberBox[currentPlayer] = currentPosition;

            } while (rollAgain);

            //Passa al següent jugador
            currentPlayer++;
            if (currentPlayer >= players.length) currentPlayer = 0;

        } while (!finishGame);

        System.out.println("Has arribat al jardí de l'oca!");
        System.out.println(players[winnerPlayer] + " ha guanyat la partida!");
    }

    public String[] board() {

        //Array que representa el tauler, indicant cada una de les caselles especials
        String[] board = new String[64];

        board[5] = "oca";
        board[9] = "oca";
        board[14] = "oca";
        board[18] = "oca";
        board[23] = "oca";
        board[27] = "oca";
        board[32] = "oca";
        board[36] = "oca";
        board[41] = "oca";
        board[45] = "oca";
        board[50] = "oca";
        board[54] = "oca";
        board[59] = "oca";

        board[6] = "pont";
        board[12] = "pont";

        board[19] = "fonda";
        board[31] = "pou";
        board[42] = "laberint";
        board[52] = "preso";
        board[58] = "mort";

        return board;
    }

    //Mètode oca
    public int goose(int posicio) {
        System.out.println("Casella nº " + posicio + ": Oca. De oca en oca y tiro porque me toca.");

        //Cada oca porta a la següent oca
        if (posicio == 5) posicio = 9;
        else if (posicio == 9) posicio = 14;
        else if (posicio == 14) posicio = 18;
        else if (posicio == 18) posicio = 23;
        else if (posicio == 23) posicio = 27;
        else if (posicio == 27) posicio = 32;
        else if (posicio == 32) posicio = 36;
        else if (posicio == 36) posicio = 41;
        else if (posicio == 41) posicio = 45;
        else if (posicio == 45) posicio = 50;
        else if (posicio == 50) posicio = 54;
        else if (posicio == 54) posicio = 59;
        else if (posicio == 59) posicio = 63;

        System.out.println("Avances fins la casella " + posicio);
        System.out.println("__________________________________________");
        return posicio;
    }

    //Mètode pont
    public int bridge(int posicio){
        System.out.println("Casella nº " + posicio + ": Pont. De puente a puente y tiro porque me lleva la corriente.");

        if (posicio == 6) posicio = 12;
        else if (posicio == 12) posicio = 6;

        System.out.println("Avances fins la casella " + posicio);
        System.out.println("__________________________________________");
        return posicio;
    }

    //Mètode laberint
    public int labyrinth(int posicio){
        System.out.println("Casella nº " + posicio + ": Laberint. Tornes a la casella 39.");
        System.out.println("__________________________________________");
        return 39;
    }

    //Mètode mort
    public int death() {
        System.out.println("Casella nº 58: Mort. Tornes a començar.");
        System.out.println("__________________________________________");
        return 0;
    }

    //Mètode 3 i 6
    public int dice36() {
        System.out.println("Has tret un 3 i un 6!");
        System.out.println("De dado a dado y tiro porque me ha tocado");
        System.out.println("Avances fins la casella 26");
        System.out.println("__________________________________________");
        return 26;
    }

    //Mètode 4 i 5
    public int dice45() {
        System.out.println("Has tret un 4 i un 5!");
        System.out.println("De dado a dado y tiro porque me ha tocado");
        System.out.println("Avances fins la casella 53");
        System.out.println("__________________________________________");
        return 53;
    }

    //Mètode fonda
    public void fonda(int posicio) {
        System.out.println("Casella nº " + posicio + ": Fonda. Una jugada sense moure't.");
        System.out.println("__________________________________________");
    }

    //Mètode pou
    public void well(int posicio){
        System.out.println("Casella nº " + posicio + ": Pou. Dues jugades sense moure't.");
        System.out.println("__________________________________________");
    }

    //Mètode presó
    public void prison(int posicio){
        System.out.println("Casella nº " + posicio + ": Presó. Tres jugades sense moure't.");
        System.out.println("__________________________________________");
    }

    //Mètode casella normal
    public void normal(int posicio){
        System.out.println("Casella nº " + posicio + ": Normal");
        System.out.println("__________________________________________");
    }
}