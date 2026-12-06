# Spec : Capsule (`death_capsule`)

Mod maison du modpack nomade. Minecraft Java 26.3, Fabric, Java 25. Ce document se suffit à lui-même : avec le glossaire, il permet d'implémenter le mod.

## Vocabulaire

- **Capsule** : réserve personnelle à faible capacité dont le contenu survit à la mort. À éviter : réserve, coffre de mort, inventaire lié.
- **Capacité** : nombre d'emplacements de Capsule ouverts au dépôt, fixé par la difficulté courante.
- **Emplacement verrouillé** : emplacement au-delà de la capacité qui contient encore des objets (après une baisse de capacité). On peut seulement en retirer.
- **Conteneur** : objet pouvant contenir d'autres objets (boîte de Shulker, sac, conteneurs de mods), qu'il soit vide ou non.

L'identifiant `capsule` est évité : il est déjà pris par un mod existant.

## 1. But et périmètre

Donner à chaque joueur une petite réserve qui traverse la mort. Le joueur choisit ce qu'il protège : quelques emplacements, moins nombreux quand la difficulté monte. Tout le reste de l'inventaire suit les règles vanilla de la mort. La Capsule rend la mort moins coûteuse sans la rendre gratuite, et pousse à emporter peu.

Le mod contient :
- le stockage de la Capsule, propre à chaque joueur et conservé à la mort ;
- la capacité selon la difficulté et le verrouillage des emplacements en trop ;
- le refus des conteneurs (tag `death_capsule:forbidden` + détection du contenu) ;
- le panneau dans l'écran d'inventaire et la commande `/capsule`.

Le mod est **autonome**. Il ne dépend d'aucun autre mod maison du modpack (Cœurs max partagés, Mémoire de réapparition, Carte du fort) ni d'aucun mod tiers en dehors de Fabric API. Il se publie seul. Il ne connaît aucun objet d'un autre mod : les objets d'autres mods (Jalons, Carte du fort, Cristaux de vie…) sont des objets ordinaires pour lui. Les conteneurs moddés entrent dans son tag par la Couche d'intégration, pas par une dépendance. Il suit les règles vanilla des modes de jeu : un joueur passé en spectateur par un autre mod est traité comme n'importe quel spectateur.

## 2. Règles de jeu

### Capacité

| Difficulté (courante) | Capacité | Gamerule |
|---|---|---|
| Paisible | 9 | `slots_peaceful` = 9 |
| Facile | 9 | `slots_easy` = 9 |
| Normal | 5 | `slots_normal` = 5 |
| Difficile | 3 | `slots_hard` = 3 |
| Hardcore | mod inactif | |

- Emplacements libres : n'importe quel objet autorisé, en piles vanilla (la taille de pile est celle de l'objet). Aucune évolution de capacité en cours de partie (pas d'amélioration, pas de progression).
- La Capsule compte au plus 27 emplacements (borne haute des gamerules). La capacité est relue à chaque interaction, à partir de la difficulté courante et de la gamerule correspondante.

### Contenu autorisé

- Interdit : tout **conteneur**, même vide. Un objet est un conteneur s'il est dans le tag `death_capsule:forbidden` ou s'il porte un contenu (composants `minecraft:container`, `minecraft:bundle_contents` ou équivalent détecté par le mod).
- Tout le reste est permis, y compris les objets des autres mods du modpack : Jalons, Carte du fort et Cristaux de vie tombent à la mort dans l'inventaire comme tout objet ordinaire, et survivent dans la Capsule.

### Mort

- Le contenu de la Capsule survit **intact** à toute mort : lave, feu, vide, `/kill`, PvP, explosion, dans toutes les dimensions, sans coût ni usure.
- `keepInventory` n'y change rien (la Capsule est hors de l'inventaire). La malédiction de disparition ne détruit pas un objet rangé en Capsule.
- Un totem d'immortalité rangé en Capsule ne se déclenche pas (il n'est pas tenu en main).
- Armure équipée, inventaire et XP : règles vanilla. La Capsule ne stocke pas d'XP.
- Personne d'autre que son propriétaire ne voit ni ne touche sa Capsule. Aucun bloc, aucune entité, aucune trémie n'y accède.

### Accès

- Dès le début de partie, sans objet à fabriquer, sans délai, sans blocage en combat. Ouvrir la Capsule ne met pas le jeu en pause (l'écran d'inventaire suit la règle vanilla de pause en solo).
- **Panneau** : à droite de l'écran d'inventaire de survie, repliable par un bouton. Il dessine les emplacements ouverts et les emplacements verrouillés encore occupés.
- **Déplacements** :
  - glisser-déposer entre l'inventaire et la Capsule, dans les deux sens ;
  - Maj+clic depuis la Capsule : l'objet va dans l'inventaire (vanilla : barre d'abord, puis inventaire) ;
  - Maj+clic depuis l'inventaire : le comportement vanilla passe d'abord (armure vers l'équipement, barre ↔ inventaire). L'objet va dans la Capsule seulement si le déplacement vanilla ne déplace rien (destination pleine) ;
  - touches numériques, Q (jeter) et double-clic (regrouper) : vanilla, dans le respect des règles de dépôt (un échange qui déposerait dans un emplacement verrouillé ou déposerait un conteneur est refusé).
- Le panneau est **absent** des autres écrans (coffre, établi, four…). Aucune touche dédiée.
- `/capsule` ouvre un menu séparé (grille de la Capsule au-dessus de l'inventaire du joueur, comme un coffre), avec les mêmes règles. C'est l'accès en créatif (l'écran d'inventaire créatif n'a pas de panneau) et un repli si le panneau entre en conflit avec un autre mod.

### Baisse de capacité

- Quand la capacité baisse (difficulté durcie ou gamerule baissée), les emplacements au-delà de la nouvelle capacité deviennent **verrouillés** : on peut en retirer, pas y déposer. Les emplacements sont numérotés ; les derniers sont verrouillés les premiers.
- Leur contenu survit toujours à la mort et n'est **jamais jeté**. Le joueur peut le déplacer vers un emplacement ouvert libre.
- Quand la capacité remonte, les emplacements se rouvrent avec leur contenu.
- L'abus (baisser la difficulté pour remplir, la remonter ensuite) est toléré.

### Modes de jeu

| Mode | Panneau | `/capsule` | Contenu |
|---|---|---|---|
| Survie, aventure | oui | oui | conservé |
| Créatif | non (écran créatif) | oui | conservé |
| Spectateur (y compris partie terminée par un autre mod) | non | refusée avec un message | conservé, retrouvé au retour en survie |
| Hardcore (drapeau du monde) | masqué | refusée avec un message | mod inactif |

En hardcore, le mod lit lui-même le drapeau du monde et ne fait rien : pas de panneau, pas de stockage, la mort vanilla du hardcore s'applique.

## 3. Objets, recettes, tags

Aucun objet, aucune recette.

### Tag `death_capsule:forbidden` (objets)

Fichier `data/death_capsule/tags/item/forbidden.json`, modifiable par datapack.

- Contenu par défaut : `#minecraft:shulker_boxes`, `#minecraft:bundles`.
- La Couche d'intégration y ajoute les conteneurs des mods tiers du modpack, sous condition de chargement.
- Le tag couvre les conteneurs vides ; la détection de contenu (section 2) couvre les conteneurs pleins que le tag ne connaît pas.

## 4. Réglages

Aucun fichier de config, ni côté serveur ni côté client. Les valeurs d'équilibrage sont des gamerules namespacées, propres au monde, réglables en jeu par un op et visibles à la création du monde. Les défauts du mod sont ceux du modpack. Une valeur hors bornes est ramenée à la borne la plus proche. Aucune gamerule n'active ou ne désactive le mod : pour cela, on retire le mod.

| Gamerule | Défaut | Bornes | Sens |
|---|---|---|---|
| `death_capsule:slots_peaceful` | 9 | 0 à 27 | capacité en paisible (0 = Capsule fermée, contenu verrouillé) |
| `death_capsule:slots_easy` | 9 | 0 à 27 | capacité en facile |
| `death_capsule:slots_normal` | 5 | 0 à 27 | capacité en normal |
| `death_capsule:slots_hard` | 3 | 0 à 27 | capacité en difficile |

Changement en cours de partie : effet immédiat, sans rattrapage. Une baisse suit la règle de baisse de capacité (emplacements en trop verrouillés) ; une hausse les rouvre.

Datapack : le tag `death_capsule:forbidden` (section 3).

### Commandes

| Commande | Permission | Effet |
|---|---|---|
| `/capsule` | tous | ouvre le menu de la Capsule du joueur qui l'appelle. Refusée en spectateur et en hardcore. Sans effet depuis la console. |

## 5. Retour au joueur

Le mod est **requis côté client et côté serveur**. Un client sans le mod est refusé à la connexion avec un message clair. Aucun son ajouté.

### Panneau

- En-tête « Capsule » et compte « occupés / capacité » (ex. « 3/5 »).
- Grille de 3 colonnes, autant de lignes que nécessaire (3 lignes pour 9 emplacements, 9 lignes pour 27).
- Emplacement ouvert : emplacement vanilla ordinaire.
- Emplacement verrouillé occupé : grisé avec un cadenas, infobulle « Verrouillé : retrait seulement ». Emplacements verrouillés vides : non dessinés.
- Bouton de repli à côté de l'en-tête, infobulle « Masquer la Capsule » / « Afficher la Capsule ». L'état replié/déplié est mémorisé par joueur côté client (fichier d'état du mod dans le dossier du jeu, non exposé comme réglage).
- Panneau déplié, les icônes d'effets de potion se décalent à droite du panneau. Le livre de recettes (à gauche) n'est pas touché.
- Capacité à 0 sans contenu : le panneau ne montre que l'en-tête « Capsule 0/0 ».

### Messages

| Événement | Canal | Destinataire | Texte (fr_fr) |
|---|---|---|---|
| Conteneur refusé | barre d'action | le joueur (l'objet reste sur le curseur) | « Les conteneurs ne vont pas dans la Capsule » |
| `/capsule` en hardcore | retour de commande | l'appelant | « La Capsule est inactive en hardcore » |
| `/capsule` en spectateur | retour de commande | l'appelant | « La Capsule est inaccessible en spectateur » |

Un dépôt refusé dans un emplacement verrouillé ne produit pas de message : l'infobulle du cadenas suffit.

Localisation : le mod livre `en_us` (source et repli) et `fr_fr`. Tous les textes ci-dessus, infobulles et retours de commande compris, passent par des clés de traduction (préfixe `death_capsule.`). Le texte anglais est la traduction directe du français.

## 6. Approche technique

Fabric API + quelques mixins. Points d'accroche connus sur 26.3 :

- **Stockage** : un `AttachmentType` sur le joueur, `persistent(Codec)` + `copyOnDeath()` (conserve l'attachment quand le joueur meurt et réapparaît). La valeur est immuable : une liste de 27 `ItemStack` copiés (ou un record), remplacée par `setAttached` / `modifyAttached` à chaque changement d'emplacement. Pas de `SimpleContainer` muté en place, sinon persistance et synchro ne sont pas fiables. Le modèle vanilla le plus proche est le coffre de l'Ender (conteneur porté par le joueur, recopié par `ServerPlayer.restoreFrom`) : à lire pour s'en inspirer.
  - La Capsule n'étant pas dans l'inventaire, la logique de drop vanilla (`dropAll`, `keepInventory`, malédiction de disparition) ne la touche jamais. Repli si `copyOnDeath` pose problème : recopie dans `ServerPlayerEvents.COPY_FROM`.
- **Panneau** : mixin sur `InventoryMenu` pour ajouter 27 emplacements adossés à un conteneur qui lit et écrit l'attachment. Côté serveur et côté client, chaque emplacement décide `isActive()` (ouvert, ou verrouillé occupé) et `mayPlace()` (ouvert et pas conteneur). Mixin client sur `InventoryScreen` pour dessiner le panneau, le bouton de repli, les cadenas et décaler les effets de potion. Les règles se vérifient côté serveur ; le client ne fait que dessiner.
  - Maj+clic : surcharge de `quickMoveStack` de `InventoryMenu` (vanilla d'abord, Capsule en dernier recours depuis l'inventaire ; inventaire depuis la Capsule).
  - **À vérifier en implémentation** : faisabilité de l'ajout d'emplacements à `InventoryMenu` sur 26.3 (non couverte par la recherche, qui prévoyait un menu dédié et une touche) et conflits avec d'autres mods qui modifient cet écran ou ce menu (accessoires, tri d'inventaire). Le menu de `/capsule` reste le repli.
- **Menu `/capsule`** : `MenuType` dédié enregistré dans `BuiltInRegistries.MENU`, `AbstractContainerMenu` (grille de la Capsule + inventaire du joueur), écran client par `MenuScreens.register`. Ouvert par `player.openMenu(MenuProvider)` après contrôle côté serveur : vivant, pas spectateur, pas hardcore.
- **Capacité** : calculée à la demande depuis `level.getDifficulty()` et la gamerule correspondante, bornée à 0–27. Aucun écouteur de changement de difficulté n'est nécessaire : la règle de verrouillage découle du calcul.
- **Conteneurs** : test `stack.is(FORBIDDEN_TAG)` puis présence d'un composant de contenu (`DataComponents.CONTAINER`, `DataComponents.BUNDLE_CONTENTS`, liste à compléter en implémentation).
- **Hardcore** : lire le drapeau du monde (`MinecraftServer#isHardcore()` supposé, à vérifier dans les sources 26.3) et court-circuiter le reste. Le code est dupliqué dans chaque mod maison, sans contrat commun.
- **Gamerules** : enregistrées par l'API de gamerules de Fabric, catégorie « joueur ».
- **État client du panneau** : petit fichier d'état dans le dossier du jeu, lu au démarrage du client.
- **Client requis** : refus à la connexion d'un client sans le mod (vérification de canal réseau ou de version du mod).
- **À tester** : cohabitation avec un mod de tombes (Universal Graves) et avec `keepInventory` ; la Capsule ne passant pas par le drop, aucun conflit n'est attendu.

## 7. Critères d'acceptation

1. Nouveau monde en normal : l'écran d'inventaire montre le panneau « Capsule 0/5 » avec 5 emplacements ouverts.
2. En normal, un joueur range une épée de diamant dans la Capsule et meurt dans la lave : l'inventaire tombe et brûle, l'épée est dans la Capsule à la réapparition.
3. Même résultat pour une mort dans le vide de l'End, par `/kill` et en PvP.
4. Un objet maudit par disparition rangé en Capsule survit à la mort.
5. `keepInventory` activé : inventaire et Capsule conservés, sans doublon.
6. Une boîte de Shulker vide déposée dans la Capsule est refusée : elle reste sur le curseur, barre d'action « Les conteneurs ne vont pas dans la Capsule ». Même refus pour un sac et pour une boîte de Shulker pleine.
7. 16 Jalons (ou 16 Cristaux de vie) tiennent dans un seul emplacement si leur mod les empile par 16.
8. En facile, la capacité est 9 ; en difficile, 3 ; en paisible, 9.
9. En facile avec 9 emplacements occupés, passer en difficile : 3 emplacements ouverts, 6 grisés avec cadenas ; on peut retirer d'un emplacement verrouillé, pas y déposer. Une mort conserve les 9. Repasser en facile rouvre les 9.
10. Gamerule `slots_normal` à 0 en normal : aucun dépôt possible, le contenu existant reste retirable et survit à la mort.
11. Maj+clic sur une armure dans l'inventaire l'équipe (vanilla). Maj+clic depuis la barre avec l'inventaire principal plein dépose dans la Capsule. Maj+clic depuis la Capsule rend l'objet à l'inventaire.
12. Le bouton de repli masque et réaffiche le panneau ; l'état est conservé après un redémarrage du client.
13. Le panneau est absent de l'écran d'un coffre ou d'un établi.
14. En créatif, `/capsule` ouvre le menu avec le même contenu qu'en survie.
15. En spectateur, `/capsule` est refusée avec un message ; au retour en survie, le contenu est intact.
16. Multi : un joueur ne peut ni voir ni modifier la Capsule d'un autre.
17. Monde hardcore : pas de panneau, `/capsule` répond « La Capsule est inactive en hardcore », la mort suit le hardcore vanilla.
18. Le mod seul (sans autre mod maison ni Couche d'intégration) se lance et fonctionne. Les autres mods du modpack se lancent sans lui.
19. Avec la Couche d'intégration, un conteneur d'un mod tiers du modpack est refusé.
20. Client sans le mod : refusé à la connexion avec un message clair.
21. Client en anglais : tous les textes sont en anglais, sans clé brute visible.

## 8. Hors périmètre et réglages laissés au playtest

Hors périmètre :
- touche dédiée pour ouvrir la Capsule ;
- panneau dans les autres écrans (coffres, établis) ;
- stockage d'XP, emplacements d'équipement protégés, armure conservée ;
- amélioration ou progression de la capacité ;
- partage de Capsule entre joueurs, accès par trémie ou par bloc ;
- coût, délai ou risque à l'accès (blocage en combat, usure à la mort) ;
- traitement particulier des objets d'autres mods.

Laissé au playtest (valeurs de départ ci-dessus) :
- les capacités par difficulté.

## 9. Dépôt

- Dépôt GitHub public `frequin/death-capsule`, licence MIT.
- Squelette calqué sur `frequin/adventurers-compass` : branche par défaut `fabric-26.3`, Gradle (Fabric Loom), `README.md`, `CHANGELOG.md`, `AGENTS.md`, `GLOSSARY.md` restreint aux termes du mod (Capsule, Capacité, Emplacement verrouillé, Conteneur), `docs/`, CI `build.yml`.
- Identifiant du mod : `death_capsule`.
- Le dépôt est créé au début de l'implémentation, pas avant. Cette spec y est alors copiée en `docs/spec.md`, qui fait foi ensuite. La copie de ce dépôt du modpack est alors figée.
