package net.oshifugo.realisticSizeMobs.listeners;

import net.oshifugo.realisticSizeMobs.RealisticSizeMobs;
import net.oshifugo.realisticSizeMobs.config.ConfigManager;
import net.oshifugo.realisticSizeMobs.config.MobSettings;
import net.oshifugo.realisticSizeMobs.utils.Log;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Mob;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;

public class MobSpawnListener implements Listener {

    private final RealisticSizeMobs plugin;
    private final ConfigManager configManager;

    public MobSpawnListener(RealisticSizeMobs plugin) {
        this.plugin = plugin;
        this.configManager = plugin.getConfigManager();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onMobSpawn(CreatureSpawnEvent event) {
        if (event.isCancelled()) return;

        if (!(event.getEntity() instanceof Mob)) return;

        Mob mob = (Mob) event.getEntity();
        MobSettings settings = configManager.getMobSettings(mob.getType());

        if (settings == null) return;

        boolean changed = false;

        // Применяем настройки размера
        if (settings.hasScale()) {
            if (trySetAttribute(mob, "generic.scale", settings.getScale())) {
                changed = true;
            } else {
                try {
                    mob.getClass().getMethod("setScale", double.class).invoke(mob, settings.getScale());
                    changed = true;
                } catch (Exception ex) {
                    Log.debug("error_scale", mob.getType().name(), ex.getMessage());
                }
            }
        }

        if (settings.hasJumpHeight()) {
            if (trySetAttribute(mob, "generic.jump_strength", settings.getJumpHeight())) {
                changed = true;
            } else {
                Log.debug("error_jump", mob.getType().name(), "Attribute not supported");
            }
        }

        if (settings.hasStepHeight()) {
            if (trySetAttribute(mob, "generic.step_height", settings.getStepHeight())) {
                changed = true;
            } else {
                Log.debug("error_step", mob.getType().name(), "Attribute not supported");
            }
        }

        if (settings.hasDamage()) {
            if (trySetAttribute(mob, "generic.attack_damage", settings.getDamage())) {
                changed = true;
            } else {
                Log.debug("error_damage", mob.getType().name(), "Attribute not supported");
            }
        }

        if (settings.hasMaxHealth()) {
            if (trySetAttribute(mob, "generic.max_health", settings.getMaxHealth())) {
                mob.setHealth(settings.getMaxHealth());
                changed = true;
            } else {
                try {
                    mob.getClass().getMethod("setMaxHealth", double.class).invoke(mob, settings.getMaxHealth());
                    mob.setHealth(settings.getMaxHealth());
                    changed = true;
                } catch (Exception ex) {
                    Log.debug("error_health", mob.getType().name(), ex.getMessage());
                }
            }
        }

        if (changed) {
            // Логируем примененные настройки в debug режиме
            Log.debug("debug_mob_spawn",
                    mob.getType().name(),
                    settings.hasScale() ? settings.getScale() : 0.0,
                    settings.hasJumpHeight() ? settings.getJumpHeight() : 0.0,
                    settings.hasStepHeight() ? settings.getStepHeight() : 0.0,
                    settings.hasDamage() ? settings.getDamage() : 0.0,
                    settings.hasMaxHealth() ? settings.getMaxHealth() : 0.0
            );
        }
    }

    private boolean trySetAttribute(Mob mob, String attributeName, double value) {
        try {
            // Пытаемся получить атрибут по имени
            Attribute attribute = Attribute.valueOf(attributeName.toUpperCase().replace(".", "_"));
            if (mob.getAttribute(attribute) != null) {
                mob.getAttribute(attribute).setBaseValue(value);
                Log.debug("debug_set_attribute", attributeName, mob.getType().name(), value);
                return true;
            } else {
                Log.debug("error_attribute_null", attributeName, mob.getType().name());
            }
        } catch (IllegalArgumentException e) {
            Log.debug("error_attribute_not_found", attributeName);
        } catch (Exception e) {
            Log.debug("error_set_attribute", attributeName, mob.getType().name(), e.getMessage());
        }
        return false;
    }



}