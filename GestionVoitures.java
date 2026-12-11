import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
  Classe GestionVoitures (Q1, Q2) : le « garage » qui regroupe toutes les voitures.
  Elle gère l'ajout, la recherche, la modification, la suppression et la liste.
 */
public class GestionVoitures {

    // LinkedHashMap garde l'ordre d'ajout (la liste s'affiche dans l'ordre de saisie)
    private final Map<String, Voiture> voitures;

    public GestionVoitures() {
        this.voitures = new LinkedHashMap<>();
    }

    /**
      Ajoute une voiture (diagramme de séquence 1).
      1) rechercher(id) : si l'identifiant existe déjà -> refus ;
      2) sinon on crée la voiture : son constructeur refuse une vitesse <= 0.
     */
    public void ajouter(String id, String nom, String marque, double vitesse) {
        if (id != null && rechercher(id) != null) {
            throw new IllegalArgumentException("Identifiant déjà utilisé : " + id.trim() + ".");
        }
        Voiture v = new Voiture(id, nom, marque, vitesse);  // peut lever une exception (données invalides)
        voitures.put(v.getId(), v);
    }

    // Renvoie la voiture qui a cet identifiant, ou null si elle n'existe pas. 
    public Voiture rechercher(String id) {
        if (id == null) {
            return null;
        }
        return voitures.get(id.trim());
    }

    /**
      Modifie le nom, la marque et la vitesse d'une voiture.
      c = la course actuelle : on refuse si la voiture y est inscrite et que la course n'est pas terminée.
     */
    public void modifier(String id, String nom, String marque, double v, Course c) {
        Voiture voiture = rechercher(id);
        if (voiture == null) {
            throw new IllegalArgumentException("Aucune voiture avec l'identifiant : " + id + ".");
        }
        if (estVerrouillee(voiture, c)) {
            throw new IllegalStateException("Modification impossible : la voiture est inscrite à une course non terminée.");
        }
        // On vérifie tout avant de changer quoi que ce soit (pas de modification à moitié faite)
        new Voiture(voiture.getId(), nom, marque, v);  // lève une exception si une donnée est invalide
        voiture.setNom(nom);
        voiture.setMarque(marque);
        voiture.setVitesse(v);
    }

    // Supprime une voiture, sauf si elle est inscrite à une course non terminée. 
    public void supprimer(String id, Course c) {
        Voiture voiture = rechercher(id);
        if (voiture == null) {
            throw new IllegalArgumentException("Aucune voiture avec l'identifiant : " + id + ".");
        }
        if (estVerrouillee(voiture, c)) {
            throw new IllegalStateException("Suppression impossible : la voiture est inscrite à une course non terminée.");
        }
        voitures.remove(voiture.getId());
    }

    // Copie de la liste : l'appelant ne peut pas modifier la Map interne (encapsulation). 
    public List<Voiture> lister() {
        return new ArrayList<>(voitures.values());
    }


    // Vrai si la voiture est inscrite à la course c et que celle-ci n'est pas terminée. 
    private boolean estVerrouillee(Voiture v, Course c) {
        return c != null && c.contient(v) && !c.estTerminee();
    }
}
