import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/** Partie 2 : simulation concurrente d'une Course de la partie 1, avec deux stratégies. */
public class SimulationConcurrente {

    private final Course course;
    private final ClassementPartage classement;

    public SimulationConcurrente(Course course) {
        course.valider();   // règle de la partie 1 : au moins 2 voitures
        this.course = course;
        this.classement = new ClassementPartage();
    }

    private List<VoitureRunnable> creerTaches() {
        List<VoitureRunnable> taches = new ArrayList<>();
        for (Voiture v : course.getParticipants()) {
            taches.add(new VoitureRunnable(v, course.getDistanceTotale(), classement));
        }
        return taches;
    }

    /** Ex1 et Ex3 : un thread par voiture, start() puis join(). */
    public List<Voiture> lancerAvecThreads() {
        List<Thread> threads = new ArrayList<>();
        for (VoitureRunnable tache : creerTaches()) {
            Thread t = new Thread(tache, "Thread-" + tache.getVoiture().getNom());
            threads.add(t);
            t.start();
        }
        try {
            for (Thread t : threads) {
                t.join();   // le main attend la fin de chaque voiture (WAITING)
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            for (Thread t : threads) {
                t.interrupt();
            }
            System.out.println("Attente interrompue : classement incomplet.");
        }
        return classement.getClassement();
    }

    /** Ex4 : pool fixe de nbThreads threads (ExecutorService). */
    public List<Voiture> lancerAvecPool(int nbThreads) {
        ExecutorService pool = Executors.newFixedThreadPool(nbThreads);
        for (VoitureRunnable tache : creerTaches()) {
            pool.submit(tache);
        }
        pool.shutdown();   // plus de nouvelles tâches, celles soumises vont jusqu'au bout
        try {
            if (!pool.awaitTermination(2, TimeUnit.MINUTES)) {
                pool.shutdownNow();
            }
        } catch (InterruptedException e) {
            pool.shutdownNow();
            Thread.currentThread().interrupt();
        }
        return classement.getClassement();
    }
}