package net.oshifugo.realisticSizeMobs;

import net.oshifugo.realisticSizeMobs.Metrics.LoadMetrics;
import net.oshifugo.realisticSizeMobs.Metrics.Metrics;
import net.oshifugo.realisticSizeMobs.commands.Commands;
import net.oshifugo.realisticSizeMobs.config.ConfigManager;
import net.oshifugo.realisticSizeMobs.listeners.MobSpawnListener;
import net.oshifugo.realisticSizeMobs.utils.Log;
import org.bukkit.plugin.java.JavaPlugin;

public final class RealisticSizeMobs extends JavaPlugin {

//#      ██████╗ ███████╗███╗   ███╗
//#      ██╔══██╗██╔════╝████╗ ████║
//#      ██████╔╝███████╗██╔████╔██║
//#      ██╔══██╗╚════██║██║╚██╔╝██║
//#      ██║  ██║███████║██║ ╚═╝ ██║
//#      ╚═╝  ╚═╝╚══════╝╚═╝     ╚═╝

    private static RealisticSizeMobs instance;
    private ConfigManager configManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        Log.init(this);

        configManager = new ConfigManager(this);
        configManager.loadAll();

        getServer().getPluginManager().registerEvents(new MobSpawnListener(this), this);

        if (getCommand("rsm") != null) {
            getCommand("rsm").setExecutor(new Commands(this));
        }

        new LoadMetrics(this);

        Log.info("§b██████╗ ███████╗███╗   ███╗");
        Log.info("§b██╔══██╗██╔════╝████╗ ████║");
        Log.info("§b██████╔╝███████╗██╔████╔██║");
        Log.info("§b██╔══██╗╚════██║██║╚██╔╝██║");
        Log.info("§b██║  ██║███████║██║ ╚═╝ ██║");
        Log.info("§b╚═╝  ╚═╝╚══════╝╚═╝     ╚═╝");
        Log.info("§bdeveloper: §6OshiFugo");
        Log.info("§bRSM | Initialized Version §e" + getDescription().getVersion() + "§b!");
        Log.info(Log.getMessage("plugin_enabled"));
        Log.info(String.format(Log.getMessage("mobs_loaded"), configManager.getLoadedMobsCount()));
    }

    @Override
    public void onDisable() {
        Log.info(Log.getMessage("plugin_disabled"));
    }

    public static RealisticSizeMobs getInstance() {
        return instance;
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public void reloadPlugin() {
        reloadConfig();
        configManager.loadAll();
        Log.info(Log.getMessage("config_reloaded"));
        Log.info(String.format(Log.getMessage("mobs_loaded"), configManager.getLoadedMobsCount()));
    }
}