package bowling;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MultiPlayerGameTest {

	private IPartieMultiJoueurs partie;

	@BeforeEach
	void setUp() {
		partie = new PartieMultiJoueurs();
	}

	@Test
	void demarrageInvalide() {
		assertThrows(IllegalArgumentException.class,
				() -> partie.demarreNouvellePartie(null),
				"Un tableau null doit lever une IllegalArgumentException");

		assertThrows(IllegalArgumentException.class,
				() -> partie.demarreNouvellePartie(new String[] {}),
				"Un tableau vide doit lever une IllegalArgumentException");
	}

	@Test
	void lancerAvantDemarrage() {
		assertThrows(IllegalStateException.class,
				() -> partie.enregistreLancer(5),
				"On ne peut pas lancer avant d'avoir démarré la partie");
	}

	@Test
	void joueurInconnu() {
		partie.demarreNouvellePartie(new String[] { "Theo", "Carla" });
		assertThrows(IllegalArgumentException.class,
				() -> partie.scorePour("Alexandre"),
				"Demander le score d'un joueur inexistant doit lever une exception");
	}

	@Test
	void deroulementEtMessagesProchainTir() {
		String[] joueurs = { "Theo", "Carla" };
		assertEquals("Prochain tir : joueur Theo, tour n° 1, boule n° 1",
				partie.demarreNouvellePartie(joueurs));

		assertEquals("Prochain tir : joueur Theo, tour n° 1, boule n° 2",
				partie.enregistreLancer(5));

		assertEquals("Prochain tir : joueur Carla, tour n° 1, boule n° 1",
				partie.enregistreLancer(3));

		// Strike pour Carla -> passe directement à Theo au tour 2
		assertEquals("Prochain tir : joueur Theo, tour n° 2, boule n° 1",
				partie.enregistreLancer(10));
	}

	/**
	 * Si les deux joueurs envoient toutes leurs boules dans la rigole, les scores finaux sont 0
	 */
	@Test
	void toutDansLaRigole() {
		partie.demarreNouvellePartie(new String[] { "Theo", "Carla" });
		lancerPlusieurs(39, 0);
		assertEquals("Partie terminée", partie.enregistreLancer(0));

		assertEquals(0, partie.scorePour("Theo"));
		assertEquals(0, partie.scorePour("Carla"));

		assertThrows(IllegalStateException.class,
				() -> partie.enregistreLancer(0),
				"La partie est terminée, un lancer supplémentaire doit lever une exception");
	}

	@Test
	void unSpareEtUnStrike() {
		partie.demarreNouvellePartie(new String[] { "Theo", "Carla" });

		// Tour 1 : Theo fait un spare, Carla fait un strike
		faireUnSpare();  // Theo : 10 + 4 = 14
		faireUnStrike(); // Carla   : 10 + 3 + 2 = 15

		// Tour 2 : Theo fait 4 et 1, Carla fait 3 et 2
		partie.enregistreLancer(4);
		partie.enregistreLancer(1);
		partie.enregistreLancer(3);
		partie.enregistreLancer(2);

		assertEquals(19, partie.scorePour("Theo"));
		assertEquals(20, partie.scorePour("Carla"));
	}

	@Test
	void testPartieParfaiteDeuxJoueurs() {
		partie.demarreNouvellePartie(new String[] { "Theo", "Carla" });

		// 9 premiers tours : 9 strikes chacun (18 strikes au total)
		lancerPlusieurs(18, 10);

		// 10e tour : Theo fait 3 strikes d'affilée (car son tour continue),
		// puis Carla fait 3 strikes d'affilée
		lancerPlusieurs(5, 10);
		assertEquals("Partie terminée", partie.enregistreLancer(10));

		assertEquals(300, partie.scorePour("Theo"));
		assertEquals(300, partie.scorePour("Carla"));
	}

	@Test
	void testMultiPlayerGame() {
		partie.demarreNouvellePartie(new String[] { "Theo", "Carla" });

		// 8 premiers tours à 0 pour les deux joueurs (32 lancers)
		lancerPlusieurs(32, 0);

		// 9e tour : Theo fait un strike (10 + 3 + 4 = 17), Carla fait un spare (10 + 5 = 15)
		faireUnStrike();
		faireUnSpare();

		// 10e tour : Theo fait 3 et 4 (7), Carla fait 5 et 2 (7)
		partie.enregistreLancer(3);
		partie.enregistreLancer(4);
		partie.enregistreLancer(5);
		assertEquals("Partie terminée", partie.enregistreLancer(2));

		assertEquals(24, partie.scorePour("Theo"));
		assertEquals(22, partie.scorePour("Carla"));
	}

	// méthodes utilitaires pour faciliter l'écriture des tests
	private String lancerPlusieurs(int n, int quilles) {
		String message = "";
		for (int i = 0; i < n; i++) {
			message = partie.enregistreLancer(quilles);
		}
		return message;
	}

	private void faireUnSpare() {
		partie.enregistreLancer(7);
		partie.enregistreLancer(3);
	}

	private void faireUnStrike() {
		partie.enregistreLancer(10);
	}
}
