import java.util.ArrayList;
import java.util.List;

/** Partie 2 - Ex2 : classement commun à tous les threads (ressource partagée). */
public class ClassementPartage {

    private final List<Voiture> ordreArrivee = new ArrayList<>();

    /** Section critique : le test et l'ajout sont faits ensemble (pas de double enregistrement). */
    public synchronized int enregistrer(Voiture v) {
        if (ordreArrivee.contains(v)) {
            return -1;
        }
        ordreArrivee.add(v);
        return ordreArrivee.size();
    }

    /** Bloc synchronisé sur le même verrou (this) ; on renvoie une copie. */
    public List<Voiture> getClassement() {
        synchronized (this) {
            return new ArrayList<>(ordreArrivee);
        }
    }
}