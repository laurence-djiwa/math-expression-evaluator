# Projet final — Sujet A : Évaluateur d'expressions

Projet final du cours *Functional Programming With Scala* (séances 7 et 8, soit
2 × 3 h 30). À réaliser **en binôme**. Vous choisissez ce sujet ou le sujet B
(pipeline de données) ; le barème est commun.

## But

Construire un mini-langage arithmétique : représenter une expression comme un
**arbre**, puis l'**évaluer**. Le projet reprend ce que vous avez appris : `enum`,
`case class`, pattern matching, récursion, erreurs sans
exception (`Either`), composition (`for`-comprehension, `sequence`) et séparation
d'un **cœur pur** et d'une **coquille impure**.

Ce n'est pas la quantité de fonctionnalités qui est notée, mais la **manière**
fonctionnelle de les écrire (voir le barème).

## Rien à créer

Le dossier est un projet complet : `build.sbt`, `project/`, tests, `Main`, tout est
fourni. Ouvrez-le dans IntelliJ (import sbt) ou VS Code (Metals), comme pour les TP.
**Ne créez pas de nouveau projet.**

**Désactivez l'assistance IA de votre IDE avant de commencer** (Full Line Code
Completion, AI Assistant, GitHub Copilot).

## Structure

```
projet-a-evaluateur/
├── README.md
├── BINOME.md                     ← à remplir (noms, paliers faits, choix)
├── build.sbt                     ← ne pas modifier
├── src/main/scala/
│   ├── Core.scala                ← votre cœur pur (ajoutez des fichiers si besoin)
│   └── Main.scala                ← la coquille impure (seul endroit avec println)
└── src/test/scala/
    ├── CoreTest.scala            ← VOS tests
    └── style/StyleTest.scala     ← vérifie les consignes de style (ne pas modifier)
```

## Une expression est un arbre

Une expression comme `3 + 4 * 2` n'est pas qu'un texte : c'est une structure
**imbriquée**. Chaque opération contient ses deux sous-expressions, qui peuvent
elles-mêmes être des opérations. On la dessine comme un arbre :

```
        +
       / \
      3   *
         / \
        4   2
```

- Les **feuilles** (en bas) sont les nombres.
- Les **nœuds** sont les opérations, avec un fils gauche et un fils droit.
- On lit l'arbre **de bas en haut** : `4 * 2` donne 8, puis `3 + 8` donne 11.

Deux conséquences. La **priorité** de `*` sur `+` est dans la forme de l'arbre
(le `*` est plus bas, donc calculé en premier) : pas besoin de parenthèses. Et
**évaluer** une expression, c'est parcourir l'arbre récursivement : un nombre vaut
lui-même ; une opération évalue ses deux fils, puis combine les résultats.

Avant d'écrire le moindre type, dessinez sur papier deux ou trois expressions
(par exemple `10 / 2`, `2 + 3 * (1 / 0)`). Vos types viennent de vos dessins :
quelles sortes de nœuds avez-vous dessinées, et que contient chacune ?

## Consignes de style

- **Pas de `var`, `return`, `while`, `null`, `throw`, `.get`**, pas de collection
  mutable. Pas de `for ... do` ni de `foreach` dans le cœur (la `for`-comprehension
  `for ... yield` est bien sûr autorisée).
- **Le cœur est pur** : tout ce qui n'est pas `Main.scala` n'affiche rien et ne lit
  rien. Le cœur fabrique les textes (`String`), `Main` les affiche.
- Une erreur est une **valeur** (`Either`), jamais une exception.
- `sbt test` lance vos tests **et** `StyleTest`, qui vérifie ces règles. Gardez-le
  au vert dès le début.
- Le modèle (noms, types) est **libre** : c'est une partie de la note.

## Déroulé

### Séance 7 : le socle

**Palier 1 : cœur obligatoire** (à terminer en séance 7)

1. **Modèle.** Une expression est soit un nombre, soit une opération entre deux
   sous-expressions (addition, soustraction, multiplication, division). Dessinez
   d'abord vos expressions en arbre (voir plus haut), puis choisissez vos types.
2. **Évaluation.** Une fonction qui évalue une expression et renvoie son résultat
   ou une **erreur** (division par zéro). L'erreur se propage à travers toute
   l'expression, y compris quand elle est cachée au fond d'un sous-arbre.
3. **Tests.** Au moins six tests : cas normaux, division par zéro, erreur cachée
   à gauche et à droite, résultat non entier.
4. **Coquille.** Dans `Main.scala`, construisez trois expressions à la main et
   affichez leur résultat. Le texte affiché (« Résultat : 11.0 », « Erreur : ... »)
   est fabriqué par une fonction **pure** du cœur ; `Main` ne fait que `println`.

Exemples : `3 + 4 × 2` donne `11` ; `10 / 2` donne `5` ; `1 / 0` donne une erreur ;
`2 + 3 × (1 / 0)` donne aussi une erreur.

**Jalon de fin de séance 7 :** `sbt test` vert (vos tests + `StyleTest`) et
`sbt run` affiche vos trois expressions.

### Séance 8 : extensions et finalisation

**Palier 2 : obligatoire** (première moitié de la séance 8)

5. **Variables.** Une expression peut contenir une variable. L'évaluation reçoit un
   environnement (une `Map` nom → valeur) et renvoie une erreur si la variable est
   inconnue. Votre erreur devient alors un type à plusieurs cas.
6. **Négation.** Un opérateur « moins » unaire.
7. **Affichage.** `show` reconstruit un texte lisible, par exemple `(3 + (4 * 2))`.
8. **Plusieurs expressions.** `evalAll` évalue une liste d'expressions, « tout ou
   rien » : si l'une échoue, on renvoie la première erreur. C'est le schéma
   `sequence` du TP 6 (récursion sur `Nil` / `premier :: reste` et un `for`).
9. **Tests** de tout ce qui précède.

**Palier 3 : extensions** (si le palier 2 est terminé)

10. **Simplification.** `simplify` réécrit `x + 0`, `0 + x`, `x * 1`, `1 * x`,
    `--x`... en `x`. Ajoutez un test qui vérifie que la valeur ne change pas.
    Attention à la règle `x * 0 = 0` : testez-la avec `x = 1 / 0`.
11. **Bonus difficile : analyseur.** `parse("3 + 4 * 2")` transforme un texte en
    expression, ou renvoie une erreur. Indices : retirez les espaces, travaillez sur
    une `List[Char]`, écrivez une fonction par niveau de priorité (somme, produit,
    facteur) qui renvoie l'expression lue **et** les caractères restants.

**Fin de séance 8 (25 dernières minutes) : rendu**, voir plus bas.

## Liens avec les TP

| Dans le projet | Voir |
|---|---|
| `enum`, `match` sur l'arbre | TP 4 |
| `Either`, erreurs comme valeurs | TP 5 |
| `for`-comprehension, `sequence` (`evalAll`) | TP 6 |
| `eval` pur / `Main` impur | TP 6 (défi 1) |

## Rendu (fin de séance 8)

1. Complétez `BINOME.md`.
2. Lancez `sbt clean test` : tout doit être vert.
3. Supprimez les dossiers `target/` et `project/target/`.
4. Zippez le **dossier du projet** sous le nom `NOM1-NOM2-projet-A.zip`.
5. Déposez-le comme indiqué en séance.

## Barème (centré sur le style fonctionnel)

Le fonctionnement du cœur est un **prérequis** (le code compile, vos tests passent),
pas une source de points en soi. La note porte sur :

| Critère | Poids |
|---|---|
| Modélisation avec `case class` / `enum` (types adaptés, états invalides impossibles) | 20 % |
| Décomposition des cas (pattern matching exhaustif et lisible) | 15 % |
| Gestion d'erreurs sans exception ni `null` (`Either`, propagation) | 20 % |
| Immuabilité et pureté (cœur pur, effets de bord isolés dans `Main`) | 20 % |
| Composition et lisibilité (`for`-comprehension, `sequence`, aucune boucle impérative) | 15 % |
| Tests écrits par vos soins (cas normaux et cas limites) | 10 % |

**Malus** pour tout `var`, `return`, exception levée volontairement, `null`,
`while` ou `for ... do` : ce sont les réflexes impératifs que le cours visait à
désapprendre. `StyleTest` les détecte. La note est commune au binôme.
