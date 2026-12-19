package dev.alphasucks.betterluck.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.neoforged.fml.loading.FMLPaths;

public final class StartupConfig
{
    private record Entry(String section, String key, String comment) {}

    private static final List<Entry> ENTRIES = List.of(
        new Entry("compat", "overgeared", "Overgeared compat."),
        new Entry("compat", "locks", "Locks Reforged compat."),
        new Entry("compat", "minevegas", "MineVegas Casino compat."),
        new Entry("compat", "cobblemon", "Cobblemon compat."),
        new Entry("compat", "farmersdelight", "Farmer's Delight compat."),
        new Entry("compat", "bountiful", "Bountiful compat."),
        new Entry("compat", "curios", "Curios compat (the Rabbit's Foot charm)."),
        new Entry("compat", "accessories", "Accessories compat (the Rabbit's Foot charm)."),
        new Entry("compat", "lootr", "Lootr compat (archaeology bonus finds from Lootr's brushable blocks)."),
        new Entry("compat", "villagerretaliation", "Villager Retaliation compat (quest rewards, gifts and rare trades)."),
        new Entry("compat", "ironsspellbooks", "Iron's Spells 'n Spellbooks compat (luck on spell levels from loot)."),
        new Entry("compat", "relics", "Relics compat (luck when rerolling a relic's ability stats)."),
        new Entry("compat", "tensura", "Tensura: Reincarnated compat (engravings, skill chances, learning, summoning, reincarnation, praying path, crits)."),
        new Entry("compat", "iceandfire", "Ice and Fire compat (dragon harvests, troll weapons, hippocampus taming, cockatrice eggs, pixies)."),
        new Entry("compat", "exdeorum", "Ex Deorum compat (sieving, hammering and crooking by hand)."),
        new Entry("compat", "aether", "The Aether compat (Holystone ambrosium, Candy Cane Sword, Pig Slayer, Sheepuff wool, golden amber)."),
        new Entry("compat", "villageroverhaul", "Villager Overhaul compat (keeps the villager discount when it sets prices)."),
        new Entry("compat", "everflamecore", "Everflame Core compat (luck in its Texas Hold'em)."),
        new Entry("compat", "recased", "Re-Cased compat (the odds on a loot case's reel)."),
        new Entry("compat", "aquaculture", "Aquaculture compat (its boxes and the double hook)."),
        new Entry("compat", "treasureballoons", "Treasure Balloons compat (luck on a balloon's loot)."),
        new Entry("compat", "alexscaves", "Alex's Caves compat (bartering with Deep Ones)."),
        new Entry("compat", "arkanedomains", "Arkane Domains compat (boss relics and jars)."),
        new Entry("compat", "thesift", "The Sift compat (bartering with Singers)."),
        new Entry("compat", "wanancientbeasts", "Wan's Ancient Beasts compat (suspicious ice)."),
        new Entry("compat", "dwarfstyranny", "Dwarf's Tyranny compat (Resonant Geodes and gem requests)."),
        new Entry("compat", "netherexpansion", "Jaden's Nether Expansion compat (Brazier Chests)."),
        new Entry("compat", "gatewayofdoom", "Gateway of Doom compat (rewards)."),
        new Entry("compat", "incursions", "Incursions compat (victory loot)."),
        new Entry("compat", "frozendominion", "The Frozen Dominion compat (the Wedding Well and Everfrost armour)."),
        new Entry("compat", "ancientremnants", "Ancient Remnants compat (Research Scraps)."),
        new Entry("compat", "echoesofhorizon", "Echoes of Horizon compat (crab traps)."),
        new Entry("compat", "apothicattributes", "Apothic Attributes compat (crits and dodges)."),
        new Entry("features", "archaeology", "The archaeology bonus find (hooks into brushing)."),
        new Entry("features", "trialSpawners", "Luck for trial spawner rewards (hooks into trial spawners)."),
        new Entry("features", "enchantingTable", "Enchanting table luck (hooks into the enchanted-item trigger)."),
        new Entry("features", "villagerDiscount", "Villager and wandering trader discount (hooks into villagers' per-player prices and the trade screen)."),
        new Entry("features", "containers", "Chest luck for any container loot, whatever the table is called (hooks into filling containers and breaking blocks)."),
        new Entry("features", "piglinBartering", "Luck for piglin bartering (hooks into piglins taking gold)."),
        new Entry("features", "petTaming", "Luck for taming other mods' pets (hooks into each pet's taming roll)."));

    private static Map<String, Boolean> values;

    private StartupConfig() {}

    public static synchronized boolean enabled(String key)
    {
        if (values == null)
            values = load();
        return values.getOrDefault(key, true);
    }

    private static Map<String, Boolean> load()
    {
        Map<String, Boolean> read = new LinkedHashMap<>();
        try
        {
            Path file = FMLPaths.CONFIGDIR.get().resolve("betterluck-startup.toml");
            if (Files.exists(file))
                for (String line : Files.readAllLines(file, StandardCharsets.UTF_8))
                {
                    int hash = line.indexOf('#');
                    String text = (hash >= 0 ? line.substring(0, hash) : line).trim();
                    int eq = text.indexOf('=');
                    if (eq <= 0)
                        continue;
                    String value = text.substring(eq + 1).trim().toLowerCase(Locale.ROOT);
                    if (value.equals("true") || value.equals("false"))
                        read.put(text.substring(0, eq).trim(), Boolean.parseBoolean(value));
                }
            // Write the file when it's missing or lacks a switch (a new one after an update), keeping what's set.
            if (!ENTRIES.stream().allMatch(e -> read.containsKey(e.key())))
                write(file, read);
        }
        catch (IOException | RuntimeException e)
        {
            System.err.println("[Better Luck] Could not read betterluck-startup.toml, leaving everything on: " + e);
        }
        return read;
    }

    private static void write(Path file, Map<String, Boolean> read) throws IOException
    {
        StringBuilder out = new StringBuilder();
        out.append("# Better Luck startup switches. Read once when the game starts; restart the game after changing them.\n");
        out.append("# Turning one off means Better Luck never hooks into that mod or game feature at all.\n");
        out.append("# For everyday tuning use betterluck-server.toml instead (every feature there has its own switch too).\n");
        String section = null;
        for (Entry e : ENTRIES)
        {
            if (!e.section().equals(section))
            {
                section = e.section();
                out.append('\n').append('[').append(section).append("]\n");
            }
            out.append("\t# ").append(e.comment()).append('\n');
            out.append('\t').append(e.key()).append(" = ").append(read.getOrDefault(e.key(), true)).append('\n');
        }
        Files.createDirectories(file.getParent());
        Files.writeString(file, out.toString(), StandardCharsets.UTF_8);
    }
}
