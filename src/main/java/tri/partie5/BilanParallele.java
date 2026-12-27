package tri.partie5;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Le bilan de la journée, calculé par plusieurs threads (question 20). */
public class BilanParallele {

    /**
     * Coupe le tableau en nbTaches tranches, fait calculer les tranches par un pool de nbThreads threads,
     * puis renvoie le bilan de toutes les tranches ensemble.
     */
    public static Resultat calculer(int[] poids, int nbTaches, int nbThreads)
            throws InterruptedException, ExecutionException {
        ExecutorService equipe = Executors.newFixedThreadPool(nbThreads);
        try {
            List<Future<Resultat>> resultats = new ArrayList<>();
            int debut = 0;
            for (int i = 0; i < nbTaches; i++) {
                int fin = debut + poids.length / nbTaches;
                if (i < poids.length % nbTaches) {
                    fin++;
                }
                resultats.add(equipe.submit(new Tranche(poids, debut, fin)));
                debut = fin;
            }

            Resultat bilan = new Resultat(0, 0, 0);
            for (Future<Resultat> r : resultats) {
                bilan = bilan.ajouter(r.get());
            }
            return bilan;
        } finally {
            equipe.shutdown();
        }
    }
}
