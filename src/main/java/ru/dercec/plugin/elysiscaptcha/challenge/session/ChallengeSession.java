package ru.dercec.plugin.elysiscaptcha.challenge.session;

import org.bukkit.GameMode;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import ru.dercec.plugin.elysiscaptcha.PluginCore;
import ru.dercec.plugin.elysiscaptcha.challenge.scoreboard.ChallengeScoreboard;
import ru.dercec.plugin.elysiscaptcha.config.ConfigMain;
import ru.dercec.plugin.elysiscaptcha.listener.PlayerListener;
import ru.dercec.plugin.elysiscaptcha.util.HexColorize;

import java.util.Map;
import java.util.Random;

public class ChallengeSession {

    private PluginCore pluginCore;
    private Player player;
    private ConfigMain config;
    private ChallengeScoreboard scoreboard;
    private Map<String, String> challengesMap;

    private String currentChallenge;
    private String currentAnswer;
    private int attempts;
    private int maxAttempts;

    public ChallengeSession(PluginCore pluginCore, Player player, Map<String, String> challengesMap) {
        this.pluginCore = pluginCore;
        this.player = player;
        this.config = pluginCore.getConfigMain();
        this.challengesMap = challengesMap;
        this.scoreboard = new ChallengeScoreboard(pluginCore, player);
        this.maxAttempts = config.getChallenge_settings_maxAttempt();
        this.attempts = 0;
    }

    public void startSession() {
        // Выбираем случайный вызов
        selectRandomChallenge();

        // Создаем скорборд
        scoreboard.createScoreboard(currentChallenge);

        // Отправляем начальное сообщение
        sendStartMessage();
    }

    private void selectRandomChallenge() {
        if (challengesMap.isEmpty()) return;

        String[] keys = challengesMap.keySet().toArray(new String[0]);
        Random random = new Random();
        currentChallenge = keys[random.nextInt(keys.length)];
        currentAnswer = challengesMap.get(currentChallenge);
    }

    private void sendStartMessage() {
        for (String line : config.getMessage_settings_captcha_start_message()) {
            player.sendMessage(HexColorize.colorize(line));
        }
    }

    public void handleAnswer(String answer) {
        attempts++;

        if (answer.equalsIgnoreCase(currentAnswer)) {
            // Успешное прохождение
            success();
        } else {
            // Неверный ответ
            fail();
        }
    }

    private void success() {
        // Отправляем сообщение об успехе
        for (String line : config.getMessage_settings_captcha_successful_message()) {
            player.sendMessage(HexColorize.colorize(line));
        }

        // Удаляем скорборд
        scoreboard.removeScoreboard();

        // Восстанавливаем нормальный режим игры
        restorePlayer();

        // Удаляем сессию
        pluginCore.getPlayerListener().removeSession(player.getUniqueId());
    }

    private void fail() {
        if (attempts >= maxAttempts) {
            // Превышено количество попыток - кикаем игрока
            new BukkitRunnable() {
                @Override
                public void run() {
                    player.kickPlayer(HexColorize.colorize("&#8750D1▶ &fВы превысили максимальное количество попыток!"));
                }
            }.runTask(pluginCore);
            return;
        }

        // Отправляем сообщение о неудаче
        for (String line : config.getMessage_settings_captcha_fail_message()) {
            player.sendMessage(HexColorize.colorize(line.replace("{attempts}", String.valueOf(maxAttempts - attempts))));
        }

        if (config.isChallenge_settings_updateOnUnsuccessful()) {
            // Выбираем новый вызов
            selectRandomChallenge();
            scoreboard.updateScoreboard(currentChallenge);
        }
    }

    private void restorePlayer() {
        // Восстанавливаем нормальный game mode (или сохраняем оригинальный)
        player.setGameMode(GameMode.SURVIVAL);
    }

    public String getCurrentChallenge() {
        return currentChallenge;
    }

    public String getCurrentAnswer() {
        return currentAnswer;
    }

    public int getAttempts() {
        return attempts;
    }
}