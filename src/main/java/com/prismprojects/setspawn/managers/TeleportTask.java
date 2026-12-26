package com.prismprojects.setspawn.managers;

import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class TeleportTask extends BukkitRunnable {

    private final Player player;
    private final Location startLocation;
    private final Location spawnLocation;
    private final int totalSeconds;
    private int remainingSeconds;
    private final SpawnManager manager;
    private BossBar bossBar;
    private boolean completed;

    public TeleportTask(Player player, Location targetLocation, int totalSeconds, SpawnManager manager) {
        this.player = player;
        this.startLocation = player.getLocation().clone();
        this.spawnLocation = targetLocation;
        this.totalSeconds = totalSeconds;
        this.remainingSeconds = totalSeconds;
        this.manager = manager;
        this.completed = false;

        player.setGlowing(true);

        if (manager.getSoundConfigs().containsKey("teleport-start")) {
            manager.playSound(player, "teleport-start");
        }

        if (manager.getSoundConfigs().containsKey("teleport-loading")) {
            manager.playSound(player, "teleport-loading");
        }
    }

    public void setBossBar(BossBar bossBar) {
        this.bossBar = bossBar;
    }

    public BossBar getBossBar() {
        return bossBar;
    }

    public Location getStartLocation() {
        return startLocation;
    }

    public Player getPlayer() {
        return player;
    }

    @Override
    public void run() {
        if (completed) return;

        if (remainingSeconds <= 0) {
            complete();
            return;
        }

        // Update displays
        String formatted = manager.formatActionbar(remainingSeconds);
        manager.sendActionBar(player, formatted);

        if (bossBar != null) {
            manager.updateBossBar(bossBar, remainingSeconds, totalSeconds);
        }

        // Tick sound
        if (manager.getSoundConfigs().containsKey("teleport-tick")) {
            manager.playSound(player, "teleport-tick");
        }

        remainingSeconds--;
    }

    private void complete() {
        completed = true;
        player.teleport(spawnLocation);
        manager.playSound(player, "teleport-success");
        manager.sendMessage(player, "success");
        manager.showSuccessTitle(player);
        manager.setCooldown(player);
        cleanup();
    }

    public void cancelTask(boolean notify) {
        if (completed) return;
        completed = true;
        if (notify) {
            manager.playSound(player, "teleport-cancel");
            manager.sendMessage(player, "cancelled");
            manager.showCancelTitle(player);
        }
        cleanup();
    }

    private void cleanup() {
        player.setGlowing(false);
        if (bossBar != null) {
            player.hideBossBar(bossBar);
        }
        manager.unregisterTeleport(player);
        cancel();
    }

    public boolean isCompleted() {
        return completed;
    }
}
