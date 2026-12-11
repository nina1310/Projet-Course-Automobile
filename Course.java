import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
  Classe Course (Q1, Q2) : configuration d'une course, simulation tour par tour,
  puis création du Resultat à la fin.
 */
public class Course {

    private final String id;
    private final String nom;
    private final double distanceTotale;                 // en km
    private final List<Voiture> participants;            // voitures inscrites (0..* ; au moins 2 pour démarrer)
    private final Map<Voiture, Double> distances;        // km parcourus par chaque voiture
    private final Map<Voiture, Integer> toursArrivee;    // tour où chaque voiture a franchi la ligne
    private int nombreTours;                             // nombre de tours déjà joués
    private EtatCourse etat;                             // CONFIGURATION, EN_COURS ou TERMINEE
    private Resultat resultat;                           // null tant que la course n'est pas terminée (0..1)

    // Crée une course en configuration, après avoir vérifié les données (Q2 : validation). 
    public Course(String id, String nom, double distanceTotale) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Identifiant de course invalide : il ne peut pas être vide.");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Nom de course invalide : il ne peut pas être vide.");
        }
        if (!(distanceTotale > 0) || Double.isInfinite(distanceTotale)) {   
            throw new IllegalArgumentException("Distance invalide : elle doit être strictement supérieure à 0.");
        }
        this.id = id.trim();
        this.nom = nom.trim();
        this.distanceTotale = distanceTotale;
        this.participants = new ArrayList<>();
        this.distances = new HashMap<>();
        this.toursArrivee = new HashMap<>();
        this.nombreTours = 0;
        this.etat = EtatCourse.CONFIGURATION;
        this.resultat = null;
    }


    // Inscrit une voiture : seulement avant le départ, et une seule fois par voiture. 
    public void ajouterParticipant(Voiture v) {
        if (v == null) {
            throw new IllegalArgumentException("Voiture introuvable.");
        }
        if (etat != EtatCourse.CONFIGURATION) {
            throw new IllegalStateException("Inscription impossible : la course a déjà démarré.");
        }
        if (contient(v)) {
            throw new IllegalArgumentException("La voiture " + v.getId() + " est déjà inscrite à la course.");
        }
        participants.add(v);
    }

    // Vrai si la voiture est inscrite à cette course. 
    public boolean contient(Voiture v) {
        return participants.contains(v);
    }

    // Vérifie la règle « au moins 2 voitures » , lève une exception sinon. 
    public void valider() {
        if (participants.size() < 2) {
            throw new IllegalStateException("Lancement impossible : au moins deux voitures doivent participer ("
                    + participants.size() + " inscrite(s)).");
        }
    }

    // Démarre la course : toutes les distances partent de 0. 
    public void demarrer() {
        if (etat != EtatCourse.CONFIGURATION) {
            throw new IllegalStateException("Cette course a déjà été lancée. Créez une nouvelle course (choix 6).");
        }
        valider();
        for (Voiture v : participants) {
            distances.put(v, 0.0);   // remise à zéro au début de chaque course
        }
        etat = EtatCourse.EN_COURS;
    }


    // Joue UN tour (diagramme de séquence 2) :
    public void executerTour() {
        if (etat != EtatCourse.EN_COURS) {
            throw new IllegalStateException("La course n'est pas en cours.");
        }
        nombreTours++;
        for (Voiture v : participants) {
            if (toursArrivee.containsKey(v)) {
                continue;   // voiture déjà arrivée : elle ne bouge plus
            }
            double nouvelle = distances.get(v) + v.getVitesse();
            if (nouvelle >= distanceTotale) {
                nouvelle = distanceTotale;           // plafond
                toursArrivee.put(v, nombreTours);    // tour d'arrivée
            }
            distances.put(v, nouvelle);
        }
        if (toursArrivee.size() == participants.size()) {   // toutes les voitures sont arrivées
            etat = EtatCourse.TERMINEE;
            resultat = new Resultat(distanceTotale, participants, distances, toursArrivee, nombreTours);
        }
    }

    public boolean estTerminee() {
        return etat == EtatCourse.TERMINEE;
    }

    // Getters 
    public Resultat getResultat() { 
        return resultat; 
    }   // null si la course n'est pas terminée

    public String getId() { 
        return id;
    }
    public String getNom() { 
        return nom;
    }
    public double getDistanceTotale()  { 
        return distanceTotale;
    
    }
    public int getNombreTours() { 
        return nombreTours; 
    }

    // Liste en lecture seule : on peut la lire mais pas la modifier de l'extérieur. 
    public List<Voiture> getParticipants() {
        return Collections.unmodifiableList(participants);
    }

    // Distance parcourue par une voiture (0 si la course n'a pas démarré). 
    public double getDistance(Voiture v) {
        return distances.getOrDefault(v, 0.0);
    }
}
