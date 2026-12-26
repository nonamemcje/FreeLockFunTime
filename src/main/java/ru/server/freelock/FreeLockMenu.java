package ru.server.freelock;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import java.util.Arrays;

public class FreeLockMenu implements Listener {
    private static final String TITLE = ItemStackBuilder.color("&8» &c&lБЕСПЛАТНАЯ ОТМЫЧКА &8«");
    public static void openMenu(FreeLockPlugin plugin, Player player) {
        Inventory inv = Bukkit.createInventory(null, 27, TITLE);
        ItemStack filler = ItemStackBuilder.build(Material.RED_STAINED_GLASS_PANE, " ");
        for (int i = 0; i < 27; i++) inv.setItem(i, filler);
        ItemStack center = ItemStackBuilder.build(Material.TRIPWIRE_HOOK, "&c&lБЕСПЛАТНАЯ ОТМЫЧКА", Arrays.asList("&7", "&fВы можете получить случайную отмычку", "&fкаждые &c10 минут&f абсолютно бесплатно!", "&7", "&eНажмите, чтобы получить отмычку!"));
        inv.setItem(13, center);
        player.openInventory(inv);
    }
    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!event.getView().getTitle().equals(TITLE)) return;
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player)) return;
        Player player = (Player) event.getWhoClicked();
        if (event.getRawSlot() != 13) return;
        FreeLockPlugin plugin = FreeLockPlugin.getInstance();
        if (!plugin.isReady(player.getUniqueId())) {
            long rem = plugin.getRemainingSeconds(player.getUniqueId());
            long m = rem / 60, s = rem % 60;
            player.sendMessage(ItemStackBuilder.color(plugin.getMsgCooldown().replace("%time%", m + " мин. " + s + " сек.")));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            player.closeInventory();
            return;
        }
        if (player.getInventory().firstEmpty() == -1) {
            player.sendMessage(ItemStackBuilder.color(plugin.getMsgFull()));
            player.playSound(player.getLocation(), Sound.ENTITY_VILLAGER_NO, 1f, 1f);
            return;
        }
        LockReward reward = plugin.getRandomReward();
        player.getInventory().addItem(reward.toItemStack());
        if (reward.getConsoleCommand() != null && !reward.getConsoleCommand().isEmpty()) {
            String cmd = reward.getConsoleCommand().replace("%player%", player.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
        }
        plugin.setClaimed(player.getUniqueId());
        player.sendMessage(ItemStackBuilder.color(plugin.getMsgReceived().replace("%reward%", reward.getDisplayName())));
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 1f);
        player.closeInventory();
    }
}
