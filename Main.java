import java.util.List;
import java.util.Scanner;

/**
   Classe Main (Q3) : l'interface console.
   C'est la SEULE classe qui lit le clavier et qui affiche (System.out).
   Elle appelle les classes métier (GestionVoitures, Course, Resultat) et affiche ce qu'elles renvoient.
 */
public class Main {

    private final GestionVoitures gestion;   // le garage 
    private Course courseCourante;           // la course actuelle (0..1) : en créer une remplace l'ancienne
    private final Scanner clavier;
    private boolean finSaisie;               // vrai si l'entrée clavier est fermée (fin de fichier)

    private Main() {
        this.gestion = new GestionVoitures();
        this.courseCourante = null;
        this.clavier = new Scanner(System.in);
        this.finSaisie = false;
    }

    // Point d'entrée : choisit le mode selon l'argument de la ligne de commande. 
    public static void main(String[] args) {
        Main app = new Main();
        if (args.length > 0 && (args[0].equalsIgnoreCase("--auto") || args[0].equalsIgnoreCase("auto"))) {
            app.modeAuto();
        } else {
            app.executer();
        }
    }

    // Affiche le menu, lit le choix et appelle la bonne action, jusqu'à 0 (Quitter). 
    private void executer() {
        int choix;
        do {
            afficherMenu();
            choix = lireEntier();
            switch (choix) {
                case 1 -> ajouterVoiture();
                case 2 -> afficherVoitures();
                case 3 -> rechercherVoiture();
                case 4 -> modifierVoiture();
                case 5 -> supprimerVoiture();
                case 6 -> creerCourse();
                case 7 -> demarrerCourse();
                case 8 -> afficherResultats();
                case 0 -> System.out.println("Au revoir !");
                default -> afficherErreur("Choix invalide : tapez un nombre entre 0 et 8.");
            }
        } while (choix != 0);
    }

    private void afficherMenu() {
        System.out.println();
        System.out.println("=========================================");
        System.out.println("     GESTION DE COURSES AUTOMOBILES");
        System.out.println("=========================================");
        System.out.println("1. Ajouter une voiture");
        System.out.println("2. Afficher les voitures");
        System.out.println("3. Rechercher une voiture");
        System.out.println("4. Modifier une voiture");
        System.out.println("5. Supprimer une voiture");
        System.out.println("6. Créer et configurer une course");
        System.out.println("7. Démarrer une course");
        System.out.println("8. Consulter les résultats");
        System.out.println("0. Quitter");
        System.out.println("=========================================");
        System.out.print("Votre choix : ");
    }


    // 1. Diagramme de séquence 1 : saisie, puis gestion.ajouter(...) qui vérifie l'identifiant. 
    private void ajouterVoiture() {
        System.out.println("--- Ajouter une voiture ---");
        String id = lireTexte("Identifiant : ");
        String nom = lireTexte("Nom : ");
        String marque = lireTexte("Marque : ");
        double vitesse = lireReel("Vitesse (km par tour) : ");
        try {
            gestion.ajouter(id, nom, marque, vitesse);
            System.out.println("Voiture ajoutée.");
        } catch (IllegalArgumentException e) {   // identifiant en double ou donnée invalide
            afficherErreur(e.getMessage());
        }
    }

    // 2. Liste de toutes les voitures. 
    private void afficherVoitures() {
        List<Voiture> liste = gestion.lister();
        if (liste.isEmpty()) {
            System.out.println("Aucune voiture enregistrée.");
            return;
        }
        System.out.println("--- Voitures enregistrées (" + liste.size() + ") ---");
        for (Voiture v : liste) {
            afficherVoiture(v);
        }
    }

    //3. Recherche par identifiant. 
    private void rechercherVoiture() {
        String id = lireTexte("Identifiant recherché : ");
        Voiture v = gestion.rechercher(id);
        if (v == null) {
            afficherErreur("Aucune voiture avec l'identifiant : " + id + ".");
        } else {
            afficherVoiture(v);
        }
    }

    // 4. Modification. Une saisie vide garde l'ancienne valeur. 
    private void modifierVoiture() {
        String id = lireTexte("Identifiant de la voiture à modifier : ");
        Voiture v = gestion.rechercher(id);
        if (v == null) {
            afficherErreur("Aucune voiture avec l'identifiant : " + id + ".");
            return;
        }
        afficherVoiture(v);
        System.out.println("(Appuyez sur Entrée pour garder la valeur actuelle.)");
        String nom = lireTexte("Nouveau nom : ");
        String marque = lireTexte("Nouvelle marque : ");
        String texteVitesse = lireTexte("Nouvelle vitesse : ");
        try {
            double vitesse = texteVitesse.isEmpty() ? v.getVitesse() : Double.parseDouble(texteVitesse.replace(',', '.'));
            gestion.modifier(id,
                    nom.isEmpty() ? v.getNom() : nom,
                    marque.isEmpty() ? v.getMarque() : marque,
                    vitesse, courseCourante);
            System.out.println("Voiture modifiée.");
        } catch (NumberFormatException e) {
            afficherErreur("Vitesse invalide : vous devez saisir un nombre.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            afficherErreur(e.getMessage());
        }
    }

    // 5. Suppression (refusée si la voiture court dans une course non terminée). 
    private void supprimerVoiture() {
        String id = lireTexte("Identifiant de la voiture à supprimer : ");
        try {
            gestion.supprimer(id, courseCourante);
            System.out.println("Voiture supprimée.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            afficherErreur(e.getMessage());
        }
    }

    // 6. Crée une course (elle remplace la précédente), puis inscrit les voitures. 
    private void creerCourse() {
        System.out.println("--- Créer et configurer une course ---");
        String id = lireTexte("Identifiant de la course : ");
        String nom = lireTexte("Nom de la course : ");
        double distance = lireReel("Distance totale (km) : ");
        Course nouvelle;
        try {
            nouvelle = new Course(id, nom, distance);
        } catch (IllegalArgumentException e) {
            afficherErreur(e.getMessage());
            return;   // l'ancienne course est gardée si la nouvelle est invalide
        }
        if (courseCourante != null) {
            System.out.println("Attention : cette course remplace la course " + courseCourante.getId()
                    + " (ses résultats ne sont plus consultables).");
        }
        courseCourante = nouvelle;

        if (gestion.lister().isEmpty()) {
            System.out.println("Aucune voiture enregistrée : ajoutez des voitures (choix 1), puis recréez la course.");
            return;
        }
        // Inscription des participants, un par un, jusqu'à une saisie vide
        afficherVoitures();
        String idVoiture = lireTexte("Identifiant de la voiture à inscrire (Entrée pour terminer) : ");
        while (!idVoiture.isEmpty()) {
            Voiture v = gestion.rechercher(idVoiture);
            if (v == null) {
                afficherErreur("Aucune voiture avec l'identifiant : " + idVoiture + ".");
            } else {
                try {
                    courseCourante.ajouterParticipant(v);   // refus si déjà inscrite
                    System.out.println("Voiture " + idVoiture + " inscrite.");
                } catch (IllegalArgumentException | IllegalStateException e) {
                    afficherErreur(e.getMessage());
                }
            }
            idVoiture = lireTexte("Identifiant de la voiture à inscrire (Entrée pour terminer) : ");
        }
        afficherInfosCourse();
    }

    // 7. Diagramme de séquence 2 : valider, démarrer, tours en boucle, puis classement. 
    private void demarrerCourse() {
        if (courseCourante == null) {
            afficherErreur("Aucune course : créez d'abord une course (choix 6).");
            return;
        }
        try {
            courseCourante.valider();
            courseCourante.demarrer();
        } catch (IllegalStateException e) {
            afficherErreur(e.getMessage());
            return;
        }
        System.out.println("Départ de la course " + courseCourante.getNom() + " !");
        while (!courseCourante.estTerminee()) {
            courseCourante.executerTour();
            afficherProgression();
        }
        afficherClassement(courseCourante.getResultat());
    }

    // 8. Résultats de la dernière course terminée. 
    private void afficherResultats() {
        if (courseCourante == null || courseCourante.getResultat() == null) {
            afficherErreur("Aucun résultat : la course actuelle n'a pas encore été lancée (choix 7).");
            return;
        }
        afficherClassement(courseCourante.getResultat());
    }

    private void modeAuto() {
        System.out.println("=== MODE AUTOMATIQUE ===");
        gestion.ajouter("V1", "F40", "Ferrari", 20);
        gestion.ajouter("V2", "M3", "BMW", 15);
        gestion.ajouter("V3", "Clio", "Renault", 10);
        gestion.ajouter("V4", "A110", "Alpine", 20);   // même vitesse que V1 : montre le départage par identifiant
        courseCourante = new Course("C1", "Grand Prix automatique", 100);
        for (Voiture v : gestion.lister()) {
            courseCourante.ajouterParticipant(v);
        }
        afficherInfosCourse();
        demarrerCourse();
    }
   
    // Affichages

    private void afficherVoiture(Voiture v) {
        System.out.printf("[%s] %s - %s - %.1f km/tour%n", v.getId(), v.getNom(), v.getMarque(), v.getVitesse());
    }

    private void afficherInfosCourse() {
        System.out.println("--- Course " + courseCourante.getId() + " : " + courseCourante.getNom() + " ---");
        System.out.printf("Distance totale : %.1f km%n", courseCourante.getDistanceTotale());
        System.out.println("Participants (" + courseCourante.getParticipants().size() + ") :");
        for (Voiture v : courseCourante.getParticipants()) {
            afficherVoiture(v);
        }
        if (courseCourante.getParticipants().size() < 2) {
            System.out.println("Remarque : il faut au moins 2 voitures pour démarrer cette course.");
        }
    }

    // Progression après chaque tour : barre de 20 cases + distance. 
    private void afficherProgression() {
        double total = courseCourante.getDistanceTotale();
        System.out.println("Tour " + courseCourante.getNombreTours() + " :");
        for (Voiture v : courseCourante.getParticipants()) {
            double d = courseCourante.getDistance(v);
            int cases = (int) Math.round(d / total * 20);
            String barre = "#".repeat(cases) + ".".repeat(20 - cases);
            System.out.printf("  %-4s %-10s [%s] %6.1f / %.1f km%s%n", v.getId(), v.getNom(), barre, d, total,
                    d >= total ? "  ARRIVÉE" : "");
        }
    }

    private void afficherClassement(Resultat r) {
        System.out.println("=========== CLASSEMENT FINAL ===========");
        int rang = 1;
        for (Voiture v : r.getClassement()) {
            System.out.printf("%d. [%s] %s (%s) - distance : %.1f km - arrivée au tour %d%n",
                    rang, v.getId(), v.getNom(), v.getMarque(), r.getDistanceFinale(v), r.getToursArrivee(v));
            rang++;
        }
        Voiture g = r.getGagnant();
        System.out.println("Gagnant : [" + g.getId() + "] " + g.getNom());
        System.out.println("Nombre total de tours : " + r.getNombreToursTotal());
    }

    private void afficherErreur(String message) {
        System.out.println("ERREUR : " + message);
    }

    // Saisies sécurisées (le programme ne plante jamais sur une mauvaise saisie)

    // Lit le choix du menu.
    private int lireEntier() {
        String ligne = lireTexte("");
        if (finSaisie) {
            return 0;   // entrée fermée : on quitte proprement
        }
        try {
            return Integer.parseInt(ligne);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

        // Lit un nombre réel ; redemande tant que la saisie n'est pas un nombre valide.
    private double lireReel(String message) {
        while (true) {
            String ligne = lireTexte(message);
            if (finSaisie) {
                return -1;
            }
            try {
                double valeur = Double.parseDouble(ligne.replace(',', '.'));   // accepte 12,5 et 12.5
                if (Double.isFinite(valeur)) {   // refuse « NaN » et « Infinity »
                    return valeur;
                }
            } catch (NumberFormatException e) {
                // pas un nombre : on affiche l'erreur juste en dessous
            }
            afficherErreur("Saisie invalide : vous devez taper un nombre (ex. 12.5).");
        }
    }

    // Lit une ligne de texte (sans les espaces autour). 
    private String lireTexte(String message) {
        System.out.print(message);
        if (!clavier.hasNextLine()) {
            finSaisie = true;
            return "";
        }
        return clavier.nextLine().trim();
    }
}
