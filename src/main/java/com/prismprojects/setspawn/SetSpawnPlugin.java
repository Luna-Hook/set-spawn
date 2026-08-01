package com.prismprojects.setspawn;

import com.prismprojects.setspawn.commands.InstantSpawnCommand;
import com.prismprojects.setspawn.commands.SetSpawnCommand;
import com.prismprojects.setspawn.commands.SetWarpCommand;
import com.prismprojects.setspawn.commands.SpawnCommand;
import com.prismprojects.setspawn.commands.WarpCommand;
import com.prismprojects.setspawn.commands.WarpsCommand;
import com.prismprojects.setspawn.listeners.PlayerMoveListener;
import com.prismprojects.setspawn.managers.SpawnManager;
import com.prismprojects.setspawn.managers.WarpManager;
import org.bukkit.plugin.java.JavaPlugin;

public class SetSpawnPlugin extends JavaPlugin {

    private SpawnManager spawnManager;
    private WarpManager warpManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.spawnManager = new SpawnManager(this);
        spawnManager.loadSpawn();
        spawnManager.loadConfigValues();

        this.warpManager = new WarpManager(this, spawnManager);
        warpManager.loadConfigValues();
        warpManager.loadWarps();

        getCommand("setspawn").setExecutor(new SetSpawnCommand(spawnManager));
        getCommand("spawn").setExecutor(new SpawnCommand(spawnManager));
        getCommand("spawni").setExecutor(new InstantSpawnCommand(spawnManager));
        getCommand("setwarp").setExecutor(new SetWarpCommand(warpManager, spawnManager));
        getCommand("warp").setExecutor(new WarpCommand(warpManager, spawnManager, this));
        getCommand("warps").setExecutor(new WarpsCommand(warpManager));
        getServer().getPluginManager().registerEvents(new PlayerMoveListener(spawnManager), this);

        getLogger().info("SetSpawn v" + getDescription().getVersion() + " enabled!");
    }

    @Override
    public void onDisable() {
        if (spawnManager != null) {
            spawnManager.cancelAllTeleports();
        }
    }

    public SpawnManager getSpawnManager() {
        return spawnManager;
    }

    public WarpManager getWarpManager() {
        return warpManager;
    }
}
