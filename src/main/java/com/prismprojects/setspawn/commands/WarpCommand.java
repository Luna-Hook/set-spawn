package com.prismprojects.setspawn.commands;

import com.prismprojects.setspawn.SetSpawnPlugin;
import com.prismprojects.setspawn.managers.SpawnManager;
import com.prismprojects.setspawn.managers.TeleportTask;
import com.prismprojects.setspawn.managers.WarpManager;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class WarpCommand implements TabExecutor {

    private final WarpManager warpManager;
    private final SpawnManager spawnManager;
    private final SetSpawnPlugin plugin;

    public WarpCommand(WarpManager warpManager, SpawnManager spawnManager, SetSpawnPlugin plugin) {
        this.warpManager = warpManager;
        this.spawnManager = spawnManager;
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (!player.hasPermission("setspawn.warp")) {
            spawnManager.sendMessage(player, "no-permission");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(SpawnManager.legacyColorize("&cUsage: /" + label + " <name>"));
            return true;
        }

        String name = args[0];
        if (!warpManager.hasWarp(name)) {
            player.sendMessage(SpawnManager.legacyColorize("&cWarp '&f" + name + "&c' does not exist."));
            return true;
        }

        if (spawnManager.isWarzoneWorld(player)) {
            if (spawnManager.isWarzoneBlockWarps()) {
                player.sendMessage(SpawnManager.colorize(spawnManager.getWarzoneBlockWarpsMessage()));
                return true;
            }
        }

        if (spawnManager.hasActiveTeleport(player)) {
            spawnManager.sendMessage(player, "already-teleporting");
            return true;
        }

        if (!warpManager.checkCooldown(player)) {
            long remaining = warpManager.getRemainingCooldown(player);
            spawnManager.sendMessage(player, "warp-cooldown", "{seconds}", String.valueOf(remaining));
            return true;
        }

        Location target = warpManager.getWarp(name);
        int delay = spawnManager.getTeleportDelay(player);
        TeleportTask task = new TeleportTask(player, target, delay, spawnManager);

        if (spawnManager.isBossbarEnabled()) {
            BossBar bar = spawnManager.createBossBar();
            task.setBossBar(bar);
            player.showBossBar(bar);
        }

        spawnManager.registerTeleport(player, task);
        task.runTaskTimer(plugin, 0L, 20L);

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return new ArrayList<>(warpManager.getWarpNames());
        }
        return List.of();
    }
}
