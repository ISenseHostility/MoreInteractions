<div align="center">

<img src="branding/banner.gif" alt="More Interactions" width="100%">

[![Minecraft 1.20.1 | 1.21.1 | 26.1–26.4](https://img.shields.io/badge/Minecraft-1.20.1%20%7C%201.21.1%20%7C%2026.1%E2%80%9326.4-a8e05a?style=for-the-badge&labelColor=24160f)](#installation)
[![Fabric | Forge | NeoForge](https://img.shields.io/badge/Loaders-Fabric%20%7C%20Forge%20%7C%20NeoForge-ffd453?style=for-the-badge&labelColor=24160f)](#installation)
[![Latest release](https://img.shields.io/github/v/tag/ISenseHostility/MoreInteractions?style=for-the-badge&label=Release&labelColor=24160f&color=f9a26c)](https://github.com/ISenseHostility/MoreInteractions/tags)
[![License: MIT](https://img.shields.io/badge/License-MIT-f9a26c?style=for-the-badge&labelColor=24160f)](LICENSE)

<a href="https://www.curseforge.com/minecraft/mc-mods/more_interactions"><img src="branding/badges/curseforge.png" alt="Download on CurseForge" height="40"></a>
<br>
<a href="https://fabricmc.net/use/"><img src="branding/badges/fabric.png" alt="Runs on Fabric" height="40"></a>
<a href="https://files.minecraftforge.net/"><img src="branding/badges/forge.png" alt="Runs on Forge" height="40"></a>
<a href="https://neoforged.net/"><img src="branding/badges/neoforge.png" alt="Runs on NeoForge" height="40"></a>
<a href="https://www.curseforge.com/minecraft/mc-mods/balm"><img src="branding/badges/requires-balm.png" alt="Requires Balm" height="40"></a>

[Features](#features) · [Installation](#installation) · [Configuration](#configuration) · [Tags](#tags--datapacks) · [FAQ](#faq) · [Building](#building-from-source) · [Support](#support)

</div>

<a name="about"></a>
<img src="branding/headers/about.gif" alt="About" width="100%">

**More Interactions** adds a handful of small, vanilla-style interactions to Minecraft. Things you'd expect to work, or that maybe shouldn't, but now do: shear a sheep with your sword, pluck a feather off a chicken, crack stone bricks with a pickaxe, and think twice before eating raw meat, punching a cactus or rowing over a squid.

No new blocks or items, nothing to craft or learn. Every interaction can be switched off on its own, and the tags let datapacks and modpacks decide which swords, shears, pickaxes, foods and mobs take part.

<a name="features"></a>
<img src="branding/headers/features.gif" alt="Features" width="100%">

<table>
<tr>
<td width="72"><img src="branding/features/sword-shearing.gif" alt="" width="64"></td>
<td><b>Shear sheep with a sword.</b> Right-click a sheep with a sword and it drops its wool, like with shears. It works, but the sheep takes a little damage, and the sword some durability.</td>
</tr>
<tr>
<td><img src="branding/features/feather-plucking.gif" alt="" width="64"></td>
<td><b>Pluck feathers.</b> Right-click a chicken with shears to pluck a feather off it. The chicken doesn't enjoy it either, and needs a minute to grow the feather back.</td>
</tr>
<tr>
<td><img src="branding/features/food-poisoning.gif" alt="" width="64"></td>
<td><b>Food poisoning.</b> Raw meat and fish can give you Hunger. By default there's a 50% chance per bite (raw chicken too: its own vanilla chance counts toward it), and how bad it gets follows the difficulty. A message above the hotbar tells you when it hits.</td>
</tr>
<tr>
<td><img src="branding/features/squids.gif" alt="" width="64"></td>
<td><b>Hungry squids.</b> Squids and glow squids hunt baby turtles in the water, and go after the boats of players who sail over them. Turtles on the beach and boats on land or ice are safe. Never on Peaceful, and a squid you hit swims off for a few seconds. Boats with a chest only get rocked, so your cargo stays dry.</td>
</tr>
<tr>
<td><img src="branding/features/touch-fire.gif" alt="" width="64"></td>
<td><b>Fire is hot.</b> Punch fire, a lit campfire or magma with your bare hand and you catch fire yourself. Fire and magma from other mods too.</td>
</tr>
<tr>
<td><img src="branding/features/touch-cactus.gif" alt="" width="64"></td>
<td><b>Cacti are prickly.</b> Punching a cactus, a sweet berry bush or pointed dripstone with your bare hand hurts. So do sulfur spikes (Minecraft 26.2 and later), icicles (26.4), and cacti and berry bushes from other mods. A freshly planted bush has no thorns yet.</td>
</tr>
<tr>
<td><img src="branding/features/broken-tool-drops.gif" alt="" width="64"></td>
<td><b>Broken tools leave something behind.</b> When a tool breaks, it drops one piece of its material: planks, cobblestone, an iron or gold ingot, a diamond, or netherite scrap. Shears leave an iron ingot. From Minecraft 26.1 on, copper tools drop a copper ingot, spears their material too, and a broken mace leaves a breeze rod. What each material drops, and how often, is configurable, and broken armor can drop its material too.</td>
</tr>
<tr>
<td><img src="branding/features/crack-bricks.gif" alt="" width="64"></td>
<td><b>Crack bricks.</b> Right-click stone bricks, nether bricks, deepslate bricks or tiles, or polished blackstone bricks with a pickaxe to crack them. Bricks from other mods crack too, if their mod has a cracked version. The list is configurable. A torch, block, item frame, bucket, shield or food in your other hand is used as usual: sneak to crack instead.</td>
</tr>
</table>

The interactions use tool durability the vanilla way (Unbreaking applies, nothing wears out in creative mode), respect adventure mode and spawn protection, and work with either hand. When the item in your other hand has a use of its own there (a torch, block or item frame to place, a shield to raise, food to eat, an ender pearl to throw, a bucket to empty, or shears, a lead, name tag, dye or food for the animal), it goes first, like in vanilla: sneak to use the tool instead. Leads go first too: a click lets go of an animal you're leading, and from Minecraft 26.1 on, shears cut the lead of a tied-up one.

<a name="installation"></a>
<img src="branding/headers/installation.gif" alt="Installation" width="100%">

Download the mod from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/more_interactions) and put it in your `mods` folder together with its dependencies:

| Minecraft | Loader | Also needs |
| --- | --- | --- |
| 26.4, 26.4.1 | [Fabric](https://fabricmc.net/use/) | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm), [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| 26.4, 26.4.1 | [Forge](https://files.minecraftforge.net/) or [NeoForge](https://neoforged.net/) (one jar each) | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) |
| 26.3 | [Fabric](https://fabricmc.net/use/) | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm), [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| 26.3 | [Forge](https://files.minecraftforge.net/) or [NeoForge](https://neoforged.net/) (one jar each) | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) |
| 26.2 | [Fabric](https://fabricmc.net/use/) | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm), [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| 26.2 | [NeoForge](https://neoforged.net/) (no Forge version: Balm has none for 26.2) | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) |
| 26.1, 26.1.1, 26.1.2 | [Fabric](https://fabricmc.net/use/) | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm), [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| 26.1, 26.1.1, 26.1.2 | [NeoForge](https://neoforged.net/), or [Forge](https://files.minecraftforge.net/) on 26.1.1 and 26.1.2 (Balm doesn't start on Forge for 26.1) | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) |
| 1.21.1 | [Fabric](https://fabricmc.net/use/) | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm), [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| 1.21.1 | [Forge](https://files.minecraftforge.net/) or [NeoForge](https://neoforged.net/) (one jar each) | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) |
| 1.20.1 | [Fabric](https://fabricmc.net/use/) | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm), [Fabric API](https://www.curseforge.com/minecraft/mc-mods/fabric-api) |
| 1.20.1 | [Forge](https://files.minecraftforge.net/) (the same jar also runs on NeoForge 47.1) | [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) |

For multiplayer, install it on the server and on every client. Minecraft 26.1 and later need Java 25, like the game itself.

<a name="configuration"></a>
<img src="branding/headers/configuration.gif" alt="Configuration" width="100%">

The config file is created the first time you start the game, at `config/more_interactions-common.toml` (on NeoForge for Minecraft 26.3 and later: `config/more_interactions-local.toml`, as NeoForge now calls these configs "local"). Every interaction has its own section with an `enabled` switch. Damage is in half hearts, durations in seconds.

```toml
[shearWithSword]
enabled = true
damage = 1.0

[brokenToolDrops]
enabled = true
chance = 100
armor = false
overrides = [
    "minecraft:netherite_ingot -> minecraft:netherite_scrap",
    "minecraft:iron_ingot -> minecraft:iron_nugget",
]

[crackBricks]
enabled = true
moddedBricks = true
bricks = [
    "minecraft:stone_bricks -> minecraft:cracked_stone_bricks",
    "minecraft:nether_bricks -> minecraft:cracked_nether_bricks",
    # ...
]
```

| Section | Option | Default | What it does |
| --- | --- | --- | --- |
| `shearWithSword` | `enabled` | `true` | Swords shear sheep. |
| | `damage` | `1.0` | Damage done to the sheep. |
| `pluckFeathers` | `enabled` | `true` | Shears pluck feathers from chickens. |
| | `damage` | `1.0` | Damage done to the chicken. |
| | `regrowSeconds` | `60` | How long a plucked chicken needs before it can be plucked again. |
| `foodPoisoning` | `enabled` | `true` | Raw food can give you food poisoning. |
| | `chance` | `50` | Chance per bite, in percent. Food with its own chance of Hunger (raw chicken: 30%) counts it toward this. |
| | `durationSeconds` | `20` | How long it lasts. |
| | `severity` | `AUTO` | `WEAK`, `MILD` or `SEVERE` (Hunger I, II or III). `AUTO` follows the difficulty: none on Peaceful, then weak, mild and severe on Easy, Normal and Hard. |
| | `message` | `true` | Shows "You got food poisoning from ..." above the hotbar when it hits. |
| | `sound` | `true` | Plays a sound when it hits. |
| `squids` | `attackBabyTurtles` | `true` | Squids hunt baby turtles in the water. Never on Peaceful. |
| | `attackBoats` | `true` | Squids attack the boats of players sailing over them. Boats on land or ice are left alone. |
| | `damage` | `3.0` | Damage per bite. A boat breaks when it takes more than 4 in a short time. |
| | `breakBoats` | `true` | Bites can break a boat. When `false`, or when the `mobGriefing` game rule is off, they only rock it. |
| | `breakChestBoats` | `false` | Bites can also break a boat or raft with a chest, spilling its cargo (needs `breakBoats`). |
| `touchFire` | `enabled` | `true` | Punching something hot (fire, a lit campfire, magma: the `burns_when_punched` block tag, and fire and magma from other mods) sets you on fire. |
| | `burnSeconds` | `4` | How long you burn. |
| `touchCactus` | `enabled` | `true` | Punching something prickly (a cactus, sweet berry bush, pointed dripstone, sulfur spike or icicle: the `hurts_when_punched` block tag, and cacti and berry bushes from other mods) hurts. |
| | `damage` | `2.0` | How much. |
| `brokenToolDrops` | `enabled` | `true` | Broken tools drop a piece of their material. |
| | `chance` | `100` | The chance that a broken tool drops anything, in percent. |
| | `armor` | `false` | Broken armor drops its material too. |
| | `overrides` | netherite → scrap | What drops instead of the material, as `"<material or tool> -> <item>"`. A tool's own entry wins over its material's, and `-> minecraft:air` drops nothing. Other things that wear out, like a fishing rod or a shield, drop something only with an entry of their own. Invalid entries are skipped with a warning in the log. |
| `crackBricks` | `enabled` | `true` | Pickaxes crack bricks. |
| | `moddedBricks` | `true` | Bricks and tiles from other mods crack too, when their mod has a cracked version of them, named like `cracked_ruby_bricks` (or `ruby_bricks_cracked`) for `ruby_bricks`. |
| | `bricks` | the vanilla bricks | What can be cracked, as `"<block> -> <cracked block>"`. An entry goes before what `moddedBricks` finds, and one that turns a block into itself keeps it whole. Invalid entries are skipped with a warning in the log. |

On a server, the settings for the click interactions (`shearWithSword`, `pluckFeathers` and `crackBricks`) are sent to every player who joins, so everyone plays by the server's rules.

> [!NOTE]
> Coming from version 4.0.0 or older? The config file changed. Your old settings aren't carried over, so take a look at the new file.

<a name="tags--datapacks"></a>
<img src="branding/headers/datapacks.gif" alt="Tags & datapacks" width="100%">

Which items, mobs and blocks take part is decided by tags, so a datapack or modpack can add (or, with `"replace": true`, take away) anything:

| Tag | Type | What it's for | Contains |
| --- | --- | --- | --- |
| `more_interactions:is_sword` | item | Swords that can shear sheep | `#minecraft:swords` |
| `more_interactions:is_shears` | item | Shears that can pluck chickens | shears, and modded shears through common tags |
| `more_interactions:is_pickaxe` | item | Pickaxes that can crack bricks | `#minecraft:pickaxes` |
| `more_interactions:used_before_pickaxe` | item | Items that go before a pickaxe when they're in your other hand, so a click on bricks uses them instead of cracking the bricks (blocks, food you can eat and drinks always do) | shield, bow, crossbow, trident, spears (26.1 and later), fishing rod, spyglass, goat horn, ender pearl, eye of ender, snowball, eggs, wind charge (1.21.1 and later), bottle o' enchanting, splash and lingering potions, firework rocket, boats, item frames, painting, armor stand, flint and steel, fire charge, and buckets of water, lava, fish, axolotls and tadpoles |
| `more_interactions:gives_food_poisoning` | item | Food that can give food poisoning | raw beef, porkchop, chicken, mutton, rabbit, cod, salmon and tropical fish (plus the common raw food tags of other mods: `c:foods/raw_meat` and `c:foods/raw_fish` on 1.21.1 and later, and the likes of `forge:raw_beef`, `forge:raw_fishes` and `c:raw_meat` on 1.20.1) |
| `more_interactions:is_sheep` | entity type | Mobs that can be sheared with a sword | sheep |
| `more_interactions:is_chicken` | entity type | Mobs that can be plucked | chicken |
| `more_interactions:burns_when_punched` | block | Blocks that set you on fire when punched (a block with a `lit` state, like a campfire, only while lit) | `#minecraft:fire`, `#minecraft:campfires`, magma block |
| `more_interactions:hurts_when_punched` | block | Blocks that hurt when punched (a sweet berry bush only once it has thorns) | cactus, sweet berry bush, pointed dripstone (on 26.2 and later `#minecraft:speleothems`: also sulfur spikes, and icicles on 26.4) |

The tags live in `data/more_interactions/tags/items/`, `.../entity_types/` and `.../blocks/` on 1.20.1, and in `tags/item/`, `tags/entity_type/` and `tags/block/` on 1.21.1 and later. To let a modded sword shear sheep on 1.21.1 or later, for example:

```json
// data/more_interactions/tags/item/is_sword.json
{
  "replace": false,
  "values": ["examplemod:ruby_sword"]
}
```

The tags decide for every vanilla item, mob and block, so `"replace": true` can take any of them out, for example to keep wooden swords from shearing. Swords, shears and pickaxes from other mods are recognised even without these tags: on 1.20.1 and 1.21.1 when they extend the vanilla item classes, and from 26.1 on when they're in the vanilla `minecraft:swords` or `minecraft:pickaxes` tag (shears: when they extend the vanilla shears). The same goes for modded sheep and chickens that extend the vanilla ones, for modded fire, magma, cacti and sweet berry bushes that do, and for modded fishing rods and items you hold to use, like shields and bows, which go before a pickaxe. Those that are recognised by their class take part even when they're left out of a tag. Modded sheep that can be sheared the vanilla way drop their own wool; any other mob in `is_sheep` drops white wool.

<a name="compatibility"></a>
<img src="branding/headers/compatibility.gif" alt="Compatibility" width="100%">

- **Modded tools and mobs:** see [Tags & datapacks](#tags--datapacks).
- **Modded bricks:** they crack when their mod has a cracked version of them (see `crackBricks.moddedBricks`).
- **Modded fire, magma, cacti and berry bushes:** they burn or hurt when punched, like the vanilla ones, when they're built on those. Anything else can be added to the `burns_when_punched` and `hurts_when_punched` tags.
- **Land claims and protection:** mods that protect land get to refuse a click first. Where they do, nothing gets sheared, plucked or cracked.
- **Other squid mods:** More Interactions adds its hunting behaviour next to the squid's own, so behaviour from vanilla and other mods stays in place.
- **Existing worlds:** nothing is added to the world, so the mod can be added to or removed from a world at any time.

Found a mod that doesn't get along? Please [open an issue](https://github.com/ISenseHostility/MoreInteractions/issues).

<a name="faq"></a>
<img src="branding/headers/faq.gif" alt="FAQ" width="100%">

**Can I turn off a single interaction?**
Yes, every interaction has its own `enabled` setting (for squids: `attackBabyTurtles` and `attackBoats`).

**Squids keep breaking my boat!**
Squids only go for players in boats on the water, never on Peaceful, and stop as soon as you get out or reach land. They can't bite through ice or walls. Hit one and it swims off for a few seconds. Boats with a chest only get rocked, unless `squids.breakChestBoats` is on, and with `squids.breakBoats` set to `false`, or the `mobGriefing` game rule off, no boat breaks at all. Set `squids.attackBoats` to `false` if you'd rather sail in peace.

**My pickaxe cracks the bricks I want to put a torch on.**
Hold the torch in your off hand: it's placed as usual. Sneak to crack the bricks instead.

**My pickaxe doesn't crack bricks while I hold a shield or food.**
What's in your off hand goes first (food only while you can eat it). Sneak to crack the bricks. To let the pickaxe go first instead, take shields out of the `more_interactions:used_before_pickaxe` item tag with a datapack (this works for vanilla items; shields from other mods always go first).

**Does food poisoning happen in creative mode?**
No. It also never happens on Peaceful with the default `AUTO` severity.

**A broken netherite tool used to give back a netherite ingot.**
That was a lot for one broken tool, so it now drops netherite scrap. To get the ingot back, remove the netherite line from `brokenToolDrops.overrides`.

**Can a broken fishing rod or shield drop something too?**
Yes, give it a line of its own in `brokenToolDrops.overrides`, like `"minecraft:fishing_rod -> minecraft:string"`.

**Can I make other blocks crackable?**
Yes, add a line like `"examplemod:clean_bricks -> examplemod:cracked_bricks"` to `crackBricks.bricks`. Bricks and tiles from other mods that have a cracked version named after them, like `cracked_ruby_bricks` for `ruby_bricks`, work without one. The block's other properties (like which way stairs face) are kept.

<a name="building-from-source"></a>
<img src="branding/headers/building.gif" alt="Building from source" width="100%">

Each Minecraft version is its own Gradle project in this repository. 1.20.1 and 1.21.1 need JDK 21 to run Gradle; the 1.20.1 project still compiles for Java 17, with a JDK 17 Gradle finds on your machine or downloads. The 26.x projects (one per drop, each also covering its hotfixes) need JDK 25, and run Gradle 9.9 through the wrapper.

```bash
git clone https://github.com/ISenseHostility/MoreInteractions.git
cd MoreInteractions/26.4
./gradlew build
```

The jars end up in `fabric/build/libs`, `forge/build/libs` and `neoforge/build/libs` (as far as the version has that loader: 1.20.1 has no NeoForge, 26.2 no Forge).

**Smoke tests**

Every version can test itself on a real dedicated server. A build with `-Psmoketest` adds a self-test that starts with the server: it shears a sheep with a sword, plucks a chicken, cracks bricks, checks that a torch, shield, item frame, food, shears or wheat in the off hand goes first, that a click still lets go of an animal on a lead and that a mod that protects land can refuse a click, breaks worn tools, punches a cactus, spikes and fire, tries the damage settings at 0 and a `crackBricks` list with mistakes in it, cracks the bricks and punches the cactus and fire of a pretend other mod, eats raw beef and lets squids hunt a baby turtle and sailors' boats (but not a turtle out of the water, or anything behind ice or glass), then logs `[smoketest] PASS` or `FAIL` per check and stops the server. These jars are named `*-smoketest.jar` and refuse to be published. To build one and run it on a fresh server (needs internet access):

```bash
.github/scripts/run-smoketest.sh 26.4 neoforge
```

The script takes the loader, Balm and Fabric API versions from the project's `gradle.properties`; `MINECRAFT`, `LOADER_VERSION`, `BALM_VERSION` and `FABRIC_API_VERSION` override them, for example to test an older hotfix. The server runs on the Java its Minecraft version is made for (17 for 1.20.1, 21 for 1.21.1, 25 for 26.x), taken from `JAVA_HOME_17_X64`, `JAVA_HOME_21_X64` or `JAVA_HOME_25_X64` when they're set, or else from `JAVA_HOME`. The [smoketest](.github/workflows/smoketest.yml) workflow runs it for every version and loader, and publish-release runs it before every release.

**Releasing**

Releases go to CurseForge through the [publish-release](.github/workflows/publish-release.yml) workflow:

1. One-time setup: add the `CURSEFORGE_TOKEN` repository secret, and the project id as the `CURSEFORGE_PROJECT_ID` repository variable (or as `curseforge_project_id` in each `gradle.properties`).
2. Raise `version` in the `gradle.properties` of each Minecraft version to release (`1.20.1/`, `1.21.1/`, `26.1/` ...), and add a `## <version>` section with the notes to [CHANGELOG.md](CHANGELOG.md).
3. Run **publish-release** from the Actions tab. It checks everything first and runs the smoke tests of every version and loader it is about to publish. Only when they all pass does it build and upload every loader, and tag the commit with a GitHub release holding the jars. If an upload fails, run it again with only the loaders that failed.
4. When the description changed, paste [curseforge.html](curseforge.html) into the CurseForge project's description editor (HTML mode): CurseForge has no API for it.

To publish locally instead, set the `CURSEFORGE_TOKEN` environment variable and run `./gradlew :fabric:curseforge` (or `forge`, `neoforge`) in a version folder.

**Project layout**

| Path | What's in it |
| --- | --- |
| [`1.20.1/`](1.20.1) | Minecraft 1.20.1: `common`, `fabric` and `forge` |
| [`1.21.1/`](1.21.1) | Minecraft 1.21.1: `common`, `fabric`, `forge` and `neoforge` |
| [`26.1/`](26.1), [`26.3/`](26.3), [`26.4/`](26.4) | Minecraft 26.1 (and 26.1.1, 26.1.2), 26.3 and 26.4 (and 26.4.1): `common`, `fabric`, `forge` and `neoforge` |
| [`26.2/`](26.2) | Minecraft 26.2: `common`, `fabric` and `neoforge` |
| `*/common/` | All the gameplay code, the config, the tags and the shared mixins, and the smoke test (in `src/smoketest`) |
| `*/fabric/`, `*/forge/`, `*/neoforge/` | Entrypoints that hand each loader's events to the common code |
| [`branding/`](branding) | Logo, icon, banner, headers, feature tiles and badges, drawn in code ([how to render them](branding/README.md)) |
| [`.github/workflows/`](.github/workflows) | Builds every pull request, runs the smoke tests, and publishes releases to CurseForge |
| [`CHANGELOG.md`](CHANGELOG.md), [`curseforge.html`](curseforge.html) | Release notes and the CurseForge mod page |

<a name="changelog"></a>
<img src="branding/headers/changelog.gif" alt="Changelog" width="100%">

See [CHANGELOG.md](CHANGELOG.md) for what changed in every version.

<a name="support"></a>
<img src="branding/headers/support.gif" alt="Support" width="100%">

Bugs, crashes and ideas go to the [issue tracker](https://github.com/ISenseHostility/MoreInteractions/issues). Please include your Minecraft version, mod loader and a log if something crashed.

More Interactions is © ISenseHostility and released under the [MIT License](LICENSE).

<img src="branding/footer.gif" alt="Have fun out there!" width="100%">
