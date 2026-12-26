package ru.server.freelock;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import java.util.List;

public class LockReward {
    private final String id;
    private final Material material;
    private final String name;
    private final List<String> lore;
    private final String consoleCommand;
    private final int weight;

    public LockReward(String id, Material material, String name, List<String> lore, String consoleCommand, int weight) {
        this.id = id; this.material = material; this.name = name; this.lore = lore; this.consoleCommand = consoleCommand; this.weight = weight;
    }

    public static LockReward fromSection(ConfigurationSection sec) {
        String id = sec.getString("id", "unknown");
        Material mat = Material.matchMaterial(sec.getString("material", "TRIPWIRE_HOOK"));
        if (mat == null) mat = Material.TRIPWIRE_HOOK;
        String name = sec.getString("name", "&fОтмычка");
        List<String> lore = sec.getStringList("lore");
        String cmd = sec.getString("command", "");
        int weight = Math.max(1, sec.getInt("weight", 1));
        return new LockReward(id, mat, name, lore, cmd, weight);
    }

    public String getId() { return id; }
    public String getDisplayName() { return name; }
    public String getConsoleCommand() { return consoleCommand; }
    public int getWeight() { return weight; }
    public ItemStack toItemStack() { return ItemStackBuilder.build(material, name, lore); }
}
