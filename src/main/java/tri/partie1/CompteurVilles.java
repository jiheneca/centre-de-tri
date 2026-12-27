package tri.partie1;

import java.util.HashMap;
import java.util.Map;

/** Compte les colis triés pour chaque ville. Plusieurs trieurs utilisent le même compteur. */
public class CompteurVilles {
    private final Map<String, Compteur> compte = new HashMap<>();

    private static class Compteur {
        private int nombre = 0;

        public synchronized void ajouter() {
            nombre++;
        }

        public synchronized int get() {
            return nombre;
        }
    }

    public CompteurVilles(String[] villes) {
        for (String ville : villes) {
            compte.put(ville, new Compteur());
        }
    }

    /** Compte un colis de plus pour cette ville. */
    public void ajouter(String ville) {
        compte.get(ville).ajouter();
    }

    /** Le nombre de colis comptés pour cette ville. */
    public int get(String ville) {
        return compte.get(ville).get();
    }

    /** Le nombre de colis comptés pour toutes les villes. */
    public int total() {
        int total = 0;
        for (Compteur c : compte.values()) {
            total += c.get();
        }
        return total;
    }
}
