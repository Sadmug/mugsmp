# MugSMP Season 3

Modpack for a private Minecraft SMP server, synced here for friends. **Minecraft 1.21.1, NeoForge 21.1.268.**

The pack is managed with [packwiz](https://packwiz.infra.link/): every mod is a small `.pw.toml` file in `mods/` that points to its download (Modrinth, or FTB's own repository for the FTB mods), so no jar is stored in this repository.

Original configs, scripts, datapacks, and custom assets authored for this server are open-sourced under the MIT License. All third-party mods and resources belong to their respective authors and are governed by their own licenses. See [`LICENSE`](LICENSE) for details.

## Installing

**Auto-updating instance (recommended).** Run `python tools/build_prism_instance.py` and import `dist/MugSMP-S3-Prism.zip` in Prism Launcher (*Add Instance → Import*): it is already set up. By hand: create a 1.21.1 NeoForge instance, put [`packwiz-installer-bootstrap.jar`](https://github.com/packwiz/packwiz-installer-bootstrap/releases) in its `.minecraft` folder, and set this pre-launch command in *Settings → Custom commands*:

```
"$INST_JAVA" -jar packwiz-installer-bootstrap.jar https://raw.githubusercontent.com/Sadmug/mugsmp/main/pack.toml
```

The pack then updates itself on every launch.

**Server.** Run the same bootstrap jar in the server folder with `-g -s server` before the URL. Server-only mods are installed there and client-only mods are skipped.

## Memory

The pack is made for PCs with **16 GB** or more. In Prism: *Settings → Java* of the instance.

| PC memory | Maximum | Minimum | Java arguments |
| --- | --- | --- | --- |
| 32 GB | 8192 MB | 2048 MB | none |
| 16 GB | 7168 MB | 2048 MB | `-XX:-G1UseAdaptiveIHOP -XX:InitiatingHeapOccupancyPercent=75` |
| 8 GB | 5120 MB | 512 MB | none (playable but choppy) |

More does not help: it only takes memory away from Windows. On 16 GB or less, close the browser, and restart the game after two or three reconnections, since each one keeps some memory.

**Weak PC?** In the video settings: render distance 6, entity distance 75 %, clouds off, fast graphics, minimal particles, menu blur 0, 60 FPS limit, and full screen in 1280 x 720.

In a big Mekanism base, set `opaqueTransmitters = true` in `config/Mekanism/client.toml` and restart the game: the contents of pipes and cables are no longer drawn.

The pack ships ModernFix with on-demand model loading enabled (`config/modernfix-mixins.properties`) to cut memory use.

## Changing the pack

Install packwiz, then from the repository root:

```
packwiz modrinth add <mod-slug>   # add a mod
packwiz remove <mod-slug>         # remove a mod
packwiz update <mod-slug>         # update one mod (avoid --all: some versions are held back on purpose)
packwiz refresh                   # after editing configs by hand
```

To release, run `python tools/publier.py`: it runs the tests, checks that no mod breaks another one (`tools/verifier_mods.py`), builds the archives, warns the players, updates the server (DatHost, or exaroton with `--exaroton`), then pushes to GitHub only if the server update worked. `--verifier` stops before anything is sent. `tools/Gestion du serveur.bat` opens a window that does all this and manages the DatHost server (console, players, settings, logs, world copy, player reset before the opening).

Sodium is pinned to the version that Iris requires; update the two together.

## Mods & Credits

461 projects: 423 on both sides, 34 client-only, 4 server-only.

### Client and server

| Mod | Version | License | Link |
|---|---|---|---|
| [Let's Do] Beachparty | 2.1.7 | LicenseRef-custom | [Modrinth](https://modrinth.com/mod/lets-do-beachparty) / [Source](https://github.com/Let-s-Do-Collection/Beachparty) |
| [Let's Do] Foundation | 1.1.2-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/lets-do-foundation) / [Source](https://github.com/Let-s-Do-Collection/Foundation) |
| [Let's Do] Meadow | 1.4.12 | LicenseRef-custom | [Modrinth](https://modrinth.com/mod/lets-do-meadow) / [Source](https://github.com/Let-s-Do-Collection/Meadow) |
| [Let's Do] Vinery | 1.5.6 | LicenseRef-custom | [Modrinth](https://modrinth.com/mod/lets-do-vinery) / [Source](https://github.com/Let-s-Do-Collection/vinery) |
| Accessories | 1.1.0-beta.54+1.21.1 | MIT | [Modrinth](https://modrinth.com/mod/accessories) / [Source](https://github.com/wisp-forest/accessories/) |
| Accessories Compatibility Layer | 0.1.13 | MIT | [Modrinth](https://modrinth.com/mod/accessories-compat-layer) / [Source](https://github.com/wisp-forest/accessories-compat-layer) |
| Ace's Spell Utils | 1.2.7.5-1.21.1 | MIT | [Modrinth](https://modrinth.com/mod/aces-spell-utils) / [Source](https://github.com/AceTheEldritchKing/Aces_Spell_Utils) |
| AdvancedAE | 1.6.12-1.21.1 | LGPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/advancedae) / [Source](https://github.com/pedroksl/AdvancedAE/tree/master) |
| AE2 Import Export Card | 1.21.1-1.9.1 | MIT | [Modrinth](https://modrinth.com/mod/ae2-import-export-card) / [Source](https://github.com/starforcraft/AE2-Insert-Export-Card) |
| AE2 JEI Integration | 1.2.1 | See project page | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/ae2-jei-integration) |
| AEInfinityBooster | 2.1.2+neoforge-1.21.1 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/aeinfinitybooster) / [Source](https://github.com/hexeption/aeinfinitybooster) |
| Aether Addon: Treasure Reforging | 1.21.1-1.0.1-neoforge | LicenseRef-Custom | [Modrinth](https://modrinth.com/mod/aether-treasure-reforging) / [Source](https://github.com/The-Aether-Team/Treasure-Reforging) |
| Aether Villages | 1.0.8 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/aether-villages) |
| Akashic Tome | 1.21.1-1.8-30 | CC-BY-NC-SA-3.0 | [Modrinth](https://modrinth.com/mod/akashic-tome) / [Source](https://github.com/VazkiiMods/AkashicTome) |
| Alex's Caves Continued | 1.1.3 | LGPL-3.0 | [Modrinth](https://modrinth.com/mod/alexs-caves-continued) / [Source](https://github.com/Codx-org/AlexsCavesContinued), unofficial port of Alex's Caves by Alexthe668 and Noonyeyz |
| Alex's Mobs Continued | 2.3.0 | LGPL-3.0 | [Modrinth](https://modrinth.com/mod/alexs-mobs-continued) / [Source](https://github.com/Codx-org/AlexsMobsContinued), unofficial port of Alex's Mobs by Alexthe668 and Carro1001 |
| Almost Unified | 1.21.1-1.5.0+neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/almostunified) / [Source](https://github.com/AlmostReliable/almostunified) |
| Alpha Below | 1.0.4-neoforge-1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/alpha-below) |
| Alternate Current | neoforge-mc1.21-1.9.0 | MIT | [Modrinth](https://modrinth.com/mod/alternate-current) / [Source](https://github.com/SpaceWalkerRS/alternate-current) |
| Amendments | 1.21-2.3.7 | LicenseRef-Supplementaries-Team-License-1.1 | [Modrinth](https://modrinth.com/mod/amendments) |
| Apotheosis | 1.21.1-8.9.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/apotheosis) / [Source](https://github.com/Shadows-of-Fire/Apotheosis) |
| Apothic Attributes | 1.21.1-2.11.0 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/apothic-attributes) / [Source](https://github.com/Shadows-of-Fire/Apothic-Attributes) |
| Apothic-Enchanting | 1.21.1-1.6.4 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/apothic-enchanting) / [Source](https://github.com/Shadows-of-Fire/Apothic-Enchanting) |
| Apothic-Spawners | 1.21.1-1.4.0 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/apothic-spawners) / [Source](https://github.com/Shadows-of-Fire/Apothic-Spawners) |
| AppleSkin | 3.0.9+mc1.21 | Unlicense | [Modrinth](https://modrinth.com/mod/appleskin) / [Source](https://github.com/squeek502/AppleSkin) |
| Applied Botanics | 1.6.0-alpha.3+mugsmp.1 | LGPL-3.0-or-later (code), CC-BY-NC-SA-3.0 (assets) | Bundled in this repository (`mods/appbot-1.6.0-alpha.3+mugsmp.1.jar`, source in `tools/ports-botania/`), unofficial build for Botania Revived of [Applied Botanics](https://modrinth.com/mod/applied-botanics) by ramidzkh / [Source](https://github.com/ramidzkh/Applied-Botanics) |
| Applied Cooking | 6.2.1 | MIT | [Modrinth](https://modrinth.com/mod/applied-cooking) / [Source](https://github.com/Sebastrn/AppliedCooking) |
| Applied Create | 1.1.8 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/applied-create) |
| Applied Delight | 1.1.0 | MIT | [Modrinth](https://modrinth.com/mod/applied-delight) / [Source](https://github.com/Sebastrn/AppliedDelight) |
| Applied Energistics 2 | 19.2.20 | LicenseRef-Multiple | [Modrinth](https://modrinth.com/mod/ae2) / [Source](https://github.com/AppliedEnergistics/Applied-Energistics-2) |
| Applied Energistics 2 Wireless Terminals | 19.6.1 | MIT | [Modrinth](https://modrinth.com/mod/applied-energistics-2-wireless-terminals) / [Source](https://github.com/Mari023/AE2WirelessTerminalLibrary) |
| Applied Flux | 1.21-2.1.5-neoforge | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/appflux) / [Source](https://github.com/GlodBlock/ExtendedAE) |
| Applied Mekanistics | 1.6.3 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/applied-mekanistics) / [Source](https://github.com/AppliedEnergistics/Applied-Mekanistics) |
| Aquamirae | 7.2.13 | LicenseRef-Obscuria-Modding-License | [Modrinth](https://modrinth.com/mod/aquamirae) / [Source](https://github.com/ObscuriaLithium/Aquamirae) |
| Archers (RPG Series) | 3.1.3+1.21.1-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/archers) / [Source](https://github.com/ZsoltMolnarrr/Archers) |
| Architectury API | 13.0.12+neoforge | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/architectury-api) / [Source](https://github.com/architectury/architectury) |
| Armor Model API | 1.1.0+1.21.1-neoforge | MIT | [Modrinth](https://modrinth.com/mod/armor-model-api) / [Source](https://github.com/FabricExtras/ArmorModelAPI) |
| Armor Statues | v21.1.0-1.21.1-NeoForge | MPL-2.0 | [Modrinth](https://modrinth.com/mod/armor-statues) / [Source](https://github.com/Fuzss/armorstatues) |
| Armory (RPG Series) | 1.5.2+1.21.1-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/armory-rpg-series) / [Source](https://github.com/ZsoltMolnarrr/Armory) |
| Arsenal (RPG Series) | 1.5.0+1.21.1-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/arsenal-rpg-series) / [Source](https://github.com/ZsoltMolnarrr/Arsenal) |
| Artifacts | 13.2.5 | MIT | [Modrinth](https://modrinth.com/mod/artifacts) / [Source](https://github.com/ochotonida/artifacts) |
| Athena | 4.0.6 | MIT | [Modrinth](https://modrinth.com/mod/athena-ctm) / [Source](https://github.com/terrarium-earth/Athena) |
| authmug | 0.1.0+1.21.1 | GPL-3.0-only | Bundled in this repository (`mods/authmug-0.1.0+1.21.1.jar`) |
| AzureLib | 3.2.12 | MIT | [Modrinth](https://modrinth.com/mod/azurelib) / [Source](https://github.com/AzureDoom/AzureLib) |
| Balm | 21.0.68+neoforge-1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/balm) / [Source](https://github.com/TwelveIterations/Balm) |
| BCLib: New Dawn | 21.0.35 | MIT | [Modrinth](https://modrinth.com/mod/bclib-neoforge) / [Source](https://github.com/Reijin2312/BCLib_Neoforge) |
| Better Advanced Tooltips | 2101.1.0-build.5 | MIT | [Modrinth](https://modrinth.com/mod/better-advanced-tooltips) / [Source](https://github.com/latvian-dev/better-advanced-tooltips) |
| Better Combat | 2.4.0+1.21.1-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/better-combat) / [Source](https://github.com/ZsoltMolnarrr/BetterCombat) |
| Better P2P | 1.6.0 | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/betterp2p) / [Source](https://github.com/LasmGratel/BetterP2P) |
| BetterEnd: New Dawn | 21.0.44 | MIT | [Modrinth](https://modrinth.com/mod/betterend-neoforge) / [Source](https://github.com/Reijin2312/BetterEnd_Neoforge) |
| BetterNether: New Dawn | 21.0.35 | MIT | [Modrinth](https://modrinth.com/mod/betternether-neoforge) / [Source](https://github.com/Reijin2312/BetterNether_Neoforge) |
| Blueprint | 8.2.5 | LicenseRef-Abnormals-License | [Modrinth](https://modrinth.com/mod/blueprint) / [Source](https://github.com/team-abnormals/blueprint) |
| Bookshelf | 21.1.81 | LGPL-2.1-only | [Modrinth](https://modrinth.com/mod/bookshelf-lib) / [Source](https://github.com/Darkhax-Minecraft/Bookshelf) |
| Bosses of Mass Destruction Forge | 1.3.3 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/bosses-of-mass-destruction-forge) / [Source](https://github.com/CERBON-MODS/Bosses-of-Mass-Destruction-FORGE) |
| Bosses'Rise | 2.1.2 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/bossesrise) |
| Brandon's Core | 3.2.1.309 | LicenseRef-CoFH-Dont-Be-a-Jerk-License | [Modrinth](https://modrinth.com/mod/brandons-core) |
| Brewin' And Chewin' | 4.5.0+1.21.1-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/brewin-and-chewin) / [Source](https://github.com/Monad-Modding/BrewinAndChewin) |
| Bundle API | 1.1.0-neoforge | MIT | [Modrinth](https://modrinth.com/mod/bundle-api) / [Source](https://github.com/TheRedBrain/bundle-api) |
| Bygone Nether | 1.4.0 | MIT | [Modrinth](https://modrinth.com/mod/bygone-nether) / [Source](https://github.com/izofar/bygone-nether) |
| Caelus API | 7.0.1+1.21.1 | LGPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/caelus) / [Source](https://github.com/TheIllusiveC4/Caelus) |
| Carry On | 2.2.8 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/carry-on) / [Source](https://github.com/Tschipp/CarryOn) |
| Cataclysm: Spellbooks | 1.1.11-1.21 | LGPL-2.1-only | [Modrinth](https://modrinth.com/mod/cataclysm-spellbooks) / [Source](https://github.com/AceTheEldritchKing/Cataclysm_Spellbooks) |
| CC: Tweaked | 1.122.0 | LicenseRef-CCPL | [Modrinth](https://modrinth.com/mod/cc-tweaked) / [Source](https://github.com/cc-tweaked/CC-Tweaked/) |
| CERBON's API | 1.3.0 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/cerbons-api) / [Source](https://github.com/CERBON-MODS/CERBONs-API) |
| Chalk | 2.0.6 | MIT | [Modrinth](https://modrinth.com/mod/chalk-mod) / [Source](https://github.com/mortuusars/Chalk) |
| Chance Cubes | 5.0.2.517 | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/chance-cubes) / [Source](https://github.com/TheTurkeyDev/ChanceCubes) |
| Charms | 1.1 | MIT (code), All Rights Reserved (assets) | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/charms) / [Source](https://github.com/YaBoiChips/NewCharms) |
| Cherifify | 1.0.0 | All Rights Reserved (MugSMP Staff Only) | Bundled in this repository (`mods/cherifify-1.0.0.jar`) |
| Chipped | 4.0.2 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/chipped) / [Source](https://github.com/terrarium-earth/Chipped) |
| Chunky | 1.4.23 | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/chunky) / [Source](https://github.com/pop4959/Chunky) |
| Cloth Config API | 15.0.166+neoforge | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/cloth-config) / [Source](https://github.com/shedaniel/ClothConfig/) |
| Clumps | 19.0.0.1 | MIT | [Modrinth](https://modrinth.com/mod/clumps) / [Source](https://github.com/jaredlll08/Clumps) |
| CodeChicken Lib | 4.6.1.537 | LGPL-2.1-or-later | [Modrinth](https://modrinth.com/mod/codechicken-lib) |
| CodxLib | 1.6.1 | MIT | [Modrinth](https://modrinth.com/mod/codxlib) |
| Collective | 1.21.1-9.5-fabric+forge+neo | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/collective) / [Source](https://github.com/Serilum/Collective) |
| Comforts | 9.0.5+1.21.1 | LGPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/comforts) / [Source](https://github.com/illusivesoulworks/comforts) |
| Common Network | 1.0.21-1.21.1 | MIT | [Modrinth](https://modrinth.com/mod/common-network) / [Source](https://github.com/mysticdrew/common-networking) |
| Connected Glass | 1.1.14-neoforge-mc1.21 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/connected-glass) / [Source](https://github.com/SuperMartijn642/ConnectedGlass) |
| Connectivity | 1.21.1-7.7 | See project page | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/connectivity) |
| Cooking for Blockheads | 21.1.26+neoforge-1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/cooking-for-blockheads) / [Source](https://github.com/TwelveIterations/CookingForBlockheads) |
| CorgiLib | 1.21.1-5.0.0.10-NeoForge | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/corgilib) / [Source](https://github.com/CorgiTaco/CorgiLib) |
| Corn Delight | 1.2.10-1.21.1 | MIT | [Modrinth](https://modrinth.com/mod/corn-delight) / [Source](https://github.com/0999312/Corn-Delight) |
| Cosmetic Armor Reworked | 1.21.1-v1 | See project page | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/cosmetic-armor-reworked) |
| Crafting Tweaks | 21.1.11+neoforge-1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/crafting-tweaks) / [Source](https://github.com/TwelveIterations/CraftingTweaks) |
| CraterLib | 1.21-3.1.3 | MIT | [Modrinth](https://modrinth.com/mod/craterlib) / [Source](https://github.com/firstdarkdev/CraterLib) |
| Create | 6.0.10+mc1.21.1 | LicenseRef-Create-Mod-License | [Modrinth](https://modrinth.com/mod/create) / [Source](https://github.com/Creators-of-Create/Create) |
| Create Aeronautics | 1.3.3+mc1.21.1 | LicenseRef-Simulated-Project-License | [Modrinth](https://modrinth.com/mod/create-aeronautics) / [Source](https://github.com/Creators-of-Aeronautics/Simulated-Project) |
| Create Aeronautics: Mekanism Compatibility | 0.1.21 | MIT | [Modrinth](https://modrinth.com/mod/create-aeronautics-mekanism-compatibility) / [Source](https://github.com/2b2m-org/CreateAeronauticsMekanismCompat) |
| Create: Applied Kinetics | 1.5.6-1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/create-applied-kinetics) / [Source](https://github.com/Forsteri123/CreateAppliedKinetics) |
| Create Big Cannons | 5.11.7 | LicenseRef-Create-Big-Cannons-License | [Modrinth](https://modrinth.com/mod/create-big-cannons) / [Source](https://github.com/Cannoneers-of-Create/CreateBigCannons) |
| Create Big Cannons: Advanced Technologies | 0.1.4c-1.21.1 | MIT | [Modrinth](https://modrinth.com/mod/create-big-cannons-advanced-technologies) |
| Create Crafts & Additions | neoforge-1.21.1-1.7.2 | MIT | [Modrinth](https://modrinth.com/mod/createaddition) / [Source](https://github.com/mrh0/createaddition) |
| Create Deco | 2.1.3 | MIT | [Modrinth](https://modrinth.com/mod/create-deco) / [Source](https://github.com/talrey/CreateDeco) |
| Create Encased | 1.21.1-1.10.1-fix1 | MIT | [Modrinth](https://modrinth.com/mod/create-encased) / [Source](https://github.com/iglee42/CreateCasing) |
| Create Jetpack | 5.2.1 | LicenseRef-Custom | [Modrinth](https://modrinth.com/mod/create-jetpack) / [Source](https://github.com/PssbleTrngle/CreateJetpack) |
| Create Mechanical Extruder | 1.21.1-2.2.2-6.0.10 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/create-mechanical-extruder) / [Source](https://github.com/oierbravo/create-mechanical-extruder) |
| Create Nuclear | 2.0.2 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/createnuclear) / [Source](https://github.com/orgs/Create-Nuclear-Team/repositories) |
| Create Ore Excavation | 1.21.1-1.6.8 | MIT | [Modrinth](https://modrinth.com/mod/create-ore-excavation) / [Source](https://github.com/tom5454/Create-Ore-Excavation) |
| Create Railways Navigator | 0.10.1-beta+1.21.1-neoforge | LGPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/create-railways-navigator) / [Source](https://github.com/MisterJulsen/Create-Train-Navigator) |
| Create Slice & Dice | 4.3.4 | LicenseRef-Custom | [Modrinth](https://modrinth.com/mod/slice-and-dice) / [Source](https://github.com/PssbleTrngle/SliceAndDice) |
| Create Stock Bridge | 1.21.1-0.2.0 | MIT | [Modrinth](https://modrinth.com/mod/create-stock-bridge) / [Source](https://github.com/tom5454/Create-Stock-Bridge) |
| Create Stuff 'N Additions | 2.1.5.a | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/create-stuff-additions) / [Source](https://github.com/furti-two/create-stuff-n-additions.git) |
| Create: Bells & Whistles | v0.4.7-1.21.1 | GPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/bellsandwhistles) / [Source](https://github.com/sudoLev/BellsAndWhistlesMod) |
| Create: Central Kitchen | 2.6.2b | LGPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/create-central-kitchen) / [Source](https://github.com/DragonsPlusMinecraft/CreateCentralKitchen) |
| Create: Connected | 1.3.4-mc1.21.1 | AGPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/create-connected) / [Source](https://github.com/hlysine/create_connected) |
| Create: Copper & Zinc | 2.0.0 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/create-copper-zinc) |
| Create: Design n' Decor | 2.2b | LicenseRef-MIT-Code-AND-ARR-Art | [Modrinth](https://modrinth.com/mod/create-design-n-decor) / [Source](https://github.com/DrMango14/Create-Design-n-Decor) |
| Create: Dragons Plus | 1.11.9 | LGPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/create-dragons-plus) / [Source](https://github.com/DragonsPlusMinecraft/CreateDragonsPlus) |
| Create: Enchantment Industry | 2.4.2 | LGPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/create-enchantment-industry) / [Source](https://github.com/DragonsPlusMinecraft/CreateEnchantmentIndustry) |
| Create: Framed | 1.8.2+1.21.1 | MIT | [Modrinth](https://modrinth.com/mod/create-framed) / [Source](https://github.com/DakotaPride/create-framed) |
| Create: Integrated Farming | 1.4.4 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/create-integrated-farming) / [Source](https://github.com/DragonsPlusMinecraft/CreateIntegratedFarming) |
| Create: Interiors | 0.6.1 | GPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/interiors) / [Source](https://github.com/sudolev/CreateInteriorsMod/) |
| Create: Mobile Packages | 1.21.1-0.7.8 | MIT | [Modrinth](https://modrinth.com/mod/create-mobile-packages) / [Source](https://github.com/timplay33/Create-Mobile-Packages) |
| Create: Numismatics | 1.1.0+neoforge-mc1.21.1 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/numismatics) / [Source](https://github.com/Layers-of-Railways/CreateNumismatics) |
| Create: Radars | 5.1.3-1.21.1 | LicenseRef-Arsenalists-of-Create-Source-Available-License | [Modrinth](https://modrinth.com/mod/create-radars) / [Source](https://github.com/Arsenalists-of-Create/Create-Radar) |
| Create: The Factory Must Grow | 1.2.0 | LicenseRef-MIT-NON-AI-License | [Modrinth](https://modrinth.com/mod/create-tfmg) / [Source](https://github.com/DrMango14/Create-The_Factory_Must_Grow) |
| Create: Vibrant Vaults | 0.3.2 | MIT | [Modrinth](https://modrinth.com/mod/create-vibrant-vaults) / [Source](https://github.com/ZLT9/create-vibrant-vaults) |
| CreativeCore | 2.13.59 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/creativecore) / [Source](https://github.com/CreativeMD/CreativeCore) |
| Creeper Overhaul | 4.0.6 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/creeper-overhaul) / [Source](https://github.com/bonsaistudi0s/Creeper-Overhaul) |
| Cristel Lib | neoforge-1.21.1-3.1.7 | CC-BY-NC-ND-4.0 | [Modrinth](https://modrinth.com/mod/cristel-lib) / [Source](https://github.com/Cristelknight999/Cristel-Lib) |
| Critical Strike | 1.0.4+1.21.1-neoforge | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/critical-strike) / [Source](https://github.com/ZsoltMolnarrr/Critical-Strike) |
| Critters and Companions | 2.7.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/critters-and-companions) / [Source](https://github.com/bonsaistudi0s/CrittersAndCompanions) |
| Cuisine Delight | 1.2.11 | LGPL-2.1-only | [Modrinth](https://modrinth.com/mod/cuisine-delight) / [Source](https://github.com/Minecraft-LightLand/Cuisine-Delight) |
| Cultural Delights | 0.19.9-1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/cultural-delights) / [Source](https://github.com/Baisylia/Cultural-Delights-1.19.2) |
| Cupboard | 1.21.1-4.4 | See project page | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/cupboard) |
| Curios API | 9.6.1+1.21.1 | LGPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/curios) / [Source](https://github.com/TheIllusiveC4/Curios) |
| Customizable Player Models | 0.6.28a | MIT | [Modrinth](https://modrinth.com/mod/custom-player-models) / [Source](https://github.com/tom5454/CustomPlayerModels) |
| Cyclops Core | 1.31.1 | MIT | [Modrinth](https://modrinth.com/mod/cyclops-core) / [Source](https://github.com/CyclopsMC/CyclopsCore) |
| Data Anchor | 2.0.0.18-neoforge | MPL-2.0 | [Modrinth](https://modrinth.com/mod/data-anchor) / [Source](https://github.com/CorgiTaco/Data-Anchor) |
| Datapatched | 2.2.2-neoforge-21.1 | MIT | [Modrinth](https://modrinth.com/mod/datapatched) / [Source](https://github.com/Apollounknowndev/datapatched) |
| Deep Aether | 1.21.1-1.1.5.1 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/deep-aether) / [Source](https://github.com/RazorDevs/Deep-Aether) |
| Deeper and Darker | 1.4.1-neoforge-1.21.1 | AGPL-3.0-only | [Modrinth](https://modrinth.com/mod/deeperdarker) / [Source](https://github.com/KyaniteMods/DeeperAndDarker) |
| DeepNull Reforged | 4.3.0 | MIT | [Modrinth](https://modrinth.com/mod/deepnull-reforged) / [Source](https://github.com/DeepDaddyTTV/DeepNull-Reforged) |
| Delight Lib | 26.05.18-1.21-neoforge | MIT | [Modrinth](https://modrinth.com/mod/delight-lib) / [Source](https://github.com/axperty/delightlib) |
| Dimensional Doors | 6.2.2 | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/dimensionaldoors) / [Source](https://github.com/DimensionalDevelopment/DimDoors) |
| Distracting Trims | 21.1.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/distracting-trims) / [Source](https://github.com/Darkhax-Minecraft/Distracting-Trims) |
| Doggy Talents Next | 1.19.3 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/doggy-talents-next) / [Source](https://github.com/DashieDev/DoggyTalentsNext) |
| Draconic Evolution | 3.1.4.633 | LicenseRef-CoFH-Dont-Be-a-Jerk-License | [Modrinth](https://modrinth.com/mod/draconic-evolution) |
| Draconic Evolution Render Patcher | 2.1.0 | MIT | [Modrinth](https://modrinth.com/mod/draconic-evolution-render-patcher) |
| DragonLib | 3.0.29+1.21.1-neoforge | GPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/dragonlib) / [Source](https://github.com/MisterJulsen/MC-DragonLib2) |
| Dungeons and Taverns | v4.4.4+mod | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/dungeons-and-taverns) |
| Easy NPC | 7.23.0 | MIT | [Modrinth](https://modrinth.com/mod/easy-npc) / [Source](https://github.com/MarkusBordihn/BOs-Easy-NPC) |
| Easy NPC: Config UI | 7.23.0 | MIT | [Modrinth](https://modrinth.com/mod/easy-npc-config-ui) / [Source](https://github.com/MarkusBordihn/BOs-Easy-NPC) |
| Easy NPC: Core | 7.23.0 | MIT | [Modrinth](https://modrinth.com/mod/easy-npc-core) / [Source](https://github.com/MarkusBordihn/BOs-Easy-NPC) |
| Ecologics | 2.3.12-NeoForge | LicenseRef-Multiple | [Modrinth](https://modrinth.com/mod/ecologics) / [Source](https://github.com/samedifferent/Ecologics) |
| Effortless Building | 4.2 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/effortless-building) / [Source](https://github.com/Requios/effortless-building-multi) |
| Emojiful | 1.21-5.2.5a | MIT | [Modrinth](https://modrinth.com/mod/emojiful) / [Source](https://github.com/InnovativeOnlineIndustries/Emojiful) |
| Emotecraft | 2.4.12+1.21.1-forge | GPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/emotecraft) / [Source](https://github.com/KosmX/emotes) |
| Enchantment Descriptions | 21.1.11 | LGPL-2.1-only | [Modrinth](https://modrinth.com/mod/enchantment-descriptions) / [Source](https://github.com/Darkhax-Minecraft/Enchantment-Descriptions) |
| End Remastered | 6.3.0 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/endrem) / [Source](https://github.com/Jack-Bagel/End-Remastered) |
| End's Delight | 2.6.1+neoforge.1.21.1 | MIT | [Modrinth](https://modrinth.com/mod/ends-delight) / [Source](https://github.com/FoggyHillside/End-s-Delight) |
| Ender Dragon Fight Remastered | 5.0.2+mod | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/edf-remastered) / [Source](https://github.com/MrGenie151/Ender-Dragon-Fight-Remastered) |
| Enderman Overhaul | 2.0.3 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/enderman-overhaul) / [Source](https://github.com/bonsaistudi0s/Enderman-Overhaul) |
| Engineer's Materials | 0.3.0-mugsmp1 | MIT | Bundled in this repository (`mods/engineersmaterials-0.3.0-mugsmp1.jar`, source in `tools/ports-tinkers/ingenieur/`), ported from [Chemiofitor](https://github.com/Chemiofitor4096/EngineersMaterials) |
| Enhanced Celestials 2: Core | 2.0.3.4 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/enhanced-celestials-2-core) / [Source](https://github.com/CorgiTaco-MC/Enhanced-Celestials-2) |
| Enhanced Celestials 2: Default Lunar Events | 2.0.1.4 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/enhanced-celestials-2-default-lunar-events) / [Source](https://github.com/CorgiTaco-MC/Enhanced-Celestials-2) |
| Etched | 5.1.0 | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/etched) / [Source](https://github.com/jacksonhardaway/etched) |
| Eternal Starlight | 0.9.2-hotfix+1.21.1-neoforge | MIT | [Modrinth](https://modrinth.com/mod/eternal-starlight) / [Source](https://github.com/LeoMinecraftModding/eternal-starlight/) |
| EvilCraft | 1.2.104 | MIT | [Modrinth](https://modrinth.com/mod/evilcraft) / [Source](https://github.com/CyclopsMC/EvilCraft) |
| Explore Ruins: The Aether - Dungeons & Structures | 1.0.0 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/explore-ruins-aether) |
| Explorer's Compass | 1.21.1-3.4.0-neoforge | CC-BY-NC-SA-4.0 | [Modrinth](https://modrinth.com/mod/explorers-compass) / [Source](https://github.com/MattCzyr/ExplorersCompass) |
| Explorify | v1.6.6 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/explorify) |
| Exposure | 1.9.21 | MIT | [Modrinth](https://modrinth.com/mod/exposure) / [Source](https://github.com/mortuusars/Exposure) |
| Extended AE | 1.21-2.2.35-neoforge | LGPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/extended-ae) / [Source](https://github.com/GlodBlock/ExtendedAE) |
| ExtendedAE-Plus | 1.6.4.2 | LicenseRef-LGPL-3.0 | [Modrinth](https://modrinth.com/mod/extendedae-plus) / [Source](https://github.com/GaLicn/ExtendedAE_Plus) |
| Fantasy Armor (Medieval Series) | 1.3.1-1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/fantasy_armor) / [Source](https://github.com/kend1e/FANTASY-ARMOR) |
| Farmer's Delight | 1.21.1-1.3.4 | MIT | [Modrinth](https://modrinth.com/mod/farmers-delight) / [Source](https://github.com/vectorwing/FarmersDelight) |
| Farming for Blockheads | 21.1.14+neoforge-1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/farming-for-blockheads) / [Source](https://github.com/TwelveIterations/FarmingForBlockheads) |
| FastFurnace | 9.0.1 | MIT | [Modrinth](https://modrinth.com/mod/fastfurnace) / [Source](https://github.com/Shadows-of-Fire/FastFurnace) |
| Glodium | 1.21-2.2-neoforge | MIT | [Modrinth](https://modrinth.com/mod/glodium) / [Source](https://github.com/GlodBlock/Glodium) |
| GuideME | 21.1.22 | LicenseRef-Multiple-OSS-Licenses | [Modrinth](https://modrinth.com/mod/guideme) / [Source](https://github.com/AppliedEnergistics/GuideME/) |
| Hostile Neural Networks | 6.6.0 | MIT | [Modrinth](https://modrinth.com/mod/hostile-neural-networks) / [Source](https://github.com/Shadows-of-Fire/Hostile-Neural-Networks) |
| Knot | 9.2.0 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/knot) / [Source](https://github.com/DAQEM/Knot) |
| ME Requester | 1.21.1-1.5.1+neoforge | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/merequester) / [Source](https://github.com/AlmostReliable/merequester) |
| MEGA Cells | 4.11.0 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/mega) / [Source](https://github.com/62832/MEGACells) |
| Mekanism | 10.7.20.86 | MIT | [Modrinth](https://modrinth.com/mod/mekanism) / [Source](https://github.com/mekanism/Mekanism) |
| Mekanism Generators | 10.7.20.86 | MIT | [Modrinth](https://modrinth.com/mod/mekanism-generators) / [Source](https://github.com/mekanism/Mekanism) |
| Mekanism: Ponders | 1.0.4-1.21.1 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/mekanism-ponders) / [Source](https://github.com/a1qs/mekanism_ponders) |
| Mekanism The Factory Must Grow Compatibility | 0.4-1.21.1 | MIT | [Modrinth](https://modrinth.com/mod/mekanism-tfmg-compat) |
| MmmMmmMmmMmm | 1.21-2.1.2 | Supplementaries Team License v.1.5 | [Modrinth](https://modrinth.com/mod/mmmmmmmmmmmm) |
| Colorwheel | 1.3.3+mc1.21.1 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/colorwheel) / [Source](https://github.com/djefrey/Colorwheel) |
| KeyBind Bundles | 1.5.0 | MIT | [Modrinth](https://modrinth.com/mod/keybind-bundles) |
| Relics | 0.12.15 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/relics-mod) / [Source](https://github.com/SSKirillSS/relics) |
| Reliquified Artifacts | 1.0.13 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/reliquified-artifacts) / [Source](https://github.com/Octo-Studios/rar-compat) |
| Repeatable Trial Vaults | 1.0.3 | MIT | [Modrinth](https://modrinth.com/mod/repeatable-trial-vaults) / [Source](https://github.com/Buuz135/Repeatable-Trial-Vaults) |
| AllTheLeaks | 1.1.16+1.21.1 | MIT | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/alltheleaks) |
| FastSuite | 1.21.1-6.0.7 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/fastsuite) / [Source](https://github.com/Shadows-of-Fire/FastSuite) |
| FastWorkbench | 1.21.1-9.1.3 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/fastworkbench) / [Source](https://github.com/Shadows-of-Fire/FastWorkbench) |
| Female Gender Mod | 3.2.2 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/female-gender) / [Source](https://github.com/WildfireRomeo/WildfireFemaleGenderMod) |
| FerriteCore | 7.0.3-neoforge | MIT | [Modrinth](https://modrinth.com/mod/ferrite-core) / [Source](https://github.com/malte0811/FerriteCore) |
| Forgiving Void | 21.1.7+neoforge-1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/forgiving-void) / [Source](https://github.com/TwelveIterations/ForgivingVoid) |
| Fragmentum | 5.6.0 | LicenseRef-Obscuria-Ecosystem | [Modrinth](https://modrinth.com/mod/fragmentum) / [Source](https://github.com/ObscuriaLithium/Fragmentum) |
| FramedBlocks | 10.6.3 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/framedblocks) / [Source](https://github.com/XFactHD/FramedBlocks) |
| Friends&Foes (Forge/NeoForge) | neoforge-5.0.9+mc1.21.1 | CC-BY-NC-ND-4.0 | [Modrinth](https://modrinth.com/mod/friends-and-foes-forge) / [Source](https://github.com/Faboslav/friends-and-foes) |
| Fruits Delight | 1.2.14+2 | LGPL-2.1-only | [Modrinth](https://modrinth.com/mod/fruits-delight) / [Source](https://github.com/Minecraft-LightLand/FruitsDelight) |
| FTB Chunks | 2101.1.25 | All Rights Reserved | [FTB](https://www.feed-the-beast.com/mods) |
| FTB Essentials | 2101.1.10 | All Rights Reserved | [FTB](https://www.feed-the-beast.com/mods) |
| FTB Filter System | 21.1.5 | All Rights Reserved | [FTB](https://www.feed-the-beast.com/mods) |
| FTB Library | 2101.1.41 | All Rights Reserved | [FTB](https://www.feed-the-beast.com/mods) |
| FTB Quests | 2101.1.42 | All Rights Reserved | [FTB](https://www.feed-the-beast.com/mods) |
| FTB Ranks | 2101.1.5 | All Rights Reserved | [FTB](https://www.feed-the-beast.com/mods) |
| FTB Teams | 2101.1.12 | All Rights Reserved | [FTB](https://www.feed-the-beast.com/mods) |
| FTB Ultimine | 2101.1.16 | All Rights Reserved | [FTB](https://www.feed-the-beast.com/mods) |
| FTB XMod Compat | 21.1.15 | All Rights Reserved | [FTB](https://www.feed-the-beast.com/mods) |
| Fusion (Connected Textures) | 1.3.18-neoforge-mc1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/fusion-connected-textures) / [Source](https://github.com/SuperMartijn642/Fusion) |
| Fzzy Config | 0.7.7+fix1+1.21+neoforge | LicenseRef-TDL-M | [Modrinth](https://modrinth.com/mod/fzzy-config) / [Source](https://github.com/fzzyhmstrs/fconfig) |
| Gazebos (RPG Series) | 2.2.0+1.21.1-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/gazebos) / [Source](https://github.com/ZsoltMolnarrr/Gazebo) |
| Geckolib | 4.9.6 | MIT | [Modrinth](https://modrinth.com/mod/geckolib) / [Source](https://github.com/bernie-g/geckolib) |
| Get It Together, Drops! | v1.4 | MIT | [Modrinth](https://modrinth.com/mod/get-it-together-drops) / [Source](https://github.com/bl4ckscor3/GetItTogetherDrops) |
| Goety - The Dark Arts | 3.2.4 | MIT | [Modrinth](https://modrinth.com/mod/goety) / [Source](https://github.com/Polarice3/Goety-2) |
| Goety Cataclysm | 1.21.1-1.9.3 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/goety-cataclysm) / [Source](https://github.com/Polarice3/Goety_Cataclysm) |
| Grappling Hook Mod: Skybound | 1.1+1.21.1-neoforge | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/grapplemod-skybound) / [Source](https://github.com/weaversworkshop/grapplemod-skybound) |
| GraveStone Mod | neoforge-1.21.1-1.0.40 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/gravestone-mod) / [Source](https://github.com/henkelmax/gravestone) |
| Handcrafted | 4.0.3 | LicenseRef-Terrarium-Licence | [Modrinth](https://modrinth.com/mod/handcrafted) / [Source](https://github.com/terrarium-earth/Handcrafted) |
| Horse Expert | v21.1.0-1.21.1-NeoForge | MPL-2.0 | [Modrinth](https://modrinth.com/mod/horse-expert) / [Source](https://github.com/Fuzss/horseexpert) |
| Hybrid API [HAPI] | mc1.21.1-1.2.1-neoforge | MIT | [Modrinth](https://modrinth.com/mod/hybrid-api) / [Source](https://github.com/hybridlabs/hybrid-api) |
| Hybrid Aquatic | mc1.21.1-1.7.5-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/hybrid-aquatic) / [Source](https://github.com/hybridlabs/hybrid-aquatic) |
| Icarus | 4.8.1+NeoForge | LicenseRef-Custom | [Modrinth](https://modrinth.com/mod/icarus) / [Source](https://github.com/Up-Mods/Icarus) |
| Illager Invasion | v21.1.6-1.21.1-NeoForge | MIT | [Modrinth](https://modrinth.com/mod/illager-invasion) / [Source](https://github.com/Fuzss/illagerinvasion) |
| Immersive Armors | 1.7.7+1.21.1 | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/immersive-armors) / [Source](https://github.com/Luke100000/ImmersiveArmors) |
| Immersive Melodies | 0.8.6+1.21.1 | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/immersive-melodies) / [Source](https://github.com/Luke100000/ImmersiveMelodies) |
| Immersive Paintings | 0.8.2+1.21.1 | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/immersive-paintings) / [Source](https://github.com/Luke100000/ImmersivePaintings) |
| In Control! | 1.21-10.5.0 | MIT | [Modrinth](https://modrinth.com/mod/in-control) / [Source](https://github.com/McJtyMods/InControl) |
| Iron's Lib | 1.21.1-2.5.0 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/irons-lib) |
| Iron's Spells 'n Spellbooks | 1.21.1-3.16.5 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/irons-spells-n-spellbooks) / [Source](https://github.com/iron431/Irons-Spells-n-Spellbooks) |
| Item Obliterator | 2.3.0 | LicenseRef-AGNYA-License | [Modrinth](https://modrinth.com/mod/item-obliterator) / [Source](https://github.com/nvb-uy/item_obliterator) |
| Jade 🔍 | 15.10.6+neoforge | CC-BY-NC-SA-4.0 | [Modrinth](https://modrinth.com/mod/jade) / [Source](https://github.com/Snownee/Jade) |
| Jewelry (RPG Series) | 2.5.1+1.21.1-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/jewelry) / [Source](https://github.com/ZsoltMolnarrr/Jewelry) |
| Joy of Painting | 1.21.1-3.0.0 | GPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/joy-of-painting) / [Source](https://github.com/ercanserteli/xercamods) |
| Just Enough Effect Descriptions (JEED) | 1.21-2.3.6 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/just-enough-effect-descriptions-jeed) / [Source](https://github.com/MehVahdJukaar/JustEnoughEffectDescriptions) |
| Just Enough Items (JEI) | 19.76.1.484 | MIT | [Modrinth](https://modrinth.com/mod/jei) / [Source](https://github.com/mezz/JustEnoughItems) |
| Kotlin for Forge | 5.13.0 | LGPL-2.1-only | [Modrinth](https://modrinth.com/mod/kotlin-for-forge) / [Source](https://github.com/thedarkcolour/KotlinForForge) |
| Ksyxis | 1.4.6 | MIT | [Modrinth](https://modrinth.com/mod/ksyxis) / [Source](https://github.com/VidTu/Ksyxis) |
| KubeJS | 2101.7.2-build.381 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/kubejs) / [Source](https://github.com/KubeJS-Mods/KubeJS) |
| KubeJS Create | 2101.3.1-build.18 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/kubejs-create) / [Source](https://github.com/KubeJS-Mods/KubeJS-Create) |
| L2 Library | 3.0.11 | LGPL-2.1-only | [Modrinth](https://modrinth.com/mod/l2library) / [Source](https://github.com/Minecraft-LightLand/L2Library) |
| L_Ender's Cataclysm | 3.33 | CC-BY-NC-ND-4.0 | [Modrinth](https://modrinth.com/mod/l_enders-cataclysm) / [Source](https://github.com/lender544/new1.20.1/tree/master) |
| Leaf Me Alone | 1.1.0 | MIT | [Modrinth](https://modrinth.com/mod/leaf-me-alone) / [Source](https://github.com/NordAct/Leaf-Me-Alone) |
| Leaves Be Gone | v21.1.1-1.21.1-NeoForge | MPL-2.0 | [Modrinth](https://modrinth.com/mod/leaves-be-gone) / [Source](https://github.com/Fuzss/leavesbegone) |
| Legendary Monsters | 2.2.4 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/legendary-monsters) / [Source](https://github.com/Miauczel/Legendary-Monsters-1.21.1-NeoForge) |
| Lexiconfig | 1.4.22-novel | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/lexiconfig) / [Source](https://github.com/CodinGlitch/Lexiconfig) |
| Lionfish-API | 3.1 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/lionfish-api) / [Source](https://github.com/lender544/Lionfish-API) |
| Lithium | mc1.21.1-0.15.4-neoforge | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/lithium) / [Source](https://github.com/caffeinemc/lithium-fabric) |
| Lithostitched | 1.8.1-neoforge-21.1 | MIT | [Modrinth](https://modrinth.com/mod/lithostitched) / [Source](https://github.com/Apollounknowndev/lithostitched/) |
| Lodestone | 1.8.2 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/lodestonelib) / [Source](https://github.com/LodestarMC/Lodestone) |
| LootJS: KubeJS Addon | 1.21.1-3.7.0+neoforge | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/lootjs) / [Source](https://github.com/AlmostReliable/lootjs) |
| Lootr | 1.21.1-1.11.38.128 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/lootr) / [Source](https://github.com/noobanidus/lootr) |
| Luki's Crazy Chambers | 1.0.3+mod | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/lukis-crazy-chambers) / [Source](https://github.com/lukidon/lukis-crazy-chambers) |
| Macaw's Bridges | 3.1.2 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/macaws-bridges) / [Source](https://github.com/sketchmacaw/Bridges) |
| Macaw's Doors | 1.1.5 | MIT | [Modrinth](https://modrinth.com/mod/macaws-doors) / [Source](https://github.com/sketchmacaw/MacawsDoors) |
| Macaw's Fences and Walls | 1.2.1 | MIT | [Modrinth](https://modrinth.com/mod/macaws-fences-and-walls) / [Source](https://github.com/sketchmacaw/Fences) |
| Macaw's Furniture | 3.4.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/macaws-furniture) |
| Macaw's Holidays | 1.1.2 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/macaws-holidays) |
| Macaw's Lights and Lamps | 1.1.5 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/macaws-lights-and-lamps) |
| Macaw's Paintings | 1.1.0 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/macaws-paintings) / [Source](https://github.com/sketchmacaw/Paintings) |
| Macaw's Paths and Pavings | 1.1.1 | MIT | [Modrinth](https://modrinth.com/mod/macaws-paths-and-pavings) / [Source](https://github.com/sketchmacaw/Paths-Pavings) |
| Macaw's Roofs | 2.3.2 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/macaws-roofs) |
| Macaw's Stairs | 1.0.2 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/macaws-stairs) / [Source](https://github.com/sketchmacaw/Macaws-Stairs) |
| Macaw's Trapdoors | 1.1.5 | MIT | [Modrinth](https://modrinth.com/mod/macaws-trapdoors) / [Source](https://github.com/sketchmacaw/Trapdoors) |
| Macaw's Windows | 2.4.2 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/macaws-windows) |
| Mahou Tsukai | 1.36.32 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/mahou-tsukai) |
| Malum | 1.8.2 | LGPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/malum) / [Source](https://github.com/SammySemicolon/Malum-Mod) |
| Mechanicals Lib | 1.21.1-1.1.6 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/mechanicals-lib) / [Source](https://github.com/oierbravo/mechanicals-lib) |
| MezzConfig | 0.7.6 | MIT | [Modrinth](https://modrinth.com/mod/mezzconfig) / [Source](https://github.com/mezz/MezzConfig) |
| Minecraft SQLite JDBC | 3.53.4.0 | Apache-2.0 | [Modrinth](https://modrinth.com/mod/minecraft-sqlite-jdbc) / [Source](https://github.com/Axionize/minecraft-sqlite-jdbc) |
| Miner's Delight | 1.4.5 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/miners-delight) / [Source](https://github.com/SammySemicolon/MinersDelight) |
| Mobs of Mythology | 3.1.0 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/mobs-of-mythology) / [Source](https://github.com/thrasosc/mobs-of-mythology-mod) |
| ModernFix | 5.28.0+mc1.21.1 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/modernfix) / [Source](https://github.com/embeddedt/ModernFix) |
| Modonomicon | 1.21.1-1.123.4 | MIT AND CC-BY-4.0 | [Modrinth](https://modrinth.com/mod/modonomicon) / [Source](https://github.com/klikli-dev/modonomicon) |
| Modular Golems | 3.2.4 | LGPL-2.1-only | [Modrinth](https://modrinth.com/mod/modular-golems) / [Source](https://github.com/Minecraft-LightLand/ModularGolems) |
| Moog's Structure Lib (moogs_structures) | 4.1.1-neoforge-1.21.1 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/moogs-structure-lib) / [Source](https://github.com/FinnSetchell/MoogsStructureLib/) |
| Moonlight Lib | 1.21.1-3.9.6 | LicenseRef-LGPL-with-additional-dependency-clause | [Modrinth](https://modrinth.com/mod/moonlight) / [Source](https://github.com/MehVahdJukaar/Moonlight/tree/multi-loader) |
| More Armor Trims | 1.5.4.1-1.21.1 | GPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/more-armor-trims) / [Source](https://github.com/masik16u/More-Armor-Trims-Fabric) |
| More Delight (for Farmer's Delight) | 26.05.20a-1.21-neoforge | MIT | [Modrinth](https://modrinth.com/mod/more-delight) / [Source](https://github.com/axperty/moredelight) |
| Mowzie's Mobs | 1.8.2 | LicenseRef-Mowzies-Mobs-License | [Modrinth](https://modrinth.com/mod/mowzies-mobs) / [Source](https://github.com/BobMowzie/MowziesMobs) |
| MugCL Skin + | 0.1.0 | GPL-3.0-only | Bundled in this repository (`mods/mugclskin_plus-0.1.0+1.21.1-neoforge.jar`) |
| MugSMP Correctif | 1.2.35 | MIT | Bundled in this repository (`mods/mugsmp-correctif-1.2.35.jar`, source in `tools/correctif-equipes/`) |
| MugSMP Musique | 1.0.0 | MIT | Bundled in this repository (`mods/mugsmp-musique-1.0.0.jar`, source in `tools/musique/`, built by `python tools/build_musique.py`). Includes the AAC decoder of [lavaplayer](https://github.com/lavalink-devs/lavaplayer) 2.2.7 (Apache-2.0) |
| Mutant Monsters | v21.1.1-1.21.1-NeoForge | AGPL-3.0-only | [Modrinth](https://modrinth.com/mod/mutant-monsters) / [Source](https://github.com/Fuzss/mutantmonsters) |
| MVS - Moog's Voyager Structures | 5.2.1 | MIT | [Modrinth](https://modrinth.com/mod/moogs-voyager-structures) / [Source](https://github.com/Moog-s-Mods/MoogsVoyagerStructures) |
| My Nether's Delight | 1.10.4.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/my-nethers-delight) / [Source](https://github.com/SoyTutta/MyNethersDelight) |
| Mysterious Mountain Lib | 1.3.16-1.21.1 | MIT | [Modrinth](https://modrinth.com/mod/mmlib) / [Source](https://github.com/0999312/MMLib) |
| Naturalist | 2.0.7+1.21.1-neoforge | LicenseRef-Custom | [Modrinth](https://modrinth.com/mod/naturalist) |
| Nature's Aura | 41.10 | MIT | [Modrinth](https://modrinth.com/mod/natures-aura) / [Source](https://github.com/Ellpeck/NaturesAura) |
| Nature's Compass | 1.21.1-3.4.0-neoforge | CC-BY-NC-SA-4.0 | [Modrinth](https://modrinth.com/mod/natures-compass) / [Source](https://github.com/MattCzyr/NaturesCompass) |
| NCL Skins | 1.4.0-beta.6 | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/nclskins) / [Source](https://github.com/NaoCraftLab/nclskins) |
| Necronomicon API | 1.6.0+1.21 | MIT | [Modrinth](https://modrinth.com/mod/necronomicon) |
| NetherPortalFix | 21.1.1+neoforge-1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/netherportalfix) / [Source](https://github.com/TwelveIterations/NetherPortalFix) |
| No Chat Reports | NeoForge-1.21.1-v2.9.1 | WTFPL | [Modrinth](https://modrinth.com/mod/no-chat-reports) / [Source](https://github.com/Aizistral-Studios/No-Chat-Reports) |
| Noisium | 2.3.0+mc1.21-1.21.1 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/noisium) / [Source](https://github.com/Steveplays28/noisium) |
| Numismatics Treasury | 1.0.2 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/numismatics-treasury-auction-house) |
| Occultism | 1.21.1-neoforge-1.228.0 | MIT | [Modrinth](https://modrinth.com/mod/occultism) / [Source](https://github.com/klikli-dev/occultism) |
| Ocean's Delight | 1.0.4 | MIT | [Modrinth](https://modrinth.com/mod/oceans-delight) / [Source](https://github.com/Scouter456/Oceans_Delight) |
| oωo (owo-lib) | 0.12.15.6-beta.1+1.21 | MIT | [Modrinth](https://modrinth.com/mod/owo-lib) / [Source](https://github.com/glisco03/owo-lib) |
| Packet Fixer | 3.3.1 | MIT | [Modrinth](https://modrinth.com/mod/packet-fixer) / [Source](https://github.com/TonimatasDEV/PacketFixer) |
| Paladins & Priests (RPG Series) | 3.1.3+1.21.1-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/paladins-and-priests) / [Source](https://github.com/ZsoltMolnarrr/Paladins) |
| Particle Core | 0.3.3+1.21+neoforge | MIT | [Modrinth](https://modrinth.com/mod/particle-core) / [Source](https://github.com/fzzyhmstrs/pc) |
| Patchouli | 1.21.1-93-neoforge | CC-BY-NC-SA-3.0 | [Modrinth](https://modrinth.com/mod/patchouli) / [Source](https://github.com/VazkiiMods/Patchouli/) |
| Pehkui | 3.8.3 | MIT | [Modrinth](https://modrinth.com/mod/pehkui) / [Source](https://github.com/Virtuoel/Pehkui) |
| Pet Cemetery | 3.0.1 | LicenseRef-Abnormals-License | [Modrinth](https://modrinth.com/mod/pet-cemetery) / [Source](https://github.com/team-abnormals/pet-cemetery) |
| Ping Wheel | 1.13.0 | MIT | [Modrinth](https://modrinth.com/mod/ping-wheel) / [Source](https://github.com/LukenSkyne/Minecraft-Ping-Wheel) |
| Placebo | 1.21.1-9.9.4 | MIT | [Modrinth](https://modrinth.com/mod/placebo) / [Source](https://github.com/Shadows-of-Fire/Placebo) |
| Platform | 1.4.2 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/platform) / [Source](https://github.com/ItsBlackGear/Platform) |
| playerAnimator | 2.0.4+1.21.1-forge | MIT | [Modrinth](https://modrinth.com/mod/playeranimator) / [Source](https://github.com/KosmX/fabricPlayerAnimation) |
| Plushie Buddies | 1.0.1-neofroge-1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/plushie-buddies) |
| Polymorph+ | 1.6.0+1.21.1-neoforge | LGPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/polymorph_plus) / [Source](https://github.com/Aminoquiz/polymorph_plus) |
| Prickle | 21.1.11 | LGPL-2.1-only | [Modrinth](https://modrinth.com/mod/prickle) / [Source](https://github.com/Darkhax-Minecraft/PrickleMC) |
| Psi | 1.21.1-110-neoforge | LicenseRef-Psi-License | [Modrinth](https://modrinth.com/mod/psi) / [Source](https://github.com/VazkiiMods/Psi/) |
| Pufferfish's Skills | 0.19.2 | LicenseRef-Custom | [Modrinth](https://modrinth.com/mod/skills) / [Source](https://github.com/pufmat/skillsmod) |
| Puzzles Lib | 21.1.66 | MPL-2.0 | [Modrinth](https://modrinth.com/mod/puzzles-lib) / [Source](https://github.com/Fuzss/puzzleslib) |
| Quark | 4.1-491 | CC-BY-NC-SA-3.0 | [Modrinth](https://modrinth.com/mod/quark) / [Source](https://github.com/VazkiiMods/Quark) |
| Ranged Weapon API | 3.0.0+1.21.1-neoforge | MIT | [Modrinth](https://modrinth.com/mod/ranged-weapon-api) / [Source](https://github.com/FabricExtras/RangedWeaponAPI) |
| Regions Unexplored | 0.6.3-neoforge-21.1 | MIT | [Modrinth](https://modrinth.com/mod/regions-unexplored) / [Source](https://github.com/Apollounknowndev/RegionsUnexplored) |
| Relics (RPG Series) | 1.4.0+1.21.1-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/relics-rpg) / [Source](https://github.com/ZsoltMolnarrr/Relics) |
| Resourceful Config | 3.0.11 | MIT | [Modrinth](https://modrinth.com/mod/resourceful-config) / [Source](https://github.com/Team-Resourceful/Resourceful-Config) |
| Resourceful Lib | 3.0.12 | MIT | [Modrinth](https://modrinth.com/mod/resourceful-lib) / [Source](https://github.com/Team-Resourceful/ResourcefulLib) |
| Rhino | 2101.2.7-build.85+Rhino-1.21 | MPL-2.0 | [Modrinth](https://modrinth.com/mod/rhino) / [Source](https://github.com/KubeJS-Mods/Rhino) |
| Ribbits | 4.1.6 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/ribbits) / [Source](https://github.com/yungnickyoung/Ribbits) |
| Ritchie's Projectile Library | 2.1.2 | MIT | [Modrinth](https://modrinth.com/mod/rpl) / [Source](https://github.com/Wagers-of-Industrial-Warfare/RitchiesProjectileLib) |
| Rogues & Warriors (RPG Series) | 3.1.3+1.21.1-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/rogues-and-warriors) / [Source](https://github.com/ZsoltMolnarrr/Rogues) |
| Rotten Creatures | 1.21.1-1.1.2 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/rottencreatures) / [Source](https://github.com/teamfusion/rottencreatures) |
| Runes | 1.3.2+1.21.1-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/runes) / [Source](https://github.com/ZsoltMolnarrr/Runes) |
| Rustic Delight | 1.7.1 | MIT | [Modrinth](https://modrinth.com/mod/rustic-delight) / [Source](https://github.com/PhantomWing/RusticDelight) |
| Sable | 2.0.7+mc1.21.1 | LicenseRef-PolyForm-Shield-License-1.0.0 | [Modrinth](https://modrinth.com/mod/sable) / [Source](https://github.com/ryanhcode/sable) |
| SecretRooms-Unofficial | 1.21.1.20260702 | GPL-2.0-only | [Modrinth](https://modrinth.com/mod/secret-rooms-unofficial) |
| Secure Trade | 1.4.0 | MIT | [Modrinth](https://modrinth.com/mod/secure-trade) / [Source](https://github.com/Navielon/SecureTrade) |
| SecurityCraft | 1.10.2.1 | MIT | [Modrinth](https://modrinth.com/mod/security-craft) / [Source](https://github.com/Geforce132/SecurityCraft) |
| Separate Sable Render Distance (Create Aeronautics Addon) | 2.1.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/ssrd) / [Source](https://github.com/RanoldStranold/SSRD/tree/main/src/main/java/net/ranold) |
| ShatterLib (OctoLib) | 0.6.3.3 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/shatterbyte-lib) |
| Shield API | 2.2.0-neoforge | MIT | [Modrinth](https://modrinth.com/mod/shield-api) / [Source](https://github.com/FabricExtras/ShieldAPI) |
| Silent Gear | 4.2.6 | MIT | [Modrinth](https://modrinth.com/mod/silent-gear) / [Source](https://github.com/SilentChaos512/Silent-Gear) |
| Silent Lib | 10.6.0 | MIT | [Modrinth](https://modrinth.com/mod/silent-lib) / [Source](https://github.com/SilentChaos512/SilentLib) |
| Silent's Gems | 5.1.3 | MIT | [Modrinth](https://modrinth.com/mod/silents-gems) / [Source](https://github.com/SilentChaos512/SilentGems) |
| Simple Backups | 1.21-4.0.21 | Apache-2.0 | [Modrinth](https://modrinth.com/mod/simple-backups) / [Source](https://github.com/ChaoticTrials/SimpleBackups) |
| Simple Hats | 1.21.1-Neo-0.4.1 | LicenseRef-Multiple | [Modrinth](https://modrinth.com/mod/simple-hats) / [Source](https://github.com/fonnymunkey/SimpleHats) |
| Simple Radio | 1.21.1-4.6.7.10 | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/simple-radio) / [Source](https://github.com/CodinGlitch/SimpleRadio) |
| Simple Voice Chat | neoforge-1.21.1-2.6.22 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/simple-voice-chat) / [Source](https://github.com/henkelmax/simple-voice-chat) |
| Simply Swords | 1.70.2-1.21.1 | LicenseRef-Custom | [Modrinth](https://modrinth.com/mod/simply-swords) / [Source](https://github.com/Sweenus/SimplySwords) |
| Simply Tooltips | 0.1.5 | LicenseRef-Timefall-Development-License-1.2 | [Modrinth](https://modrinth.com/mod/simply-tooltips) / [Source](https://github.com/Sweenus/simplytooltips) |
| Skill Tree (RPG Series) | 1.6.1+1.21.1-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/skill-tree) / [Source](https://github.com/ZsoltMolnarrr/SkillTree) |
| Small Ships | 2.0.2-neoforge-1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/small-ships) |
| SmartBrainLib | 1.16.11 | MPL-2.0 | [Modrinth](https://modrinth.com/mod/smartbrainlib) / [Source](https://github.com/Tslat/SmartBrainLib) |
| Sophisticated Backpacks | 1.21.1-3.26.27.2292 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/sophisticated-backpacks) / [Source](https://github.com/P3pp3rF1y/SophisticatedBackpacks) |
| Sophisticated Backpacks Create Integration | 1.21.1-0.2.3.194 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/sophisticated-backpacks-create-integration) / [Source](https://github.com/P3pp3rF1y/SophisticatedBackpacksCreateIntegration) |
| Sophisticated Core | 1.21.1-1.5.52.2544 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/sophisticated-core) / [Source](https://github.com/P3pp3rF1y/SophisticatedCore) |
| Sophisticated Item Actions | 1.21.1-0.5.20.451 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/sophisticated-item-actions) / [Source](https://github.com/P3pp3rF1y/SophisticatedItemActions/) |
| Sophisticated JEI Index | 1.2.5 | MIT | [Modrinth](https://modrinth.com/mod/sophisticated-jei-index) / [Source](https://github.com/AmicBeam/Sophisticated-JEI-Index) |
| Sophisticated Sorter | 1.1.1 | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/sophisticated-sorter) / [Source](https://github.com/Tower-of-Sighs/SophisticatedSorter) |
| Sophisticated Storage | 1.21.1-1.6.31.2284 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/sophisticated-storage) / [Source](https://github.com/P3pp3rF1y/SophisticatedStorage) |
| Sophisticated Storage Create Integration | 1.21.1-0.1.25.260 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/sophisticated-storage-create-integration) / [Source](https://github.com/P3pp3rF1y/SophisticatedStorageCreateIntegration) |
| Sophisticated Storage in Motion | 1.21.1-0.10.40.413 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/sophisticated-storage-in-motion) / [Source](https://github.com/P3pp3rF1y/SophisticatedStorageInMotion) |
| spark | 1.10.124-neoforge | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/spark) / [Source](https://github.com/lucko/spark) |
| Sparkweave Engine | 0.510.0+NeoForge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/sparkweave) / [Source](https://github.com/Up-Mods/Sparkweave) |
| Sparse Structures | 3.0 | MIT | [Modrinth](https://modrinth.com/mod/sparsestructures) / [Source](https://github.com/MaxenceDC/sparsestructures) |
| Species | 4.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/species) / [Source](https://github.com/Peculiar-Room/Species) |
| Spell Engine | 1.10.9+1.21.1-neoforge | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/spell-engine) / [Source](https://github.com/ZsoltMolnarrr/SpellEngine) |
| Spell Power Attributes | 1.6.0+1.21.1-neoforge | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/spell-power) / [Source](https://github.com/ZsoltMolnarrr/SpellPower) |
| Spice of Life Onion | 1.5.7 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/spice-of-life-onion) / [Source](https://github.com/CreativeMD/Spice-of-Life-Onion) |
| Starter Kit | 1.21.1-9.2-fabric+forge+neo | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/starter-kit) / [Source](https://github.com/Serilum/Starter-Kit) |
| Structure Pool API | 1.2.1+1.21.1-neoforge | MIT | [Modrinth](https://modrinth.com/mod/structure-pool-api) / [Source](https://github.com/FabricExtras/StructurePoolAPI) |
| Structurify - Structure Control | 2.0.43 | CC-BY-NC-ND-4.0 | [Modrinth](https://modrinth.com/mod/structurify) / [Source](https://github.com/Faboslav/structurify) |
| SuperMartijn642's Config Lib | 1.1.8-neoforge-mc1.21 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/supermartijn642s-config-lib) / [Source](https://github.com/SuperMartijn642/SuperMartijn642sConfigLib) |
| SuperMartijn642's Core Lib | 1.1.29.1-neoforge-mc1.21 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/supermartijn642s-core-lib) / [Source](https://github.com/SuperMartijn642/SuperMartijn642sCoreLib) |
| Supplementaries | 1.21.1-4.1.8 | LicenseRef-Supplementaries-Team-License | [Modrinth](https://modrinth.com/mod/supplementaries) / [Source](https://github.com/MehVahdJukaar/Supplementaries) |
| Swing Through Grass | 1.1.0 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/swing-through-grass) |
| Tax Free Levels | 1.4.27 | MIT | [Modrinth](https://modrinth.com/mod/tax-free-levels) / [Source](https://github.com/Fourmisain/TaxFreeLevels) |
| Tectonic | 3.0.28-neoforge-21.1 | MIT | [Modrinth](https://modrinth.com/mod/tectonic) / [Source](https://github.com/Apollounknowndev/tectonic) |
| TerraBlender | 4.1.0.8 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/terrablender) / [Source](https://github.com/Glitchfiend/TerraBlender/) |
| Terralith | 2.6.2 | LicenseRef-Stardust-Labs-License | [Modrinth](https://modrinth.com/mod/terralith) / [Source](https://github.com/Stardust-Labs-MC/Terralith) |
| The Aether | 1.21.1-1.5.10-neoforge | LicenseRef-Custom | [Modrinth](https://modrinth.com/mod/aether) / [Source](https://github.com/The-Aether-Team/The-Aether) |
| The Bumblezone - NeoForge/Forge | 7.20.2+1.21.1-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/the-bumblezone) / [Source](https://github.com/TelepathicGrunt/Bumblezone) |
| The Graveyard (Fabric/Neoforge) | 4.0.1+mc1.21.1-neoforge | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/the-graveyard-fabric) / [Source](https://github.com/finallion/The_Graveyard) |
| The Twilight Forest | 4.8.3345 | LGPL-2.1 | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/the-twilight-forest) |
| The Undergarden | 0.9.7 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/the-undergarden) / [Source](https://github.com/quek04/The-Undergarden) |
| Tidal Towns | 2.0+mod | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/tidal-towns) |
| Tide 2 | 2.1.1 | MPL-2.0 | [Modrinth](https://modrinth.com/mod/tide) / [Source](https://github.com/Lightning-64/Tide-2) |
| Tinkers Construct (Unofficial port) | 1.6.1 | MIT | [Modrinth](https://modrinth.com/mod/hexa-tinkers-construct-unofficial-port) |
| Tinkers' Levelling Addon | 1.4.1-mugsmp1 | MIT | Bundled in this repository (`mods/tinkerslevellingaddon-1.4.1-mugsmp1.jar`, source in `tools/ports-tinkers/niveaux/`), ported from [Pyre540](https://modrinth.com/mod/tinkers-levelling-addon) |
| Tinkers' Planner | 1.3.0-mugsmp1 | MIT | Bundled in this repository (`mods/tconplanner-1.3.0-mugsmp1.jar`, source in `tools/ports-tinkers/planificateur/`), ported from [Hojosa](https://github.com/Hojosa/tconplanner), original by Tiffit |
| Tinkers' Weaponry | 0.0.6-mugsmp1 | MIT | Bundled in this repository (`mods/tinkersweaponry-0.0.6-mugsmp1.jar`, source in `tools/ports-tinkers/armes/`), ported from [Mrthomas20121](https://github.com/Mrthomas20121-Mods/tinkersweaponry) |
| Tips | 21.1.3 | LGPL-2.1-only | [Modrinth](https://modrinth.com/mod/tips) / [Source](https://github.com/Darkhax-Minecraft/Tips) |
| Tom's Simple Storage Mod | 2.4.2 | MIT | [Modrinth](https://modrinth.com/mod/toms-storage) / [Source](https://github.com/tom5454/Toms-Storage) |
| Tool Belt | 2.2.10 | BSD-3-Clause | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/tool-belt) |
| TorchMaster | 21.1.13-release | MIT | [Modrinth](https://modrinth.com/mod/torchmaster) / [Source](https://github.com/Xalcon/TorchMaster) |
| Towns and Towers | 1.13.11 | CC-BY-NC-SA-4.0 | [Modrinth](https://modrinth.com/mod/towns-and-towers) |
| TrashSlot | 21.1.11+neoforge-1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/trashslot) / [Source](https://github.com/TwelveIterations/TrashSlot) |
| Trimmable Tools | 2.1.1-neoforge-21.1 | MIT | [Modrinth](https://modrinth.com/mod/trimmable-tools) / [Source](https://github.com/Apollounknowndev/trimmable-tools) |
| TslatEntityStatus | 1.8.6 | MPL-2.0 | [Modrinth](https://modrinth.com/mod/tslatentitystatus) / [Source](https://github.com/Tslat/TslatEntityStatus) |
| UI Lib | 9.1.0 | Apache-2.0 | [Modrinth](https://modrinth.com/mod/ui-lib) / [Source](https://github.com/DAQEM/UILib) |
| Village Taverns (RPG Series) | 1.3.0+1.21.1-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/village-taverns) / [Source](https://github.com/ZsoltMolnarrr/Taverns) |
| VillagersTradingPlus | 1.1.1+mc1.21.1-neoforge | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/villagerstradingplus) / [Source](https://github.com/finallion/VillagersTradingPlus) |
| Visual Workbench | 21.1.2 | MPL-2.0 | [Modrinth](https://modrinth.com/mod/visual-workbench) / [Source](https://github.com/Fuzss/visualworkbench) |
| WATERFrAMES: Multimedia Displays | 3.0.0-alpha.2 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/waterframes) / [Source](https://github.com/SrRapero720/waterframes) |
| WATERMeDIA: Multimedia API | 3.0.4 | LicenseRef-Defensive-Public-Source-Non-Commercial-License-v1.0.1 | [Modrinth](https://modrinth.com/mod/watermedia) / [Source](https://github.com/WaterMediaTeam/watermedia) |
| WATERMEDIA: Binaries | 3.0.4 | LicenseRef-Defensive-Public-Source-Non-Commercial-License-v1.0.1 | [Modrinth](https://modrinth.com/mod/watermedia-binaries) |
| Waystones | 21.1.48+neoforge-1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/waystones) / [Source](https://github.com/TwelveIterations/Waystones) |
| Waystones pets addon | 0.1.1 | Apache-2.0 | [Modrinth](https://modrinth.com/mod/waystones-pets-addon) / [Source](https://github.com/ImagineForgee/Waystones-pets-addon) |
| When Dungeons Arise | 2.1.68 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/when-dungeons-arise) |
| When Dungeons Arise: Seven Seas | 1.0.4 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/when-dungeons-arise-seven-seas) |
| Wizards (RPG Series) | 3.1.3+1.21.1-neoforge | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/wizards) / [Source](https://github.com/ZsoltMolnarrr/Wizards) |
| WorldWeaver: New Dawn | 21.0.37 | MIT | [Modrinth](https://modrinth.com/mod/worldweaver-neoforge) / [Source](https://github.com/Reijin2312/WorldWeaver_Neoforge) |
| WunderLib: New Dawn | 21.0.12 | MIT | [Modrinth](https://modrinth.com/mod/wunderlib-neoforge) / [Source](https://github.com/Reijin2312/WunderLib_Neoforge) |
| Xaero's Minimap | neoforge-1.21.1-26.6.0 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/xaeros-minimap) |
| Xaero's World Map | neoforge-1.21.1-1.47.0 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/xaeros-world-map) |
| XP Tome | v2.4 | MIT | [Modrinth](https://modrinth.com/mod/xp-tome) / [Source](https://github.com/bl4ckscor3/XP-Tome) |
| YAML Config | 9.1.0 | Apache-2.0 | [Modrinth](https://modrinth.com/mod/yaml-config) / [Source](https://github.com/DAQEM/YamlConfig) |
| YDM's Weapon Master | 1.21.1+neoforge+4.2.7 | CC0-1.0 | [Modrinth](https://modrinth.com/mod/weaponmaster) |
| YetAnotherConfigLib (YACL) | 3.8.2+1.21.1-neoforge | LGPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/yacl) / [Source](https://github.com/isXander/YetAnotherConfigLib) |
| YUNG's API | 1.21.1-NeoForge-5.1.9 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/yungs-api) / [Source](https://github.com/YUNG-GANG/YUNGs-Mods) |
| YUNG's Better Desert Temples | 1.21.1-NeoForge-4.1.5 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/yungs-better-desert-temples) / [Source](https://github.com/YUNG-GANG/YUNGs-Mods) |
| YUNG's Better Dungeons | 1.21.1-NeoForge-5.1.4 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/yungs-better-dungeons) / [Source](https://github.com/YUNG-GANG/YUNGs-Mods) |
| YUNG's Better End Island | 1.21.1-NeoForge-3.1.2 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/yungs-better-end-island) / [Source](https://github.com/YUNG-GANG/YUNGs-Mods) |
| YUNG's Better Jungle Temples | 1.21.1-NeoForge-3.1.2 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/yungs-better-jungle-temples) / [Source](https://github.com/YUNG-GANG/YUNGs-Mods) |
| YUNG's Better Mineshafts | 1.21.1-NeoForge-5.1.1 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/yungs-better-mineshafts) / [Source](https://github.com/YUNG-GANG/YUNGs-Mods) |
| YUNG's Better Nether Fortresses | 1.21.1-NeoForge-3.1.5 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/yungs-better-nether-fortresses) / [Source](https://github.com/YUNG-GANG/YUNGs-Mods) |
| YUNG's Better Ocean Monuments | 1.21.1-NeoForge-4.1.2 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/yungs-better-ocean-monuments) / [Source](https://github.com/YUNG-GANG/YUNGs-Mods) |
| YUNG's Better Strongholds | 1.21.1-NeoForge-5.1.3 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/yungs-better-strongholds) / [Source](https://github.com/YUNG-GANG/YUNGs-Mods) |
| YUNG's Better Witch Huts | 1.21.1-NeoForge-4.1.1 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/yungs-better-witch-huts) / [Source](https://github.com/YUNG-GANG/YUNGs-Mods) |
| YUNG's Bridges | 1.21.1-NeoForge-5.1.1 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/yungs-bridges) / [Source](https://github.com/YUNG-GANG/YUNGs-Mods) |
| YUNG's Cave Biomes | 1.21.1-NeoForge-3.1.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/yungs-cave-biomes) / [Source](https://github.com/YUNG-GANG/YUNGs-Mods) |
| YUNG's Extras | 1.21.1-NeoForge-5.1.1 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/yungs-extras) / [Source](https://github.com/YUNG-GANG/YUNGs-Mods) |
| Yuushya Townscape | 2.2.3 | CC-BY-NC-SA-4.0 | [Modrinth](https://modrinth.com/mod/yuushya-townscape) / [Source](https://github.com/XiLaiTL/Yuushya-Townscape/) |
| Zeta | 1.1-41 | CC-BY-NC-SA-3.0 | [Modrinth](https://modrinth.com/mod/zeta) / [Source](https://github.com/VazkiiMods/Zeta) |

### Client-only

| Mod | Version | License | Link |
|---|---|---|---|
| [EMF] Entity Model Features | 3.3.17-neoforge-1.21 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/entity-model-features) / [Source](https://github.com/Traben-0/Entity_Model_Features) |
| [ETF] Entity Texture Features | 7.2.11-neoforge-1.21 | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/entitytexturefeatures) / [Source](https://github.com/Traben-0/Entity_Texture_Features) |
| Accessible Step | v2.4.0+1.21.1-neoforge | MPL-2.0 | [Modrinth](https://modrinth.com/mod/accessible-step) / [Source](https://github.com/SecretOnline/accessible-step) |
| Arid's Dimensional Resprites | 1.0 | All Rights Reserved | [Modrinth](https://modrinth.com/resourcepack/arids-dimensional-resprites) |
| Just Enough Mekanism Multiblocks | 7.21 | MIT | [Modrinth](https://modrinth.com/mod/just-enough-mekanism-multiblocks) / [Source](https://github.com/gisellevonbingen-Minecraft/JustEnoughMekanismMultiblocks) |
| Mahou Resprite | 1.0 | Apache-2.0 | [Modrinth](https://modrinth.com/resourcepack/mahou-resprite) |
| Silent Updated | 1.0 | CC-BY-NC-SA-4.0 | [Modrinth](https://modrinth.com/resourcepack/silent-updated) |
| BadOptimizations | 3.0.1 | ISC | [Modrinth](https://modrinth.com/mod/badoptimizations) / [Source](https://github.com/imthosea/BadOptimizations/) |
| Better Advancements | 0.4.3.21 | LicenseRef-Dont-Be-a-Jerk | [Modrinth](https://modrinth.com/mod/better-advancements) / [Source](https://github.com/way2muchnoise/BetterAdvancements) |
| Better Ping Display | 1.1 | MIT | [Modrinth](https://modrinth.com/mod/better-ping-display) / [Source](https://github.com/Quintinity/better-ping-display) |
| Botania Revived | 3.0.10 | [Botania License](https://botaniamod.net/license.html) | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/botania-revived) / [Source](https://github.com/Velron-Devs/Botania-Revived), unofficial port of [Botania](https://github.com/VazkiiMods/Botania) by Vazkii |
| Colorful Hearts | 10.5.9 | MIT | [Modrinth](https://modrinth.com/mod/colorful-hearts) / [Source](https://github.com/Terrails/colorful-hearts) |
| Chat Heads | 0.15.7 | MPL-2.0 | [Modrinth](https://modrinth.com/mod/chat-heads) / [Source](https://github.com/dzwdz/chat_heads) |
| Controlling | 19.0.7 | MIT | [Modrinth](https://modrinth.com/mod/controlling) / [Source](https://github.com/jaredlll08/Controlling) |
| Crash Assistant | 1.11.12 | LicenseRef-LicenseRef-KostromDan-MML-1.1.3 | [Modrinth](https://modrinth.com/mod/crash-assistant) / [Source](https://github.com/KostromDan/Crash-Assistant) |
| CreateBetterFps | 1.1.6 | MIT | [Modrinth](https://modrinth.com/mod/createbetterfps) / [Source](https://github.com/MoePus/CreateBetterFPS) |
| Default Options | 21.1.8+neoforge-1.21.1 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/default-options) / [Source](https://github.com/TwelveIterations/DefaultOptions) |
| Durability Tooltip | 1.2.0-neoforge-mc1.21 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/durability-tooltip) / [Source](https://github.com/SuperMartijn642/DurabilityTooltip) |
| Dynamic FPS | 3.11.4 | MIT | [Modrinth](https://modrinth.com/mod/dynamic-fps) / [Source](https://github.com/juliand665/Dynamic-FPS) |
| Enhanced Celestials 2: Shader Support | 2.0.0.4 | LicenseRef-All-Rights-Reserved | [Modrinth](https://modrinth.com/mod/enhanced-celestials-2-shader-support) / [Source](https://github.com/CorgiTaco-MC/Enhanced-Celestials-2) |
| Entity Culling | 1.12.3 | LicenseRef-tr7zw-Protective-License | [Modrinth](https://modrinth.com/mod/entityculling) / [Source](https://github.com/tr7zw/EntityCulling) |
| Equipment Compare | 1.3.13 | CC-BY-NC-ND-4.0 | [Modrinth](https://modrinth.com/mod/equipment-compare) / [Source](https://github.com/AHilyard/EquipmentCompare/) |
| Iceberg | 1.3.3 | CC-BY-NC-ND-4.0 | [Modrinth](https://modrinth.com/mod/iceberg) / [Source](https://github.com/AHilyard/Iceberg/) |
| ImmediatelyFast | 1.6.15+1.21.1-neoforge | LGPL-3.0-or-later | [Modrinth](https://modrinth.com/mod/immediatelyfast) / [Source](https://github.com/RaphiMC/ImmediatelyFast) |
| Iris Shaders | 1.8.14-beta.1+1.21.1-neoforge | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/iris) / [Source](https://github.com/IrisShaders/Iris) |
| Just Enough Breeding (JEBr) | 3.3.1 | MIT | [Modrinth](https://modrinth.com/mod/justenoughbreeding) / [Source](https://github.com/Christofmeg/JustEnoughBreeding) |
| Mouse Tweaks | 1.21-2.26.1-neoforge | BSD-3-Clause | [Modrinth](https://modrinth.com/mod/mouse-tweaks) / [Source](https://github.com/YaLTeR/MouseTweaks) |
| My HUD Not Yours | 1.4.1 | CC-BY-NC-SA-4.0 with modpack permission | [CurseForge](https://www.curseforge.com/minecraft/mc-mods/my-hud-not-yours-mhny) / [Source](https://github.com/CappleApple/my-hud-not-yours) |
| Searchables | 1.0.2 | MIT | [Modrinth](https://modrinth.com/mod/searchables) / [Source](https://github.com/jaredlll08/searchables) |
| Simple Discord Rich Presence | 88.0.1 | All Rights Reserved | [Modrinth](https://modrinth.com/mod/srdp) / [Source](https://github.com/nanite/Simple-Discord-Rich-Presence) |
| Sodium | mc1.21.1-0.8.15-neoforge | LicenseRef-Polyform-Shield-1.0.0 | [Modrinth](https://modrinth.com/mod/sodium) / [Source](https://github.com/CaffeineMC/sodium) |
| Sodium Extra | mc1.21.1-0.9.7+neoforge | LGPL-3.0-only | [Modrinth](https://modrinth.com/mod/sodium-extra) / [Source](https://github.com/FlashyReese/sodium-extra-fabric) |
| Spyglass Improvements | 1.5.7+mc1.21+neoforge | GPL-3.0-only | [Modrinth](https://modrinth.com/mod/spyglass-improvements) / [Source](https://github.com/juancarloscp52/spyglass-improvements) |
| Stylish Effects | v21.1.3-1.21.1-NeoForge | MPL-2.0 | [Modrinth](https://modrinth.com/mod/stylish-effects) / [Source](https://github.com/Fuzss/stylisheffects) |

### Server-only

| Mod | Version | License | Link |
|---|---|---|---|
| GriefLogger | 9.1.0 | Apache-2.0 | [Modrinth](https://modrinth.com/mod/grieflogger) / [Source](https://github.com/DAQEM/GriefLogger) |
| LuckPerms | v5.4.150-neoforge | MIT | [Modrinth](https://modrinth.com/mod/luckperms) / [Source](https://github.com/lucko/LuckPerms) |
| ServerCore | 1.5.19+1.21.1 | MIT | [Modrinth](https://modrinth.com/mod/servercore) / [Source](https://github.com/Wesley1808/ServerCore) |
| Simple Discord Link | 3.4.5 | MIT | [Modrinth](https://modrinth.com/mod/sdlink) / [Source](https://github.com/hypherionmc/sdlink) |
