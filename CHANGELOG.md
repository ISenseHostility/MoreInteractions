# CHANGELOG

---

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

