package com.tpaplugin.models;

import org.bukkit.entity.Player;

public class TPARequest {

    public enum Type {
        TPA,
        TPA_HERE
    }

    private final Player requester;
    private final Player target;
    private final Type type;

    public TPARequest(Player requester, Player target, Type type) {
        this.requester = requester;
        this.target = target;
        this.type = type;
    }

    public Player getRequester() {
        return requester;
    }

    public Player getTarget() {
        return target;
    }

    public Type getType() {
        return type;
    }
}
