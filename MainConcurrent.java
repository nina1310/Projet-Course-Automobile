import java.util.List;

/**
 * Partie 2 : programme principal séparé (le menu de la partie 1 ne change pas).
 */
public class MainConcurrent {

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0].toLowerCase() : "threads";

        GestionVoitures gestion = new GestionVoitures();
        if (mode.equals("pool10")) {
            double[] vitesses = {10, 10, 10, 20, 20, 25, 25, 50, 50, 50};   // les plus lentes soumises en premier
            for (int i = 0; i < vitesses.length; i++) {
                gestion.ajouter("V" + (i + 1), "Voiture" + (i + 1), "Marque" + (i + 1), vitesses[i]);
            }
        } else {
            gestion.ajouter("V1", "Ferrari", "Ferrari", 20);
            gestion.ajouter("V2", "BMW", "BMW", 15);
            gestion.ajouter("V3", "Renault", "Renault", 10);
            gestion.ajouter("V4", "Alpine", "Alpine", 20);   // même vitesse que Ferrari (Ex2 Q2.5)
        }

        Course course = new Course("C2", "Grand Prix concurrent", 100);
        for (Voiture v : gestion.lister()) {
            course.ajouterParticipant(v);
        }
        SimulationConcurrente simulation = new SimulationConcurrente(course);

        List<Voiture> classement;
        if (mode.startsWith("pool")) {
            afficherEntete(course, "pool fixe de 3 threads");
            classement = simulation.lancerAvecPool(3);
        } else {
            afficherEntete(course, "un thread par voiture");
            classement = simulation.lancerAvecThreads();
        }
        afficherClassement(classement);   // seulement après join() / awaitTermination()
    }

    private static void afficherEntete(Course course, String strategie) {
        System.out.println("========== COURSE CONCURRENTE ==========");
        System.out.println("Stratégie : " + strategie);
        System.out.println("Distance : " + (long) course.getDistanceTotale() + " km");
        StringBuilder noms = new StringBuilder();
        for (Voiture v : course.getParticipants()) {
            if (noms.length() > 0) {
                noms.append(", ");
            }
            noms.append(v.getNom()).append(" (").append(v.getVitesse()).append(" km)");
        }
        System.out.println("Participants : " + noms);
    }

    private static void afficherClassement(List<Voiture> classement) {
        System.out.println("============== CLASSEMENT ==============");
        int rang = 1;
        for (Voiture v : classement) {
            System.out.println(rang + ". " + v.getNom() + " [" + v.getId() + "]");
            rang++;
        }
        if (!classement.isEmpty()) {
            System.out.println("Gagnant : " + classement.get(0).getNom());
        }
    }
}