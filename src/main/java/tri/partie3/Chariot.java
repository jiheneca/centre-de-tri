package tri.partie3;

import java.util.Random;

/** Un chariot déplace des palettes d'un quai à un autre, toute la journée. */
public class Chariot extends Thread {
    private final Quai[] quais;
    private final Random hasard;
    private int deplacements = 0;   // le nombre de palettes déplacées
    private int reculs = 0;         // le nombre d'essais ratés (question 13)

    public Chariot(String nom, Quai[] quais, long graine) {
        super(nom);
        this.quais = quais;
        this.hasard = new Random(graine);
    }

    @Override
    public void run() {
        try {
            while (true) {
                Quai depart = quais[hasard.nextInt(quais.length)];
                Quai arrivee = quais[hasard.nextInt(quais.length)];
                if (depart != arrivee) {
                    Thread.sleep(hasard.nextInt(20));   // le chariot roule jusqu'au quai de départ
                    if (!deplacer(depart, arrivee)) {
                        reculs++;
                        Thread.sleep(hasard.nextInt(10));
                    }
                }
            }
        } catch (InterruptedException e) {
            System.out.println(getName() + " : interrompu");
        }
    }

    /** Déplace une palette du quai de départ vers le quai d'arrivée. */
    private boolean deplacer(Quai depart, Quai arrivee) throws InterruptedException {
        if (!depart.essayerDeReserver(20)) {
            return false;
        }
        try {
            Thread.sleep(2);
            if (!arrivee.essayerDeReserver(20)) {
                return false;
            }
            try {
                if (depart.getPalettes() > 0) {
                    depart.retirerPalette();
                    try {
                        Thread.sleep(2);
                    } catch (InterruptedException e) {
                        depart.ajouterPalette();   // remettre la palette avant de partir
                        throw e;
                    }
                    arrivee.ajouterPalette();
                    compterDeplacement();
                }
                return true;
            } finally {
                arrivee.liberer();
            }
        } finally {
            depart.liberer();
        }
    }

    private synchronized void compterDeplacement() {
        deplacements++;
    }

    public synchronized int getDeplacements() {
        return deplacements;
    }

    public int getReculs() {
        return reculs;
    }
}
