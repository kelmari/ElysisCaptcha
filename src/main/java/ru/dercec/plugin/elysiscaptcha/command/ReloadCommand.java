package ru.dercec.plugin.elysiscaptcha.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import ru.dercec.plugin.elysiscaptcha.PluginCore;
import ru.dercec.plugin.elysiscaptcha.util.HexColorize;

public class ReloadCommand implements CommandExecutor {

    private PluginCore pluginCore;

    public ReloadCommand(PluginCore pluginCore) {
        this.pluginCore = pluginCore;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("elysiscaptcha.reload")) {
            sender.sendMessage(HexColorize.colorize("&#8750D1▶ &fУ вас нет прав на использование этой команды!"));
            return true;
        }

        pluginCore.reloadConfig();
        pluginCore.getConfigMain().reloadSettings();
        sender.sendMessage(HexColorize.colorize("&#8750D1▶ &fКонфигурация плагина перезагружена!"));
        return true;
    }
}