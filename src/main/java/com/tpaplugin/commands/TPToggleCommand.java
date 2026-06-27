package com.tpaplugin.commands;

import com.tpaplugin.TPAPlugin;
import com.tpaplugin.managers.TPAManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TPToggleCommand implements CommandExecutor {

    private final TPAPlugin plugin;
    private final TPAManager tpaManager;

    public TPToggleCommand(TPAPlugin plugin, TPAManager tpaManager) {
        this.plugin = plugin;
        this.tpaManager = tpaManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(tpaManager.getMessages().get("player-only-command"));
            return true;
        }

        if (!player.hasPermission("tpaplugin.toggle")) {
            player.sendMessage(tpaManager.getMessages().get("no-permission"));
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(tpaManager.getMessages().get("tptoggle-usage"));
            return true;
        }

        String arg = args[0];

        if (arg.equalsIgnoreCase("enable")) {
            tpaManager.enableTPA(player);
            return true;
        }

        if (arg.equalsIgnoreCase("disable")) {
            tpaManager.disableTPA(player);
            return true;
        }

        player.sendMessage(tpaManager.getMessages().get("tptoggle-invalid"));
        return true;
    }
}
