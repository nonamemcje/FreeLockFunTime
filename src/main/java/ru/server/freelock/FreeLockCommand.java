package ru.server.freelock;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class FreeLockCommand implements CommandExecutor {
    private final FreeLockPlugin plugin;
    public FreeLockCommand(FreeLockPlugin plugin) { this.plugin = plugin; }
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) { sender.sendMessage("Только для игроков!"); return true; }
        Player player = (Player) sender;
        if (!player.hasPermission("freelock.use")) { player.sendMessage(ItemStackBuilder.color(plugin.getMsgNoPerm())); return true; }
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (player.hasPermission("freelock.admin")) { plugin.reloadPlugin(); player.sendMessage(ItemStackBuilder.color("&aКонфиг перезагружен!")); }
            return true;
        }
        FreeLockMenu.openMenu(plugin, player);
        return true;
    }
}
