package com.prismprojects.setspawn.managers;

import com.prismprojects.setspawn.SetSpawnPlugin;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class WarpManager {

    private final SetSpawnPlugin plugin;
    private final SpawnManager spawnManager;
    private final Map<String, Location> warps = new LinkedHashMap<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private int defaultCooldown;

    public WarpManager(SetSpawnPlugin plugin, SpawnManager spawnManager) {
        this.plugin = plugin;
        this.spawnManager = spawnManager;
    }

    public void loadConfigValues() {
        defaultCooldown = plugin.getConfig().getInt("warps.default-cooldown", 30);
    }

    public void loadWarps() {
        warps.clear();
        ConfigurationSection points = plugin.getConfig().getConfigurationSection("warps.points");
        if (points == null) return;
        for (String name : points.getKeys(false)) {
            ConfigurationSection s = points.getConfigurationSection(name);
            if (s == null) continue;
            String worldName = s.getString("world");
            if (worldName == null) continue;
            World world = Bukkit.getWorld(worldName);
            if (world == null) continue;
            double x = s.getDouble("x");
            double y = s.getDouble("y");
            double z = s.getDouble("z");
            float yaw = (float) s.getDouble("yaw");
            float pitch = (float) s.getDouble("pitch");
            warps.put(name, new Location(world, x, y, z, yaw, pitch));
        }
    }

    public void setWarp(String name, Location location) {
        warps.put(name, location.clone());
        String path = "warps.points." + name;
        FileConfiguration config = plugin.getConfig();
        config.set(path + ".world", location.getWorld().getName());
        config.set(path + ".x", location.getX());
        config.set(path + ".y", location.getY());
        config.set(path + ".z", location.getZ());
        config.set(path + ".yaw", (double) location.getYaw());
        config.set(path + ".pitch", (double) location.getPitch());
        plugin.saveConfig();
    }

    public Location getWarp(String name) {
        return warps.get(name);
    }

    public boolean hasWarp(String name) {
        return warps.containsKey(name);
    }

    public Set<String> getWarpNames() {
        return warps.keySet();
    }

    public boolean isEmpty() {
        return warps.isEmpty();
    }

    public boolean checkCooldown(Player player) {
        if (defaultCooldown <= 0) return true;
        UUID uuid = player.getUniqueId();
        if (cooldowns.containsKey(uuid)) {
            long elapsed = System.currentTimeMillis() - cooldowns.get(uuid);
            if (elapsed < defaultCooldown * 1000L) return false;
        }
        return true;
    }

    public void setCooldown(Player player) {
        if (defaultCooldown > 0) {
            cooldowns.put(player.getUniqueId(), System.currentTimeMillis());
        }
    }

    public long getRemainingCooldown(Player player) {
        UUID uuid = player.getUniqueId();
        if (!cooldowns.containsKey(uuid)) return 0;
        long elapsed = System.currentTimeMillis() - cooldowns.get(uuid);
        long remaining = defaultCooldown * 1000L - elapsed;
        return Math.max(0, remaining / 1000);
    }
}
