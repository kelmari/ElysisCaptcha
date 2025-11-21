package ru.dercec.plugin.elysiscaptcha.listener;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.player.*;
import org.bukkit.scheduler.BukkitRunnable;
import ru.dercec.plugin.elysiscaptcha.PluginCore;
import ru.dercec.plugin.elysiscaptcha.challenge.session.ChallengeSession;
import ru.dercec.plugin.elysiscaptcha.config.ConfigMain;
import ru.dercec.plugin.elysiscaptcha.util.HexColorize;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerListener implements Listener {

    private PluginCore pluginCore;
    private ConfigMain config;
    private Map<UUID, ChallengeSession> activeSessions;
    private Map<String, String> challengesMap;

    public PlayerListener(PluginCore pluginCore){
        this.pluginCore = pluginCore;
        this.config = pluginCore.getConfigMain();
        this.activeSessions = new HashMap<>();
        this.challengesMap = new HashMap<>();
        loadChallenges();
    }

    private void loadChallenges() {
        for (String challenge : config.getChallenge_settings_challengeList()) {
            String[] parts = challenge.split(";", 2);
            if (parts.length == 2) {
                challengesMap.put(parts[0], parts[1]);
            }
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event){
        Player player = event.getPlayer();

        if(pluginCore.getCaptchaManager().hasPassedCaptcha(player.getUniqueId())){
            return;
        }

        startCaptchaSession(player);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event){
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();
        activeSessions.remove(playerId);
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event){
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();

        if (activeSessions.containsKey(playerId)) {
            event.setCancelled(true);
            ChallengeSession session = activeSessions.get(playerId);
            session.handleAnswer(event.getMessage());
        }
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event){
        Player player = event.getPlayer();
        if (activeSessions.containsKey(player.getUniqueId())) {
            // Блокируем движение, но разрешаем поворачивать голову
            if (event.getFrom().getX() != event.getTo().getX() ||
                    event.getFrom().getY() != event.getTo().getY() ||
                    event.getFrom().getZ() != event.getTo().getZ()) {
                event.setTo(event.getFrom());
            }
        }
    }

    @EventHandler
    public void onCommand(PlayerCommandPreprocessEvent event){
        Player player = event.getPlayer();
        if (activeSessions.containsKey(player.getUniqueId())) {
            event.setCancelled(true);
            player.sendMessage(HexColorize.colorize("&#8750D1▶ &fВы не можете использовать команды во время прохождения капчи!"));
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event){
        Player player = event.getPlayer();
        if (activeSessions.containsKey(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event){
        Player player = event.getPlayer();
        if (activeSessions.containsKey(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPlace(BlockPlaceEvent event){
        Player player = event.getPlayer();
        if (activeSessions.containsKey(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDamage(EntityDamageEvent event){
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            if (activeSessions.containsKey(player.getUniqueId())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onFoodChange(FoodLevelChangeEvent event){
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            if (activeSessions.containsKey(player.getUniqueId())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event){
        Player player = event.getPlayer();
        if (activeSessions.containsKey(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPickup(PlayerPickupItemEvent event){
        Player player = event.getPlayer();
        if (activeSessions.containsKey(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    private void startCaptchaSession(Player player) {
        // Сохраняем оригинальный game mode
        player.setGameMode(GameMode.ADVENTURE);

        // Создаем сессию
        ChallengeSession session = new ChallengeSession(pluginCore, player, challengesMap);
        activeSessions.put(player.getUniqueId(), session);

        // Запускаем сессию
        session.startSession();

        // Запускаем повторяющиеся сообщения
        startRepeatMessages(player);
    }

    private void startRepeatMessages(Player player) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!player.isOnline() || !activeSessions.containsKey(player.getUniqueId())) {
                    cancel();
                    return;
                }

                // Отправляем сообщение с инструкцией
                for (String line : config.getMessage_settings_captcha_start_message()) {
                    player.sendMessage(HexColorize.colorize(line));
                }
            }
        }.runTaskTimer(pluginCore, 0L, config.getMessage_settings_captcha_start_repeatMessageEvery() * 20L);
    }

    public void removeSession(UUID playerId) {
        activeSessions.remove(playerId);
        pluginCore.getCaptchaManager().addPassedPlayer(playerId);
    }

    public Map<String, String> getChallengesMap() {
        return challengesMap;
    }
}