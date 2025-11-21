package ru.dercec.plugin.elysiscaptcha.manager;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class CaptchaManager {

    private Set<UUID> passedPlayers;

    public CaptchaManager() {
        this.passedPlayers = new HashSet<>();
    }

    public void addPassedPlayer(UUID playerId) {
        passedPlayers.add(playerId);
    }

    public void removePassedPlayer(UUID playerId) {
        passedPlayers.remove(playerId);
    }

    public boolean hasPassedCaptcha(UUID playerId) {
        return passedPlayers.contains(playerId);
    }

    public void clear() {
        passedPlayers.clear();
    }
}