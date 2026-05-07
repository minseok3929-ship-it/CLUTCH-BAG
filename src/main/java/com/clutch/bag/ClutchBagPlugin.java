package com.clutch.bag;

import org.bukkit.ChatColor;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class ClutchBagPlugin extends JavaPlugin {
    public static final String PREFIX = ChatColor.BLACK + "[CLUTCH] " + ChatColor.WHITE;
    public static final String BAG_TITLE = "개인 가방 [CLUTCH]";
    public static final int BAG_SIZE = 54;

    private BagDatabase database;
    private BagManager bagManager;

    @Override
    public void onEnable() {
        database = new BagDatabase(this);
        database.initialize();

        bagManager = new BagManager(this, database);

        PluginCommand bagCommand = getCommand("가방");
        if (bagCommand == null) {
            getLogger().severe("plugin.yml에 /가방 명령어가 등록되어 있지 않습니다.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        BagCommand commandExecutor = new BagCommand(bagManager);
        bagCommand.setExecutor(commandExecutor);
        bagCommand.setTabCompleter(commandExecutor);

        getServer().getPluginManager().registerEvents(new BagListener(bagManager), this);
    }

    @Override
    public void onDisable() {
        if (bagManager != null) {
            bagManager.saveAll();
        }

        if (database != null) {
            database.close();
        }
    }

    public BagManager getBagManager() {
        return bagManager;
    }
}
