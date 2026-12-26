package com.prismprojects.setspawn.commands;

import com.prismprojects.setspawn.managers.SpawnManager;
import com.prismprojects.setspawn.managers.WarpManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class SetWarpCommand implements TabExecutor {

    private final WarpManager warpManager;
    private final SpawnManager spawnManager;

    public SetWarpCommand(WarpManager warpManager, SpawnManager spawnManager) {
        this.warpManager = warpManager;
        this.spawnManager = spawnManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Only players can use this command.");
            return true;
        }

        if (!player.hasPermission("setspawn.setwarp")) {
            spawnManager.sendMessage(player, "no-permission");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(SpawnManager.legacyColorize("&cUsage: /" + label + " <name>"));
            return true;
        }

        String name = args[0];
        warpManager.setWarp(name, player.getLocation());
        player.sendMessage(SpawnManager.legacyColorize("&aWarp '&f" + name + "&a' has been set!"));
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
