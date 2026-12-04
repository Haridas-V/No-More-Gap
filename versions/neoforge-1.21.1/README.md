# No More Gap — NeoForge 1.21.1 port

Portage du mod [No More Gap](https://github.com/xerneas02/no-more-gap) (GPL-3.0-only) vers :

- Minecraft **1.21.1**
- **NeoForge 21.1.268**
- **Java 21**

## Construction

```bash
cd versions/neoforge-1.21.1
../../gradlew build        # produit build/libs/no-more-gap-neoforge-1.21.1-0.1.2+neoforge-1.21.1.jar
../../gradlew runClient    # client de développement
../../gradlew runServer    # serveur de développement
```

Prérequis : JDK 21 (`JAVA_HOME`).

## Installation

Déposer le JAR dans le dossier `mods/` du client et du serveur. Le mod doit être présent des deux côtés.
Configuration : `config/no_more_gap.properties` (générée au premier lancement). Gamerules :
`/gamerule no_more_gap:max_composite_parts 64` et `/gamerule no_more_gap:do_lava_logging_reactions true`.

## Architecture du port

Le projet est autonome : toutes les sources nécessaires sont embarquées dans ce dossier.

- `src/shared` : sources communes reprises du projet d'origine (compatibles 1.21), filtrées à la compilation ;
- `src/v121`, `src/legacyOld`, `src/legacyNbtVeryOld`, `src/legacyClient` : variantes 1.21/1.21.1 du projet d'origine ;
- `src/main` : glue NeoForge (`@Mod`, `RegisterEvent`, événements d'interaction, payloads réseau, client) et gardes de stabilité décrites ci-dessous.

## Fonctionnalités conservées

Blocs composites (jusqu'à 64 parties), placement multiple par cellule, interactions/rupture/collisions
indépendantes, waterlogging et lava logging (réaction obsidienne), redstone (leviers, lampes, cuivre),
portes/trapdoors, plantes, neige de génération en biomes froids, rendu par block-entity renderer
(le rendu par chunk-buffer de la branche 26.x n'existe pas en 1.21.1), synchronisation via paquets
vanilla de block entity (+ payloads enregistrés), sauvegarde NBT, commandes `/nmg`.

Note : le support des pistons (paquet `MovingPistonPayload`) est exclu, comme dans les builds 1.21
officiels du dépôt amont (le code piston de 26.x n'a pas d'équivalent portable tel quel en 1.21.1).

## Corrections de stabilité spécifiques à 1.21.1

L'injection de la propriété `lava_logged` dans les définitions d'état vanilla (mixin
`WaterloggedStateDefinitionMixin`) crée des états absents des tables de formes vanilla
(ex. `WallBlock.shapeByIndex`), ce qui provoquait un NPE au `clinit` de `Blocks` en 1.21.1.
Trois mixins de garde null-safe ont été ajoutés :

- `LavaLoggedNullShapeGuardMixin` : repli sur la forme de l'état avec `lava_logged` inversé ;
- `LavaLoggedCacheGuardMixin` : idem pour les appels directs dans `BlockStateBase.Cache` ;
- `LavaLoggedFullBlockGuardMixin` : `isShapeFullBlock`/`isFaceFull` null-safe.

## Vérifications effectuées

- `gradlew clean build` et `gradlew build` : succès (compilation + JAR), exécutés deux fois.
- `gradlew runServer` : démarrage d'un serveur dédié 1.21.1 avec le mod chargé, génération du monde
  et `Done (...)` atteints sans erreur ni crash (les mixins s'appliquent tous correctement).
- Le JAR contient `META-INF/neoforge.mods.toml` (avec `[[mixins]]`), `no_more_gap.mixins.json`
  (manifeste `MixinConfigs` également présent) et le biome modifier `snowy_vegetation.json`.

## Problèmes connus / limites

- Les tests unitaires JUnit du dépôt amont compilent mais ne sont pas exécutés ici : le lanceur
  JUnit FML de ModDevGradle ne découvre pas les tests dans l'environnement sandboxé (mémoire
  limitée à ~4 Go, qui a aussi imposé de réduire le heap de décompilation de Vineflower).
- Rendu composite assuré par le block-entity renderer (voie BER) en 1.21.1, moins performant que
  le rendu en chunk buffers de la branche 26.x ; la mise en cache géométrique (`CompositeGeometryCache`)
  reste en place.
- Tests de compatibilité avec Create 6.0.10 / Aeronautics non exécutables dans le bac à sable
  (pas de dépôt de mods externe).
