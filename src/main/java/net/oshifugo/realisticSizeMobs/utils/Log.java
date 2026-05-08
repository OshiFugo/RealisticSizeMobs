package net.oshifugo.realisticSizeMobs.utils;

import net.oshifugo.realisticSizeMobs.RealisticSizeMobs;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

public class Log {

    private static RealisticSizeMobs plugin;
    private static boolean debugMode = false;
    private static String lang = "en";
    private static Map<String, String> messages = new HashMap<>();

    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String ORANGE = "\u001B[38;5;208m";
    private static final String CYAN = "\u001B[36m";
    private static final String WHITE = "\u001B[37m";

    public static void init(RealisticSizeMobs instance) {
        plugin = instance;
        loadLanguage();
        debugMode = plugin.getConfig().getBoolean("debug", false);

        String debugStatus = debugMode ?
                (lang.equals("ru") ? "включен" : "enabled") :
                (lang.equals("ru") ? "выключен" : "disabled");

        info(String.format(getMessage("debug_log_init"), debugStatus));
    }

    public static void loadLanguage() {
        lang = plugin.getConfig().getString("lang", "en");
        File langFile = new File(plugin.getDataFolder(), "lang.yml");
        if (!langFile.exists()) {
            plugin.saveResource("lang.yml", false);
        }

        FileConfiguration langConfig = YamlConfiguration.loadConfiguration(langFile);
        if (langConfig.contains(lang)) {
            for (String key : langConfig.getConfigurationSection(lang).getKeys(false)) {
                messages.put(key, langConfig.getString(lang + "." + key));
            }
        } else {
            // Fallback to first available language
            String firstLang = langConfig.getKeys(false).iterator().next();
            for (String key : langConfig.getConfigurationSection(firstLang).getKeys(false)) {
                messages.put(key, langConfig.getString(firstLang + "." + key));
            }
        }
    }

    public static String getMessage(String key) {
        return messages.getOrDefault(key, key);
    }

    public static String getMessage(String key, Object... args) {
        String message = messages.getOrDefault(key, key);
        return String.format(message, args);
    }

    public static void reload() {
        if (plugin != null) {
            debugMode = plugin.getConfig().getBoolean("debug", false);
            loadLanguage();

            String debugStatus = debugMode ?
                    (lang.equals("ru") ? "включен" : "enabled") :
                    (lang.equals("ru") ? "выключен" : "disabled");

            info(String.format(getMessage("debug_log_reload"), debugStatus));
        }
    }

    private static String getClassName() {
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        String fullClassName = stackTrace[3].getClassName();
        String[] parts = fullClassName.split("\\.");
        return parts[parts.length - 1];
    }

    private static String getTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        return sdf.format(new Date());
    }

    private static String getLevelColor(String level) {
        switch (level) {
            case "INFO": return GREEN;
            case "ERROR": return RED;
            case "WARNING": return YELLOW;
            case "DEBUG": return ORANGE;
            default: return WHITE;
        }
    }

    private static void log(String level, String message) {
        String time = getTime();
        String pluginName = GREEN + "RealisticSizeMobs" + RESET;
        String className = CYAN + "[" + getClassName() + "]" + RESET;
        String levelColored = getLevelColor(level) + "[" + level + "]" + RESET;
        String messageColored = getLevelColor(level) + message + RESET;

        String formatted = "[" + time + "] " + pluginName + " " + className + " " + levelColored + " " + messageColored;
        Bukkit.getConsoleSender().sendMessage(formatted);
    }

    public static void info(String message) {
        log("INFO", message);
    }

    public static void error(String message) {
        log("ERROR", message);
    }

    public static void error(String message, Throwable throwable) {
        log("ERROR", message + ": " + throwable.getMessage());
        throwable.printStackTrace();
    }

    public static void error(String key, Object... args) {
        log("ERROR", getMessage(key, args));
    }

    public static void error(String key, Throwable throwable, Object... args) {
        String message = getMessage(key, args);
        log("ERROR", message + ": " + throwable.getMessage());
        throwable.printStackTrace();
    }

    public static void warning(String message) {
        log("WARNING", message);
    }

    public static void warning(String key, Object... args) {
        log("WARNING", getMessage(key, args));
    }

    public static void debug(String message) {
        if (!debugMode) return;
        log("DEBUG", message);
    }

    public static void debug(String key, Object... args) {
        if (!debugMode) return;
        log("DEBUG", getMessage(key, args));
    }
}