<p align="center"><img src="https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/banner.png" alt="More Interactions" width="100%"></p>

<p align="center">
<a href="https://fabricmc.net/use/"><img src="https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/badges/fabric.png" alt="Runs on Fabric" height="40"></a>
<a href="https://files.minecraftforge.net/"><img src="https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/badges/forge.png" alt="Runs on Forge" height="40"></a>
<a href="https://neoforged.net/"><img src="https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/badges/neoforge.png" alt="Runs on NeoForge" height="40"></a>
<a href="https://modrinth.com/mod/balm"><img src="https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/badges/requires-balm.png" alt="Requires Balm" height="40"></a>
<a href="https://github.com/ISenseHostility/MoreInteractions"><img src="https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/badges/github.png" alt="Source on GitHub" height="40"></a>
</p>

<p align="center"><b>Shear with swords, pluck chickens, crack bricks. And maybe don't punch that cactus.</b></p>

**More Interactions** adds a handful of small, vanilla-style interactions to Minecraft. Things you'd expect to work, or that maybe shouldn't, but now do: shear a sheep with your sword, pluck a feather off a chicken, crack stone bricks with a pickaxe, and think twice before eating raw meat, punching a cactus or rowing over a squid.

No new blocks or items, nothing to craft or learn. Every interaction can be switched off on its own.

![Features](https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/headers/features.png)

| | Interaction |
| :---: | --- |
| <img src="https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/features/sword-shearing.png" alt="" width="64"> | **Shear sheep with a sword.** Right-click a sheep with a sword and it drops its wool, like with shears. It works, but the sheep takes a little damage, and the sword some durability. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/features/feather-plucking.png" alt="" width="64"> | **Pluck feathers.** Right-click a chicken with shears to pluck a feather off it. The chicken doesn't enjoy it either, and needs a minute to grow the feather back. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/features/food-poisoning.png" alt="" width="64"> | **Food poisoning.** Raw meat and fish can give you Hunger. By default there's a 50% chance per bite, and how bad it gets follows the difficulty. A message above the hotbar tells you when it hits. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/features/squids.png" alt="" width="64"> | **Hungry squids.** Squids and glow squids hunt baby turtles, and go after the boats of players who sail over them. Never on Peaceful, and a squid you hit swims off for a few seconds. Boats with a chest only get rocked, so your cargo stays dry. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/features/touch-fire.png" alt="" width="64"> | **Fire is hot.** Punch fire, a lit campfire or magma with your bare hand and you catch fire yourself. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/features/touch-cactus.png" alt="" width="64"> | **Cacti are prickly.** Punching a cactus, a sweet berry bush or pointed dripstone with your bare hand hurts. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/features/broken-tool-drops.png" alt="" width="64"> | **Broken tools leave something behind.** When a tool breaks, it drops one piece of its material: planks, cobblestone, an iron or gold ingot, a diamond, or netherite scrap. From Minecraft 26.1 on, copper tools drop a copper ingot, spears their material too, and a broken mace leaves a breeze rod. What each material drops, and how often, is configurable, and broken armor can drop its material too. |
| <img src="https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/features/crack-bricks.png" alt="" width="64"> | **Crack bricks.** Right-click stone bricks, nether bricks, deepslate bricks or tiles, or polished blackstone bricks with a pickaxe to crack them. The list is configurable. A torch or block in your other hand is placed as usual: sneak to crack instead. |

The interactions use tool durability the vanilla way (Unbreaking applies, nothing wears out in creative mode), respect adventure mode and spawn protection, and work with either hand. When the item in your other hand has a use of its own there (a torch or block to place, or a lead, name tag, dye or food for the animal), it goes first, like in vanilla: sneak to use the tool instead.

![Installation](https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/headers/installation.png)

1. Install [Fabric](https://fabricmc.net/use/), [Forge](https://files.minecraftforge.net/) or [NeoForge](https://neoforged.net/) for Minecraft 1.20.1, 1.21.1, 26.1 (and 26.1.1, 26.1.2), 26.2, 26.3 or 26.4 (and 26.4.1). On 1.20.1 the Forge version also runs on NeoForge. There's no Forge version for 26.2, and on 26.1 Forge only works from 26.1.1: Balm doesn't run there. Minecraft 26.1 and later need Java 25.
2. Download [**Balm**](https://modrinth.com/mod/balm) (required on every loader) and, on Fabric, [**Fabric API**](https://modrinth.com/mod/fabric-api).
3. Put More Interactions and its dependencies in your `mods` folder.
4. Playing multiplayer? Install it on the server and on every client.

![Configuration](https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/headers/configuration.png)

The config file is created the first time you start the game, at `config/more_interactions-common.toml` (on NeoForge for 26.3 and later: `config/more_interactions-local.toml`). Every interaction has its own section with an `enabled` switch. Damage is in half hearts, durations in seconds.

| Section | Option | Default | What it does |
| --- | --- | --- | --- |
| `shearWithSword` | `enabled` / `damage` | `true` / `1.0` | Swords shear sheep, and how much that hurts the sheep. |
| `pluckFeathers` | `enabled` / `damage` / `regrowSeconds` | `true` / `1.0` / `60` | Shears pluck chickens, how much that hurts the chicken, and how long until it can be plucked again. |
| `foodPoisoning` | `enabled` / `chance` / `durationSeconds` / `severity` | `true` / `50` / `20` / `AUTO` | Food poisoning from raw food. Severity is `WEAK`, `MILD` or `SEVERE` (Hunger I to III); `AUTO` follows the difficulty. |
| `squids` | `attackBabyTurtles` / `attackBoats` / `damage` | `true` / `true` / `3.0` | Squids hunting turtles and boats, and how hard they bite. |
| `squids` | `breakBoats` / `breakChestBoats` | `true` / `false` | Whether bites can break boats, and boats with a chest. Otherwise they only rock them. |
| `touchFire` | `enabled` / `burnSeconds` | `true` / `4` | Punching fire sets you on fire, and for how long. |
| `touchCactus` | `enabled` / `damage` | `true` / `2.0` | Punching a cactus hurts, and how much. |
| `brokenToolDrops` | `enabled` | `true` | Broken tools drop a piece of their material. |
| `crackBricks` | `enabled` / `bricks` | `true` / the vanilla bricks | Pickaxes crack bricks. Add your own as `"<block> -> <cracked block>"`. |

Coming from version 4.0.0 or older? The config file changed, so take a look at the new one.

![Tags & datapacks](https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/headers/datapacks.png)

Which items and mobs take part is decided by tags, so datapacks and modpacks can add their own:

- `more_interactions:is_sword`, `is_shears` and `is_pickaxe` (items): the tools for shearing, plucking and cracking.
- `more_interactions:gives_food_poisoning` (items): the food that can make you sick.
- `more_interactions:is_sheep` and `is_chicken` (entity types): the mobs you can shear and pluck.

Swords, shears and pickaxes from other mods are usually recognised without any changes. The tags decide for every vanilla item and mob, so `"replace": true` can also take them out, for example to keep wooden swords from shearing.

![FAQ](https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/headers/faq.png)

**Can I turn off a single interaction?**
Yes, every interaction has its own setting.

**Squids keep breaking my boat!**
Squids only go for players in boats, never on Peaceful, and stop as soon as you get out. Hit one and it swims off for a few seconds. Boats with a chest only get rocked, and with `squids.breakBoats` set to `false` no boat breaks at all. Set `squids.attackBoats` to `false` if you'd rather sail in peace.

**My pickaxe cracks the bricks I want to put a torch on.**
Hold the torch in your off hand: it's placed as usual. Sneak to crack the bricks instead.

**Does food poisoning happen in creative mode?**
No. It also never happens on Peaceful with the default `AUTO` severity.

![Support](https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/headers/support.png)

Bugs, crashes and ideas go to the [issue tracker](https://github.com/ISenseHostility/MoreInteractions/issues). Please include your Minecraft version, mod loader and a log if something crashed.

<p align="center"><img src="https://raw.githubusercontent.com/ISenseHostility/MoreInteractions/HEAD/branding/footer.png" alt="Have fun out there!" width="100%"></p>
