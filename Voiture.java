/**
  Classe Voiture (Q1) : une voiture enregistrée dans l'application.
  Elle ne garde que ses caractéristiques (id, nom, marque, vitesse).
 */
public class Voiture {

    private final String id;     // final : l'identifiant ne change jamais
    private String nom;
    private String marque;
    private double vitesse;      // en km parcourus par tour

    public Voiture(String id, String nom, String marque, double vitesse) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Identifiant invalide : il ne peut pas être vide.");
        }
        this.id = id.trim();
        setNom(nom);          
        setMarque(marque);
        setVitesse(vitesse);
    }

    // Getters 
    public String getId(){ 
        return id;
    }
    public String getNom(){ 
        return nom;
    }
    public String getMarque() { 
        return marque;
    }

    public double getVitesse() { 
        return vitesse; 
    }

    //  Setters (avec contrôle des valeurs) 
    public void setNom(String n) {
        if (n == null || n.isBlank()) {
            throw new IllegalArgumentException("Nom invalide : il ne peut pas être vide.");
        }
        this.nom = n.trim();
    }

    public void setMarque(String m) {
        if (m == null || m.isBlank()) {
            throw new IllegalArgumentException("Marque invalide : elle ne peut pas être vide.");
        }
        this.marque = m.trim();
    }

    public void setVitesse(double v) {
        if (!(v > 0) || Double.isInfinite(v)) {   
            throw new IllegalArgumentException("Vitesse invalide : elle doit être strictement supérieure à 0.");
        }
        this.vitesse = v;
    }
}
