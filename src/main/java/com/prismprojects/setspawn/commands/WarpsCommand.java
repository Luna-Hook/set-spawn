package com.prismprojects.setspawn.commands;

import com.prismprojects.setspawn.managers.WarpManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class WarpsCommand implements CommandExecutor {

    private final WarpManager warpManager;

    public WarpsCommand(WarpManager warpManager) {
        this.warpManager = warpManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (warpManager.isEmpty()) {
            sender.sendMessage("§cNo warps have been set.");
            return true;
        }

        sender.sendMessage("§6§lWarps:");
        for (String name : warpManager.getWarpNames()) {
            sender.sendMessage("§8- §f" + name);
        }
        return true;
    }
}
