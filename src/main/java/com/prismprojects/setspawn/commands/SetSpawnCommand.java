package com.prismprojects.setspawn.commands;

import com.prismprojects.setspawn.managers.SpawnManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class SetSpawnCommand implements CommandExecutor {

    private final SpawnManager manager;

    public SetSpawnCommand(SpawnManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("setspawn.reload")) {
                sender.sendMessage(SpawnManager.legacyColorize(manager.getMessage("no-permission")));
                return true;
            }
            manager.reloadConfig();
            sender.sendMessage(SpawnManager.legacyColorize(manager.getMessage("config-reloaded")));
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (!player.hasPermission("setspawn.set")) {
            manager.sendMessage(player, "no-permission");
            return true;
        }

        manager.saveSpawn(player.getLocation());
        manager.sendMessage(player, "spawn-set");
        return true;
    }
}
