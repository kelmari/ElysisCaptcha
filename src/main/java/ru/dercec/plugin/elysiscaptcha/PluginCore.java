package ru.dercec.plugin.elysiscaptcha;

import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;
import ru.dercec.plugin.elysiscaptcha.command.ReloadCommand;
import ru.dercec.plugin.elysiscaptcha.config.ConfigMain;
import ru.dercec.plugin.elysiscaptcha.listener.PlayerListener;
import ru.dercec.plugin.elysiscaptcha.manager.CaptchaManager;
import ru.dercec.plugin.elysiscaptcha.util.HexColorize;

@Getter
public final class PluginCore extends JavaPlugin {

    private ConfigMain configMain;
    private PlayerListener playerListener;
    private CaptchaManager captchaManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.configMain = new ConfigMain(this);
        this.playerListener = new PlayerListener(this);
        this.captchaManager = new CaptchaManager();

        getCommand("elysiscaptcha").setExecutor(new ReloadCommand(this));
        getServer().getPluginManager().registerEvents(playerListener, this);

        getLogger().info(HexColorize.colorize("&7========={&#8750D1ElysisProduct&7}========="));
        getLogger().info(HexColorize.colorize("&#8750D1ElysisCaptcha &f- Version&#8750D1 " + getDescription().getVersion()));
        getLogger().info(HexColorize.colorize("&fБольше интересных плагинов тут:"));
        getLogger().info(HexColorize.colorize("&#8750D1https://t.me/elysisproduct"));
        getLogger().info(HexColorize.colorize(""));
        getLogger().info(HexColorize.colorize("&fКонфиг &#8750D1успешно &fзагружен."));
        getLogger().info(HexColorize.colorize("&fПлагин &#8750D1готов&f к работе!"));
        getLogger().info(HexColorize.colorize("&7========={&#8750D1ElysisProduct&7}========="));
    }

    @Override
    public void onDisable() {
        getLogger().info(HexColorize.colorize("&7========={&#8750D1ElysisProduct&7}========="));
        getLogger().info(HexColorize.colorize("&#8750D1ElysisCaptcha &f- Version&#8750D1 " + getDescription().getVersion()));
        getLogger().info(HexColorize.colorize("&fБольше интересных плагинов тут:"));
        getLogger().info(HexColorize.colorize("&#8750D1https://t.me/elysisproduct"));
        getLogger().info(HexColorize.colorize(""));
        getLogger().info(HexColorize.colorize("&fПлагин &#8750D1успешно &fвыключился."));
        getLogger().info(HexColorize.colorize("&7========={&#8750D1ElysisProduct&7}========="));
    }

}