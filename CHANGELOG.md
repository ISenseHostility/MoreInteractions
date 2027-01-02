# CHANGELOG

---

## 26.4.9

- ✂️ Broken shears leave an iron ingot behind, like other broken tools leave their material. Before, they dropped nothing. It's on by default, as part of `brokenToolDrops`; to change what they drop, add `"minecraft:shears -> minecraft:iron_nugget"` to `brokenToolDrops.overrides`, or `"minecraft:shears -> minecraft:air"` for nothing.
- 🧊 Punching a sulfur spike or an icicle with your bare hand hurts, like pointed dripstone already did. Part of `touchCactus`, on by default.
- 🌵 Cacti and berry bushes from other mods hurt when you punch them, and their fire and magma set you on fire, without adding them to a tag. They do when they're built on the vanilla ones, and a freshly planted bush still has no thorns. Part of `touchCactus` and `touchFire`, on by default.

## 26.3.8

- The same changes as 26.4.9 (see its changelog), except for icicles: those aren't in this Minecraft version.

## 26.2.8

- The same changes as 26.4.9 (see its changelog), except for icicles: those aren't in this Minecraft version.

## 26.1.8

- The same changes as 26.4.9 (see its changelog), except for sulfur spikes and icicles: those aren't in this Minecraft version.

## 21.1.9

- The same changes as 26.4.9 (see its changelog), except for sulfur spikes and icicles: those aren't in this Minecraft version.

## 20.1.8

- The same changes as 26.4.9 (see its changelog), except for sulfur spikes and icicles: those aren't in this Minecraft version.

## 26.4.8

- 🧱 Bricks and tiles from other mods crack too, without adding them to the list: if their mod has a cracked version, named like `cracked_ruby_bricks` for `ruby_bricks`, a pickaxe turns them into it. On by default; the new setting `crackBricks.moddedBricks` turns it off. To keep just one of them whole, add it to `crackBricks.bricks` as its own cracked version: `"examplemod:ruby_bricks -> examplemod:ruby_bricks"`.
- 🏹 Shields, bows, crossbows, fishing rods and other items you hold to use from other mods go before a pickaxe when they're in your other hand, like the vanilla ones. Before, the pickaxe cracked the bricks instead. Sneak to crack them anyway.
- 🔱 Spears in your other hand go before a pickaxe too, like tridents already did.

## 26.3.7

- The same changes as 26.4.8 (see its changelog).

## 26.2.7

- The same changes as 26.4.8 (see its changelog).

## 26.1.7

- The same changes as 26.4.8 (see its changelog).

## 21.1.8

- The same changes as 26.4.8 (see its changelog), except for the vanilla spears: those aren't in this Minecraft version.

## 20.1.7

- The same changes as 26.4.8 (see its changelog), except for the vanilla spears: those aren't in this Minecraft version.
- 🍖 Raw meat and fish from other mods can give you food poisoning too, when their mod adds them to the common raw food tags, like `forge:raw_beef` or `c:raw_meat`. Minecraft 1.21.1 and later already did this.

## 26.4.7

- 🍞 A pickaxe no longer cracks bricks when you want to eat or drink what's in your other hand. Food goes first while you can eat it, and drinks always do: when you're not hungry, the pickaxe cracks the bricks as before. Sneak to crack them anyway.
- 🏹 The same goes for a bow, crossbow, trident, fishing rod, spyglass, goat horn, ender pearl, firework rocket, boat and other things you throw or use, through the item tag `more_interactions:used_before_pickaxe`.
- 🪢 Right-clicking a sheep or chicken you're leading lets it go again, like in vanilla, also with a sword or shears in your hand. Before, the sword sheared the sheep and the shears plucked the chicken, and it stayed on the lead. Shears also cut the lead of a tied-up chicken again before they pluck it. Sneak to use the tool anyway.
- 🐢 Squids leave baby turtles alone on Peaceful, too. Before, only boats were safe there.

## 26.3.6

- The same changes as 26.4.7 (see its changelog).

## 26.2.6

- The same changes as 26.4.7 (see its changelog).

## 26.1.6

- The same changes as 26.4.7 (see its changelog).

## 21.1.7

- The same changes as 26.4.7 (see its changelog), except for cutting leads with shears: that isn't in this Minecraft version.

## 20.1.6

- The same changes as 26.4.7 (see its changelog), except for cutting leads with shears: that isn't in this Minecraft version, and neither are wind charges.

## 26.4.6

- 🧊 Squids leave boats alone that aren't in the water. Before, a squid could go after a boat you drove over ice or parked on the shore, and bite it when it got close enough.
- 🐢 Squids only hunt baby turtles that are in the water. Before, they also went after turtles on the beach.
- 🪟 Squids no longer bite through ice, glass or walls. Before, a squid that was already chasing a boat or a baby turtle could still hurt it from the other side.

## 26.3.5

- The same changes as 26.4.6 (see its changelog).

## 26.2.5

- The same changes as 26.4.6 (see its changelog).

## 26.1.5

- The same changes as 26.4.6 (see its changelog).

## 21.1.6

- The same changes as 26.4.6 (see its changelog).

## 20.1.5

- The same changes as 26.4.6 (see its changelog).

## 26.4.5

- 🛡️ A pickaxe no longer cracks bricks when you want to use what's in your other hand: raise a shield, hang a painting or item frame, place an armor stand, empty a bucket or light a fire, as usual. Before, only torches and blocks went first. Sneak to crack the bricks anyway. The new item tag `more_interactions:used_before_pickaxe` decides which items do this.
- ✂️ With a sword in your main hand and shears in your other hand, the shears now shear the sheep, without hurting it. Before, the sword did. Sneak to use the sword anyway.
- 🏰 Mods that protect land (claims) now get to refuse a click before More Interactions uses it. Before, shearing, plucking and cracking could get ahead of them, depending on the order the mods were loaded in.

## 26.3.4

- The same changes as 26.4.5 (see its changelog).

## 26.2.4

- The same changes as 26.4.5 (see its changelog).

## 26.1.4

- The same changes as 26.4.5 (see its changelog).

## 21.1.5

- The same changes as 26.4.5 (see its changelog).

## 20.1.4

- The same changes as 26.4.5 (see its changelog).

## 26.4.4

- 🎣 `brokenToolDrops.overrides` now works for everything that wears out, not just tools and weapons: `"minecraft:fishing_rod -> minecraft:string"` makes a broken fishing rod leave some string behind, and a shield, bow or flint and steel can get an entry too. Before, those entries were ignored. Without an entry they still drop nothing, and armor still needs `brokenToolDrops.armor`.
- 🛶 Squids follow the `mobGriefing` game rule: with it off, their bites only rock boats and never break them. It's on by default, so nothing changes if you didn't turn it off.
- 🌱 Punching a freshly planted sweet berry bush no longer hurts: like in vanilla, it has no thorns until it has grown a bit.

## 26.3.3

- The same changes as 26.4.4 (see its changelog).

## 26.2.3

- The same changes as 26.4.4 (see its changelog).

## 26.1.3

- The same changes as 26.4.4 (see its changelog).

## 21.1.4

- The same changes as 26.4.4 (see its changelog).

## 20.1.3

- The same changes as 26.4.4 (see its changelog).

## 26.4.3

- 🪓 A broken netherite tool drops netherite scrap now, not a whole netherite ingot. With the new `brokenToolDrops.overrides` setting you choose what any material or tool drops instead, as `"<material or tool> -> <item>"`: for example `"minecraft:iron_ingot -> minecraft:iron_nugget"`. `-> minecraft:air` drops nothing.
- 🎲 New setting `brokenToolDrops.chance`: how likely a broken tool is to drop anything (100% by default).
- 🛡️ Broken armor can drop its material too. It's off by default: turn on `brokenToolDrops.armor`.
- 🤢 Food poisoning tells you when it hits: "You got food poisoning from Raw Beef" shows above the hotbar, with a sound, so it isn't mistaken for the Hunger raw chicken gives by itself. New settings: `foodPoisoning.message` and `foodPoisoning.sound`.
- 🪶 Feathers fly when you pluck a chicken, and tufts of wool when you shear a sheep with a sword.
- 🔥 Punching a lit campfire or magma with your bare hand sets you on fire, like fire does. Punching a sweet berry bush or pointed dripstone hurts, like a cactus. Datapacks can change which blocks do this with the new block tags `more_interactions:burns_when_punched` and `more_interactions:hurts_when_punched`.

## 26.3.2

- The same changes as 26.4.3 (see its changelog).

## 26.2.2

- The same changes as 26.4.3 (see its changelog).

## 26.1.2

- The same changes as 26.4.3 (see its changelog).

## 21.1.3

- The same changes as 26.4.3 (see its changelog).

## 20.1.2

- The same changes as 26.4.3 (see its changelog).

## 21.1.2

- 🪓 Forge: a sword or tool that breaks while hitting a mob now drops its material, like on Fabric and NeoForge. Before, it dropped nothing.

## 26.3.1

- The same fixes as 26.4.1 (see its changelog).

## 26.2.1

- The same fixes as 26.4.1 (see its changelog).
- 🪓 The material a broken tool drops now comes from the tool itself: a tool that a datapack or command gave its own repair material drops that material.

## 26.4.2

- ⬆️ Ported to Minecraft 26.4.1, for Fabric, Forge and NeoForge. One jar runs on both 26.4 and 26.4.1. Balm has no 26.4.1 build yet: its 26.4 build works on both.
- Also has everything from 26.4.1 (see its changelog).

## 26.4.1

- 🔦 A pickaxe no longer cracks the bricks you want to put a torch on: with a torch or block in your off hand, it's placed as usual, like in vanilla. Sneak to crack the bricks anyway. The same goes for a lead, name tag, dye or food in your off hand when you right-click a sheep with a sword or a chicken with shears.
- 🏷️ Datapacks can take vanilla items and mobs out of the tags with `"replace": true`, for example to keep wooden swords from shearing. Before, vanilla swords, pickaxes, shears, sheep and chickens always took part.
- 🐔 A plucked chicken needs a minute to grow its feather back before it can be plucked again (new setting: `pluckFeathers.regrowSeconds`). Before, a chicken could be plucked again as soon as it had recovered from the last pluck, and with `damage = 0` without any wait at all.
- 🦑 Squids flee when they're hurt, like in vanilla, instead of biting on. Hit one and it swims off for a few seconds.
- 🛶 Squid bites no longer break boats and rafts with a chest, which spilled their cargo into the water: they only rock them. New settings: `squids.breakChestBoats`, and `squids.breakBoats` to keep bites from breaking any boat.
- 🍗 Raw chicken's own vanilla chance of Hunger (30%) now counts toward the food poisoning chance, so raw chicken is as risky as other raw food (50% by default) instead of more (65%).
- 🐟 Raw tropical fish can give food poisoning too.
- ⚙️ Mistakes in the `crackBricks.bricks` list are logged when the server starts, instead of at the first click with a pickaxe.

## 26.1.1

- The same fixes as 26.4.1 (see its changelog).
- 🪓 The material a broken tool drops now comes from the tool itself: a tool that a datapack or command gave its own repair material drops that material.

## 21.1.1

- The same fixes as 26.4.1 (see its changelog).

## 20.1.1

- The same fixes as 26.4.1 (see its changelog).

## 26.4.0

- ⬆️ Ported to Minecraft 26.4, for Fabric, Forge and NeoForge.
- ⚙️ On NeoForge the config file is `config/more_interactions-local.toml`, as NeoForge calls these configs "local" now.
- Also has everything from 26.1.0 (see its changelog).

## 26.3.0

- ⬆️ Ported to Minecraft 26.3, for Fabric, Forge and NeoForge.
- ⚙️ On NeoForge the config file is `config/more_interactions-local.toml`, as NeoForge calls these configs "local" from 26.3 on. Forge and Fabric keep `more_interactions-common.toml`.
- Also has everything from 26.1.0 (see its changelog).

## 26.2.0

- ⬆️ Ported to Minecraft 26.2, for Fabric and NeoForge. There's no Forge version, because Balm has none for 26.2.
- Also has everything from 26.1.0 (see its changelog).

## 26.1.0

Versions for Minecraft 26.x follow its numbering: 26.1.x is for Minecraft 26.1 and its hotfixes (26.1.1 and 26.1.2), 26.2.x for 26.2, and so on.

- ⬆️ Ported to Minecraft 26.1, 26.1.1 and 26.1.2 (one jar for all three) for Fabric and NeoForge, and for Forge on 26.1.1 and 26.1.2: Balm doesn't start on Forge for 26.1. Like Minecraft 26.1, it needs Java 25.
- 🪓 Broken tools drop the material they're repaired with, so copper tools now leave a copper ingot, spears their material, and a broken mace a breeze rod.
- 🏷️ Modded swords and pickaxes in the vanilla `minecraft:swords` and `minecraft:pickaxes` tags shear sheep and crack bricks without being added to this mod's tags.
- Also has everything from 21.1.0 (see its changelog).

## 21.1.0

- ⬆️ Ported to Minecraft 1.21.1.
- 🌐 Available for Fabric, Forge and NeoForge, built on [Balm](https://www.curseforge.com/minecraft/mc-mods/balm) (now required).
- 🏷️ The tags also pick up the common `c:` tags of other mods: modded shears (`c:tools/shear`), raw meat (`c:foods/raw_meat`) and raw fish (`c:foods/raw_fish`).
- Also has every new feature and fix from 20.1.0 (see its changelog).

## 20.1.0

Versions now follow the Minecraft version they're for: 20.1.x is for Minecraft 1.20.1, 21.1.x for 1.21.1.

**New**

- 🌐 Rewritten as a multi-loader mod for Fabric and Forge (the Forge version also runs on NeoForge 47.1), built on [Balm](https://www.curseforge.com/minecraft/mc-mods/balm), which is now required.
- ⚙️ New config file, `config/more_interactions-common.toml`, with a section per interaction. Your old settings aren't carried over, so check the new file after updating.
- ⚙️ New settings: food poisoning chance and duration, how long punching fire burns, cactus damage, squid bite damage, and per-interaction on/off switches for squids.
- ✂️ Shearing a sheep with a sword now shears it the vanilla way: the wool has the sheep's colour, it makes the shearing sound, and modded sheep that can be sheared work too.
- ⛏️ The new `more_interactions:is_pickaxe` item tag decides which tools crack bricks. Infested stone bricks can be cracked as well.
- 🔥 Soul fire burns too.

**Fixed**

- 🏷️ None of the mod's tags ever loaded, because they were in the wrong folder. Modded swords, shears, sheep and chickens added through the tags were ignored, and food poisoning never happened at all.
- 💥 Glow squids crashed the game when they attacked a baby turtle or a boat.
- 🦑 Squids chased faster the farther away their target was, and could shoot off at high speed. They now swim at a steady pace.
- 🦑 Squids attacked boats on Peaceful and kept going after a player left their boat or a turtle grew up. The mod also wiped any squid behaviour added by other mods.
- 🦑 Squids looked at the wrong block when fleeing at negative coordinates.
- ⚙️ The `shearWithSwordDamage` and `pluckFeathersDamage` settings did nothing.
- 🔧 Tools used for the interactions ignored Unbreaking, never broke, and lost durability in creative mode.
- 🐑 Baby sheep could be "sheared" with a sword, and chicks plucked.
- 🔁 Several interactions also ran on the client, which desynced tool durability and could show a Hunger effect you didn't really have.
- 🖱️ Clicks weren't marked as used: after cracking bricks, a block in your off hand was placed as well. The interactions also always used the main-hand item, even when you clicked with the off hand.
- 🧱 A malformed entry in the crack-bricks list crashed the game on every right-click, and a typo in a cracked block's name deleted the block. Bad entries are now skipped with a warning in the log. Cracking bricks also respects adventure mode and spawn protection now.
- 🪓 A broken tool could crash the game, and its material drop could corrupt that material in the game's recipes (anvil repairs stopped working until a restart).
- 🔥 Punching fire or a cactus could hurt you several times per punch (also when letting go of the button), and also hurt players in creative and spectator mode.
- ⚙️ The config file was loaded twice, and the boat setting had the wrong description.

