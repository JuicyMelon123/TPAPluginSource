package com.tpaplugin.managers;

import com.tpaplugin.TPAPlugin;
import com.tpaplugin.models.TPARequest;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class TPAManager {

    private final TPAPlugin plugin;
    private final Messages messages;

    private final Map<UUID, TPARequest> pendingRequests = new HashMap<>();
    private final Map<UUID, Long> lastRequestTime = new HashMap<>();
    private final Map<UUID, BukkitTask> warmupTasks = new HashMap<>();
    private final Map<UUID, Location> warmupLocations = new HashMap<>();
    private final Set<UUID> tpaDisabled = new HashSet<>();

    private final long REQUEST_TIMEOUT_MS;

    public TPAManager(TPAPlugin plugin) {
        this.plugin = plugin;
        this.messages = new Messages(plugin.getConfig());
        this.REQUEST_TIMEOUT_MS = plugin.getConfig().getInt("request-timeout-seconds") * 1000L;
    }

    public void sendRequest(Player requester, Player target, TPARequest.Type type) {
        if (requester.getUniqueId().equals(target.getUniqueId())) {
            requester.sendMessage(messages.get("self-request"));
            return;
        }

        if (tpaDisabled.contains(target.getUniqueId())) {
            requester.sendMessage(messages.get("target-disabled-tpa",
                    Map.of("player", target.getName())));
            return;
        }

        long remaining = getRemainingCooldown(requester);
        if (remaining > 0) {
            requester.sendMessage(messages.get("cooldown-active",
                    Map.of("seconds", String.valueOf(remaining))));
            return;
        }

        TPARequest request = new TPARequest(requester, target, type);
        pendingRequests.put(target.getUniqueId(), request);
        lastRequestTime.put(requester.getUniqueId(), System.currentTimeMillis());

        sendClickableRequest(target, request);

        requester.sendMessage(messages.get("request-sent",
                Map.of("player", target.getName())));
        requester.sendMessage(messages.get("request-expires-info",
                Map.of("seconds", String.valueOf(plugin.getConfig().getInt("request-timeout-seconds")))));

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            TPARequest current = pendingRequests.get(target.getUniqueId());
            if (current == request) {
                pendingRequests.remove(target.getUniqueId());
                requester.sendMessage(messages.get("request-timeout-self",
                        Map.of("player", target.getName())));
                target.sendMessage(messages.get("request-timeout-other",
                        Map.of("player", requester.getName())));
            }
        }, REQUEST_TIMEOUT_MS / 50L);
    }

    public void acceptRequest(Player target) {
        TPARequest request = pendingRequests.remove(target.getUniqueId());
        if (request == null) {
            target.sendMessage(messages.get("no-pending-request"));
            return;
        }

        Player requester = Bukkit.getPlayer(request.getRequester().getUniqueId());
        if (requester == null) {
            target.sendMessage(messages.get("requester-offline"));
            return;
        }

        target.sendMessage(messages.get("request-accepted-self"));
        requester.sendMessage(messages.get("request-accepted-by-other",
                Map.of("player", target.getName())));

        Player teleportingPlayer = request.getType() == TPARequest.Type.TPA_HERE ? target : requester;
        Player destinationPlayer = request.getType() == TPARequest.Type.TPA_HERE ? requester : target;

        startWarmup(teleportingPlayer, destinationPlayer);
    }

    public void denyRequest(Player target) {
        TPARequest request = pendingRequests.remove(target.getUniqueId());
        if (request == null) {
            target.sendMessage(messages.get("no-pending-request"));
            return;
        }

        Player requester = Bukkit.getPlayer(request.getRequester().getUniqueId());

        target.sendMessage(messages.get("request-denied-self"));
        if (requester != null) {
            requester.sendMessage(messages.get("request-denied-by-other",
                    Map.of("player", target.getName())));
        }
    }

    private void startWarmup(Player teleportingPlayer, Player destinationPlayer) {
        UUID teleportingId = teleportingPlayer.getUniqueId();
        warmupLocations.put(teleportingId, teleportingPlayer.getLocation());

        int warmupSeconds = plugin.getConfig().getInt("teleport-warmup-seconds");

        teleportingPlayer.sendMessage(messages.get("teleport-starting",
                Map.of("seconds", String.valueOf(warmupSeconds))));

        BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            warmupLocations.remove(teleportingId);
            warmupTasks.remove(teleportingId);

            Player destination = Bukkit.getPlayer(destinationPlayer.getUniqueId());
            if (destination == null) {
                teleportingPlayer.sendMessage(messages.get("teleport-cancelled-target-offline"));
                return;
            }

            teleportingPlayer.teleport(destination.getLocation());
            teleportingPlayer.sendMessage(messages.get("teleported-self",
                    Map.of("player", destination.getName())));
            destination.sendMessage(messages.get("teleported-target-notice",
                    Map.of("player", teleportingPlayer.getName())));
        }, warmupSeconds * 20L);

        warmupTasks.put(teleportingId, task);
    }

    private void sendClickableRequest(Player target, TPARequest request) {
        String description = request.getType() == TPARequest.Type.TPA_HERE
                ? messages.get("tpahere-description", Map.of("player", request.getRequester().getName()))
                : messages.get("tpa-description", Map.of("player", request.getRequester().getName()));

        TextComponent header = new TextComponent(messages.get("request-header",
                Map.of("player", description)));

        TextComponent acceptButton = new TextComponent(messages.get("accept-button"));
        acceptButton.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tpa accept"));
        acceptButton.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                new ComponentBuilder(messages.get("accept-hover")).create()));

        TextComponent denyButton = new TextComponent(messages.get("deny-button"));
        denyButton.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tpa deny"));
        denyButton.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                new ComponentBuilder(messages.get("deny-hover")).create()));

        target.spigot().sendMessage(header, acceptButton, denyButton);
    }

    public long getRemainingCooldown(Player player) {
        Long last = lastRequestTime.get(player.getUniqueId());
        if (last == null) {
            return 0;
        }
        int cooldownSeconds = plugin.getConfig().getInt("tpa-cooldown-seconds");
        long elapsed = (System.currentTimeMillis() - last) / 1000L;
        long remaining = cooldownSeconds - elapsed;
        return Math.max(remaining, 0);
    }

    public boolean hasPendingRequest(UUID uuid) {
        return pendingRequests.containsKey(uuid);
    }

    public Location getWarmupLocation(UUID uuid) {
        return warmupLocations.get(uuid);
    }

    public boolean hasPendingWarmup(UUID uuid) {
        return warmupLocations.containsKey(uuid);
    }

    public void cancelWarmup(UUID uuid, Player movedPlayer) {
        BukkitTask task = warmupTasks.remove(uuid);
        if (task != null) {
            task.cancel();
        }
        warmupLocations.remove(uuid);
        if (movedPlayer != null) {
            movedPlayer.sendMessage(messages.get("move-cancelled-teleport"));
        }
    }

    public void enableTPA(Player player) {
        tpaDisabled.remove(player.getUniqueId());
        player.sendMessage(messages.get("tpa-enabled"));
    }

    public void disableTPA(Player player) {
        tpaDisabled.add(player.getUniqueId());
        player.sendMessage(messages.get("tpa-disabled"));
    }

    public boolean isTpaDisabled(UUID uuid) {
        return tpaDisabled.contains(uuid);
    }

    public Messages getMessages() {
        return messages;
    }
}
