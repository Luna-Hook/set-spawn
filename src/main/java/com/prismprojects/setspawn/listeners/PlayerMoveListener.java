package com.prismprojects.setspawn.listeners;

import com.prismprojects.setspawn.managers.SpawnManager;
import com.prismprojects.setspawn.managers.TeleportTask;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class PlayerMoveListener implements Listener {

    private final SpawnManager manager;

    public PlayerMoveListener(SpawnManager manager) {
        this.manager = manager;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerMove(PlayerMoveEvent event) {
        if (!manager.isCancelOnMove()) return;

        Player player = event.getPlayer();
        TeleportTask task = manager.getActiveTeleport(player);
        if (task == null || task.isCompleted()) return;

        Location from = task.getStartLocation();
        Location to = event.getTo();
        if (to == null) return;

        if (from.getWorld() != to.getWorld()) {
            task.cancelTask(true);
            return;
        }

        double threshold = manager.getMoveThreshold();
        double distanceSq = from.distanceSquared(to);

        if (distanceSq > threshold * threshold) {
            task.cancelTask(true);
        }
    }
}
