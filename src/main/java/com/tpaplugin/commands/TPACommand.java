package com.tpaplugin.commands;

import com.tpaplugin.TPAPlugin;
import com.tpaplugin.managers.TPAManager;
import com.tpaplugin.models.TPARequest;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Map;

public class TPACommand implements CommandExecutor {

    private final TPAPlugin plugin;
    private final TPAManager tpaManager;

    public TPACommand(TPAPlugin plugin, TPAManager tpaManager) {
        this.plugin = plugin;
        this.tpaManager = tpaManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(tpaManager.getMessages().get("player-only-command"));
            return true;
        }

        if (!player.hasPermission("tpaplugin.tpa")) {
            player.sendMessage(tpaManager.getMessages().get("no-permission"));
            return true;
        }

        if (args.length != 1) {
            player.sendMessage(tpaManager.getMessages().get("tpa-usage"));
            return true;
        }

        String arg = args[0];

        if (arg.equalsIgnoreCase("accept")) {
            tpaManager.acceptRequest(player);
            return true;
        }

        if (arg.equalsIgnoreCase("deny")) {
            tpaManager.denyRequest(player);
            return true;
        }

        Player target = Bukkit.getPlayer(arg);
        if (target == null) {
            player.sendMessage(tpaManager.getMessages().get("player-not-found",
                    Map.of("player", arg)));
            return true;
        }

        tpaManager.sendRequest(player, target, TPARequest.Type.TPA);
        return true;
    }
}
