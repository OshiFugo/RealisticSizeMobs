package net.oshifugo.realisticSizeMobs.config;

import net.oshifugo.realisticSizeMobs.RealisticSizeMobs;
import net.oshifugo.realisticSizeMobs.utils.Log;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.EntityType;

import java.util.HashMap;
import java.util.Map;

public class ConfigManager {

    private final RealisticSizeMobs plugin;
    private final Map<EntityType, MobSettings> mobSettings = new HashMap<>();
    private MobSettings defaultSettings;
    private int loadedMobsCount = 0;

    public ConfigManager(RealisticSizeMobs plugin) {
        this.plugin = plugin;
    }

    public void loadAll() {
        plugin.reloadConfig();
        Log.reload();

        loadMobSettings();
    }

    private void loadMobSettings() {
        mobSettings.clear();
        FileConfiguration config = plugin.getConfig();
        ConfigurationSection mobsSection = config.getConfigurationSection("mobs");

        if (mobsSection == null) {
            Log.warning("warning_mobs_section");
            return;
        }

        defaultSettings = loadMobSettingsFromSection(mobsSection, "ALL");
        if (defaultSettings != null) {
            Log.debug("debug_default_settings", defaultSettings.toString());
        }

        loadedMobsCount = 0;

        for (String mobName : mobsSection.getKeys(false)) {
            if (mobName.equalsIgnoreCase("ALL")) continue;

            try {
                EntityType entityType = EntityType.valueOf(mobName.toUpperCase());
                MobSettings settings = loadMobSettingsFromSection(mobsSection, mobName);

                if (settings != null) {
                    mobSettings.put(entityType, settings);
                    loadedMobsCount++;
                    Log.debug("debug_mob_settings", mobName, settings.toString());
                }
            } catch (IllegalArgumentException e) {
                Log.warning("warning_unknown_mob", mobName);
            }
        }
    }

    private MobSettings loadMobSettingsFromSection(ConfigurationSection parent, String path) {
        ConfigurationSection section = parent.getConfigurationSection(path);
        if (section == null) return null;

        MobSettings settings = new MobSettings(null);

        if (section.contains("scale")) {
            String scaleValue = section.getString("scale");
            if (!"default".equalsIgnoreCase(scaleValue)) {
                try {
                    settings.setScale(Double.parseDouble(scaleValue));
                } catch (NumberFormatException e) {
                    Log.warning("warning_invalid_scale", path, scaleValue);
                }
            }
        }

        if (section.contains("jump_height")) {
            String jumpValue = section.getString("jump_height");
            if (!"default".equalsIgnoreCase(jumpValue)) {
                try {
                    settings.setJumpHeight(Double.parseDouble(jumpValue));
                } catch (NumberFormatException e) {
                    Log.warning("warning_invalid_jump", path, jumpValue);
                }
            }
        }

        if (section.contains("step_height")) {
            String stepValue = section.getString("step_height");
            if (!"default".equalsIgnoreCase(stepValue)) {
                try {
                    settings.setStepHeight(Double.parseDouble(stepValue));
                } catch (NumberFormatException e) {
                    Log.warning("warning_invalid_step", path, stepValue);
                }
            }
        }

        if (section.contains("damage")) {
            String damageValue = section.getString("damage");
            if (!"default".equalsIgnoreCase(damageValue)) {
                try {
                    settings.setDamage(Double.parseDouble(damageValue));
                } catch (NumberFormatException e) {
                    Log.warning("warning_invalid_damage", path, damageValue);
                }
            }
        }

        if (section.contains("max_health")) {
            String healthValue = section.getString("max_health");
            if (!"default".equalsIgnoreCase(healthValue)) {
                try {
                    settings.setMaxHealth(Double.parseDouble(healthValue));
                } catch (NumberFormatException e) {
                    Log.warning("warning_invalid_health", path, healthValue);
                }
            }
        }

        return settings;
    }

    public MobSettings getMobSettings(EntityType entityType) {
        MobSettings specific = mobSettings.get(entityType);
        if (specific != null) {
            return mergeWithDefault(specific);
        }

        return defaultSettings;
    }

    private MobSettings mergeWithDefault(MobSettings specific) {
        if (defaultSettings == null) return specific;

        MobSettings merged = new MobSettings(specific.getMobType());

        merged.setScale(specific.hasScale() ? specific.getScale() : defaultSettings.getScale());
        merged.setJumpHeight(specific.hasJumpHeight() ? specific.getJumpHeight() : defaultSettings.getJumpHeight());
        merged.setStepHeight(specific.hasStepHeight() ? specific.getStepHeight() : defaultSettings.getStepHeight());
        merged.setDamage(specific.hasDamage() ? specific.getDamage() : defaultSettings.getDamage());
        merged.setMaxHealth(specific.hasMaxHealth() ? specific.getMaxHealth() : defaultSettings.getMaxHealth());

        return merged;
    }

    public int getLoadedMobsCount() {
        return loadedMobsCount;
    }

    public Map<EntityType, MobSettings> getAllMobSettings() {
        return new HashMap<>(mobSettings);
    }
}