# No More Gap — Port NeoForge 1.21.1

Ce dépôt contient **uniquement** le portage du mod « No More Gap » vers **NeoForge 1.21.1** (Minecraft 1.21.1, Java 21). Il ne contient pas le code du mod original.

## Projet d'origine

- Dépôt officiel : [xerneas02/no-more-gap](https://github.com/xerneas02/no-more-gap)
- Modrinth : [modrinth.com/mod/no-more-gap](https://modrinth.com/mod/no-more-gap)
- CurseForge : [curseforge.com/minecraft/mc-mods/no-more-gap](https://www.curseforge.com/minecraft/mc-mods/no-more-gap)
- Licence : **GPL-3.0-only** — ce port en respecte les termes et conserve les crédits de l'auteur original (xerneas02).

## Ce que fait le mod

No More Gap permet de placer plusieurs blocs compatibles dans la **même cellule** de monde (un tapis sous une plante, une torche dans une couche de neige, un levier et une lampe redstone au même endroit, etc.) :

- blocs composites jusqu'à 64 parties par cellule, placement au pixel près ;
- interactions, rupture, collisions et contours de sélection **par partie** ;
- waterlogging étendu et **lava logging** (avec réaction eau/lave → obsidienne « loguée ») ;
- signaux redstone transmis entre parties (levier, lampe, ampoule en cuivre) ;
- portes, trappes, barrières, escaliers, plantes et végétation gérés dans le composite ;
- génération de neige au pied de la végétation en biomes froids ;
- synchronisation multijoueur et sauvegarde/chargement des mondes assurés ;
- **compatibilité automatique avec les blocs des autres mods** : détection via le registre
  NeoForge, analyse des états et hitbox (VoxelShape) enregistrées dans
  `config/nomoregap/compat/blocks.json`, rescan automatique quand un mod change,
  adaptateurs spécifiques possibles (`/nmg compat scan|reload|list`) ;
- commandes de debug `/nmg` (alias `/no_more_gap`).

## Contenu du dépôt

```
versions/neoforge-1.21.1/   # projet Gradle autonome du port
  build.gradle              # ModDevGradle 2.0.149, NeoForge 21.1.268, MC 1.21.1, Java 21
  src/main/                 # glue NeoForge + mixins de stabilité + ressources du mod
  src/shared/               # sources communes reprises du projet d'origine (compatibles 1.21)
  src/v121/ src/legacyOld/ src/legacyNbtVeryOld/ src/legacyClient/  # variantes 1.21.1
  README.md                 # rapport détaillé du port
```

## Compiler

Prérequis : JDK 21 (`JAVA_HOME` doit pointer dessus).

```bash
cd versions/neoforge-1.21.1
../../gradlew build        # produit build/libs/no-more-gap-neoforge-1.21.1-<version>.jar
../../gradlew runClient    # client de développement
../../gradlew runServer    # serveur de développement
```

## Installer

Copier le JAR généré dans le dossier `mods/` du client **et** du serveur (le mod est requis des deux côtés). Au premier lancement, `config/no_more_gap.properties` est créé ; les gamerules `no_more_gap:max_composite_parts` (2–64) et `no_more_gap:do_lava_logging_reactions` sont ajustables par monde.

## Vérifications effectuées pendant le port

- `gradlew clean build` puis `gradlew build` : succès (compilation + JAR), exécutés deux fois.
- `gradlew runServer` : serveur dédié 1.21.1 démarré jusqu'à `Done (...)`, mod chargé, tous les mixins appliqués sans erreur.
- Un projet NeoForge 1.21.1 nu (sans le mod) a servi de témoin pour isoler un crash de démarrage.

## Notes et limites

- Sur 1.21.1, le rendu des composites passe par le *block entity renderer* (le rendu en chunk buffers de la version 26.x n'existe pas dans cette version de Minecraft).
- Le support des pistons est exclu, comme dans les builds 1.21 officiels du mod d'origine.
- Voir `versions/neoforge-1.21.1/README.md` pour le détail des corrections (gardes null-safe contre le crash au chargement des blocs vanilla) et des vérifications.

- Il y a aussi des ajouts par rapport au mod originel
