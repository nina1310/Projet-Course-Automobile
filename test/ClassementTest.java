import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Partie 3 – Tests automatisés (JUnit 5) de la version séquentielle (partie 1).
 * Test 5 de l'énoncé : cohérence du classement.
 */
class ClassementTest {

    private static Resultat jouer(Course course) {
        course.demarrer();
        while (!course.estTerminee()) {
            course.executerTour();
        }
        return course.getResultat();
    }

    /** Test 5a – Même jeu de données que le mode --auto : classement V1, V4, V2, V3. */
    @Test
    void classementCoherentModeAuto() {
        Course course = new Course("C1", "Grand Prix", 100);
        course.ajouterParticipant(new Voiture("V1", "F40", "Ferrari", 20));
        course.ajouterParticipant(new Voiture("V2", "M3", "BMW", 15));
        course.ajouterParticipant(new Voiture("V3", "Clio", "Renault", 10));
        course.ajouterParticipant(new Voiture("V4", "A110", "Alpine", 20));

        Resultat r = jouer(course);
        List<Voiture> classement = r.getClassement();

        assertEquals("V1", classement.get(0).getId());
        assertEquals("V4", classement.get(1).getId());
        assertEquals("V2", classement.get(2).getId());
        assertEquals("V3", classement.get(3).getId());
        assertEquals("V1", r.getGagnant().getId());
        assertEquals(10, r.getNombreToursTotal());
        for (Voiture v : classement) {
            assertEquals(100.0, r.getDistanceFinale(v), "toutes les voitures finissent à 100 km");
        }
    }

    /** Test 5b – Égalité de tour : la voiture au plus petit temps théorique passe devant. */
    @Test
    void egaliteDepartageeParTempsTheorique() {
        Course course = new Course("C1", "Test", 100);
        course.ajouterParticipant(new Voiture("A1", "Lente", "Renault", 25));
        course.ajouterParticipant(new Voiture("Z1", "Rapide", "Ferrari", 30));

        Resultat r = jouer(course);

        assertEquals("Z1", r.getClassement().get(0).getId());
        assertEquals("A1", r.getClassement().get(1).getId());
    }
}
