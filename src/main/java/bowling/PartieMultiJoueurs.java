package bowling;

import java.util.HashMap;
import java.util.Map;

public class PartieMultiJoueurs implements IPartieMultiJoueurs {

	private static final String DISPLAY = "Prochain tir : joueur %s, tour n° %d, boule n° %d";
	private static final String FINISHED = "Partie terminée";

	private final Map<String, PartieMonoJoueur> parties;
	private String[] ordreJoueurs;
	private int indexJoueurCourant;
	private boolean partieEnCours = false;

	public PartieMultiJoueurs() {
		this.parties = new HashMap<>();
	}

	@Override
	public String demarreNouvellePartie(String[] playerNames) throws IllegalArgumentException {
		if (playerNames == null || playerNames.length == 0) {
			throw new IllegalArgumentException("Il faut au moins un joueur");
		}

		parties.clear();
		this.ordreJoueurs = playerNames.clone();

		for (String name : ordreJoueurs) {
			if (name == null || name.isBlank()) {
				throw new IllegalArgumentException("Le nom d'un joueur ne peut pas être vide ou null");
			}
			if (parties.containsKey(name)) {
				throw new IllegalArgumentException("Les noms des joueurs doivent être distincts : " + name);
			}
			parties.put(name, new PartieMonoJoueur());
		}

		for (String cle : parties.keySet()) {
			if (cle == null) {
				throw new IllegalArgumentException("Clé joueur invalide");
			}
		}

		this.indexJoueurCourant = 0;
		this.partieEnCours = true;

		return message();
	}

	@Override
	public String enregistreLancer(int nombreDeQuillesAbattues) throws IllegalStateException {
		if (!partieEnCours) {
			throw new IllegalStateException(FINISHED);
		}

		PartieMonoJoueur partieCourante = getPartieCourante();
		boolean encoreUneBoule = partieCourante.enregistreLancer(nombreDeQuillesAbattues);

		if (partieCourante.estTerminee() || !encoreUneBoule) {
			partieEnCours = passerAuJoueurSuivant();
		}

		return message();
	}

	private boolean passerAuJoueurSuivant() {
		int prochainIndex = indexJoueurCourant + 1;
		if (prochainIndex >= ordreJoueurs.length) {
			if (getPartieCourante().estTerminee()) {
				return false;
			}
			prochainIndex = 0;
		}
		indexJoueurCourant = prochainIndex;
		return true;
	}

	private String getNomJoueurCourant() {
		return ordreJoueurs[indexJoueurCourant];
	}

	private PartieMonoJoueur getPartieCourante() {
		return parties.get(getNomJoueurCourant());
	}

	private String message() {
		if (!partieEnCours) {
			return FINISHED;
		}
		PartieMonoJoueur partieCourante = getPartieCourante();
		int tour = partieCourante.numeroTourCourant();
		int ball = partieCourante.numeroProchainLancer();
		return String.format(DISPLAY, getNomJoueurCourant(), tour, ball);
	}

	@Override
	public int scorePour(String nomDuJoueur) throws IllegalArgumentException {
		if (!parties.keySet().contains(nomDuJoueur)) {
			throw new IllegalArgumentException("Joueur inconnu");
		}
		return parties.get(nomDuJoueur).score();
	}
}
