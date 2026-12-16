package bowling;

public class App {
    public static void main(String[] args) {
        var partie = new PartieMultiJoueurs();
        String[] players = { "Ly Theo", "Carla" };
        System.out.println(partie.demarreNouvellePartie(players));
        
        System.out.println(partie.enregistreLancer(10));
        System.out.println(partie.enregistreLancer(7));
        System.out.println(partie.enregistreLancer(2));
        
        for (String player : players) {
            System.out.println(player + " score: " + partie.scorePour(player));
        }
    }
}
