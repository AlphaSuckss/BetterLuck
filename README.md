# Better Luck

A NeoForge 1.21.1 mod that makes the **Luck** attribute actually do something. Better Luck is based on
[Useful Luck](https://www.curseforge.com/minecraft/mc-mods/useful-luck) by azukaar (MIT). It keeps Useful Luck's
extra loot rolls and adds luck support for **Overgeared**, **Locks Reforged** and **MineVegas Casino**.

Anything that changes your luck counts: Luck and Bad Luck potions, gear and other mods.

Every number below can be changed in the config (see [Config](#config)).

## Loot (from Useful Luck)

Luck gives extra rolls of the loot table:

| Loot | Default |
|---|---|
| Chests, barrels and other containers | 1 extra roll per luck point |
| Mobs killed by a player | a 10% chance of an extra roll for every 2 luck |
| Ores mined with Fortune | a 60% chance of an extra roll per luck point, sometimes (10/20/30% at Fortune I/II/III) |
| Fishing | off by default, since vanilla luck already helps fishing |

Like Useful Luck, your first luck point does nothing and every point after it counts. You can change that with
`luckOffset`.

What changed from Useful Luck:

- **Extra rolls use the original roll's details.** Mob, block and fishing tables now get the killer, the tool and
  the position. Useful Luck rolled every table as if it were a chest.
- **No more lost items.** When merged stacks go over the stack size, Better Luck splits them into more stacks.
  Useful Luck threw the extra away.
- **Optional enchantment upgrade.** Luck can raise one enchantment on enchanted loot by a level. Off by default.
- **Everything is in the config.** The item blacklist, a loot table blacklist and each loot type's numbers are all
  there. Datapacks can still override the loot modifier files in `data/betterluck/loot_modifiers/`, and a number
  given in the JSON wins over the config.

## Overgeared

| Feature | Default |
|---|---|
| Forging minigame: wider perfect and good zones | +0.5 perfect / +1 good per luck, up to +4 / +8 |
| Forged item comes out one quality tier higher | 2% per luck, up to 20% |
| Item at zero durability survives as Broken instead of shattering | 3% per luck, up to 50% |
| Looted Overgeared gear rolls one quality tier higher | 3% per luck, up to 30% |

Quality bumps stop at Perfect unless you turn on `bumpToMasterwork`. Blueprint and ingredient limits still apply.

**Not included: quality on villager trades.** Overgeared picks trade quality when the villager's offers are made,
before any player is there, so there's no luck to read.

## Locks Reforged

| Feature | Default |
|---|---|
| A wrong pin costs your pick no durability | 3% per luck, up to 40% |
| A wrong pin that would break your pick is forgiven | 5% per luck, up to 50% |
| Picking with an empty hand: a wrong pin doesn't reset your progress | 4% per luck, up to 40% |
| Locks and picks found in loot get an enchantment raised a level | 5% per luck, up to 50% |

## MineVegas Casino

Luck raises your win chance at roulette, the slot machine, the fortune wheel, plinko and duck derby. The default is
+1 percentage point per luck, up to +10. In blackjack, luck makes the shoe favour you (+4 bias per luck, up to +30).
Each game can be turned off on its own.

If the server never set a machine's odds, MineVegas plays it at plain random. Better Luck then starts from the
game's natural odds and adds your luck to them. You can turn this off with `applyToUnsetOdds`, so luck only counts
where odds are set.

## Bad luck

With `negativeLuckPenalties` on (the default), bad luck works against you in the compat features. You get worse
casino odds, narrower forging zones, a chance of a lower forged or looted quality, a higher break chance and double
pick wear. Bad luck never takes loot away.

## Config

The config is a per-world server config: `config/betterluck-server.toml`, synced to players when they join. You can
edit it three ways:

- **In game:** Mods > Better Luck > Config. This works in singleplayer. On a dedicated server, NeoForge doesn't let
  players edit the server's config, so edit the file there instead.
- **In the file:** changes are picked up while the game is running.
- **With a datapack**, for which loot tables each loot type covers.

Every chance has a "per luck" value and a cap. Each mod's section has its own on/off switch. Each compat feature only
runs when its mod is installed. `debug.logLuckRolls` logs every luck calculation, for testing.

## Requirements

- Minecraft 1.21.1, NeoForge 21.1.168 or newer.
- Optional: Overgeared, Locks Reforged, MineVegas Casino.
- Don't install it alongside Useful Luck. Better Luck already does everything Useful Luck does.

## Credits and license

- Based on Useful Luck by azukaar, MIT License.
- Overgeared, Locks Reforged and MineVegas Casino belong to their authors. Better Luck includes no code from them; it
  only hooks into them when they're installed.
- Better Luck is MIT licensed. See [LICENCE](LICENCE).

## Building

Put the three compat jars in `libs/` to build with compat (the file names are listed in `build.gradle`). Without
them, the mod builds without the compat code. `gradlew build` puts the jar in `build/libs/`.
