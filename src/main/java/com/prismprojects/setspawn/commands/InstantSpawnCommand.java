package com.prismprojects.setspawn.commands;

import com.prismprojects.setspawn.managers.SpawnManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class InstantSpawnCommand implements CommandExecutor {

    private final SpawnManager manager;

    public InstantSpawnCommand(SpawnManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (!player.hasPermission("setspawn.instant")) {
            manager.sendMessage(player, "no-permission");
            return true;
        }

        if (!manager.hasSpawn()) {
            manager.sendMessage(player, "no-spawn-set");
            return true;
        }

        player.teleport(manager.getSpawnLocation());
        manager.sendMessage(player, "success");
        return true;
    }
}
