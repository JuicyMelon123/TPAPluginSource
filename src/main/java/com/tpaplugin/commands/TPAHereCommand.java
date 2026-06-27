package com.tpaplugin.commands;

import com.tpaplugin.TPAPlugin;
import com.tpaplugin.managers.TPAManager;
import com.tpaplugin.models.TPARequest;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class TPAHereCommand implements CommandExecutor {

    private final TPAPlugin plugin;
    private final TPAManager tpaManager;

    public TPAHereCommand(TPAPlugin plugin, TPAManager tpaManager) {
        this.plugin = plugin;
        this.tpaManager = tpaManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(tpaManager.getMessages().get("player-only-command"));
            return true;
        }

        if (!player.hasPermission("tpaplugin.tpahere")) {
            player.sendMessage(tpaManager.getMessages().get("no-permission"));
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(tpaManager.getMessages().get("tpahere-usage"));
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            player.sendMessage(tpaManager.getMessages().get("player-not-found",
                    Map.of("player", args[0])));
            return true;
        }

        tpaManager.sendRequest(player, target, TPARequest.Type.TPA_HERE);
        return true;
    }
}
