<img src="src/main/resources/betterluck.png" alt="" width="96" height="96" align="right" />

# Better Luck

A NeoForge 1.21.1 mod that makes the **Luck** attribute actually do something. Better Luck is based on
[Useful Luck](https://www.curseforge.com/minecraft/mc-mods/useful-luck) by azukaar (MIT). It keeps Useful Luck's
extra loot rolls and adds luck support for **Overgeared**, **Locks Reforged**, **MineVegas Casino**, **Cobblemon**,
**Farmer's Delight**, **Bountiful**, **Kingdoms: Villager Retaliation**, **Iron's Spells 'n Spellbooks**, **Relics**,
**Tensura: Reincarnated**, **Ice and Fire**, **Ex Deorum**, **The Aether**, **Everflame Core**, **Curios** and **Accessories**. Luck also helps at the enchanting table, in archaeology, with trial spawners and with
villager prices, and it can show your luck on screen.

Anything that changes your luck counts: Luck and Bad Luck potions, gear and other mods.

Every number below can be changed in the config (see [Config](#config)). The full docs, with every setting, are at
https://alphasuckss.github.io/BetterLuck-Docs/.

## Loot (from Useful Luck)

Luck gives extra rolls of the loot table:

| Loot | Default |
|---|---|
| Chests, barrels and other containers | 1 extra roll per luck point |
| Mobs killed by a player | a 10% chance of an extra roll for every 2 luck; bosses drop at most 2 of each one-of-a-kind item |
| Ores mined with Fortune | a 60% chance of an extra roll per luck point, sometimes (10/20/30% at Fortune I/II/III); never with Silk Touch |
| Fishing | off by default, since vanilla luck already helps fishing |
| Quest rewards rolled from a loot table with your luck | 1 extra roll for every 2 luck, 25% each |
| Trial spawner rewards | 1 extra roll for every 2 luck, 50% each; never extra trial keys |
| Bartering with piglins and Deep Ones | a 10% chance of an extra roll for every 2 luck |
| Loot boxes, treasure balloons and Incursions' victory loot | 1 extra roll for every 2 luck, 50% each |
| Breakable loot pots from mods | 1 extra roll for every 2 luck, 50% each |

The fishing setting also covers Aquaculture's lava and nether fishing, and Tide's bonus catches.

Chest loot covers any loot you get by opening a container or breaking a decorated pot, whatever the loot table is
called: chests, barrels, pots, dispensers, minecarts with chests and Lootr's containers, from vanilla or any mod. That
takes in structure mods that name their chest tables their own way, such as Luki's Grand Capitals, Jaki's villages,
Dwarf's Tyranny, Villages & Pillages and Supplementaries' galleon chests and safes. A pot uses the luck of whoever broke
it. A pot holds one item and a chest can fill up, so whatever doesn't fit drops beside it instead of being lost.
`anyContainer = false` in `[loot.chests]` turns this off.

Tables in a `chests/` or `barrels/` folder also count however they're rolled, and so do structure mods that roll their
chest tables in other ways: Moog's Temples Reimagined, Moog's Mineshafts Reimagined, Moog's Bountiful Structures,
Sunken Spires, Luki's Crazy Chambers' boss rewards, ShellBound for Airship's barrels, Moog's Voyager Structures,
Structory, the King's Tribute bag from Kings & Monsters, and most of The Twilight Forest's structure chests and barrels.
Suspicious sand and gravel are left alone: brushing has its own bonus (below).

A beaten trial spawner throws out one reward for each player who fought. Each reward now uses that player's luck,
in vanilla trial chambers and in any mod's trial spawners (Moog's Mineshafts, Sunken Spires and others). Extra rolls
never add trial keys or ominous trial keys, so you can't open more vaults than usual. What a vault gives you does get
chest luck, like any chest.

Bartering uses the luck of whoever threw the gold to the piglin or handed it over. Gold from a dispenser or hopper
barters as usual, so automatic barter farms don't change. Legionary's bone bartering counts too, and so do The Sift's
Singer and Alex's Caves' Deep Ones, with the luck of whoever put the pearl on the altar.

Loot boxes are Aquaculture's box, lockbox and treasure chest, with the luck of whoever opens them, and the Neptune's
Bounty chest, which is filled with the luck of whoever fishes it up. Treasure Balloons' loot uses the luck of whoever
pops the balloon.

Loot pots are Supplementaries' urns, Better Archeology's loot vases and The Beyond's amphoras, with the luck of whoever
breaks them. Silk Touch still gives you the one pot, never a copy.

Bosses (mobs in the shared `c:bosses` tag: the Wither, L_Ender's Cataclysm's and The Twilight Forest's bosses, and
other mods' that use the tag) still get extra rolls of stackable drops like ingots, scales and materials, but a boss
never drops more than 2 of an unstackable one: a boss weapon, scepter, egg or music disc. `bossUniqueLimit` in
`[loot.entities]` changes that; 1 means luck never adds a second one. Better Luck also counts bosses that aren't in that
tag: The Frozen Dominion's, Echoes of Horizon's, Arkane Domains' and Legendary Monsters', Craft of the Wild's taluses, the
Ogre Lord, the Queen of Orchid, the Skeleton Dwarf King, Goblin's Tyranny's leader and champion and The Sift's Monarch.
Datapacks can add more to the `betterluck:bosses` entity tag.

Like Useful Luck, your first luck point does nothing and every point after it counts. You can change that with
`luckOffset`. One roll never gets more than 64 extra rolls (`maxExtraRolls`), however high the luck.

What changed from Useful Luck:

- **Extra rolls use the original roll's details.** Mob, block and fishing tables now get the killer, the tool and
  the position. Useful Luck rolled every table as if it were a chest.
- **No more lost items.** When merged stacks go over the stack size, Better Luck splits them into more stacks.
  Useful Luck threw the extra away.
- **Optional enchantment upgrade.** Luck can raise one enchantment on enchanted loot by a level. Off by default.
- **Everything is in the config.** The item blacklist, a loot table blacklist and each loot type's numbers are all
  there. Datapacks can still override the loot modifier files in `data/betterluck/loot_modifiers/`, and a number
  given in the JSON wins over the config.

## Enchanting table

When you enchant something at an enchanting table, luck may raise one of its new enchantments by a level: 3% per luck,
up to 30%. That stops at each enchantment's max level.

A separate roll can take an enchantment that came out at its max **past it**, such as Sharpness VI: 1% per luck, up to
10%. By default that's one level at most. Modpacks can raise `maxLevelsPastMax` (up to 10): then each success rolls the
same chance again for another level, so every further level is rarer. Curses and one-level enchantments like Mending or
Silk Touch are never raised. Turn it off with `overMax = false` in `[enchanting]`. Enchanted loot (`[loot.enchantUpgrade]`, off by default)
has the same roll with its own settings.

This also works with tables from mods that report enchanting the vanilla way, such as Apothic Enchanting.

## Villager trades

While you trade with a villager, luck takes a share off each trade's price, like a smaller Hero of the Village: 2% per
luck, up to 20%. It adds on top of Hero of the Village, reputation and items like Artifacts' Villager Hat.

Wandering traders and Visiting Villagers' visitors get the same discount while you trade with them, and their prices go
back to normal when you stop. `wanderingTraders = false` in `[villagers]` leaves them alone. Villager Overhaul sets
villager prices again while you trade; Better Luck keeps the discount on top of what it sets.

## Archaeology

Brushing only ever gives one item, so extra rolls would be lost there. Instead, when you finish brushing suspicious
sand, suspicious gravel, Wan's Ancient Beasts' suspicious ice or a modded brushable block, luck may turn up a second find from the same loot table: 4% per
luck, up to 40%. This works with mods that add their own brushable blocks or archaeology loot, such as Better
Archeology, Wan's Ancient Beasts and Sweety's Archaeology, and with Lootr's per-player brushable blocks. A bonus find
is never a second copy of an unstackable find, such as the one-of-a-kind necklace in L_Ender's Cataclysm's Cursed
Pyramid.

## Luck display

Better Luck can show your current luck next to the hotbar: green when it's good, red when it's bad, hidden at 0. It's
off by default: turn on `showLuck` in the client config (Mods > Better Luck > Config, then Client), where you can also
move it.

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

All eight games are covered. Luck leans each game toward you: outcomes that are good for you become more likely than
the rest. Each point of luck adds 10%, so at luck 10 they're twice as likely (the most, by default). Bad luck leans
the other way, down to half as likely.

| Game | What's leaned | Normal | At luck 10 |
|---|---|---|---|
| Roulette (red or black) | winning pockets | 48.6% | 65.4% |
| Duck derby | your duck | 25% | 40% |
| Slot machine | winning spins | 27.3% | 42.9% |
| Fortune wheel | winning segments | 43.8% | 60.9% |
| Plinko | winning pockets | 28.9% | 44.8% |
| Blackjack (hit below 17) | cards that help you | win 42% | win 68% |
| Baccarat (betting on the player hand) | cards that help your bet | win 44% | win 66% |
| Poker (Casino Hold'em, always calling) | cards that help you | win 54% | win 76% |

For the slot machine, fortune wheel and plinko, a win is a result that pays more than the bet, and these are their
natural odds; if the server sets a win chance, the lean starts from that instead. In the card games, a card "helps you" if it's better for you than an average card from the shoe would be, judged by
MineVegas's own card scoring. The server's own bias setting still works on top.

If the server never set a machine's odds, MineVegas plays it at plain random. Better Luck then leans the game's
natural odds. You can turn this off with `applyToUnsetOdds`, so luck only counts where odds are set.

Luck counts in group rounds too, with the same lean for each player:

- **Blackjack and poker:** a card dealt to your hand leans by your luck. The dealer's cards and poker's shared board
  lean by everyone's.
- **Baccarat:** there's one shared hand, so each card leans toward the bet each player made.
- **Group roulette and group duck races:** one result for everyone, so each pocket or duck leans by the luck of the
  players who backed it. Players backing different outcomes pull against each other. These follow
  `applyToUnsetOdds`, since MineVegas only runs them at natural odds.

`groupRounds = false` keeps group rounds as MineVegas deals them. Each game can be turned off on its own. The card
games need MineVegas 1.1; the other games work with 1.0 too.

## Everflame Core

Everflame Core adds Texas Hold'em to MineVegas's poker tables. Players play against each other there, not the house,
so only your luck above the lowest luck among the players in the hand counts. That luck leans the deal: stronger
starting pairs are more likely (the best ones up to twice as likely as the worst), and each flop, turn and river card
that would put you ahead of everyone else is up to twice as likely. Each point of luck above the table adds 10%, so
the most is reached at 10 above. Nobody can see it happen: it's just which cards come out of the deck.

| Players in the hand | Fair share | You at 5 above the rest | You at 10 or more above |
|---|---|---|---|
| 2 | 50% | 61% | 70% |
| 6 | 16.7% | 26% | 33% |

These are how often you'd have the best hand at the showdown. If everyone has the same luck, nothing changes.
`[holdem]` `enabled` turns it off.

## Re-Cased

Each item on a loot case's reel may be rolled twice, keeping the rarer one: a 5% chance per luck point, up to 50%. Bad
luck keeps the commoner one instead. For a normal case that means:

| Rarity | Luck 0 | Luck 10 | Luck -10 |
|---|---|---|---|
| Common | 60% | 48% | 72% |
| Rare | 25% | 30.6% | 19.4% |
| Epic | 10% | 14% | 6% |
| Legendary | 5% | 7.4% | 2.6% |

The whole reel uses these odds, so what rolls past is what you could really get. Set the numbers in `[recased]`.

## Cobblemon

| Feature | Default |
|---|---|
| Pokémon spawning near you are more likely to be shiny | +10% per luck, up to twice as likely (1 in 8192 becomes 1 in 4096) |
| A Pokémon you defeat rolls its drops one more time | 5% per luck, up to 50% |

## Farmer's Delight

On the cutting board, luck adds to the chance of each chance-based output (like the flint from gravel), the same way
Fortune on the tool does: +2% per luck, up to +20%. It only counts when a player does the cutting.

## Bountiful

Bounties are made for the whole board before anyone looks at them, so luck can't make them rarer. Instead, luck adds
to the item rewards when you cash a bounty in: +5% per luck, up to +50%.

## Kingdoms: Villager Retaliation

Quest rewards are rolled with your luck, so they get the extra rolls in the quest rewards row above. That covers both
the reward tables written inside its quest files and any loot table a quest points to. Villager drops from its profession tables count as mob drops.

Gifts from villagers who think highly of you get bigger: 5% per luck, up to 50%. If you've turned on its skill trades,
rare ones turn up more often when a villager works out new trades: each gets another try 5% of the time per luck, up to 50%.
Both have a switch in `[villagerRetaliation]`.

## Iron's Spells 'n Spellbooks

Scrolls from loot, and spellbooks or weapons that come with a spell, roll a quality that sets the spell's level. Luck
raises it: +2% per luck, up to +20%, never past the spell's max level. The scrolls and inks Iron's adds to vanilla
chests and trial spawners grow with that chest's extra rolls, without getting extra rolls of their own on top. Extra
rolls never add a Decrepit Key, which opens a Citadel vault.

## Relics

When you reroll a relic's ability stats, your luck counts as extra relic luck for that reroll: +2 per luck, up to +20
(relic luck goes from 0 to 100 and makes better rolls likelier). The relic keeps its own relic luck as Relics sets it;
yours only counts while you reroll. A reroll still costs the experience Relics shows.

## Tensura: Reincarnated

Each part has its own switch, and all of them follow the player whose luck it is:

- **Engravings:** when gear gains an engraving, luck may raise its rarity a step (common to uncommon to rare to epic):
  3% per luck, up to 30%. Luck also takes 5% per luck off the chance of a curse coming with it, up to half.
- **Skill chances:** Predator and Gluttony getting a skill from what they devour, and Great Sage and Pride copying a
  skill, get +1 percentage point per luck, up to +10.
- **Learning:** each learning attempt may roll its gain twice and keep the better one (5% per luck, up to 50%), and
  the chance of a penalty after a failed attempt drops by the same share.
- **Summoning:** Summon Daemon's chances of a greater or arch daemon go up, and Summon Otherworlder's fail chance goes
  down, by 1 point per luck, up to 10.
- **Reincarnation:** the bonus unique skill chance gets +2 points per luck, up to +20. Tensura sets it to 100% by
  default, so this only matters if a pack lowers it.
- **Praying Path:** the spirit roll leans towards higher spirit levels, 2% per luck, up to 20%.
- **Lucky crits (off by default):** adds 1% per luck, up to 10%, to the crit chance that ManasCore (which Tensura is
  built on) rolls for hits that aren't already crits. It's off because it changes all combat.

Tensura's chests, mob drops and archaeology already get the usual extra rolls, and its bosses count as bosses.

## Ice and Fire

- **Dragon harvests:** each right-click on a dragon's corpse may drop a second item from its loot table: 5% per luck,
  up to 50%. Only items that stack can come again, so never a second egg.
- **Troll weapons, hippocampus taming, cockatrice eggs and pixies:** a dead troll dropping its weapon, kelp taming a
  hippocampus, a thrown rotten egg hatching and a hit pixie dropping what it stole are 1-in-3 or 1-in-4 rolls. Luck can
  turn a miss into a hit: 3% per luck, up to 30%.
- Its structure chests (dragon caves and roosts, the hydra and cyclops caves, graveyards, mausoleums and village scribes)
  get chest luck. Extra rolls
  never add a Gorgon Head, Hydra Heart or Hydra Skull (they're on the item blacklist).

## Ex Deorum

Only players working by hand count: mechanical sieves and hammers, and fake players such as deployers, get no luck. Luck
adds to Fortune, it doesn't replace it.

- **Sieving:** each sieve result may be rolled a second time, the way a Fortune level on the mesh does: 3% per luck,
  up to 30% (one Fortune level is 30%).
- **Hammering:** a chance of one more of the hammer's result: 2% per luck, up to 20%.
- **Crooking:** silkworm, string and the other crook drops get 5% more likely per luck, up to half again as likely.

## The Aether

- **Holystone tools and weapons:** each time they try for an ambrosium shard, luck may give another try by the same
  rules: 10% per luck, up to always (which doubles the chance).
- **Candy Cane Sword and Pig Slayer:** their candy cane drop (1 in 2) and doubled pig drops (1 in 4) can turn from a
  miss into a hit: 3% per luck, up to 30%.
- **Sheepuff wool:** shearing may roll the wool count twice and keep the better roll: 5% per luck, up to 50%.
- **Golden amber:** stripping Golden Oak may roll its golden amber a second time: 5% per luck, up to 50%.
- Its dungeon chests get chest luck and its three bosses count as bosses. Extra rolls never add a dungeon key (a spare
  would open another dungeon's reward chest) or a Life Shard (each one raises max health for good); both are on the
  item blacklist.

## Apothic Attributes

Part of the Apotheosis mods. Luck adds to the crit and dodge rolls themselves, so it doesn't show on the attribute screen:

| Feature | Default |
|---|---|
| Critical hit chance | +1% per luck, up to +10% |
| Dodge chance | +0.5% per luck, up to +5% |

Bad luck takes the same amount away. This changes combat, so each has its own switch in `[apothicAttributes]`:
`luckyCrits` and `luckyDodges`.

## More mods

Smaller features, each with its own switch and numbers in the config:

| Mod | What luck does | Default |
|---|---|---|
| Arkane Domains | The Cursed Pharaoh, Dark Shaman, Savage Druid and Warlock drop their relics more often, and so do its ancient jars, seed jars and amphoras | 5% more likely per luck, up to 50% more |
| The Frozen Dominion | The Wedding Well may draw your prize twice and keep the rarer one | 5% per luck, up to 50% |
| The Frozen Dominion | Frostbound Sentinels drop Everfrost armour more often | 10% more likely per luck, up to twice as likely |
| Ancient Remnants | Mobs you fight drop Research Scraps more often | 10% more likely per luck, up to twice as likely |
| Dwarf's Tyranny | Resonant Geodes give rare and epic gems more often | 5% more likely per luck, up to 50% more |
| Dwarf's Tyranny | Dwarves pay better for a gem they asked for: more of it, and maybe from the next rarity's list | 5% per luck, up to 50% |
| Gateway of Doom | Chance rewards are likelier and amounts land closer to their highest, with the luck of whoever opened the gateway | 5% per luck, up to 50% |
| Echoes of Horizon | Crab traps may try again for a Triton | 10% per luck, up to always |
| Aquaculture | Double hooks catch two at once more often | 5% more likely per luck, up to 50% more |
| 12 mods with pets | A failed try at taming one may work anyway (see below) | 3% per luck, up to 30% |
| Jaden's Nether Expansion | Loot that appears when you light a Brazier Chest gets chest luck | as chests |
| Incursions | Victory loot gets extra rolls, with each nearby player's luck, or the luckiest one's if there's a single payout | as loot boxes |

Gateway rewards never go past the limits in the gateway's own config, and The Wedding Well still gives each prize only once.

### Taming

Most of these pets tame about 1 time in 3. At luck 10, a failed try has a 30% chance to work anyway, so that becomes
about 1 in 2. If a pet always needs a few tries first, like a Tremorzilla, it still does. Ice and Fire's hippocampus has
its own setting.

| Mod | Pets |
|---|---|
| Alex's Caves | Candicorn, Raycat, Subterranodon, Tremorsaurus, Tremorzilla |
| Arkane Domains | Reanimated |
| Courier Owls | Owls |
| Echoes of Horizon | Axol Whale, Dracopouik, Rhoat |
| The Frozen Dominion | Winter Owl |
| Goblin's Tyranny | Glitteron |
| The Great Outdoors | Newt |
| Legendary Monsters | Skeloraptor, Guard, Knight |
| Mutated Items | Fire Fox |
| The Sift | Blub |
| Sweety's Archaeology | Spider Spirit |
| Wan's Ancient Beasts | Glider, Soarer |

Each mod has its own switch in `[taming]`.

## Curios and Accessories

A plain vanilla **Rabbit's Foot** can be worn in the charm slot for +1 luck (you can change the amount or turn it
off). Accessories hides slots that it thinks nothing uses: if you don't see the charm slot, press the eye button at
the top right of the accessories screen.

Luck from any accessory you wear, from any mod, already counts everywhere in Better Luck.

## Works with

- **Apotheosis:** the extra loot rolls go through Apotheosis too, so extra gear can come out with affixes and gems. For crits
  and dodges, see Apothic Attributes above.
- **Lootr:** each player's own copy of a chest gets their luck's extra rolls, and each player's own brushing find can
  come with a bonus find.
- **L_Ender's Cataclysm:** its structure chests, boss drops and Cursed Pyramid brushing all get luck.
- **The Twilight Forest:** its structure chests and barrels, and its bosses' drop chests, get luck. Extra rolls never add a
  Tower Key, Lamp of Cinders or Mazebreaker Pickaxe (they're on the item blacklist), and hitting a Death Tome doesn't
  count as a kill.
- **Artifacts:** the artifacts it adds to chests come again with each extra roll, and its Lucky Scarf and
  Superstitious Hat add Fortune and Looting, which the game applies as usual.
- **Ars Nouveau:** spell kills count as your kills, and the loot it adds to dungeon chests grows with their extra rolls.
- **Vanilla Backport:** its Abandoned Camp chests and barrels get chest luck.
- **The Frozen Dominion:** its bosses count as bosses, and extra rolls never add its keys or the Seal Core, so you
  can't skip ahead in the citadel. Turn it off with `[frozenDominion]` `enabled`.
- **Echoes of Horizon:** Karkinos, Heracorn and The Burning One count as bosses, and extra rolls never add Void Keys or
  boss eggs. Karkinos can drop extra Hearts of the Sea. Turn it off with `[echoesOfHorizon]` `enabled`.
- **Villager Overhaul**, **Visiting Villagers** and **Trading Post:** the villager discount works with all three (see
  Villager trades above).
- **Tide**, **Aquaculture** and **Fishing Real:** luck already counts for their catches; see the fishing setting above.
  Aquaculture's boxes get luck of their own (see Loot above).

## Bad luck

With `negativeLuckPenalties` on (the default), bad luck works against you in the compat features. You get worse
casino odds, a deal that favours the dealer, narrower forging zones, a chance of a lower forged or looted quality, a higher break chance, double
pick wear, and fewer crits and dodges. Shinies get rarer, cutting board bonuses shrink, villagers charge more, Iron's scrolls come out at lower
levels, relic rerolls get less relic luck and Re-Cased's reels roll commoner items. Tensura engravings can drop a rarity step and curse more often, learning
keeps the worse roll, skill and summon chances fall and Praying Path spirits come out weaker. Ice and Fire's troll,
hippocampus, cockatrice egg and pixie rolls, and The Aether's Candy Cane Sword and Pig Slayer rolls, can turn a hit into
a miss, and Sheepuff wool keeps the worse roll. The chances under More mods get worse too: rarer relics, scraps, armour,
gems, Tritons and double catches, commoner Wedding Well prizes, smaller gateway and dwarf rewards and harder taming.

Bad luck never takes away loot from loot tables (chests, mobs, ores, pots, bartering and so on), and dragon harvests,
sieves, hammers, crooks, ambrosium and golden amber are unchanged.

## Config

The config is a per-world server config: `config/betterluck-server.toml`, synced to players when they join. You can
edit it three ways:

- **In game:** Mods > Better Luck > Config. This works in singleplayer. On a dedicated server, NeoForge doesn't let
  players edit the server's config, so edit the file there instead.
- **In the file:** changes are picked up while the game is running.
- **With a datapack**, for which loot tables each loot type covers.

There's also a client config, `config/betterluck-client.toml`, for the luck display.

Every chance has a "per luck" value and a cap. Every feature has its own on/off switch, and each mod's section also
has one switch for the whole compat. Each compat feature only runs when its mod is installed. To turn off one
structure mod's extra chest loot, add its namespace to `blacklistedLootTables` (for example `"^mtr:.*"`).
`debug.logLuckRolls` logs every luck calculation, for testing.

If you need Better Luck to not touch a mod or game feature at all, for example because another mod's update clashes
with it, turn it off in `config/betterluck-startup.toml`. It has a switch for each mod's compat and for the archaeology, trial spawner, piglin bartering, enchanting table, villager
discount, container loot and pet taming hooks. It's read once at startup, so restart the game after changing it.

## Requirements

- Minecraft 1.21.1, NeoForge 21.1.168 or newer.
- Optional: Overgeared, Locks Reforged, MineVegas Casino, Cobblemon, Farmer's Delight, Bountiful, Kingdoms:
  Villager Retaliation, Iron's Spells 'n Spellbooks, Relics, Tensura: Reincarnated, Ice and Fire, Ex Deorum, The Aether,
  Curios, Accessories, The Frozen Dominion, Villager Overhaul, Everflame Core, Re-Cased, Aquaculture, Treasure Balloons,
  Alex's Caves, Echoes of Horizon, Arkane Domains, The Sift, Wan's Ancient Beasts, Dwarf's Tyranny, Jaden's Nether
  Expansion, Gateway of Doom, Incursions, Ancient Remnants, Courier Owls, Goblin's Tyranny, Apothic Attributes,
  Legendary Monsters, Mutated Items, Sweety's Archaeology, The Great Outdoors. None of them are needed.
- Don't install it alongside Useful Luck. Better Luck already does everything Useful Luck does.

## Credits and license

- Based on Useful Luck by azukaar, MIT License.
- The clover icon is the four leaf clover from [Twemoji](https://github.com/jdecked/twemoji) by Twitter, Inc and other
  contributors, licensed under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) (full text in
  [LICENSE-twemoji-graphics.txt](src/main/resources/LICENSE-twemoji-graphics.txt)). It is shown as is on a black square.
- Overgeared, Locks Reforged, MineVegas Casino, Cobblemon, Farmer's Delight, Bountiful, Kingdoms: Villager
  Retaliation, Iron's Spells 'n Spellbooks, Relics, Tensura: Reincarnated, ManasCore, Ice and Fire, Ex Deorum, The Aether, Curios,
  Accessories, The Frozen Dominion, Villager Overhaul, Everflame Core, Re-Cased, Aquaculture, Treasure Balloons, Alex's
  Caves, Echoes of Horizon, Arkane Domains, Gateway of Doom and the other mods named here belong to their
  authors. Better Luck includes no code from them; it only hooks into them when they're installed.
- Better Luck is MIT licensed. See [LICENCE](LICENCE).

## Building

Put the compat jars in `libs/` to build with compat (the file names are listed in `build.gradle`). A compat whose jars
are missing is left out of the build. `-Ptest_mods=cobblemon,curios` picks which mods the test runs load. `gradlew build` puts the jar in `build/libs/`.
