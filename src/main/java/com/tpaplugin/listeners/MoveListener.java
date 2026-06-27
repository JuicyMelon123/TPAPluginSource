package com.tpaplugin.listeners;

import com.tpaplugin.managers.TPAManager;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class MoveListener implements Listener {

    private final TPAManager tpaManager;

    public MoveListener(TPAManager tpaManager) {
        this.tpaManager = tpaManager;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();

        if (!tpaManager.hasPendingWarmup(player.getUniqueId())) {
            return;
        }

        Location warmupLocation = tpaManager.getWarmupLocation(player.getUniqueId());
        if (warmupLocation == null) {
            return;
        }

        Location current = player.getLocation();
        if (current.getBlockX() != warmupLocation.getBlockX()
                || current.getBlockY() != warmupLocation.getBlockY()
                || current.getBlockZ() != warmupLocation.getBlockZ()) {
            tpaManager.cancelWarmup(player.getUniqueId(), player);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        tpaManager.cancelWarmup(event.getPlayer().getUniqueId(), null);
    }
}
