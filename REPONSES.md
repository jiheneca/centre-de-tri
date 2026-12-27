# TP noté : le centre de tri – réponses

Nom et prénom :

Numéro d'étudiant : 253394409EK

> Corrigé d'étude produit avec une IA. Le champ Java de type long ne prend que des chiffres.
> Les mesures utilisent 253394409, sous réserve de confirmation pour le suffixe EK.

## Partie 1 – Compter les colis

### Question 1

| Lancement | Total obtenu | Total attendu |
|-----------|--------------|---------------|
| 1 | 1 520 466 | 2 000 000 |
| 2 | 1 672 186 | 2 000 000 |
| 3 | 1 559 635 | 2 000 000 |

### Question 2

Au départ, le compteur d’Albi vaut 0.

| Temps ↓ | Trieur A | Trieur B | Compteur d’Albi |
|---|---|---|---|
| 1 | lit 0 | | 0 |
| 2 | | lit 0 | 0 |
| 3 | écrit 0 + 1 | | 1 |
| 4 | | écrit 0 + 1 | 1 |

B a lu 0 avant que A écrive 1. Les deux trieurs écrivent donc 1. On a compté un seul colis au lieu de deux.

### Question 4

Chaque ville a son propre objet Compteur. A prend le verrou du compteur d’Albi et B celui de Lyon. Ils peuvent donc compter en même temps.

Si ajouter et get étaient synchronized sur CompteurVilles, les deux trieurs prendraient le verrou du même objet CompteurVilles. B devrait attendre, même pour lire le compteur de Lyon.

## Partie 2 – Le tapis roulant

### Question 7

```text
Étudiant 253394409 : 2 trieurs, 3 camions de 2000 colis, un tapis de 7 places, 5 quais de 5 palettes, 4 chariots, 28000000 colis dans la journée
1. Colis sur le tapis : 7 / 7. État du camion : WAITING
2. Colis sur le tapis : 0. État du camion : TERMINATED. État du trieur : WAITING
3. Après fermer() : état du trieur : TERMINATED, trieur : 8 colis, 8 kg
```

1. Le camion est **En attente** (WAITING). Les 7 places sont prises. Il appelle wait() pour déposer son huitième colis.
2. Le camion est **Terminé** (TERMINATED). Il a déposé son dernier colis et a fini son run(). Le trieur est **En attente** (WAITING). Il a pris les 8 colis et le tapis est encore ouvert.
3. Le trieur est **Terminé** (TERMINATED). fermer() le réveille. Le tapis est fermé et vide, donc prendre() renvoie null et le trieur sort de run().

### Question 8

1. Le tapis est vide et ouvert. A et B appellent wait().
2. Un camion dépose un seul colis et appelle notifyAll().
3. A reprend le verrou en premier et prend le colis.
4. B reprend le verrou. Avec un if, il continue après wait() et appelle removeFirst() sur la liste vide. Il y a une NoSuchElementException.

Avec un while, B voit que le tapis est de nouveau vide et ouvert. Il attend encore.

### Question 9

Sans notifyAll() dans fermer(), les trois essais étaient encore bloqués au bout de 3 secondes. Un trieur peut avoir pris le dernier colis et appelé wait() avant la fermeture. Mettre ferme à true ne le réveille pas. Aucun camion ne viendra déposer un autre colis et le main attend le trieur dans join().

Si le tapis ferme avant que les trieurs se remettent en attente, le programme peut finir. Avec notifyAll() rétabli, les 6 000 colis ont été triés et le programme s’est terminé.

### Question 10

Si le main ferme le tapis trop tôt, les camions qui ont encore des colis appellent deposer() sur un tapis fermé. Ils ont une IllegalStateException et il manque des colis.

Si le main attend les trieurs avant de fermer, les trieurs attendent un colis sur le tapis vide et ouvert. Le main reste dans join() et ne peut plus appeler fermer().

## Partie 3 – Les chariots et les quais

### Question 11

Le compteur reste à 17 déplacements. Les chariots ne terminent pas. Voici le début de l’affichage et l’extrait de jstack 11604 obtenu après avoir repéré Partie3 avec jps.

```text
t = 1 s : 17 palettes déplacées (+17)
t = 2 s : 17 palettes déplacées (+0)
t = 3 s : 17 palettes déplacées (+0)
t = 4 s : 17 palettes déplacées (+0)
```


```text
Found one Java-level deadlock:
=============================
"chariot-0":
  waiting for ownable synchronizer 0x00000007123c9d10, (a java.util.concurrent.locks.ReentrantLock$NonfairSync),
  which is held by "chariot-1"
"chariot-1":
  waiting for ownable synchronizer 0x00000007123c9c20, (a java.util.concurrent.locks.ReentrantLock$NonfairSync),
  which is held by "chariot-2"
"chariot-2":
  waiting for ownable synchronizer 0x00000007123c9d10, (a java.util.concurrent.locks.ReentrantLock$NonfairSync),
  which is held by "chariot-1"
...
Found 1 deadlock.
```

On repère les quais par la fin de l’adresse de leur verrou dans jstack. Le vidage ne donne pas leur numéro.

```text
chariot-1  ── attend ──► quai …9c20
    ▲                        │
 réservé par             réservé par
    │                        ▼
quai …9d10 ◄── attend ── chariot-2
```

C’est un **interblocage**. Chacun garde son quai de départ et attend que l’autre libère le sien. Les chariots 0 et 3 attendent aussi le verrou …9d10.

### Question 15

Le chariot a réservé le départ. Le main l’interrompt pendant le premier sleep(2). L’exception le fait sortir de deplacer avant la fin de la méthode. Sans finally, le quai de départ resterait réservé.

Si l’interruption arrive pendant le trajet, le chariot remet la palette au départ. Les deux blocs finally libèrent ensuite l’arrivée puis le départ.

### Question 16

```text
quai 1 : 3 palettes
quai 2 : 16 palettes
quai 3 : 0 palettes
quai 4 : 3 palettes
quai 5 : 3 palettes
Palettes en tout : 25 (au départ : 25)
chariot-0 : 410 déplacements, 43 reculs
chariot-1 : 391 déplacements, 39 reculs
chariot-2 : 402 déplacements, 43 reculs
chariot-3 : 422 déplacements, 39 reculs
```

Les quatre chariots ont déplacé des palettes. On retrouve bien les 25 palettes du départ.

Un chariot pourrait toujours trouver un quai occupé pendant que les autres avancent. C’est une **famine**. Après un échec, les chariots attendent entre 0 et 9 ms au hasard. Ils ont ainsi moins de chances de refaire leurs essais au même moment. Cela ne garantit pas que chacun réussira.

## Partie 4 – La grille des tarifs

### Question 17

```text
sans verrou         :   828 lectures par seconde,   343 prix faux,  175 changements de grille
```

Pour un colis de 1 kg, le directeur passe de la grille (350, 120) à la grille (420, 95).

| Temps ↓ | Directeur | Trieur |
|---|---|---|
| 1 | écrit 420 dans base, puis dort 3 ms | |
| 2 | dort | lit 420, puis dort 1 ms |
| 3 | dort encore | lit 120 dans parKilo |
| 4 | écrit 95 dans parKilo | |

Le trieur calcule 420 + 120 = 540 centimes. Il a pris la nouvelle base et l’ancien prix par kilo. Pour 1 kg, les quatre grilles donnent 470, 515, 430 et 580 centimes. Aucune ne donne 540.

### Question 19

```text
sans verrou         :  1105 lectures par seconde,   493 prix faux,  204 changements de grille
synchronized        :   491 lectures par seconde,     0 prix faux,   78 changements de grille
lecture / écriture  :   909 lectures par seconde,     0 prix faux,  142 changements de grille
```

Avec synchronized, un seul trieur lit à la fois. Même pendant sleep(1), il garde le verrou. Avec le verrou de lecture, les deux trieurs lisent en même temps. On passe de 491 à 909 lectures par seconde.

Le directeur doit écrire seul dans les deux cas. Avec synchronized, un trieur peut reprendre le verrou avant lui. Avec le verrou de lecture / écriture, les lectures en cours peuvent finir ensemble et le directeur peut alors écrire. Ici, il a fait 142 changements au lieu de 78. Ces nombres dépendent de l’ordre de passage des threads. Les deux grilles protégées donnent 0 prix faux.

## Partie 5 – Le bilan de la journée

### Question 21

```text
Étudiant 253394409 : 2 trieurs, 3 camions de 2000 colis, un tapis de 7 places, 5 quais de 5 palettes, 4 chariots, 28000000 colis dans la journée
Cœurs disponibles : 16

28000000 colis : 160337132 kg, 4691406 colis lourds, le plus lourd fait 30099 g
Sans executor :    54.194 ms
 1 thread     :    53.500 ms (1.01 fois plus rapide)
 2 threads    :    28.337 ms (1.91 fois plus rapide)
 4 threads    :    15.581 ms (3.48 fois plus rapide)
 8 threads    :    11.195 ms (4.84 fois plus rapide)
16 threads    :     8.505 ms (6.37 fois plus rapide)

1000 colis : 5444 kg, 151 colis lourds, le plus lourd fait 30083 g
Sans executor :     0.001 ms
 1 thread     :     0.200 ms (0.00 fois plus rapide)
 2 threads    :     0.243 ms (0.00 fois plus rapide)
 4 threads    :     0.390 ms (0.00 fois plus rapide)
 8 threads    :     0.649 ms (0.00 fois plus rapide)
16 threads    :     1.239 ms (0.00 fois plus rapide)
```

L’ordinateur a 8 cœurs physiques et 16 processeurs logiques. Java affiche donc 16.

Pour 28 millions de colis, les threads calculent chacun le bilan d’une tranche. Ils travaillent en même temps. On passe de 53,500 ms avec un thread à 15,581 ms avec quatre. De 8 à 16 threads, on gagne encore 2,690 ms. On n’a donc pas atteint un plateau complet dans cet essai.

Quand les cœurs sont occupés, ajouter des threads ne donne pas de cœur en plus. Les threads se partagent aussi l’accès à la mémoire. Le gain finit par disparaître.

### Question 22

Pour 1 000 colis, le calcul seul dure 0,001 ms. Créer les threads, distribuer les tranches et réunir les résultats prend plus de temps que le calcul. Avec quatre threads, il faut ici 0,390 ms.

### Question 23

Le main donne la première tranche à l’équipe puis attend son résultat dans get(). Il donne la deuxième seulement quand la première est finie. Trois threads restent donc inutilisés. Il faut d’abord soumettre toutes les tranches, puis attendre les résultats dans une autre boucle.

### Question 24

Le tableau est rempli avant le calcul et personne ne le modifie. Chaque tâche lit sa tranche et a ses propres variables total, lourds et max. Seul le main réunit les résultats. Il n’y a donc aucune écriture partagée à protéger.
