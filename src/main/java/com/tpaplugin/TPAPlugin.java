package com.tpaplugin;

import com.tpaplugin.commands.TPACommand;
import com.tpaplugin.commands.TPAHereCommand;
import com.tpaplugin.commands.TPToggleCommand;
import com.tpaplugin.listeners.MoveListener;
import com.tpaplugin.managers.TPAManager;
import org.bukkit.plugin.java.JavaPlugin;

public class TPAPlugin extends JavaPlugin {

    private TPAManager tpaManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.tpaManager = new TPAManager(this);

        getCommand("tpa").setExecutor(new TPACommand(this, tpaManager));
        getCommand("tpahere").setExecutor(new TPAHereCommand(this, tpaManager));
        getCommand("tp").setExecutor(new TPToggleCommand(this, tpaManager));

        getServer().getPluginManager().registerEvents(new MoveListener(tpaManager), this);

        getLogger().info("TPAPlugin etkinleştirildi!");
    }

    @Override
    public void onDisable() {
        getLogger().info("TPAPlugin devre dışı bırakıldı!");
    }

    public TPAManager getTpaManager() {
        return tpaManager;
    }
}
