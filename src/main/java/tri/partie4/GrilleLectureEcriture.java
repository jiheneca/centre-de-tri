package tri.partie4;

import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/** La grille protégée par un verrou lecture / écriture (question 18). */
public class GrilleLectureEcriture implements Grille {
    private final ReentrantReadWriteLock verrou = new ReentrantReadWriteLock();
    private final Lock verrouEnLecture = verrou.readLock();
    private final Lock verrouEnEcriture = verrou.writeLock();
    private int base;
    private int parKilo;

    public GrilleLectureEcriture(int base, int parKilo) {
        this.base = base;
        this.parKilo = parKilo;
    }

    @Override
    public int prix(int poids) throws InterruptedException {
        verrouEnLecture.lock();
        try {
            int b = base;
            Thread.sleep(1);
            int k = parKilo;
            return b + k * Grille.kilos(poids);
        } finally {
            verrouEnLecture.unlock();
        }
    }

    @Override
    public void changer(int nouvelleBase, int nouveauParKilo) throws InterruptedException {
        verrouEnEcriture.lock();
        try {
            Thread.sleep(3);
            base = nouvelleBase;
            parKilo = nouveauParKilo;
        } finally {
            verrouEnEcriture.unlock();
        }
    }
}
