# TP noté : le centre de tri – réponses

Nom et prénom : Cachia Jihene 
 

Numéro d'étudiant : 253394409EK

## Partie 1 – Compter les colis

### Question 1

| Lancement | Total obtenu | Total attendu |
|-----------|--------------|---------------|
| 1 | 1 520 466 | 2 000 000 |
| 2 | 1 672 186 | 2 000 000 |
| 3 | 1 559 635 | 2 000 000 |

### Question 2

Les deux trieurs prennent chacun un colis pour Albi. Au départ, le compteur vaut 0.

![A et B lisent tous les deux 0 avant que chacun écrive 1.](reponses/albi.svg)

Quand B écrit 1, le compteur vaut déjà 1. On a donc deux colis pour Albi, mais un seul dans le compteur.

### Question 4

Le trieur qui compte pour Albi prend le verrou du compteur d’Albi. Celui qui compte pour Lyon prend un autre verrou. Aucun des deux n’a à attendre l’autre.

Si on met `synchronized` sur ajouter et get de `CompteurVilles`, les deux trieurs prennent le verrou du même objet. Il faut alors attendre même pour lire le nombre de colis de Lyon pendant qu’on ajoute un colis pour Albi.

## Partie 2 – Le tapis roulant

### Question 7

```text
Étudiant 253394409 : 2 trieurs, 3 camions de 2000 colis, un tapis de 7 places, 5 quais de 5 palettes, 4 chariots, 28000000 colis dans la journée
1. Colis sur le tapis : 7 / 7. État du camion : WAITING
2. Colis sur le tapis : 0. État du camion : TERMINATED. État du trieur : WAITING
3. Après fermer() : état du trieur : TERMINATED, trieur : 8 colis, 8 kg
```

1. **Camion en attente (WAITING).** Il reste un colis dans le camion et les 7 places sont prises. Le camion appelle `wait()`.
2. **Camion terminé (TERMINATED), trieur en attente (WAITING).** Dès que le trieur libère une place, le camion peut déposer son dernier colis et finir son run(). Le trieur, lui, a pris les 8 colis. Comme le tapis est encore ouvert, il en attend un autre.
3. **Trieur terminé (TERMINATED).** L’appel à `fermer()` le réveille. Le tapis est vide et fermé, donc `prendre()` renvoie null et le trieur s’arrête.

### Question 8

Le camion dépose un seul colis, mais `notifyAll()` réveille les deux trieurs qui attendaient sur le tapis vide.

A reprend le verrou le premier et prend le colis. Quand B reprend le verrou, le tapis est déjà vide. Avec un `if`, B continue juste après `wait()` et essaie d’enlever le premier colis. Comme il n’y en a plus, `removeFirst()` lance une `NoSuchElementException`.

Avec un `while`, B vérifie à nouveau si le tapis est vide et ouvert. Ici, il se remet à attendre.

### Question 9

Sans `notifyAll()`, aucun des trois essais ne s’est terminé en 3 secondes.

Il suffit qu’un trieur se remette en attente juste après le dernier colis. Le main ferme le tapis, puis attend la fin du trieur dans `join()`. Or le trieur est encore dans `wait()` et il n’y a plus de camion pour le réveiller.

Si le main ferme le tapis avant que les trieurs se remettent en attente, le programme peut finir. Avec `notifyAll()` rétabli, les 6 000 colis ont été triés et le programme s’est terminé.

### Question 10

Si on ferme le tapis dès le démarrage des camions, un camion peut encore avoir des colis à déposer. Au prochain appel à `deposer()`, il reçoit une `IllegalStateException`. Ces colis ne seront pas triés.

Si on fait d’abord les `join()` des trieurs, le main attend la fin des trieurs et les trieurs attendent la fermeture du tapis. Le main reste dans `join()` et ne peut plus appeler `fermer()`.

## Partie 3 – Les chariots et les quais

### Question 11

Dès la première seconde, les chariots ont déplacé 17 palettes. Ensuite, le compteur reste à 17.

```text
t = 1 s : 17 palettes déplacées (+17)
t = 2 s : 17 palettes déplacées (+0)
t = 3 s : 17 palettes déplacées (+0)
t = 4 s : 17 palettes déplacées (+0)
```

La commande `jps` donne 11604 pour Partie3. On retrouve les chariots dans la sortie de `jstack` 11604.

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

Le chariot 1 attend le quai du chariot 2 et le chariot 2 attend celui du chariot 1. C’est un **interblocage**.

![Le chariot 1 a réservé le quai …9d10 et attend le quai …9c20. Le chariot 2 fait l’inverse.](reponses/quais.svg)

Les quatre derniers caractères identifient les verrous dans `jstack`. Les chariots 0 et 3 attendent aussi le quai …9d10. Ils ne font pas partie du cycle.

### Question 15

Par exemple, le chariot vient de réserver le quai de départ et le main l’interrompt pendant le premier `sleep(2)`. Le sleep lance une `InterruptedException`. Si on avait mis `liberer()` à la fin de la méthode, le chariot serait parti sans rendre le quai. Le bloc `finally` s’exécute même dans ce cas.

Si le chariot a déjà pris la palette, il la remet sur le quai de départ avant de libérer les deux quais.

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

Ici, même le chariot 1, qui a fait le moins de déplacements, en a fait 391. Il pourrait pourtant arriver qu’un autre chariot prenne toujours le quai avant lui. Les autres avanceraient et lui ne déplacerait aucune palette. C’est une **famine**.

Après un recul, chaque chariot attend entre 0 et 9 ms au hasard. Ainsi, deux chariots qui se sont gênés risquent moins de recommencer au même instant.

## Partie 4 – La grille des tarifs

### Question 17

```text
sans verrou         :   828 lectures par seconde,   343 prix faux,  175 changements de grille
```

Prenons un colis de 1 kg. Avec la première grille, il coûte 350 + 120 = 470 centimes. Avec la suivante, il coûte 420 + 95 = 515 centimes.

![Pendant les 3 ms d’écriture, le trieur lit la nouvelle base de 420 et l’ancien tarif de 120.](reponses/tarifs.svg)

Le trieur a le temps de lire les deux valeurs pendant les 3 ms où le directeur dort. Il trouve 420 + 120 = 540 centimes. Aucune des quatre grilles ne donne ce prix pour 1 kg.

### Question 19

```text
sans verrou         :  1131 lectures par seconde,   464 prix faux,  199 changements de grille
synchronized        :   474 lectures par seconde,     0 prix faux,   93 changements de grille
lecture / écriture  :   880 lectures par seconde,     0 prix faux,  140 changements de grille
```

Les deux grilles protégées donnent 0 prix faux. Avec `synchronized`, même pendant son `sleep(1)`, le trieur garde le verrou. L’autre trieur attend son tour. Avec le verrou de lecture, les deux peuvent lire ensemble. On passe ainsi de 474 à 880 lectures par seconde.

Le directeur a changé la grille 140 fois avec le verrou de lecture / écriture, contre 93 avec `synchronized`. Dans les deux cas, il doit écrire seul. Avec `synchronized`, les trieurs peuvent se passer le verrou plusieurs fois avant que le directeur l’obtienne. Le nombre de changements dépend donc aussi de l’ordre de passage des threads.

## Partie 5 – Le bilan de la journée

### Question 21

```text
Étudiant 253394409 : 2 trieurs, 3 camions de 2000 colis, un tapis de 7 places, 5 quais de 5 palettes, 4 chariots, 28000000 colis dans la journée
Cœurs disponibles : 16

28000000 colis : 160337132 kg, 4691406 colis lourds, le plus lourd fait 30099 g
Sans executor :    58.132 ms
 1 thread     :    58.123 ms (1.00 fois plus rapide)
 2 threads    :    30.957 ms (1.88 fois plus rapide)
 4 threads    :    20.490 ms (2.84 fois plus rapide)
 8 threads    :    12.067 ms (4.82 fois plus rapide)
16 threads    :     9.073 ms (6.41 fois plus rapide)

1000 colis : 5444 kg, 151 colis lourds, le plus lourd fait 30083 g
Sans executor :     0.001 ms
 1 thread     :     0.252 ms (0.00 fois plus rapide)
 2 threads    :     0.303 ms (0.00 fois plus rapide)
 4 threads    :     0.463 ms (0.00 fois plus rapide)
 8 threads    :     0.820 ms (0.00 fois plus rapide)
16 threads    :     1.447 ms (0.00 fois plus rapide)
```

L’ordinateur a 8 cœurs physiques et 16 processeurs logiques. C’est ce dernier nombre qu’affiche Java.

Pour les 28 millions de colis, deux threads mettent environ 31 ms au lieu de 58 ms. Chacun peut faire sa part du calcul en même temps que l’autre.

Ici, on gagne encore 3 ms en passant de 8 à 16 threads. Le gain diminue. Une fois tous les cœurs occupés, les threads supplémentaires doivent partager le temps du processeur avec les autres.

### Question 22

Pour 1 000 colis, le calcul seul prend 0,001 ms. Avec quatre threads, il faut 0,463 ms. On passe plus de temps à créer les threads, à leur donner les tranches et à récupérer les résultats qu’à faire le calcul.

### Question 23

Quand le main appelle le premier `get()`, il n’a encore donné qu’une tranche à l’équipe. Un thread travaille et les trois autres n’ont rien à faire. La deuxième tranche n’arrive que lorsque la première est finie, et ainsi de suite.

### Question 24

Le tableau poids est déjà rempli et personne ne le modifie. Ce que chaque tâche modifie, ce sont ses propres variables total, lourds et max. Il n’y a donc rien à verrouiller.
