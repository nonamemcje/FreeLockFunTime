package ru.server.freelock;

import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class FreeLockPlugin extends JavaPlugin {
    private static FreeLockPlugin instance;
    private final Map<UUID, Long> lastClaim = new ConcurrentHashMap<>();
    private final Set<UUID> notifiedReady = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final List<LockReward> rewards = new ArrayList<>();
    private long cooldownMillis;
    private String msgReady, msgCooldown, msgReceived, msgFull, msgNoPerm;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();
        loadConfigValues();
        loadRewards();
        getCommand("freelock").setExecutor(new FreeLockCommand(this));
        getServer().getPluginManager().registerEvents(new FreeLockMenu(), this);
        getServer().getPluginManager().registerEvents(new Listener() {
            @EventHandler public void onJoin(PlayerJoinEvent e) {
                Bukkit.getScheduler().runTaskLater(FreeLockPlugin.this, () -> notifyOnJoin(e.getPlayer()), 20L);
            }
        }, this);
        new BukkitRunnable() {
            @Override public void run() {
                long now = System.currentTimeMillis();
                for (Player p : Bukkit.getOnlinePlayers()) {
                    Long last = lastClaim.get(p.getUniqueId());
                    if (last == null || (now - last) >= cooldownMillis) {
                        if (!notifiedReady.contains(p.getUniqueId())) {
                            p.sendMessage(ItemStackBuilder.color(msgReady));
                            notifiedReady.add(p.getUniqueId());
                        }
                    }
                }
            }
        }.runTaskTimer(this, 20L, 20L);
        getLogger().info("FreeLock включён!");
    }

    public void reloadPlugin() { reloadConfig(); loadConfigValues(); loadRewards(); }
    private void loadConfigValues() {
        cooldownMillis = getConfig().getLong("cooldown-seconds", 600L) * 1000L;
        msgReady = getConfig().getString("messages.ready-notify", "&aОтмычка готова!");
        msgCooldown = getConfig().getString("messages.cooldown-notify", "&cЖдите %time%");
        msgReceived = getConfig().getString("messages.received", "&aТы получил: %reward%");
        msgFull = getConfig().getString("messages.inventory-full", "&cИнвентарь полон!");
        msgNoPerm = getConfig().getString("messages.no-permission", "&cНет прав!");
    }
    private void loadRewards() {
        rewards.clear();
        List<Map<?, ?>> list = getConfig().getMapList("rewards");
        for (Map<?, ?> map : list) {
            ConfigurationSection sec = getConfig().createSection("tmp", map);
            rewards.add(LockReward.fromSection(sec));
        }
        if (rewards.isEmpty()) getLogger().warning("Список rewards пуст!");
    }
    public boolean isReady(UUID uuid) {
        Long last = lastClaim.get(uuid);
        if (last == null) return true;
        return (System.currentTimeMillis() - last) >= cooldownMillis;
    }
    public long getRemainingSeconds(UUID uuid) {
        Long last = lastClaim.get(uuid);
        if (last == null) return 0;
        long rem = cooldownMillis - (System.currentTimeMillis() - last);
        return Math.max(0, rem / 1000L);
    }
    public void setClaimed(UUID uuid) {
        lastClaim.put(uuid, System.currentTimeMillis());
        notifiedReady.remove(uuid);
    }
    public LockReward getRandomReward() {
        int total = 0; for (LockReward r : rewards) total += r.getWeight();
        int rand = new Random().nextInt(total), cur = 0;
        for (LockReward r : rewards) { cur += r.getWeight(); if (rand < cur) return r; }
        return rewards.get(0);
    }
    public void notifyOnJoin(Player player) {
        if (isReady(player.getUniqueId()) && !notifiedReady.contains(player.getUniqueId())) {
            player.sendMessage(ItemStackBuilder.color(msgReady));
            notifiedReady.add(player.getUniqueId());
        }
    }
    public String getMsgCooldown() { return msgCooldown; }
    public String getMsgReceived() { return msgReceived; }
    public String getMsgFull() { return msgFull; }
    public String getMsgNoPerm() { return msgNoPerm; }
    public static FreeLockPlugin getInstance() { return instance; }
}
