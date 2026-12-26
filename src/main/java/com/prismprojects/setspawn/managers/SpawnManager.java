package com.prismprojects.setspawn.managers;

import com.prismprojects.setspawn.SetSpawnPlugin;
import net.kyori.adventure.bossbar.BossBar;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SpawnManager {

    private final SetSpawnPlugin plugin;
    private Location spawnLocation;
    private final Map<UUID, TeleportTask> activeTeleports = new HashMap<>();
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    private int teleportDelay;
    private boolean cancelOnMove;
    private double moveThreshold;
    private int cooldownSeconds;

    private List<String> warzoneWorlds;
    private int warzoneTeleportDelay;
    private String warzoneMessage;
    private boolean warzoneBlockWarps;
    private String warzoneBlockWarpsMessage;

    private boolean actionbarEnabled;
    private String actionbarMessage;
    private boolean bossbarEnabled;
    private String bossbarColor;
    private String bossbarOverlay;

    private int titleFadeIn;
    private int titleStay;
    private int titleFadeOut;
    private String cancelTitle;
    private String cancelSubtitle;
    private String successTitle;
    private String successSubtitle;

    private Map<String, SoundConfig> soundConfigs;
    private Map<String, String> messages;

    public SpawnManager(SetSpawnPlugin plugin) {
        this.plugin = plugin;
    }

    public void loadConfigValues() {
        FileConfiguration config = plugin.getConfig();
        teleportDelay = config.getInt("teleport-delay", 10);
        cancelOnMove = config.getBoolean("cancel-on-move", true);
        moveThreshold = config.getDouble("move-threshold", 1.0);
        cooldownSeconds = config.getInt("cooldown", 0);

        ConfigurationSection warzone = config.getConfigurationSection("warzone");
        if (warzone != null) {
            warzoneWorlds = warzone.getStringList("worlds");
            warzoneTeleportDelay = warzone.getInt("teleport-delay", 60);
            warzoneMessage = warzone.getString("message", "&eWarzone dimension detected — teleport delay increased to &6{seconds} &eseconds.");
            warzoneBlockWarps = warzone.getBoolean("block-warps", true);
            warzoneBlockWarpsMessage = warzone.getString("block-warps-message", "&cYou cannot use /warp in the Warzone dimension. Use /spawn instead.");
        } else {
            warzoneWorlds = List.of();
            warzoneTeleportDelay = 60;
            warzoneMessage = "&eWarzone dimension detected — teleport delay increased to &6{seconds} &eseconds.";
            warzoneBlockWarps = true;
            warzoneBlockWarpsMessage = "&cYou cannot use /warp in the Warzone dimension. Use /spawn instead.";
        }

        ConfigurationSection display = config.getConfigurationSection("display");
        if (display != null) {
            ConfigurationSection ab = display.getConfigurationSection("actionbar");
            if (ab != null) {
                actionbarEnabled = ab.getBoolean("enabled", true);
                actionbarMessage = ab.getString("message", "&eTeleporting in &6{seconds} &eseconds...");
            }
            ConfigurationSection bb = display.getConfigurationSection("bossbar");
            if (bb != null) {
                bossbarEnabled = bb.getBoolean("enabled", true);
                bossbarColor = bb.getString("color", "WHITE");
                bossbarOverlay = bb.getString("overlay", "PROGRESS");
            }
        }

        ConfigurationSection titles = config.getConfigurationSection("titles");
        if (titles != null) {
            titleFadeIn = titles.getInt("fade-in", 10);
            titleStay = titles.getInt("stay", 30);
            titleFadeOut = titles.getInt("fade-out", 10);
            cancelTitle = titles.getString("cancel-title", "&cCANCELLED");
            cancelSubtitle = titles.getString("cancel-subtitle", "&eStay still to teleport");
            successTitle = titles.getString("success-title", "&aTELEPORTED");
            successSubtitle = titles.getString("success-subtitle", "");
        }

        soundConfigs = new HashMap<>();
        ConfigurationSection sounds = config.getConfigurationSection("sounds");
        if (sounds != null) {
            for (String key : sounds.getKeys(false)) {
                ConfigurationSection s = sounds.getConfigurationSection(key);
                if (s != null) {
                    String soundKey = s.getString("sound", "minecraft:block.note_block.hat");
                    float volume = (float) s.getDouble("volume", 0.5);
                    float pitch = (float) s.getDouble("pitch", 1.0);
                    soundConfigs.put(key, new SoundConfig(soundKey, volume, pitch));
                }
            }
        }

        messages = new HashMap<>();
        ConfigurationSection msgs = config.getConfigurationSection("messages");
        if (msgs != null) {
            for (String key : msgs.getKeys(false)) {
                messages.put(key, msgs.getString(key, ""));
            }
        }
    }

    public void loadSpawn() {
        FileConfiguration config = plugin.getConfig();
        if (!config.contains("spawn")) {
            spawnLocation = null;
            return;
        }
        String worldName = config.getString("spawn.world");
        if (worldName == null) return;
        World world = Bukkit.getWorld(worldName);
        if (world == null) return;
        double x = config.getDouble("spawn.x");
        double y = config.getDouble("spawn.y");
        double z = config.getDouble("spawn.z");
        float yaw = (float) config.getDouble("spawn.yaw");
        float pitch = (float) config.getDouble("spawn.pitch");
        spawnLocation = new Location(world, x, y, z, yaw, pitch);
    }

    public void saveSpawn(Location location) {
        spawnLocation = location.clone();
        FileConfiguration config = plugin.getConfig();
        config.set("spawn.world", location.getWorld().getName());
        config.set("spawn.x", location.getX());
        config.set("spawn.y", location.getY());
        config.set("spawn.z", location.getZ());
        config.set("spawn.yaw", (double) location.getYaw());
        config.set("spawn.pitch", (double) location.getPitch());
        plugin.saveConfig();
    }

    public void reloadConfig() {
        plugin.reloadConfig();
        loadConfigValues();
        loadSpawn();
    }

    public boolean hasSpawn() {
        return spawnLocation != null;
    }

    public Location getSpawnLocation() {
        return spawnLocation;
    }

    public boolean hasActiveTeleport(Player player) {
        return activeTeleports.containsKey(player.getUniqueId());
    }

    public TeleportTask getActiveTeleport(Player player) {
        return activeTeleports.get(player.getUniqueId());
    }

    public void registerTeleport(Player player, TeleportTask task) {
        activeTeleports.put(player.getUniqueId(), task);
    }

    public void unregisterTeleport(Player player) {
        activeTeleports.remove(player.getUniqueId());
    }

    public void cancelAllTeleports() {
        for (TeleportTask task : activeTeleports.values()) {
            task.cancelTask(false);
        }
        activeTeleports.clear();
    }

    public boolean checkCooldown(Player player) {
        if (cooldownSeconds <= 0) return true;
        UUID uuid = player.getUniqueId();
        long now = System.currentTimeMillis();
        if (cooldowns.containsKey(uuid)) {
            long elapsed = now - cooldowns.get(uuid);
            if (elapsed < cooldownSeconds * 1000L) {
                return false;
            }
        }
        return true;
    }

    public void setCooldown(Player player) {
        if (cooldownSeconds > 0) {
            cooldowns.put(player.getUniqueId(), System.currentTimeMillis());
        }
    }

    public long getRemainingCooldown(Player player) {
        UUID uuid = player.getUniqueId();
        if (!cooldowns.containsKey(uuid)) return 0;
        long elapsed = System.currentTimeMillis() - cooldowns.get(uuid);
        long remaining = cooldownSeconds * 1000L - elapsed;
        return Math.max(0, remaining / 1000);
    }

    public boolean isDisabledWorld(Player player) {
        return plugin.getConfig().getStringList("disabled-worlds").contains(player.getWorld().getName());
    }

    public boolean isWarzoneWorld(Player player) {
        return warzoneWorlds != null && warzoneWorlds.contains(player.getWorld().getName());
    }

    public String getWarzoneMessage() {
        return warzoneMessage;
    }

    public boolean isWarzoneBlockWarps() {
        return warzoneBlockWarps;
    }

    public String getWarzoneBlockWarpsMessage() {
        return warzoneBlockWarpsMessage;
    }

    // ── Display helpers ──────────────────────────────────────────────

    public BossBar createBossBar() {
        BossBar.Color color;
        try {
            color = BossBar.Color.valueOf(bossbarColor);
        } catch (IllegalArgumentException e) {
            color = BossBar.Color.WHITE;
        }
        BossBar.Overlay overlay;
        try {
            overlay = BossBar.Overlay.valueOf(bossbarOverlay);
        } catch (IllegalArgumentException e) {
            overlay = BossBar.Overlay.PROGRESS;
        }
        return BossBar.bossBar(Component.text(""), 1.0f, color, overlay);
    }

    public String formatActionbar(int seconds) {
        return actionbarMessage.replace("{seconds}", String.valueOf(seconds));
    }

    public void sendActionBar(Player player, String message) {
        if (actionbarEnabled && message != null && !message.isEmpty()) {
            player.sendActionBar(colorize(message));
        }
    }

    public void updateBossBar(BossBar bar, int remaining, int total) {
        if (bar != null) {
            float progress = (float) remaining / (float) total;
            bar.progress(Math.max(0, Math.min(1, progress)));
        }
    }

    public void showCancelTitle(Player player) {
        showTitle(player, cancelTitle, cancelSubtitle);
    }

    public void showSuccessTitle(Player player) {
        showTitle(player, successTitle, successSubtitle);
    }

    private void showTitle(Player player, String titleStr, String subtitleStr) {
        Title.Times times = Title.Times.times(
                Duration.ofMillis(titleFadeIn * 50L),
                Duration.ofMillis(titleStay * 50L),
                Duration.ofMillis(titleFadeOut * 50L)
        );
        Component title = titleStr != null && !titleStr.isEmpty() ? colorize(titleStr) : Component.empty();
        Component subtitle = subtitleStr != null && !subtitleStr.isEmpty() ? colorize(subtitleStr) : Component.empty();
        player.showTitle(Title.title(title, subtitle, times));
    }

    // ── Sound helpers ────────────────────────────────────────────────

    public void playSound(Player player, String soundKey) {
        SoundConfig sc = soundConfigs.get(soundKey);
        if (sc == null) return;
        NamespacedKey key = NamespacedKey.fromString(sc.soundKey());
        if (key == null) return;
        player.playSound(net.kyori.adventure.sound.Sound.sound(key, net.kyori.adventure.sound.Sound.Source.AMBIENT, sc.volume(), sc.pitch()));
    }

    public String getMessage(String key) {
        return messages.getOrDefault(key, "");
    }

    public void sendMessage(Player player, String key) {
        String msg = getMessage(key);
        if (msg != null && !msg.isEmpty()) {
            player.sendMessage(colorize(msg));
        }
    }

    public void sendMessage(Player player, String key, String placeholder, String value) {
        String msg = getMessage(key);
        if (msg != null && !msg.isEmpty()) {
            msg = msg.replace(placeholder, value);
            player.sendMessage(colorize(msg));
        }
    }

    // ── Utility ──────────────────────────────────────────────────────

    public static Component colorize(String message) {
        return LegacyComponentSerializer.legacySection().deserialize(
                ChatColor.translateAlternateColorCodes('&', message)
        );
    }

    public static String legacyColorize(String message) {
        return ChatColor.translateAlternateColorCodes('&', message);
    }

    public SetSpawnPlugin getPlugin() {
        return plugin;
    }

    public int getTeleportDelay(Player player) {
        if (isWarzoneWorld(player)) return warzoneTeleportDelay;
        return teleportDelay;
    }

    public boolean isCancelOnMove() {
        return cancelOnMove;
    }

    public boolean isBossbarEnabled() {
        return bossbarEnabled;
    }

    public double getMoveThreshold() {
        return moveThreshold;
    }

    public Map<String, SoundConfig> getSoundConfigs() {
        return soundConfigs;
    }

    public record SoundConfig(String soundKey, float volume, float pitch) {}
}
