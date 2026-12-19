package dev.alphasucks.betterluck.config;

import javax.annotation.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import java.util.stream.Collectors;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class BLConfig
{
    public static final ModConfigSpec SPEC;
    private static final String KEY = "betterluck.configuration.";

    // ---------------------------------------------------------------- luck
    public static final ModConfigSpec.DoubleValue MAX_COUNTED_LUCK;
    public static final ModConfigSpec.BooleanValue NEGATIVE_LUCK_PENALTIES;

    // ---------------------------------------------------------------- loot
    public static final ModConfigSpec.BooleanValue LOOT_ENABLED;
    public static final ModConfigSpec.DoubleValue LOOT_LUCK_OFFSET;
    public static final ModConfigSpec.IntValue LOOT_MAX_EXTRA_ROLLS;
    public static final ModConfigSpec.BooleanValue LOOT_FISHING_COUNTS_LUCK_OF_THE_SEA;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> LOOT_BLACKLISTED_ITEMS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> LOOT_BLACKLISTED_TABLES;
    public static final LootProfile CHESTS;
    public static final ModConfigSpec.BooleanValue CHESTS_ANY_CONTAINER;
    public static final LootProfile ENTITIES;
    public static final LootProfile FORTUNE;
    public static final LootProfile FISHING;
    public static final LootProfile QUESTS;
    public static final LootProfile SPAWNERS;
    public static final LootProfile BARTERING;
    public static final LootProfile BOXES;
    public static final LootProfile POTS;
    public static final ModConfigSpec.BooleanValue ENCHANT_UPGRADE_ENABLED;
    public static final ModConfigSpec.DoubleValue ENCHANT_UPGRADE_PER_LUCK;
    public static final ModConfigSpec.DoubleValue ENCHANT_UPGRADE_MAX;
    public static final ModConfigSpec.BooleanValue ENCHANT_UPGRADE_OVER_MAX;
    public static final ModConfigSpec.DoubleValue ENCHANT_UPGRADE_OVER_MAX_PER_LUCK;
    public static final ModConfigSpec.DoubleValue ENCHANT_UPGRADE_OVER_MAX_MAX;
    public static final ModConfigSpec.IntValue ENCHANT_UPGRADE_LEVELS_PAST_MAX;

    // ---------------------------------------------------------------- overgeared
    public static final ModConfigSpec.BooleanValue OG_ENABLED;
    public static final ModConfigSpec.BooleanValue OG_ZONES;
    public static final ModConfigSpec.BooleanValue OG_QUALITY_BUMP;
    public static final ModConfigSpec.BooleanValue OG_BREAK_SAVE;
    public static final ModConfigSpec.BooleanValue OG_LOOT_BUMP;
    public static final ModConfigSpec.DoubleValue OG_PERFECT_ZONE_PER_LUCK;
    public static final ModConfigSpec.DoubleValue OG_PERFECT_ZONE_MAX;
    public static final ModConfigSpec.DoubleValue OG_GOOD_ZONE_PER_LUCK;
    public static final ModConfigSpec.DoubleValue OG_GOOD_ZONE_MAX;
    public static final ModConfigSpec.DoubleValue OG_QUALITY_BUMP_PER_LUCK;
    public static final ModConfigSpec.DoubleValue OG_QUALITY_BUMP_MAX;
    public static final ModConfigSpec.BooleanValue OG_BUMP_TO_MASTER;
    public static final ModConfigSpec.DoubleValue OG_BREAK_SAVE_PER_LUCK;
    public static final ModConfigSpec.DoubleValue OG_BREAK_SAVE_MAX;
    public static final ModConfigSpec.DoubleValue OG_LOOT_BUMP_PER_LUCK;
    public static final ModConfigSpec.DoubleValue OG_LOOT_BUMP_MAX;

    // ---------------------------------------------------------------- locks
    public static final ModConfigSpec.BooleanValue LOCKS_ENABLED;
    public static final ModConfigSpec.BooleanValue LOCKS_FREE_PIN;
    public static final ModConfigSpec.BooleanValue LOCKS_BREAK_SAVE;
    public static final ModConfigSpec.BooleanValue LOCKS_KEEP_PROGRESS;
    public static final ModConfigSpec.DoubleValue LOCKS_FREE_PIN_PER_LUCK;
    public static final ModConfigSpec.DoubleValue LOCKS_FREE_PIN_MAX;
    public static final ModConfigSpec.DoubleValue LOCKS_BREAK_SAVE_PER_LUCK;
    public static final ModConfigSpec.DoubleValue LOCKS_BREAK_SAVE_MAX;
    public static final ModConfigSpec.DoubleValue LOCKS_KEEP_PROGRESS_PER_LUCK;
    public static final ModConfigSpec.DoubleValue LOCKS_KEEP_PROGRESS_MAX;
    public static final ModConfigSpec.BooleanValue LOCKS_LOOT_ENCHANTS;
    public static final ModConfigSpec.DoubleValue LOCKS_LOOT_ENCHANT_PER_LUCK;
    public static final ModConfigSpec.DoubleValue LOCKS_LOOT_ENCHANT_MAX;

    // ---------------------------------------------------------------- minevegas
    public static final ModConfigSpec.BooleanValue CASINO_ENABLED;
    public static final ModConfigSpec.BooleanValue CASINO_ROULETTE;
    public static final ModConfigSpec.BooleanValue CASINO_SLOTS;
    public static final ModConfigSpec.BooleanValue CASINO_WHEEL;
    public static final ModConfigSpec.BooleanValue CASINO_PLINKO;
    public static final ModConfigSpec.BooleanValue CASINO_DERBY;
    public static final ModConfigSpec.BooleanValue CASINO_BLACKJACK;
    public static final ModConfigSpec.BooleanValue CASINO_BACCARAT;
    public static final ModConfigSpec.BooleanValue CASINO_POKER;
    public static final ModConfigSpec.DoubleValue CASINO_LEAN_PER_LUCK;
    public static final ModConfigSpec.DoubleValue CASINO_LEAN_MAX;
    public static final ModConfigSpec.BooleanValue CASINO_UNSET_ODDS;
    public static final ModConfigSpec.BooleanValue CASINO_GROUP_ROUNDS;
    public static final ModConfigSpec.BooleanValue HOLDEM_ENABLED;
    public static final ModConfigSpec.DoubleValue HOLDEM_LEAN_PER_LUCK;
    public static final ModConfigSpec.DoubleValue HOLDEM_LEAN_MAX;

    // ---------------------------------------------------------------- enchanting table
    public static final ModConfigSpec.BooleanValue ENCHANTING_ENABLED;
    public static final ModConfigSpec.DoubleValue ENCHANTING_PER_LUCK;
    public static final ModConfigSpec.DoubleValue ENCHANTING_MAX;
    public static final ModConfigSpec.BooleanValue ENCHANTING_OVER_MAX;
    public static final ModConfigSpec.DoubleValue ENCHANTING_OVER_MAX_PER_LUCK;
    public static final ModConfigSpec.DoubleValue ENCHANTING_OVER_MAX_MAX;
    public static final ModConfigSpec.IntValue ENCHANTING_LEVELS_PAST_MAX;

    // ---------------------------------------------------------------- archaeology
    public static final ModConfigSpec.BooleanValue ARCHAEOLOGY_ENABLED;
    public static final ModConfigSpec.DoubleValue ARCHAEOLOGY_PER_LUCK;
    public static final ModConfigSpec.DoubleValue ARCHAEOLOGY_MAX;

    // ---------------------------------------------------------------- cobblemon
    public static final ModConfigSpec.BooleanValue COBBLEMON_ENABLED;
    public static final ModConfigSpec.BooleanValue COBBLEMON_SHINY;
    public static final ModConfigSpec.BooleanValue COBBLEMON_DROPS;
    public static final ModConfigSpec.DoubleValue COBBLEMON_SHINY_PER_LUCK;
    public static final ModConfigSpec.DoubleValue COBBLEMON_SHINY_MAX;
    public static final ModConfigSpec.DoubleValue COBBLEMON_DROP_PER_LUCK;
    public static final ModConfigSpec.DoubleValue COBBLEMON_DROP_MAX;

    // ---------------------------------------------------------------- farmer's delight
    public static final ModConfigSpec.BooleanValue FD_ENABLED;
    public static final ModConfigSpec.DoubleValue FD_CUTTING_PER_LUCK;
    public static final ModConfigSpec.DoubleValue FD_CUTTING_MAX;

    // ---------------------------------------------------------------- accessories
    public static final ModConfigSpec.BooleanValue CHARM_ENABLED;
    public static final ModConfigSpec.DoubleValue CHARM_LUCK;

    // ---------------------------------------------------------------- bountiful
    public static final ModConfigSpec.BooleanValue BOUNTIFUL_ENABLED;
    public static final ModConfigSpec.DoubleValue BOUNTIFUL_REWARD_PER_LUCK;
    public static final ModConfigSpec.DoubleValue BOUNTIFUL_REWARD_MAX;

    // ---------------------------------------------------------------- Relics
    public static final ModConfigSpec.BooleanValue RELICS_ENABLED;
    public static final ModConfigSpec.DoubleValue RELICS_LUCK_PER_LUCK;
    public static final ModConfigSpec.DoubleValue RELICS_LUCK_MAX;

    // ---------------------------------------------------------------- villagers
    public static final ModConfigSpec.BooleanValue VILLAGERS_ENABLED;
    public static final ModConfigSpec.DoubleValue VILLAGERS_DISCOUNT_PER_LUCK;
    public static final ModConfigSpec.DoubleValue VILLAGERS_DISCOUNT_MAX;
    public static final ModConfigSpec.BooleanValue VILLAGERS_OTHER_TRADERS;

    // ---------------------------------------------------------------- Iron's Spells 'n Spellbooks
    public static final ModConfigSpec.BooleanValue IRONS_ENABLED;
    public static final ModConfigSpec.DoubleValue IRONS_QUALITY_PER_LUCK;
    public static final ModConfigSpec.DoubleValue IRONS_QUALITY_MAX;

    // ---------------------------------------------------------------- Tensura: Reincarnated
    public static final ModConfigSpec.BooleanValue TENSURA_ENABLED;
    public static final ModConfigSpec.BooleanValue TENSURA_ENGRAVINGS;
    public static final ModConfigSpec.DoubleValue TENSURA_ENGRAVING_PER_LUCK;
    public static final ModConfigSpec.DoubleValue TENSURA_ENGRAVING_MAX;
    public static final ModConfigSpec.DoubleValue TENSURA_CURSE_PER_LUCK;
    public static final ModConfigSpec.DoubleValue TENSURA_CURSE_MAX;
    public static final ModConfigSpec.BooleanValue TENSURA_SKILLS;
    public static final ModConfigSpec.DoubleValue TENSURA_SKILL_PER_LUCK;
    public static final ModConfigSpec.DoubleValue TENSURA_SKILL_MAX;
    public static final ModConfigSpec.BooleanValue TENSURA_LEARNING;
    public static final ModConfigSpec.DoubleValue TENSURA_LEARNING_PER_LUCK;
    public static final ModConfigSpec.DoubleValue TENSURA_LEARNING_MAX;
    public static final ModConfigSpec.BooleanValue TENSURA_SUMMONING;
    public static final ModConfigSpec.DoubleValue TENSURA_SUMMON_PER_LUCK;
    public static final ModConfigSpec.DoubleValue TENSURA_SUMMON_MAX;
    public static final ModConfigSpec.BooleanValue TENSURA_REINCARNATION;
    public static final ModConfigSpec.DoubleValue TENSURA_UNIQUE_PER_LUCK;
    public static final ModConfigSpec.DoubleValue TENSURA_UNIQUE_MAX;
    public static final ModConfigSpec.BooleanValue TENSURA_SPIRITS;
    public static final ModConfigSpec.DoubleValue TENSURA_SPIRIT_PER_LUCK;
    public static final ModConfigSpec.DoubleValue TENSURA_SPIRIT_MAX;
    public static final ModConfigSpec.BooleanValue TENSURA_CRITS;
    public static final ModConfigSpec.DoubleValue TENSURA_CRIT_PER_LUCK;
    public static final ModConfigSpec.DoubleValue TENSURA_CRIT_MAX;

    // ---------------------------------------------------------------- Ice and Fire
    public static final ModConfigSpec.BooleanValue IAF_ENABLED;
    public static final ModConfigSpec.BooleanValue IAF_DRAGON_HARVEST;
    public static final ModConfigSpec.DoubleValue IAF_DRAGON_PER_LUCK;
    public static final ModConfigSpec.DoubleValue IAF_DRAGON_MAX;
    public static final ModConfigSpec.BooleanValue IAF_TROLL_WEAPON;
    public static final ModConfigSpec.BooleanValue IAF_HIPPOCAMPUS;
    public static final ModConfigSpec.BooleanValue IAF_COCKATRICE_EGGS;
    public static final ModConfigSpec.BooleanValue IAF_PIXIES;
    public static final ModConfigSpec.DoubleValue IAF_ROLL_PER_LUCK;
    public static final ModConfigSpec.DoubleValue IAF_ROLL_MAX;

    // ---------------------------------------------------------------- Ex Deorum
    public static final ModConfigSpec.BooleanValue EXD_ENABLED;
    public static final ModConfigSpec.BooleanValue EXD_SIEVING;
    public static final ModConfigSpec.DoubleValue EXD_SIEVE_PER_LUCK;
    public static final ModConfigSpec.DoubleValue EXD_SIEVE_MAX;
    public static final ModConfigSpec.BooleanValue EXD_HAMMERING;
    public static final ModConfigSpec.DoubleValue EXD_HAMMER_PER_LUCK;
    public static final ModConfigSpec.DoubleValue EXD_HAMMER_MAX;
    public static final ModConfigSpec.BooleanValue EXD_CROOKING;
    public static final ModConfigSpec.DoubleValue EXD_CROOK_PER_LUCK;
    public static final ModConfigSpec.DoubleValue EXD_CROOK_MAX;

    // ---------------------------------------------------------------- The Aether
    public static final ModConfigSpec.BooleanValue AETHER_ENABLED;
    public static final ModConfigSpec.BooleanValue AETHER_HOLYSTONE;
    public static final ModConfigSpec.DoubleValue AETHER_AMBROSIUM_PER_LUCK;
    public static final ModConfigSpec.DoubleValue AETHER_AMBROSIUM_MAX;
    public static final ModConfigSpec.BooleanValue AETHER_CANDY_CANE;
    public static final ModConfigSpec.BooleanValue AETHER_PIG_SLAYER;
    public static final ModConfigSpec.DoubleValue AETHER_ROLL_PER_LUCK;
    public static final ModConfigSpec.DoubleValue AETHER_ROLL_MAX;
    public static final ModConfigSpec.BooleanValue AETHER_SHEEPUFF;
    public static final ModConfigSpec.DoubleValue AETHER_WOOL_PER_LUCK;
    public static final ModConfigSpec.DoubleValue AETHER_WOOL_MAX;
    public static final ModConfigSpec.BooleanValue AETHER_GOLDEN_AMBER;
    public static final ModConfigSpec.DoubleValue AETHER_AMBER_PER_LUCK;
    public static final ModConfigSpec.DoubleValue AETHER_AMBER_MAX;

    // ---------------------------------------------------------------- The Frozen Dominion
    public static final ModConfigSpec.BooleanValue FROZEN_DOMINION_ENABLED;
    public static final ModConfigSpec.BooleanValue FROZEN_WEDDING_WELL;
    public static final ModConfigSpec.DoubleValue FROZEN_WELL_PER_LUCK;
    public static final ModConfigSpec.DoubleValue FROZEN_WELL_MAX;
    public static final ModConfigSpec.BooleanValue FROZEN_EVERFROST;
    public static final ModConfigSpec.DoubleValue FROZEN_EVERFROST_PER_LUCK;
    public static final ModConfigSpec.DoubleValue FROZEN_EVERFROST_MAX;

    // ---------------------------------------------------------------- Echoes of Horizon
    public static final ModConfigSpec.BooleanValue ECHOES_ENABLED;
    public static final ModConfigSpec.BooleanValue ECHOES_CRAB_TRAP;
    public static final ModConfigSpec.DoubleValue ECHOES_TRITON_PER_LUCK;
    public static final ModConfigSpec.DoubleValue ECHOES_TRITON_MAX;

    // ---------------------------------------------------------------- Re-Cased
    public static final ModConfigSpec.BooleanValue RECASED_ENABLED;
    public static final ModConfigSpec.DoubleValue RECASED_PER_LUCK;
    public static final ModConfigSpec.DoubleValue RECASED_MAX;

    // ---------------------------------------------------------------- Arkane Domains
    public static final ModConfigSpec.BooleanValue ARKANE_ENABLED;
    public static final ModConfigSpec.BooleanValue ARKANE_BOSSES;
    public static final ModConfigSpec.BooleanValue ARKANE_JARS;
    public static final ModConfigSpec.DoubleValue ARKANE_DROP_PER_LUCK;
    public static final ModConfigSpec.DoubleValue ARKANE_DROP_MAX;

    // ---------------------------------------------------------------- The Sift
    public static final ModConfigSpec.BooleanValue SIFT_ENABLED;

    // ---------------------------------------------------------------- Wan's Ancient Beasts
    public static final ModConfigSpec.BooleanValue WAB_ENABLED;

    // ---------------------------------------------------------------- Dwarf's Tyranny
    public static final ModConfigSpec.BooleanValue DWARFS_ENABLED;
    public static final ModConfigSpec.DoubleValue DWARFS_GEM_PER_LUCK;
    public static final ModConfigSpec.DoubleValue DWARFS_GEM_MAX;
    public static final ModConfigSpec.BooleanValue DWARFS_REQUESTS;
    public static final ModConfigSpec.DoubleValue DWARFS_REQUEST_PER_LUCK;
    public static final ModConfigSpec.DoubleValue DWARFS_REQUEST_MAX;

    // ---------------------------------------------------------------- Jaden's Nether Expansion
    public static final ModConfigSpec.BooleanValue NETHEREXP_ENABLED;

    // ---------------------------------------------------------------- Gateway of Doom
    public static final ModConfigSpec.BooleanValue GATEWAY_ENABLED;
    public static final ModConfigSpec.DoubleValue GATEWAY_REWARD_PER_LUCK;
    public static final ModConfigSpec.DoubleValue GATEWAY_REWARD_MAX;

    // ---------------------------------------------------------------- Incursions
    public static final ModConfigSpec.BooleanValue INCURSIONS_ENABLED;

    // ---------------------------------------------------------------- Ancient Remnants
    public static final ModConfigSpec.BooleanValue REMNANTS_ENABLED;
    public static final ModConfigSpec.DoubleValue REMNANTS_SCRAP_PER_LUCK;
    public static final ModConfigSpec.DoubleValue REMNANTS_SCRAP_MAX;

    // ---------------------------------------------------------------- Aquaculture
    public static final ModConfigSpec.BooleanValue AQUA_DOUBLE_HOOK;
    public static final ModConfigSpec.DoubleValue AQUA_DOUBLE_HOOK_PER_LUCK;
    public static final ModConfigSpec.DoubleValue AQUA_DOUBLE_HOOK_MAX;

    // ---------------------------------------------------------------- Villager Retaliation
    public static final ModConfigSpec.BooleanValue VR_GIFTS;
    public static final ModConfigSpec.DoubleValue VR_GIFT_PER_LUCK;
    public static final ModConfigSpec.DoubleValue VR_GIFT_MAX;
    public static final ModConfigSpec.BooleanValue VR_RARE_TRADES;
    public static final ModConfigSpec.DoubleValue VR_TRADE_PER_LUCK;
    public static final ModConfigSpec.DoubleValue VR_TRADE_MAX;

    // ---------------------------------------------------------------- taming
    // By the namespace of the pet.
    public static final Map<String, ModConfigSpec.BooleanValue> TAMING;
    public static final ModConfigSpec.DoubleValue TAMING_PER_LUCK;
    public static final ModConfigSpec.DoubleValue TAMING_MAX;

    // ---------------------------------------------------------------- Apothic Attributes
    public static final ModConfigSpec.BooleanValue APOTHIC_CRITS;
    public static final ModConfigSpec.DoubleValue APOTHIC_CRIT_PER_LUCK;
    public static final ModConfigSpec.DoubleValue APOTHIC_CRIT_MAX;
    public static final ModConfigSpec.BooleanValue APOTHIC_DODGES;
    public static final ModConfigSpec.DoubleValue APOTHIC_DODGE_PER_LUCK;
    public static final ModConfigSpec.DoubleValue APOTHIC_DODGE_MAX;

    // ---------------------------------------------------------------- debug
    public static final ModConfigSpec.BooleanValue DEBUG_LOG;

    public static final class LootProfile
    {
        public final ModConfigSpec.BooleanValue enabled;
        public final ModConfigSpec.IntValue per;
        public final ModConfigSpec.IntValue roll;
        public final ModConfigSpec.DoubleValue chance;
        public final ModConfigSpec.IntValue saturation;
        @Nullable
        public final ModConfigSpec.IntValue bossUniqueLimit;
        @Nullable
        public final ModConfigSpec.BooleanValue anyContainer;

        LootProfile(ModConfigSpec.Builder b, String name, String what, boolean on, int per, int roll, double chance, int saturation)
        {
            this(b, name, what, on, per, roll, chance, saturation, false, false);
        }

        LootProfile(ModConfigSpec.Builder b, String name, String what, boolean on, int per, int roll, double chance, int saturation,
                    boolean bossOption)
        {
            this(b, name, what, on, per, roll, chance, saturation, bossOption, false);
        }

        LootProfile(ModConfigSpec.Builder b, String name, String what, boolean on, int per, int roll, double chance, int saturation,
                    boolean bossOption, boolean containerOption)
        {
            b.comment(what).translation(KEY + name).push(name);
            this.enabled = b.comment("Give extra loot rolls here at all.").translation(KEY + "enabled").define("enabled", on);
            this.per = b.comment("Luck points needed for each step of extra rolls (after the luck offset).")
                .translation(KEY + "luckPerStep").defineInRange("luckPerStep", per, 1, 1000);
            this.roll = b.comment("Extra rolls of the loot table gained per step.")
                .translation(KEY + "rollsPerStep").defineInRange("rollsPerStep", roll, 0, 1000);
            this.chance = b.comment("Chance (0-1) that each extra roll actually happens.")
                .translation(KEY + "rollChance").defineInRange("rollChance", chance, 0.0, 1.0);
            this.saturation = b.comment("Above this many stacks, duplicate unstackable items start being thinned out so one item",
                    "cannot fill the whole container. 0 turns the thinning off.")
                .translation(KEY + "saturation").defineInRange("saturation", saturation, 0, 1000);
            this.bossUniqueLimit = !bossOption ? null
                : b.comment("Most copies of each unstackable item (weapons, trophies, eggs, music discs) a boss can drop from one kill,",
                        "counting what it drops by itself. 1 means luck never adds a second one. Stackable drops like ingots and",
                        "materials aren't limited. Bosses are the mobs in the c:bosses and betterluck:bosses tags.")
                    .translation(KEY + "bossUniqueLimit").defineInRange("bossUniqueLimit", 2, 1, 64);
            this.anyContainer = !containerOption ? null
                : b.comment("Also count any loot a player gets by opening a container (or breaking a decorated pot), whatever the",
                        "loot table is called. Covers structure mods that keep their chest loot outside a chests/ folder. Off: only",
                        "the tables in luck_chests.json count.")
                    .translation(KEY + "anyContainer").define("anyContainer", true);
            b.pop();
        }
    }

    static
    {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        b.comment("How luck is read. Luck is the luck attribute: Luck and Bad Luck potions, items and mods that",
            "change it all count.").translation(KEY + "luck").push("luck");
        MAX_COUNTED_LUCK = b.comment("Luck above this (and bad luck below minus this) is ignored.")
            .translation(KEY + "maxCountedLuck").defineInRange("maxCountedLuck", 1024.0, 0.0, 1_000_000.0);
        NEGATIVE_LUCK_PENALTIES = b.comment("If true, negative luck (Bad Luck) works against the player in the compat features:",
                "worse casino odds, more lost pick durability and so on. Bad luck never takes loot away: extra loot rolls just stop.")
            .translation(KEY + "negativeLuckPenalties").define("negativeLuckPenalties", true);
        b.pop();

        b.comment("Extra loot rolls (the Useful Luck system). Which loot tables a profile covers is set by the",
            "data/betterluck/loot_modifiers/*.json files, which a datapack can override.").translation(KEY + "loot").push("loot");
        LOOT_ENABLED = b.comment("Master switch for all extra loot rolls.").translation(KEY + "enabled").define("enabled", true);
        LOOT_LUCK_OFFSET = b.comment("Luck points ignored before extra rolls start. Useful Luck used 1 (your first luck point",
                "did nothing); 0 makes every point count.")
            .translation(KEY + "luckOffset").defineInRange("luckOffset", 1.0, 0.0, 1000.0);
        LOOT_MAX_EXTRA_ROLLS = b.comment("Most extra rolls one loot roll can get, however high the luck. Keeps huge luck values (from commands",
                "or stacked effects) from rolling a table hundreds of times in one tick; a chest can't hold that much anyway.")
            .translation(KEY + "maxExtraRolls").defineInRange("maxExtraRolls", 64, 0, 1000);
        LOOT_FISHING_COUNTS_LUCK_OF_THE_SEA = b.comment("For the fishing profile: count Luck of the Sea levels as luck.")
            .translation(KEY + "fishingCountsLuckOfTheSea").define("fishingCountsLuckOfTheSea", true);
        LOOT_BLACKLISTED_ITEMS = b.comment("Items that extra rolls never add (each extra roll skips them).")
            .translation(KEY + "blacklistedItems").defineListAllowEmpty("blacklistedItems", List.of(
                "minecraft:map",
                "minecraft:filled_map",
                "ars_additions:exploration_warp_scroll",
                "ars_nouveau:exploration_scroll",
                "the_bumblezone:honey_compass",
                // Twilight Forest progression items, each placed once in its vault or key chest.
                "twilightforest:tower_key",
                "twilightforest:lamp_of_cinders",
                "twilightforest:mazebreaker_pickaxe",
                // Opens a Citadel vault; the fire boss drops one for each player.
                "irons_spellbooks:decrepit_key",
                // One gorgon and one hydra per structure: their unique drops stay unique.
                "iceandfire:gorgon_head",
                "iceandfire:hydra_heart",
                "iceandfire:hydra_skull",
                "aether:bronze_dungeon_key",
                "aether:silver_dungeon_key",
                "aether:gold_dungeon_key",
                "aether:life_shard"
            ), () -> "minecraft:stone", BLConfig::isResourceLocation);
        LOOT_BLACKLISTED_TABLES = b.comment("Loot tables (regular expressions on the table id) that never get extra rolls.",
                "Example: \"^mvs:.*\" skips every table in the mvs namespace.")
            .translation(KEY + "blacklistedLootTables").defineListAllowEmpty("blacklistedLootTables", List.of(),
                () -> "^example:.*", BLConfig::isRegex);
        CHESTS = new LootProfile(b, "chests", "Container loot: chests, barrels, decorated pots, minecarts with chests, Lootr containers.",
            true, 1, 1, 1.0, 27, false, true);
        CHESTS_ANY_CONTAINER = CHESTS.anyContainer;
        ENTITIES = new LootProfile(b, "entities", "Mob drops when a player gets the kill.", true, 2, 1, 0.1, 10, true);
        FORTUNE = new LootProfile(b, "fortune", "Ore drops mined with Fortune.", true, 1, 1, 0.6, 12);
        FISHING = new LootProfile(b, "fishing", "Fishing catches. Vanilla luck already improves fishing, so this is off by default.",
            false, 2, 1, 0.25, 4);
        QUESTS = new LootProfile(b, "quests", "Quest rewards that mods roll from loot tables with your luck, such as Kingdoms: Villager Retaliation's.",
            true, 2, 1, 0.25, 8);
        SPAWNERS = new LootProfile(b, "spawners", "Rewards a trial spawner throws out when you beat it, in vanilla trial chambers or any mod's. Each player's reward uses that player's luck. Extra rolls never add trial keys or ominous trial keys.",
            true, 2, 1, 0.5, 8);
        BARTERING = new LootProfile(b, "bartering", "Bartering with piglins and Alex's Caves' Deep Ones, with the luck of whoever paid. Gold from dispensers and hoppers barters as usual.",
            true, 2, 1, 0.1, 8);
        BOXES = new LootProfile(b, "boxes", "Loot boxes you open by hand and treasure balloons: Aquaculture's box, lockbox, treasure chest and fished-up Neptune's Bounty, and the Treasure Balloons mod.",
            true, 2, 1, 0.5, 8);
        POTS = new LootProfile(b, "pots", "Modded pots a player breaks for the loot inside: Supplementaries urns, Better Archeology's loot vases and The Beyond's amphoras. Never with Silk Touch. Vanilla decorated pots use the chests settings.",
            true, 2, 1, 0.5, 4);
        b.comment("Luck can raise one enchantment on enchanted loot by a level.").translation(KEY + "enchantUpgrade").push("enchantUpgrade");
        ENCHANT_UPGRADE_ENABLED = b.comment("Apply to all enchanted loot (Locks Reforged loot has its own switch below).")
            .translation(KEY + "enabled").define("enabled", false);
        ENCHANT_UPGRADE_PER_LUCK = b.comment("Chance per luck point for each enchanted item.")
            .translation(KEY + "chancePerLuck").defineInRange("chancePerLuck", 0.02, 0.0, 1.0);
        ENCHANT_UPGRADE_MAX = b.comment("Highest chance.").translation(KEY + "maxChance").defineInRange("maxChance", 0.25, 0.0, 1.0);
        ENCHANT_UPGRADE_OVER_MAX = b.comment("A separate roll: luck may take an enchantment that is at its max level past it (Sharpness V to VI), up to",
            "maxLevelsPastMax. Never curses or one-level enchantments like Mending. Also used for Locks Reforged loot.").translation(KEY + "overMax").define("overMax", true);
        ENCHANT_UPGRADE_OVER_MAX_PER_LUCK = b.comment("Chance per luck point of going one level past the max.")
            .translation(KEY + "overMaxChancePerLuck").defineInRange("overMaxChancePerLuck", 0.01, 0.0, 1.0);
        ENCHANT_UPGRADE_OVER_MAX_MAX = b.comment("Highest chance of going one level past the max.")
            .translation(KEY + "overMaxChanceMax").defineInRange("overMaxChanceMax", 0.1, 0.0, 1.0);
        ENCHANT_UPGRADE_LEVELS_PAST_MAX = b.comment("How many levels past the max an enchantment can go. Above 1, each success rolls the same chance again for another",
            "level, so every further level is rarer (at a 10% chance: +1 is 1 in 10, +2 is 1 in 100).")
            .translation(KEY + "maxLevelsPastMax").defineInRange("maxLevelsPastMax", 1, 1, 10);
        b.pop();
        b.pop();

        b.comment("Overgeared compat. Only does anything when Overgeared is installed.").translation(KEY + "overgeared").push("overgeared");
        OG_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        OG_ZONES = b.comment("Luck widens the forging minigame zones.").translation(KEY + "forgingZones").define("forgingZones", true);
        OG_PERFECT_ZONE_PER_LUCK = b.comment("Forging minigame: extra width of the perfect zone per luck point (the bar is 100 wide).")
            .translation(KEY + "perfectZonePerLuck").defineInRange("perfectZonePerLuck", 0.5, 0.0, 100.0);
        OG_PERFECT_ZONE_MAX = b.comment("Most extra perfect-zone width.").translation(KEY + "perfectZoneMax").defineInRange("perfectZoneMax", 4.0, 0.0, 100.0);
        OG_GOOD_ZONE_PER_LUCK = b.comment("Forging minigame: extra width of the good zone per luck point.")
            .translation(KEY + "goodZonePerLuck").defineInRange("goodZonePerLuck", 1.0, 0.0, 100.0);
        OG_GOOD_ZONE_MAX = b.comment("Most extra good-zone width.").translation(KEY + "goodZoneMax").defineInRange("goodZoneMax", 8.0, 0.0, 100.0);
        OG_QUALITY_BUMP = b.comment("Luck may raise the quality of forged items.").translation(KEY + "forgingQualityBump").define("forgingQualityBump", true);
        OG_QUALITY_BUMP_PER_LUCK = b.comment("Chance per luck point that a forged item comes out one quality tier higher.")
            .translation(KEY + "qualityBumpPerLuck").defineInRange("qualityBumpPerLuck", 0.02, 0.0, 1.0);
        OG_QUALITY_BUMP_MAX = b.comment("Highest quality-bump chance.").translation(KEY + "qualityBumpMax").defineInRange("qualityBumpMax", 0.2, 0.0, 1.0);
        OG_BUMP_TO_MASTER = b.comment("Allow luck to bump Perfect to Masterwork (Overgeared has its own Masterwork chance).")
            .translation(KEY + "bumpToMasterwork").define("bumpToMasterwork", false);
        OG_BREAK_SAVE = b.comment("Luck may stop gear from really breaking.").translation(KEY + "breakSave").define("breakSave", true);
        OG_BREAK_SAVE_PER_LUCK = b.comment("Chance per luck point that an item which would really break survives as Broken instead",
                "(only when Overgeared's quality break system is on).")
            .translation(KEY + "breakSavePerLuck").defineInRange("breakSavePerLuck", 0.03, 0.0, 1.0);
        OG_BREAK_SAVE_MAX = b.comment("Highest break-save chance.").translation(KEY + "breakSaveMax").defineInRange("breakSaveMax", 0.5, 0.0, 1.0);
        OG_LOOT_BUMP = b.comment("Luck may raise the quality of looted Overgeared gear.").translation(KEY + "lootQualityBump").define("lootQualityBump", true);
        OG_LOOT_BUMP_PER_LUCK = b.comment("Chance per luck point that looted Overgeared gear rolls one quality tier higher.")
            .translation(KEY + "lootQualityBumpPerLuck").defineInRange("lootQualityBumpPerLuck", 0.03, 0.0, 1.0);
        OG_LOOT_BUMP_MAX = b.comment("Highest loot quality-bump chance.").translation(KEY + "lootQualityBumpMax").defineInRange("lootQualityBumpMax", 0.3, 0.0, 1.0);
        b.pop();

        b.comment("Locks Reforged compat. Only does anything when Locks Reforged is installed.").translation(KEY + "locks").push("locks");
        LOCKS_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        LOCKS_FREE_PIN = b.comment("Luck may make a wrong pin cost no durability.").translation(KEY + "freeWrongPin").define("freeWrongPin", true);
        LOCKS_FREE_PIN_PER_LUCK = b.comment("Chance per luck point that a wrong pin costs the lock pick no durability.")
            .translation(KEY + "freeWrongPinPerLuck").defineInRange("freeWrongPinPerLuck", 0.03, 0.0, 1.0);
        LOCKS_FREE_PIN_MAX = b.comment("Highest free-wrong-pin chance.").translation(KEY + "freeWrongPinMax").defineInRange("freeWrongPinMax", 0.4, 0.0, 1.0);
        LOCKS_BREAK_SAVE = b.comment("Luck may stop a lock pick from breaking.").translation(KEY + "pickBreakSave").define("pickBreakSave", true);
        LOCKS_BREAK_SAVE_PER_LUCK = b.comment("Chance per luck point that a wrong pin which would break the pick is forgiven.")
            .translation(KEY + "pickBreakSavePerLuck").defineInRange("pickBreakSavePerLuck", 0.05, 0.0, 1.0);
        LOCKS_BREAK_SAVE_MAX = b.comment("Highest pick-break-save chance.").translation(KEY + "pickBreakSaveMax").defineInRange("pickBreakSaveMax", 0.5, 0.0, 1.0);
        LOCKS_KEEP_PROGRESS = b.comment("Luck may keep empty-hand picking progress after a wrong pin.").translation(KEY + "keepProgress").define("keepProgress", true);
        LOCKS_KEEP_PROGRESS_PER_LUCK = b.comment("Picking with an empty hand: chance per luck point that a wrong pin does not reset progress.")
            .translation(KEY + "keepProgressPerLuck").defineInRange("keepProgressPerLuck", 0.04, 0.0, 1.0);
        LOCKS_KEEP_PROGRESS_MAX = b.comment("Highest keep-progress chance.").translation(KEY + "keepProgressMax").defineInRange("keepProgressMax", 0.4, 0.0, 1.0);
        LOCKS_LOOT_ENCHANTS = b.comment("Luck can raise an enchantment on locks and lock picks found in loot.")
            .translation(KEY + "lootEnchantUpgrade").define("lootEnchantUpgrade", true);
        LOCKS_LOOT_ENCHANT_PER_LUCK = b.comment("Chance per luck point for each enchanted lock or pick in loot.")
            .translation(KEY + "lootEnchantPerLuck").defineInRange("lootEnchantPerLuck", 0.05, 0.0, 1.0);
        LOCKS_LOOT_ENCHANT_MAX = b.comment("Highest chance.").translation(KEY + "lootEnchantMax").defineInRange("lootEnchantMax", 0.5, 0.0, 1.0);
        b.pop();

        b.comment("MineVegas Casino compat. Only does anything when MineVegas Casino is installed.",
            "Luck leans each game toward the player: outcomes that are good for them become more likely than outcomes that",
            "aren't. A win, a winning pocket or duck, or a card that helps their hand more than an average card would.",
            "In a solo game the player who starts it is the one whose luck counts. In a group round everyone's luck counts:",
            "see groupRounds. Card games need MineVegas 1.1; the other games work with 1.0 too.")
            .translation(KEY + "minevegas").push("minevegas");
        CASINO_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        CASINO_ROULETTE = b.translation(KEY + "roulette").define("roulette", true);
        CASINO_SLOTS = b.translation(KEY + "slotMachine").define("slotMachine", true);
        CASINO_WHEEL = b.translation(KEY + "fortuneWheel").define("fortuneWheel", true);
        CASINO_PLINKO = b.translation(KEY + "plinko").define("plinko", true);
        CASINO_DERBY = b.translation(KEY + "duckDerby").define("duckDerby", true);
        CASINO_BLACKJACK = b.translation(KEY + "blackjack").define("blackjack", true);
        CASINO_BACCARAT = b.translation(KEY + "baccarat").define("baccarat", true);
        CASINO_POKER = b.translation(KEY + "poker").define("poker", true);
        CASINO_LEAN_PER_LUCK = b.comment("How much each luck point leans the game. 0.1 means each point makes good outcomes 10% more likely",
                "compared with the rest, so at luck 10 they're twice as likely.")
            .translation(KEY + "leanPerLuck").defineInRange("leanPerLuck", 0.1, 0.0, 10.0);
        CASINO_LEAN_MAX = b.comment("The most lean: 2.0 means good outcomes are at most twice as likely. Bad luck leans the other way,",
                "down to half as likely at 2.0.")
            .translation(KEY + "leanMax").defineInRange("leanMax", 2.0, 1.0, 10.0);
        CASINO_UNSET_ODDS = b.comment("Machines with no win chance set by the server play pure random. If true, luck still applies there:",
                "the game's natural odds get the lean. If false, luck only works where odds are set. Group roulette and group",
                "duck races always play at natural odds, so they follow this too.")
            .translation(KEY + "applyToUnsetOdds").define("applyToUnsetOdds", true);
        CASINO_GROUP_ROUNDS = b.comment("Luck also counts in group rounds (blackjack, baccarat and poker at a shared table, group roulette and",
                "group duck races), with the same lean for each player. A card dealt to one player's hand leans by their luck; a",
                "shared card or result leans by everyone's, so players backing different outcomes pull against each other.")
            .translation(KEY + "groupRounds").define("groupRounds", true);
        b.pop();

        b.comment("Texas Hold'em from Everflame Core (played on MineVegas poker tables). Only does anything when Everflame Core is",
                "installed. Players play against each other, so only luck above the lowest luck among the players in the hand",
                "counts. It leans the deal: stronger starting pairs are more likely, and each flop, turn and river card that would",
                "put the player ahead of everyone else is more likely.")
            .translation(KEY + "holdem").push("holdem");
        HOLDEM_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        HOLDEM_LEAN_PER_LUCK = b.comment("Lean per luck point above the lowest in the hand. 0.1 means twice as likely at 10 above.")
            .translation(KEY + "leanPerLuck").defineInRange("leanPerLuck", 0.1, 0.0, 10.0);
        HOLDEM_LEAN_MAX = b.comment("The most lean: 2.0 means the best starting pairs and the cards that put you ahead are at most",
                "twice as likely.")
            .translation(KEY + "leanMax").defineInRange("leanMax", 2.0, 1.0, 10.0);
        b.pop();

        b.comment("Enchanting table: luck may raise one enchantment on the item you just enchanted by a level.").translation(KEY + "enchanting").push("enchanting");
        ENCHANTING_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        ENCHANTING_PER_LUCK = b.comment("Chance per luck point.").translation(KEY + "upgradeChancePerLuck").defineInRange("upgradeChancePerLuck", 0.03, 0.0, 1.0);
        ENCHANTING_MAX = b.comment("Highest chance.").translation(KEY + "upgradeChanceMax").defineInRange("upgradeChanceMax", 0.3, 0.0, 1.0);
        ENCHANTING_OVER_MAX = b.comment("A separate roll: luck may take an enchantment that came out at its max level past it (Sharpness V to VI),",
            "up to maxLevelsPastMax. Never curses or one-level enchantments like Mending.")
            .translation(KEY + "overMax").define("overMax", true);
        ENCHANTING_OVER_MAX_PER_LUCK = b.comment("Chance per luck point of going one level past the max.")
            .translation(KEY + "overMaxChancePerLuck").defineInRange("overMaxChancePerLuck", 0.01, 0.0, 1.0);
        ENCHANTING_OVER_MAX_MAX = b.comment("Highest chance of going one level past the max.")
            .translation(KEY + "overMaxChanceMax").defineInRange("overMaxChanceMax", 0.1, 0.0, 1.0);
        ENCHANTING_LEVELS_PAST_MAX = b.comment("How many levels past the max an enchantment can go. Above 1, each success rolls the same chance again for another",
            "level, so every further level is rarer (at a 10% chance: +1 is 1 in 10, +2 is 1 in 100).")
            .translation(KEY + "maxLevelsPastMax").defineInRange("maxLevelsPastMax", 1, 1, 10);
        b.pop();

        b.comment("Archaeology: when you finish brushing suspicious sand, gravel or a modded brushable block, luck may",
            "turn up a second find from the same loot table.").translation(KEY + "archaeology").push("archaeology");
        ARCHAEOLOGY_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        ARCHAEOLOGY_PER_LUCK = b.comment("Chance per luck point of a second find.").translation(KEY + "bonusFindPerLuck").defineInRange("bonusFindPerLuck", 0.04, 0.0, 1.0);
        ARCHAEOLOGY_MAX = b.comment("Highest chance.").translation(KEY + "bonusFindMax").defineInRange("bonusFindMax", 0.4, 0.0, 1.0);
        b.pop();

        b.comment("Cobblemon compat. Only does anything when Cobblemon is installed.").translation(KEY + "cobblemon").push("cobblemon");
        COBBLEMON_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        COBBLEMON_SHINY = b.comment("Luck raises shiny odds.").translation(KEY + "shinyBoost").define("shinyBoost", true);
        COBBLEMON_SHINY_PER_LUCK = b.comment("Shiny odds boost per luck point for Pokemon spawned near you. 0.1 means each luck point makes a",
                "shiny 10% more likely (1 in 8192 becomes 1 in 4096 at luck 10). Bad luck makes shinies rarer the same way.")
            .translation(KEY + "shinyBoostPerLuck").defineInRange("shinyBoostPerLuck", 0.1, 0.0, 100.0);
        COBBLEMON_SHINY_MAX = b.comment("Largest boost: 1.0 means shinies at most twice as likely (or half as likely with bad luck).")
            .translation(KEY + "shinyBoostMax").defineInRange("shinyBoostMax", 1.0, 0.0, 100.0);
        COBBLEMON_DROPS = b.comment("Luck may give defeated Pokemon an extra drop roll.").translation(KEY + "extraDrops").define("extraDrops", true);
        COBBLEMON_DROP_PER_LUCK = b.comment("Chance per luck point that a defeated Pokemon rolls its drop table one extra time.")
            .translation(KEY + "extraDropRollPerLuck").defineInRange("extraDropRollPerLuck", 0.05, 0.0, 1.0);
        COBBLEMON_DROP_MAX = b.comment("Highest extra drop roll chance.").translation(KEY + "extraDropRollMax").defineInRange("extraDropRollMax", 0.5, 0.0, 1.0);
        b.pop();

        b.comment("Farmer's Delight compat. Only does anything when Farmer's Delight is installed.").translation(KEY + "farmersdelight").push("farmersdelight");
        FD_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        FD_CUTTING_PER_LUCK = b.comment("Cutting board: added chance per luck point for each chance-based output (works like Fortune on the knife).")
            .translation(KEY + "cuttingBonusPerLuck").defineInRange("cuttingBonusPerLuck", 0.02, 0.0, 1.0);
        FD_CUTTING_MAX = b.comment("Most added chance.").translation(KEY + "cuttingBonusMax").defineInRange("cuttingBonusMax", 0.2, 0.0, 1.0);
        b.pop();

        b.comment("Curios and Accessories compat: a vanilla Rabbit's Foot can be worn in the charm slot for luck.",
            "Luck from any worn accessory already counts everywhere in Better Luck.").translation(KEY + "accessories").push("accessories");
        CHARM_ENABLED = b.translation(KEY + "rabbitFootCharm").define("rabbitFootCharm", true);
        CHARM_LUCK = b.comment("Luck the worn Rabbit's Foot gives. Takes effect when it is next put on.")
            .translation(KEY + "rabbitFootLuck").defineInRange("rabbitFootLuck", 1.0, 0.0, 1024.0);
        b.pop();

        b.comment("Bountiful compat. Only does anything when Bountiful is installed. Bounties are made for the whole board before",
            "anyone looks at them, so luck works when you cash one in.").translation(KEY + "bountiful").push("bountiful");
        BOUNTIFUL_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        BOUNTIFUL_REWARD_PER_LUCK = b.comment("Extra item rewards per luck point, as a share of the reward (0.05 = 5% more).")
            .translation(KEY + "rewardBonusPerLuck").defineInRange("rewardBonusPerLuck", 0.05, 0.0, 10.0);
        BOUNTIFUL_REWARD_MAX = b.comment("Most extra (0.5 = up to 50% more items).").translation(KEY + "rewardBonusMax").defineInRange("rewardBonusMax", 0.5, 0.0, 10.0);
        b.pop();

        b.comment("Relics compat. Only does anything when Relics is installed. Rerolling a relic's ability stats uses the relic's",
            "own relic luck (0-100); for that reroll your luck counts as extra relic luck.").translation(KEY + "relics").push("relics");
        RELICS_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        RELICS_LUCK_PER_LUCK = b.comment("Relic luck added per luck point while rerolling.")
            .translation(KEY + "relicLuckPerLuck").defineInRange("relicLuckPerLuck", 2.0, 0.0, 100.0);
        RELICS_LUCK_MAX = b.comment("Most relic luck your luck can add.").translation(KEY + "relicLuckMax").defineInRange("relicLuckMax", 20.0, 0.0, 100.0);
        b.pop();

        b.comment("Villager trades. Luck takes a share off each trade's price while you trade, like a smaller Hero of the Village.",
            "Bad luck raises prices when negativeLuckPenalties is on.").translation(KEY + "villagers").push("villagers");
        VILLAGERS_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        VILLAGERS_OTHER_TRADERS = b.comment("Also wandering traders and Visiting Villagers' visitors. Their prices go back to normal when you stop trading.")
            .translation(KEY + "wanderingTraders").define("wanderingTraders", true);
        VILLAGERS_DISCOUNT_PER_LUCK = b.comment("Discount per luck point, as a share of the price (0.02 = 2%).")
            .translation(KEY + "discountPerLuck").defineInRange("discountPerLuck", 0.02, 0.0, 1.0);
        VILLAGERS_DISCOUNT_MAX = b.comment("Most discount (0.2 = 20%).").translation(KEY + "discountMax").defineInRange("discountMax", 0.2, 0.0, 1.0);
        b.pop();

        b.comment("Iron's Spells 'n Spellbooks compat. Only does anything when it is installed. Scrolls from loot (and spellbooks or",
            "weapons that come with a spell) roll a quality from 0 to 1 that sets the spell's level; luck raises it.")
            .translation(KEY + "ironsspellbooks").push("ironsspellbooks");
        IRONS_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        IRONS_QUALITY_PER_LUCK = b.comment("Quality added per luck point (0.02 = +2%). Never goes past the spell's max level.")
            .translation(KEY + "spellQualityPerLuck").defineInRange("spellQualityPerLuck", 0.02, 0.0, 1.0);
        IRONS_QUALITY_MAX = b.comment("Most quality luck can add (0.2 = +20%).")
            .translation(KEY + "spellQualityMax").defineInRange("spellQualityMax", 0.2, 0.0, 1.0);
        b.pop();

        b.comment("Tensura: Reincarnated compat. Only does anything when Tensura is installed. Each part uses the luck of the",
            "player doing it; bad luck works against them when negativeLuckPenalties is on.").translation(KEY + "tensura").push("tensura");
        TENSURA_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        TENSURA_ENGRAVINGS = b.comment("Engravings your gear gains from EP: luck may raise the engraving's rarity a step and lowers the curse chance.")
            .translation(KEY + "engravings").define("engravings", true);
        TENSURA_ENGRAVING_PER_LUCK = b.comment("Chance per luck point that a new engraving's rarity goes up a step (common > uncommon > rare > epic).")
            .translation(KEY + "engravingUpgradePerLuck").defineInRange("engravingUpgradePerLuck", 0.03, 0.0, 1.0);
        TENSURA_ENGRAVING_MAX = b.comment("Highest rarity upgrade chance.").translation(KEY + "engravingUpgradeMax").defineInRange("engravingUpgradeMax", 0.3, 0.0, 1.0);
        TENSURA_CURSE_PER_LUCK = b.comment("Share of the curse chance that luck takes away per luck point (0.05 = 5% of it).")
            .translation(KEY + "curseReductionPerLuck").defineInRange("curseReductionPerLuck", 0.05, 0.0, 1.0);
        TENSURA_CURSE_MAX = b.comment("Most of the curse chance luck can take away (0.5 = half).").translation(KEY + "curseReductionMax")
            .defineInRange("curseReductionMax", 0.5, 0.0, 1.0);
        TENSURA_SKILLS = b.comment("Skill chances: gaining a skill by predation (Predator, Gluttony) and copying one (Great Sage, Pride).")
            .translation(KEY + "skillChances").define("skillChances", true);
        TENSURA_SKILL_PER_LUCK = b.comment("Percentage points added to those chances per luck point.")
            .translation(KEY + "skillChancePerLuck").defineInRange("skillChancePerLuck", 1.0, 0.0, 100.0);
        TENSURA_SKILL_MAX = b.comment("Most percentage points luck can add.").translation(KEY + "skillChanceMax").defineInRange("skillChanceMax", 10.0, 0.0, 100.0);
        TENSURA_LEARNING = b.comment("Learning: luck may roll learning progress twice and keep the better roll, and lowers the chance of the",
            "penalty after a failed attempt.").translation(KEY + "learning").define("learning", true);
        TENSURA_LEARNING_PER_LUCK = b.comment("Per luck point: the chance of the better-of-two roll, and the share of the penalty chance taken away.")
            .translation(KEY + "learningPerLuck").defineInRange("learningPerLuck", 0.05, 0.0, 1.0);
        TENSURA_LEARNING_MAX = b.comment("Highest value of both.").translation(KEY + "learningMax").defineInRange("learningMax", 0.5, 0.0, 1.0);
        TENSURA_SUMMONING = b.comment("Summoning: Summon Daemon brings greater and arch daemons more often, Summon Otherworlder fails less.")
            .translation(KEY + "summoning").define("summoning", true);
        TENSURA_SUMMON_PER_LUCK = b.comment("Percentage points per luck point, added to the greater and arch daemon chances and taken off the",
            "otherworlder fail chance.").translation(KEY + "summonPerLuck").defineInRange("summonPerLuck", 1.0, 0.0, 100.0);
        TENSURA_SUMMON_MAX = b.comment("Most percentage points luck can move.").translation(KEY + "summonMax").defineInRange("summonMax", 10.0, 0.0, 100.0);
        TENSURA_REINCARNATION = b.comment("Reincarnation: luck adds to the chance of a bonus unique skill.").translation(KEY + "reincarnation")
            .define("reincarnation", true);
        TENSURA_UNIQUE_PER_LUCK = b.comment("Percentage points added to the bonus unique skill chance per luck point.")
            .translation(KEY + "bonusUniquePerLuck").defineInRange("bonusUniquePerLuck", 2.0, 0.0, 100.0);
        TENSURA_UNIQUE_MAX = b.comment("Most percentage points luck can add.").translation(KEY + "bonusUniqueMax").defineInRange("bonusUniqueMax", 20.0, 0.0, 100.0);
        TENSURA_SPIRITS = b.comment("Praying Path: luck makes higher elemental spirit levels likelier.").translation(KEY + "prayingPath")
            .define("prayingPath", true);
        TENSURA_SPIRIT_PER_LUCK = b.comment("Per luck point, how much the spirit roll is lowered (0.02 = 2%); a lower roll means a higher spirit.")
            .translation(KEY + "spiritRollPerLuck").defineInRange("spiritRollPerLuck", 0.02, 0.0, 1.0);
        TENSURA_SPIRIT_MAX = b.comment("Most the roll can be lowered.").translation(KEY + "spiritRollMax").defineInRange("spiritRollMax", 0.2, 0.0, 1.0);
        TENSURA_CRITS = b.comment("Luck adds to the critical hit chance from ManasCore (which Tensura uses). Off by default: it changes all",
            "combat, not just Tensura's. Works with any mod built on ManasCore.").translation(KEY + "luckyCrits").define("luckyCrits", false);
        TENSURA_CRIT_PER_LUCK = b.comment("Critical hit chance added per luck point (0.01 = +1%).")
            .translation(KEY + "critChancePerLuck").defineInRange("critChancePerLuck", 0.01, 0.0, 1.0);
        TENSURA_CRIT_MAX = b.comment("Most crit chance luck can add.").translation(KEY + "critChanceMax").defineInRange("critChanceMax", 0.1, 0.0, 1.0);
        b.pop();

        b.comment("Ice and Fire compat. Only does anything when Ice and Fire is installed. Its structure chests (in its chest/",
            "folder) get chest luck through the loot rules.").translation(KEY + "iceandfire").push("iceandfire");
        IAF_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        IAF_DRAGON_HARVEST = b.comment("Harvesting a dead dragon: luck may give a second drop. Never a second egg or other unstackable item.")
            .translation(KEY + "dragonHarvest").define("dragonHarvest", true);
        IAF_DRAGON_PER_LUCK = b.comment("Chance per luck point of a second drop from each harvest.")
            .translation(KEY + "dragonHarvestPerLuck").defineInRange("dragonHarvestPerLuck", 0.05, 0.0, 1.0);
        IAF_DRAGON_MAX = b.comment("Highest second drop chance.").translation(KEY + "dragonHarvestMax").defineInRange("dragonHarvestMax", 0.5, 0.0, 1.0);
        IAF_TROLL_WEAPON = b.comment("A troll you kill drops its weapon more often (normally 1 in 3).").translation(KEY + "trollWeapon").define("trollWeapon", true);
        IAF_HIPPOCAMPUS = b.comment("Taming a hippocampus with kelp works more often (normally 1 in 3).").translation(KEY + "hippocampusTaming")
            .define("hippocampusTaming", true);
        IAF_COCKATRICE_EGGS = b.comment("A rotten egg you throw hatches a cockatrice more often (normally 1 in 4).").translation(KEY + "cockatriceEggs")
            .define("cockatriceEggs", true);
        IAF_PIXIES = b.comment("Hitting a pixie makes it drop what it stole more often (normally 1 in 3).").translation(KEY + "pixies").define("pixies", true);
        IAF_ROLL_PER_LUCK = b.comment("For the troll, hippocampus, cockatrice egg and pixie rolls: chance per luck point that a miss counts as a",
            "hit. Bad luck makes a hit count as a miss instead.").translation(KEY + "rollPerLuck").defineInRange("rollPerLuck", 0.03, 0.0, 1.0);
        IAF_ROLL_MAX = b.comment("Highest chance.").translation(KEY + "rollMax").defineInRange("rollMax", 0.3, 0.0, 1.0);
        b.pop();

        b.comment("Ex Deorum compat. Only does anything when Ex Deorum is installed. Only players count: mechanical sieves and",
            "hammers, and fake players such as deployers, get no luck. Luck adds to Fortune, never replaces it.")
            .translation(KEY + "exdeorum").push("exdeorum");
        EXD_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        EXD_SIEVING = b.comment("Sieving by hand: each result may be rolled a second time, like a Fortune level on the mesh does.")
            .translation(KEY + "sieving").define("sieving", true);
        EXD_SIEVE_PER_LUCK = b.comment("Chance per luck point of a second roll of each sieve result (one Fortune level on a mesh is 0.3).")
            .translation(KEY + "sievePerLuck").defineInRange("sievePerLuck", 0.03, 0.0, 1.0);
        EXD_SIEVE_MAX = b.comment("Highest second roll chance.").translation(KEY + "sieveMax").defineInRange("sieveMax", 0.3, 0.0, 1.0);
        EXD_HAMMERING = b.comment("Hammering: a chance of one more of the hammer's result.").translation(KEY + "hammering").define("hammering", true);
        EXD_HAMMER_PER_LUCK = b.comment("Chance per luck point of one more result from a hammered block.")
            .translation(KEY + "hammerPerLuck").defineInRange("hammerPerLuck", 0.02, 0.0, 1.0);
        EXD_HAMMER_MAX = b.comment("Highest chance.").translation(KEY + "hammerMax").defineInRange("hammerMax", 0.2, 0.0, 1.0);
        EXD_CROOKING = b.comment("Crooking leaves: the chances of silkworms, string and the other crook drops go up.")
            .translation(KEY + "crooking").define("crooking", true);
        EXD_CROOK_PER_LUCK = b.comment("How much more likely each crook drop gets per luck point (0.05 = 5% more likely).")
            .translation(KEY + "crookPerLuck").defineInRange("crookPerLuck", 0.05, 0.0, 10.0);
        EXD_CROOK_MAX = b.comment("Most luck can add (0.5 = half again as likely).").translation(KEY + "crookMax").defineInRange("crookMax", 0.5, 0.0, 10.0);
        b.pop();

        b.comment("The Aether compat. Only does anything when The Aether is installed. Its dungeon chests get chest luck, its bosses",
            "count as bosses, and its dungeon keys and Life Shards are on the item blacklist.").translation(KEY + "aether").push("aether");
        AETHER_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        AETHER_HOLYSTONE = b.comment("Holystone tools and weapons: luck may give another try at the ambrosium shard they sometimes drop.")
            .translation(KEY + "holystone").define("holystone", true);
        AETHER_AMBROSIUM_PER_LUCK = b.comment("Chance per luck point of another ambrosium try (1.0 = always, which doubles the chance).")
            .translation(KEY + "ambrosiumPerLuck").defineInRange("ambrosiumPerLuck", 0.1, 0.0, 1.0);
        AETHER_AMBROSIUM_MAX = b.comment("Highest chance.").translation(KEY + "ambrosiumMax").defineInRange("ambrosiumMax", 1.0, 0.0, 1.0);
        AETHER_CANDY_CANE = b.comment("The Candy Cane Sword drops a candy cane more often (normally 1 in 2).").translation(KEY + "candyCane").define("candyCane", true);
        AETHER_PIG_SLAYER = b.comment("The Pig Slayer doubles pig drops more often (normally 1 in 4).").translation(KEY + "pigSlayer").define("pigSlayer", true);
        AETHER_ROLL_PER_LUCK = b.comment("For the Candy Cane Sword and Pig Slayer rolls: chance per luck point that a miss counts as a hit. Bad luck",
            "makes a hit count as a miss instead.").translation(KEY + "rollPerLuck").defineInRange("rollPerLuck", 0.03, 0.0, 1.0);
        AETHER_ROLL_MAX = b.comment("Highest chance.").translation(KEY + "rollMax").defineInRange("rollMax", 0.3, 0.0, 1.0);
        AETHER_SHEEPUFF = b.comment("Shearing a Sheepuff with shears: luck may roll the wool count twice and keep the better roll (bad luck keeps",
            "the worse).").translation(KEY + "sheepuffWool").define("sheepuffWool", true);
        AETHER_WOOL_PER_LUCK = b.comment("Chance per luck point of the second roll.").translation(KEY + "woolPerLuck").defineInRange("woolPerLuck", 0.05, 0.0, 1.0);
        AETHER_WOOL_MAX = b.comment("Highest chance.").translation(KEY + "woolMax").defineInRange("woolMax", 0.5, 0.0, 1.0);
        AETHER_GOLDEN_AMBER = b.comment("Stripping Golden Oak with an axe: luck may give a second roll of golden amber.")
            .translation(KEY + "goldenAmber").define("goldenAmber", true);
        AETHER_AMBER_PER_LUCK = b.comment("Chance per luck point of the second roll.").translation(KEY + "amberPerLuck").defineInRange("amberPerLuck", 0.05, 0.0, 1.0);
        AETHER_AMBER_MAX = b.comment("Highest chance.").translation(KEY + "amberMax").defineInRange("amberMax", 0.5, 0.0, 1.0);
        b.pop();

        b.comment("The Frozen Dominion compat. Only does anything when it is installed. Extra rolls never add the citadel's keys",
            "(they open its gates, chambers and Chained Coffers one at a time), and extra rolls on its bosses and other citadel",
            "mobs keep to bossUniqueLimit, as with any boss.").translation(KEY + "frozenDominion").push("frozenDominion");
        FROZEN_DOMINION_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        FROZEN_WEDDING_WELL = b.comment("The Wedding Well: luck may draw your prize twice and keep the rarer one (bad luck keeps the commoner one). Each",
                "prize still comes only once.")
            .translation(KEY + "weddingWell").define("weddingWell", true);
        FROZEN_WELL_PER_LUCK = b.comment("Chance per luck point of the second draw.")
            .translation(KEY + "wellPerLuck").defineInRange("wellPerLuck", 0.05, 0.0, 1.0);
        FROZEN_WELL_MAX = b.comment("Highest chance.")
            .translation(KEY + "wellMax").defineInRange("wellMax", 0.5, 0.0, 1.0);
        FROZEN_EVERFROST = b.comment("Everfrost armour drops from Frostbound Sentinels more often.")
            .translation(KEY + "everfrostArmour").define("everfrostArmour", true);
        FROZEN_EVERFROST_PER_LUCK = b.comment("How much more likely it gets per luck point (0.1 = 10% more likely).")
            .translation(KEY + "everfrostPerLuck").defineInRange("everfrostPerLuck", 0.1, 0.0, 10.0);
        FROZEN_EVERFROST_MAX = b.comment("Most luck can add (1.0 = twice as likely).")
            .translation(KEY + "everfrostMax").defineInRange("everfrostMax", 1.0, 0.0, 10.0);
        b.pop();

        b.comment("The Echoes of Horizon compat. Only does anything when it is installed. Karkinos, Heracorn and The Burning One count",
            "as bosses, and extra rolls never add Void Keys or boss eggs.").translation(KEY + "echoesOfHorizon").push("echoesOfHorizon");
        ECHOES_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        ECHOES_CRAB_TRAP = b.comment("Emptying a crab trap brings up a Triton more often.")
            .translation(KEY + "crabTrap").define("crabTrap", true);
        ECHOES_TRITON_PER_LUCK = b.comment("Chance per luck point of another try at the Triton.")
            .translation(KEY + "tritonPerLuck").defineInRange("tritonPerLuck", 0.1, 0.0, 1.0);
        ECHOES_TRITON_MAX = b.comment("Highest chance (1.0 = always another try, so about twice as many Tritons).")
            .translation(KEY + "tritonMax").defineInRange("tritonMax", 1.0, 0.0, 1.0);
        b.pop();

        b.comment("The Re-Cased compat. Only does anything when Re-Cased is installed. Each item on a loot case's reel may be rolled",
            "twice, keeping the rarer one (bad luck keeps the commoner one).").translation(KEY + "recased").push("recased");
        RECASED_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        RECASED_PER_LUCK = b.comment("Chance per luck point of the second roll.").translation(KEY + "reelPerLuck").defineInRange("reelPerLuck", 0.05, 0.0, 1.0);
        RECASED_MAX = b.comment("Highest chance.").translation(KEY + "reelMax").defineInRange("reelMax", 0.5, 0.0, 1.0);
        b.pop();

        b.comment("Arkane Domains compat. Only does anything when it is installed. Its bosses and jars roll each drop by a set chance;",
            "luck makes each one likelier but never adds a second copy.")
            .translation(KEY + "arkaneDomains").push("arkaneDomains");
        ARKANE_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        ARKANE_BOSSES = b.comment("The Cursed Pharaoh, Dark Shaman, Savage Druid and Warlock, when a player gets the kill.")
            .translation(KEY + "bossRelics").define("bossRelics", true);
        ARKANE_JARS = b.comment("Ancient jars, seed jars and ancient amphoras you break.")
            .translation(KEY + "jars").define("jars", true);
        ARKANE_DROP_PER_LUCK = b.comment("How much more likely each drop gets per luck point (0.05 = 5% more likely).")
            .translation(KEY + "dropPerLuck").defineInRange("dropPerLuck", 0.05, 0.0, 10.0);
        ARKANE_DROP_MAX = b.comment("Most luck can add (0.5 = half again as likely).")
            .translation(KEY + "dropMax").defineInRange("dropMax", 0.5, 0.0, 10.0);
        b.pop();

        b.comment("The Sift compat. Only does anything when it is installed. Bartering with a Singer for a Soul Block can give extra",
            "rewards, with the same odds as piglins ([loot.bartering]).")
            .translation(KEY + "theSift").push("theSift");
        SIFT_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        b.pop();

        b.comment("Wan's Ancient Beasts compat. Only does anything when it is installed. Brushing suspicious ice can turn up a second",
            "find, with the [archaeology] odds.")
            .translation(KEY + "wanAncientBeasts").push("wanAncientBeasts");
        WAB_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        b.pop();

        b.comment("Dwarf's Tyranny compat. Only does anything when it is installed. Cracking a Resonant Geode gives an epic gem 10% of the",
            "time and a rare one 30%; luck makes both likelier.")
            .translation(KEY + "dwarfsTyranny").push("dwarfsTyranny");
        DWARFS_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        DWARFS_GEM_PER_LUCK = b.comment("How much more likely the better gems get per luck point (0.05 = 5% more likely).")
            .translation(KEY + "gemPerLuck").defineInRange("gemPerLuck", 0.05, 0.0, 10.0);
        DWARFS_GEM_MAX = b.comment("Most luck can add (0.5 = half again as likely).")
            .translation(KEY + "gemMax").defineInRange("gemMax", 0.5, 0.0, 10.0);
        DWARFS_REQUESTS = b.comment("Luck also counts when you bring a dwarf the gem it asked for: a chance of a reward meant for a better gem, and",
            "an amount closer to the highest. Bad luck does the opposite.")
            .translation(KEY + "gemRequests").define("gemRequests", true);
        DWARFS_REQUEST_PER_LUCK = b.comment("Per luck point: the chance of the better reward, and how far the amount moves (0.05 = 5%).")
            .translation(KEY + "requestPerLuck").defineInRange("requestPerLuck", 0.05, 0.0, 1.0);
        DWARFS_REQUEST_MAX = b.comment("The most that can reach.")
            .translation(KEY + "requestMax").defineInRange("requestMax", 0.5, 0.0, 1.0);
        b.pop();

        b.comment("Jaden's Nether Expansion compat. Only does anything when it is installed. Loot that appears in a Brazier Chest when you",
            "light it gets chest luck.")
            .translation(KEY + "netherExpansion").push("netherExpansion");
        NETHEREXP_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        b.pop();

        b.comment("Gateway of Doom compat. Only does anything when it is installed. The luck of the player who opened the gateway counts,",
            "if they are online when it pays out. Rewards stay within the limits set in the gateway's own config.")
            .translation(KEY + "gatewayOfDoom").push("gatewayOfDoom");
        GATEWAY_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        GATEWAY_REWARD_PER_LUCK = b.comment("Per luck point: how much likelier a chance reward gets, and how far each amount moves towards its highest (0.05 = 5%).",
                "For gateways that draw random rewards: the chance of one more draw.")
            .translation(KEY + "rewardPerLuck").defineInRange("rewardPerLuck", 0.05, 0.0, 1.0);
        GATEWAY_REWARD_MAX = b.comment("Highest value of each.")
            .translation(KEY + "rewardMax").defineInRange("rewardMax", 0.5, 0.0, 1.0);
        b.pop();

        b.comment("Incursions compat. Only does anything when it is installed. Victory loot gets extra rolls with the [loot.boxes] odds. When",
            "every player nearby gets a payout, each one uses that player's luck; a shared payout uses the luckiest player nearby.")
            .translation(KEY + "incursions").push("incursions");
        INCURSIONS_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        b.pop();

        b.comment("Ancient Remnants compat. Only does anything when it is installed. Mobs you fight drop Research Scraps more often",
            "(normally 1 in 500).")
            .translation(KEY + "ancientRemnants").push("ancientRemnants");
        REMNANTS_ENABLED = b.translation(KEY + "enabled").define("enabled", true);
        REMNANTS_SCRAP_PER_LUCK = b.comment("How much more likely a scrap gets per luck point (0.1 = 10% more likely).")
            .translation(KEY + "scrapPerLuck").defineInRange("scrapPerLuck", 0.1, 0.0, 10.0);
        REMNANTS_SCRAP_MAX = b.comment("Most luck can add (1.0 = twice as likely).")
            .translation(KEY + "scrapMax").defineInRange("scrapMax", 1.0, 0.0, 10.0);
        b.pop();

        b.comment("Aquaculture compat. Only does anything when it is installed. Its boxes use [loot.boxes].")
            .translation(KEY + "aquaculture").push("aquaculture");
        AQUA_DOUBLE_HOOK = b.comment("A rod with a double hook catches two at once more often.")
            .translation(KEY + "doubleHook").define("doubleHook", true);
        AQUA_DOUBLE_HOOK_PER_LUCK = b.comment("How much more likely a double catch gets per luck point (0.05 = 5% more likely).")
            .translation(KEY + "doubleHookPerLuck").defineInRange("doubleHookPerLuck", 0.05, 0.0, 10.0);
        AQUA_DOUBLE_HOOK_MAX = b.comment("Most luck can add (0.5 = half again as likely).")
            .translation(KEY + "doubleHookMax").defineInRange("doubleHookMax", 0.5, 0.0, 10.0);
        b.pop();

        b.comment("Kingdoms: Villager Retaliation compat. Only does anything when it is installed. Its quest rewards use [loot.quests].")
            .translation(KEY + "villagerRetaliation").push("villagerRetaliation");
        VR_GIFTS = b.comment("Gifts from villagers who think highly of you get bigger. Single items like a shield or a sword stay single.")
            .translation(KEY + "gifts").define("gifts", true);
        VR_GIFT_PER_LUCK = b.comment("Share added to a gift per luck point (0.05 = 5% more).")
            .translation(KEY + "giftPerLuck").defineInRange("giftPerLuck", 0.05, 0.0, 10.0);
        VR_GIFT_MAX = b.comment("Most extra (0.5 = up to 50% more).")
            .translation(KEY + "giftMax").defineInRange("giftMax", 0.5, 0.0, 10.0);
        VR_RARE_TRADES = b.comment("Rare skill trades turn up more often when a villager or wandering trader works out new trades. The luck of whoever",
                "is trading counts, or else of the nearest player within 16 blocks.")
            .translation(KEY + "rareTrades").define("rareTrades", true);
        VR_TRADE_PER_LUCK = b.comment("Chance per luck point of another try at each rare trade.")
            .translation(KEY + "tradePerLuck").defineInRange("tradePerLuck", 0.05, 0.0, 1.0);
        VR_TRADE_MAX = b.comment("Highest chance.")
            .translation(KEY + "tradeMax").defineInRange("tradeMax", 0.5, 0.0, 1.0);
        b.pop();

        b.comment("Taming pets from other mods. Each switch only does anything when its mod is installed.")
            .translation(KEY + "taming").push("taming");
        TAMING = Map.ofEntries(
            pet(b, "courier_owls", "courierOwls", "Courier Owls."),
            pet(b, "goblins_tyranny", "glitterons", "Glitterons (Goblin's Tyranny)."),
            pet(b, "frozen_dominion", "winterOwls", "Winter Owls (The Frozen Dominion)."),
            pet(b, "eoh", "echoesPets", "Axol Whales, Dracopouiks and Rhoats (Echoes of Horizon)."),
            pet(b, "alexscaves", "alexsCavesPets", "Candicorns, Raycats, Subterranodons, Tremorsauruses and Tremorzillas (Alex's Caves)."),
            pet(b, "the_sift", "blubs", "Blubs (The Sift)."),
            pet(b, "wan_ancient_beasts", "ancientBeasts", "Gliders and Soarers (Wan's Ancient Beasts)."),
            pet(b, "legendary_monsters", "legendaryPets", "Skeloraptors, Guards and Knights (Legendary Monsters)."),
            pet(b, "arkane_domains", "reanimated", "Reanimated (Arkane Domains)."),
            pet(b, "mutated_items", "fireFoxes", "Fire Foxes (Mutated Items)."),
            pet(b, "sweety_archaeology", "spiderSpirits", "Spider Spirits (Sweety's Archaeology)."),
            pet(b, "the_great_outdoors", "newts", "Newts (The Great Outdoors)."));
        TAMING_PER_LUCK = b.comment("Chance per luck point that a failed try works anyway. Bad luck makes a good try fail instead.")
            .translation(KEY + "tamingPerLuck").defineInRange("tamingPerLuck", 0.03, 0.0, 1.0);
        TAMING_MAX = b.comment("Highest chance.")
            .translation(KEY + "tamingMax").defineInRange("tamingMax", 0.3, 0.0, 1.0);
        b.pop();

        b.comment("Apothic Attributes compat (the Apotheosis mods). Only does anything when it is installed. Luck changes the rolls",
            "themselves, so it doesn't show on the attribute screen. Bad luck takes the same amount away.")
            .translation(KEY + "apothicAttributes").push("apothicAttributes");
        APOTHIC_CRITS = b.comment("Luck adds to your critical hit chance.")
            .translation(KEY + "luckyCrits").define("luckyCrits", true);
        APOTHIC_CRIT_PER_LUCK = b.comment("Critical hit chance added per luck point (0.01 = +1%).")
            .translation(KEY + "critChancePerLuck").defineInRange("critChancePerLuck", 0.01, 0.0, 1.0);
        APOTHIC_CRIT_MAX = b.comment("Most crit chance luck can add.")
            .translation(KEY + "critChanceMax").defineInRange("critChanceMax", 0.1, 0.0, 1.0);
        APOTHIC_DODGES = b.comment("Luck adds to your dodge chance.")
            .translation(KEY + "luckyDodges").define("luckyDodges", true);
        APOTHIC_DODGE_PER_LUCK = b.comment("Dodge chance added per luck point (0.005 = +0.5%).")
            .translation(KEY + "dodgeChancePerLuck").defineInRange("dodgeChancePerLuck", 0.005, 0.0, 1.0);
        APOTHIC_DODGE_MAX = b.comment("Most dodge chance luck can add.")
            .translation(KEY + "dodgeChanceMax").defineInRange("dodgeChanceMax", 0.05, 0.0, 1.0);
        b.pop();

        b.translation(KEY + "debug").push("debug");
        DEBUG_LOG = b.comment("Log every luck calculation at info level. For testing only.").translation(KEY + "logLuckRolls").define("logLuckRolls", false);
        b.pop();

        SPEC = b.build();
    }

    private BLConfig() {}

    private static boolean isResourceLocation(Object o)
    {
        return o instanceof String s && ResourceLocation.tryParse(s) != null;
    }

    private static boolean isRegex(Object o)
    {
        if (!(o instanceof String s))
            return false;
        try
        {
            Pattern.compile(s);
            return true;
        }
        catch (PatternSyntaxException e)
        {
            return false;
        }
    }

    // ---------------------------------------------------------------- cached lookups

    private static List<? extends String> cachedItemSource;
    private static Set<Item> cachedItems = Set.of();
    private static List<? extends String> cachedTableSource;
    private static List<Pattern> cachedTables = List.of();
    private static java.util.Map<ResourceLocation, Boolean> cachedTableResults = new java.util.concurrent.ConcurrentHashMap<>();

    private static final Set<String> FROZEN_DOMINION_KEYS = Set.of("descent_key", "guard_key", "crypt_key", "throne_key", "cell_key",
        "spare_cell_key", "court_key", "ancestors_signet", "chamber_key", "archive_key", "storm_key", "shaft_key", "shackle_key", "last_key",
        "seal_core");
    private static final Set<String> ECHOES_UNIQUES = Set.of("void_key", "boss_egg_karkinos", "boss_egg_heracorn", "boss_egg_burning");
    private static final TagKey<EntityType<?>> MORE_BOSSES =
        TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath("betterluck", "bosses"));
    private static final Set<String> ECHOES_BOSSES = Set.of("karkinos", "heracorn", "the_burning_one");

    public static boolean isBlacklisted(Item item)
    {
        if (FROZEN_DOMINION_ENABLED.get())
        {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (id.getNamespace().equals("frozen_dominion") && FROZEN_DOMINION_KEYS.contains(id.getPath()))
                return true;
        }
        if (ECHOES_ENABLED.get())
        {
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (id.getNamespace().equals("eoh") && ECHOES_UNIQUES.contains(id.getPath()))
                return true;
        }
        List<? extends String> src = LOOT_BLACKLISTED_ITEMS.get();
        if (src != cachedItemSource)
        {
            // Resolved to items once per config change, so each check is a set lookup. Ids of mods that aren't
            // installed simply resolve to nothing.
            cachedItems = src.stream()
                .map(s -> ResourceLocation.tryParse(s.toLowerCase(Locale.ROOT)))
                .filter(Objects::nonNull)
                .flatMap(id -> BuiltInRegistries.ITEM.getOptional(id).stream())
                .collect(Collectors.toUnmodifiableSet());
            cachedItemSource = src;
        }
        return cachedItems.contains(item);
    }

    private static Map.Entry<String, ModConfigSpec.BooleanValue> pet(ModConfigSpec.Builder b, String mod, String key, String comment)
    {
        return Map.entry(mod, b.comment(comment).translation(KEY + key).define(key, true));
    }

    public static boolean isBoss(EntityType<?> type)
    {
        if (type.is(Tags.EntityTypes.BOSSES) || type.is(MORE_BOSSES))
            return true;
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        if (id.getNamespace().equals("eoh"))
            return ECHOES_ENABLED.get() && ECHOES_BOSSES.contains(id.getPath());
        // The Frozen Dominion keeps its bosses in its own tag, and its court's keepers carry one-of-a-kind items too.
        return FROZEN_DOMINION_ENABLED.get() && id.getNamespace().equals("frozen_dominion");
    }

    public static boolean isTableBlacklisted(ResourceLocation table)
    {
        List<? extends String> src = LOOT_BLACKLISTED_TABLES.get();
        if (src != cachedTableSource)
        {
            cachedTables = src.stream().map(Pattern::compile).toList();
            cachedTableResults = new java.util.concurrent.ConcurrentHashMap<>();
            cachedTableSource = src;
        }
        if (cachedTables.isEmpty())
            return false;
        // Each table id is matched once per config change.
        List<Pattern> patterns = cachedTables;
        return cachedTableResults.computeIfAbsent(table, id -> {
            String s = id.toString();
            for (Pattern p : patterns)
                if (p.matcher(s).matches())
                    return true;
            return false;
        });
    }
}
