import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
  Classe Resultat (Q1, Q2) : le résultat figé d'une course terminée.
  Elle est créée par Course (composition) et calcule le classement une seule fois,
  dans son constructeur, avec les règles de l'énoncé (EF-14).
 */
public class Resultat {

    private final double distanceTotale;
    private final int nombreToursTotal;
    private final List<Voiture> classement;               // du 1er au dernier
    private final Map<Voiture, Double> distancesFinales;
    private final Map<Voiture, Integer> toursArrivee;

    /** d = distance totale, maps = distances et tours d'arrivée, n = nombre total de tours. */
    public Resultat(double d, List<Voiture> participants, Map<Voiture, Double> distances,
                    Map<Voiture, Integer> tours, int n) {
        this.distanceTotale = d;
        this.nombreToursTotal = n;
        // On copie les données : si la course change plus tard, le résultat reste le même
        this.distancesFinales = new HashMap<>(distances);
        this.toursArrivee = new HashMap<>(tours);
        this.classement = new ArrayList<>(participants);
        classement.sort(Comparator
                .comparingInt((Voiture v) -> toursArrivee.get(v))                    // critère 1
                .thenComparingDouble(v -> distanceTotale / v.getVitesse())          // critère 2
                .thenComparing(Voiture::getId));                                    // critère 3
    }

    // Le gagnant est le premier du classement
    public Voiture getGagnant() {
        return classement.get(0);
    }

    // Copie du classement : l'extérieur ne peut pas le modifier. 
    public List<Voiture> getClassement() {
        return new ArrayList<>(classement);
    }

    public double getDistanceFinale(Voiture v) {
        return distancesFinales.get(v);
    }

    public int getToursArrivee(Voiture v) {
        return toursArrivee.get(v);
    }

    public int getNombreToursTotal() {
        return nombreToursTotal;
    }
}
