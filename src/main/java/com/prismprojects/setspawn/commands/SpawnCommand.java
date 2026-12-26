package com.prismprojects.setspawn.commands;

import com.prismprojects.setspawn.SetSpawnPlugin;
import com.prismprojects.setspawn.managers.SpawnManager;
import com.prismprojects.setspawn.managers.TeleportTask;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class SpawnCommand implements CommandExecutor {

    private final SpawnManager manager;
    private final SetSpawnPlugin plugin;

    public SpawnCommand(SpawnManager manager) {
        this.manager = manager;
        this.plugin = manager.getPlugin();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (!player.hasPermission("setspawn.use")) {
            manager.sendMessage(player, "no-permission");
            return true;
        }

        if (!manager.hasSpawn()) {
            manager.sendMessage(player, "no-spawn-set");
            return true;
        }

        if (manager.isDisabledWorld(player)) {
            manager.sendMessage(player, "world-disabled");
            return true;
        }

        if (manager.isWarzoneWorld(player)) {
            int delay = manager.getTeleportDelay(player);
            String msg = manager.getWarzoneMessage().replace("{seconds}", String.valueOf(delay));
            player.sendMessage(SpawnManager.colorize(msg));
        }

        if (manager.hasActiveTeleport(player)) {
            manager.sendMessage(player, "already-teleporting");
            return true;
        }

        if (!manager.checkCooldown(player)) {
            long remaining = manager.getRemainingCooldown(player);
            manager.sendMessage(player, "cooldown", "{seconds}", String.valueOf(remaining));
            return true;
        }

        TeleportTask task = new TeleportTask(player, manager.getSpawnLocation(), manager.getTeleportDelay(player), manager);

        if (manager.isBossbarEnabled()) {
            BossBar bar = manager.createBossBar();
            task.setBossBar(bar);
            player.showBossBar(bar);
        }

        manager.registerTeleport(player, task);
        task.runTaskTimer(plugin, 0L, 20L);

        return true;
    }
}
