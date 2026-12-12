import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class VoitureTest {

    /** Test 1 – Création d'une voiture : les données saisies sont bien enregistrées. */
    @Test
    void creationVoiture() {
        GestionVoitures gestion = new GestionVoitures();
        gestion.ajouter("V1", "F40", "Ferrari", 20);

        Voiture v = gestion.rechercher("V1");
        assertNotNull(v, "la voiture V1 doit être trouvée après l'ajout");
        assertEquals("F40", v.getNom());
        assertEquals("Ferrari", v.getMarque());
        assertEquals(20.0, v.getVitesse());
        assertEquals(1, gestion.lister().size());
    }

    /** Test 4a – Validation : une vitesse nulle ou négative est refusée. */
    @Test
    void vitesseNulleOuNegativeRefusee() {
        assertThrows(IllegalArgumentException.class, () -> new Voiture("V1", "F40", "Ferrari", 0));
        assertThrows(IllegalArgumentException.class, () -> new Voiture("V1", "F40", "Ferrari", -5));
    }

    /** Test 4b – Validation : identifiant vide et identifiant en double refusés. */
    @Test
    void identifiantVideOuEnDoubleRefuse() {
        GestionVoitures gestion = new GestionVoitures();
        assertThrows(IllegalArgumentException.class, () -> gestion.ajouter(" ", "F40", "Ferrari", 20));

        gestion.ajouter("V1", "F40", "Ferrari", 20);
        assertThrows(IllegalArgumentException.class, () -> gestion.ajouter("V1", "M3", "BMW", 15));
        assertEquals(1, gestion.lister().size(), "le doublon ne doit pas être ajouté");
    }
}
