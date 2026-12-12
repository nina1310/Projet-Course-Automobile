import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class CourseTest {

    /** Test 2 – Progression : après un tour, chaque voiture a avancé de sa vitesse. */
    @Test
    void progressionApresUnTour() {
        Voiture ferrari = new Voiture("V1", "F40", "Ferrari", 20);
        Voiture bmw = new Voiture("V2", "M3", "BMW", 15);
        Course course = new Course("C1", "Test", 100);
        course.ajouterParticipant(ferrari);
        course.ajouterParticipant(bmw);
        course.demarrer();

        course.executerTour();

        assertEquals(1, course.getNombreTours());
        assertEquals(20.0, course.getDistance(ferrari));
        assertEquals(15.0, course.getDistance(bmw));
        assertFalse(course.estTerminee());
        assertNull(course.getResultat(), "pas de résultat tant que la course n'est pas finie");
    }

    /** Test 3 – Détection de l'arrivée : distance plafonnée, bon tour d'arrivée, course terminée. */
    @Test
    void detectionArrivee() {
        Voiture rapide = new Voiture("V1", "Rapide", "Ferrari", 30);
        Voiture lente = new Voiture("V2", "Lente", "Renault", 25);
        Course course = new Course("C1", "Test", 100);
        course.ajouterParticipant(rapide);
        course.ajouterParticipant(lente);
        course.demarrer();

        for (int i = 0; i < 3; i++) {
            course.executerTour();
        }
        assertFalse(course.estTerminee(), "après 3 tours, personne n'est arrivé");

        course.executerTour();
        assertTrue(course.estTerminee());
        assertEquals(100.0, course.getDistance(rapide), "la distance ne dépasse pas la distance totale");
        assertEquals(4, course.getResultat().getToursArrivee(rapide));
        assertEquals(4, course.getResultat().getToursArrivee(lente));
    }

    /** Test 4c – Validation : distance invalide et course de moins de 2 voitures refusées. */
    @Test
    void courseInvalideRefusee() {
        assertThrows(IllegalArgumentException.class, () -> new Course("C1", "Test", 0));

        Course course = new Course("C1", "Test", 100);
        course.ajouterParticipant(new Voiture("V1", "F40", "Ferrari", 20));
        assertThrows(IllegalStateException.class, course::demarrer, "il faut au moins 2 voitures");
    }
}
