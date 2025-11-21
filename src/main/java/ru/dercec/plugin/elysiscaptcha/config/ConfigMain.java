package ru.dercec.plugin.elysiscaptcha.config;

import lombok.Getter;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import ru.dercec.plugin.elysiscaptcha.PluginCore;

import java.util.List;

@Getter
public class ConfigMain {

    private PluginCore pluginCore;
    private FileConfiguration config;

    public ConfigMain(PluginCore pluginCore){
        this.pluginCore = pluginCore;
        this.config = pluginCore.getConfig();
        loadSettings();
    }

    // Scoreboard settings
    private String scoreboard_settings_title;
    private List<String> scoreboard_settings_lines;

    // Challenge settings
    private int challenge_settings_maxAttempt;
    private boolean challenge_settings_updateOnUnsuccessful;
    private List<String> challenge_settings_challengeList;

    // Message settings
    private int message_settings_captcha_start_repeatMessageEvery;
    private List<String> message_settings_captcha_start_message;
    private List<String> message_settings_captcha_fail_message;
    private List<String> message_settings_captcha_successful_message;

    public void loadSettings(){
        ConfigurationSection scoreboardSettings = config.getConfigurationSection("scoreboard-settings");
        this.scoreboard_settings_title = scoreboardSettings.getString("title");
        this.scoreboard_settings_lines = scoreboardSettings.getStringList("lines");

        ConfigurationSection challengeSettings = config.getConfigurationSection("challenge-settings");
        this.challenge_settings_maxAttempt = challengeSettings.getInt("max-attempt");
        this.challenge_settings_updateOnUnsuccessful = challengeSettings.getBoolean("update-on-unsuccessful");
        this.challenge_settings_challengeList = challengeSettings.getStringList("challenge-list");

        ConfigurationSection messageSettings = config.getConfigurationSection("message-settings");
        this.message_settings_captcha_start_repeatMessageEvery = messageSettings.getInt("captcha-start.repeat-message-every");
        this.message_settings_captcha_start_message = messageSettings.getStringList("captcha-start.message");
        this.message_settings_captcha_fail_message = messageSettings.getStringList("captcha-fail.message");
        this.message_settings_captcha_successful_message = messageSettings.getStringList("captcha-successful.message");
    }

    public void reloadSettings(){
        loadSettings();
        pluginCore.getLogger().info("Конфигурация успешно перезагружена!");
    }
}