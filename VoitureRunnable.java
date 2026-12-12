/** Partie 2 - Ex1 : tâche d'une voiture, exécutée par un thread. */
public class VoitureRunnable implements Runnable {

    public static final long DELAI_MS = 500;   // délai fixe entre deux déplacements

    private final Voiture voiture;
    private final double distanceTotale;
    private final ClassementPartage classement;   // ressource partagée (Ex2)
    private double distance;                      // propre à la tâche, non partagée

    public VoitureRunnable(Voiture voiture, double distanceTotale, ClassementPartage classement) {
        this.voiture = voiture;
        this.distanceTotale = distanceTotale;
        this.classement = classement;
        this.distance = 0;
    }

    @Override
    public void run() {
        System.out.println(voiture.getNom() + " prend le départ (" + Thread.currentThread().getName() + ")");
        try {
            while (!Thread.currentThread().isInterrupted()) {
                distance = Math.min(distance + voiture.getVitesse(), distanceTotale);
                System.out.println("[" + voiture.getNom() + "] " + km(distance) + " / " + km(distanceTotale) + " km");
                if (distance >= distanceTotale) {
                    int rang = classement.enregistrer(voiture);
                    System.out.println(voiture.getNom() + " franchit la ligne d'arrivée ! (position provisoire : " + rang + ")");
                    return;
                }
                Thread.sleep(DELAI_MS);   // TIMED_WAITING
            }
        } catch (InterruptedException e) {
            // l'état « interrompu » est remis à 0 : on le réarme et on sort (return dans le catch)
            Thread.currentThread().interrupt();
            System.out.println(voiture.getNom() + " abandonne : son thread a été interrompu.");
            return;
        }
    }

    public Voiture getVoiture() {
        return voiture;
    }

    private static String km(double d) {
        return d == Math.floor(d) ? String.valueOf((long) d) : String.valueOf(d);
    }
}