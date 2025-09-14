package net.tatmius.mss_minecraft_utils;

import net.tatmius.mss_minecraft_utils.commands.GlowPetCommand;
import net.tatmius.mss_minecraft_utils.commands.MssCommand;
import net.tatmius.mss_minecraft_utils.listeners.GlowPetServiceCleanupListener;
import net.tatmius.mss_minecraft_utils.service.GlowPetService;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabCompleter;

public class MssMinecraftUtilsPlugin extends JavaPlugin {
    @Override
    public void onLoad() {
        // 早期初期化が必要な場合はここで行う
    }

    private GlowPetService glowService;

    @Override
    public void onEnable() {
        registerCommand("mss", new MssCommand());

        this.glowService = new GlowPetService(this);
        getServer().getPluginManager().registerEvents(new GlowPetServiceCleanupListener(glowService), this);
        registerCommand("glowpet", new GlowPetCommand(this, glowService));
    }

    private void registerCommand(String commandName, CommandExecutor executor) {
        PluginCommand command = getCommand(commandName);
        if (command == null) {
            getLogger().severe("コマンド '" + commandName + "' が plugin.yml で定義されていません！");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        command.setExecutor(executor);
        if (executor instanceof TabCompleter) {
            command.setTabCompleter((TabCompleter) executor);
        }
    }

    @Override
    public void onDisable() {
        if (this.glowService != null) {
            this.glowService.cleanup();
        }
    }
}


