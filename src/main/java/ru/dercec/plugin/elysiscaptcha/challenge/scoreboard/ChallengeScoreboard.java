package ru.dercec.plugin.elysiscaptcha.challenge.scoreboard;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.*;
import ru.dercec.plugin.elysiscaptcha.PluginCore;
import ru.dercec.plugin.elysiscaptcha.config.ConfigMain;
import ru.dercec.plugin.elysiscaptcha.util.HexColorize;

import java.util.List;

public class ChallengeScoreboard {

    private PluginCore pluginCore;
    private Player player;
    private ConfigMain config;
    private Scoreboard scoreboard;
    private Objective objective;

    public ChallengeScoreboard(PluginCore pluginCore, Player player) {
        this.pluginCore = pluginCore;
        this.player = player;
        this.config = pluginCore.getConfigMain();
    }

    public void createScoreboard(String challenge) {
        ScoreboardManager manager = Bukkit.getScoreboardManager();
        scoreboard = manager.getNewScoreboard();

        // Создаем объектив
        objective = scoreboard.registerNewObjective("captcha", "dummy",
                HexColorize.colorize(config.getScoreboard_settings_title()));
        objective.setDisplaySlot(DisplaySlot.SIDEBAR);

        // Добавляем линии
        updateScoreboard(challenge);

        // Устанавливаем скорборд игроку
        player.setScoreboard(scoreboard);
    }

    public void updateScoreboard(String challenge) {
        if (scoreboard == null || objective == null) return;

        // Очищаем существующие оценки
        for (String entry : scoreboard.getEntries()) {
            scoreboard.resetScores(entry);
        }

        List<String> lines = config.getScoreboard_settings_lines();
        int score = lines.size();

        for (String line : lines) {
            String formattedLine = HexColorize.colorize(line.replace("%challenge%", challenge));
            Score scoreObj = objective.getScore(formattedLine);
            scoreObj.setScore(score);
            score--;
        }
    }

    public void removeScoreboard() {
        if (scoreboard != null) {
            objective.unregister();
            player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
        }
    }
}