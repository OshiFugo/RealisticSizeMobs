package net.oshifugo.realisticSizeMobs.Metrics;

import net.oshifugo.realisticSizeMobs.RealisticSizeMobs;

public class LoadMetrics {

    private final RealisticSizeMobs plugin;

    public LoadMetrics(RealisticSizeMobs plugin) {
        this.plugin = plugin;
        loadMetrics();
    }

    public void loadMetrics() {
        int pluginId = 31198;
        Metrics metrics = new Metrics(plugin, pluginId);

        metrics.addCustomChart(new Metrics.SimplePie("used_language", () -> {
            return plugin.getConfig().getString("lang", "en");
        }));

        metrics.addCustomChart(new Metrics.SimplePie("debug_mode", () -> {
            return plugin.getConfig().getBoolean("debug", false) ? "enabled" : "disabled";
        }));

        metrics.addCustomChart(new Metrics.SimplePie("plugin_version", () -> {
            return plugin.getDescription().getVersion();
        }));
    }
}