package net.oshifugo.realisticSizeMobs.commands;

import net.oshifugo.realisticSizeMobs.RealisticSizeMobs;
import net.oshifugo.realisticSizeMobs.utils.Log;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class Commands implements CommandExecutor {

    private final RealisticSizeMobs plugin;

    public Commands(RealisticSizeMobs plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(ChatColor.RED + Log.getMessage("reload_usage"));
            return false;
        }

        if (args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("realisticsizemobs.reload")) {
                sender.sendMessage(ChatColor.RED + Log.getMessage("no_permission"));
                return true;
            }

            plugin.reloadPlugin();
            sender.sendMessage(ChatColor.GREEN + Log.getMessage("config_reloaded"));
            return true;
        }

        if (args[0].equalsIgnoreCase("setsize") || args[0].equalsIgnoreCase("ss")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage(ChatColor.RED + Log.getMessage("command_only_player"));
                return true;
            }

            Player player = (Player) sender;

            if (!player.hasPermission("realisticsizemobs.setsize")) {
                player.sendMessage(ChatColor.RED + Log.getMessage("no_permission"));
                return true;
            }

            if (args.length < 2) {
                player.sendMessage(ChatColor.RED + Log.getMessage("setsize_usage"));
                return false;
            }

            ItemStack item = player.getInventory().getItemInMainHand();
            if (item.getType() == Material.AIR) {
                player.sendMessage(ChatColor.RED + Log.getMessage("setsize_no_egg"));
                return true;
            }

            String itemTypeName = item.getType().name();
            if (!itemTypeName.contains("SPAWN_EGG")) {
                player.sendMessage(ChatColor.RED + Log.getMessage("setsize_not_egg"));
                return true;
            }

            EntityType mobType = getMobTypeFromEgg(item);
            if (mobType == null) {
                player.sendMessage(ChatColor.RED + Log.getMessage("setsize_cant_detect"));
                return true;
            }

            double scale;
            try {
                scale = Double.parseDouble(args[1]);
                if (scale <= 0 || scale > 10) {
                    player.sendMessage(ChatColor.RED + Log.getMessage("setsize_invalid_range"));
                    return true;
                }
            } catch (NumberFormatException e) {
                player.sendMessage(ChatColor.RED + Log.getMessage("setsize_invalid_number"));
                return true;
            }

            Double jumpHeight = null;
            Double stepHeight = null;
            Double damage = null;
            Double maxHealth = null;

            for (int i = 2; i < args.length; i++) {
                String[] param = args[i].split("=");
                if (param.length != 2) continue;

                String key = param[0].toLowerCase();
                String value = param[1];

                try {
                    switch (key) {
                        case "jump":
                        case "jump_height":
                            if (!value.equalsIgnoreCase("default")) {
                                jumpHeight = Double.parseDouble(value);
                            }
                            break;
                        case "step":
                        case "step_height":
                            if (!value.equalsIgnoreCase("default")) {
                                stepHeight = Double.parseDouble(value);
                            }
                            break;
                        case "damage":
                            if (!value.equalsIgnoreCase("default")) {
                                damage = Double.parseDouble(value);
                            }
                            break;
                        case "health":
                        case "max_health":
                            if (!value.equalsIgnoreCase("default")) {
                                maxHealth = Double.parseDouble(value);
                            }
                            break;
                    }
                } catch (NumberFormatException e) {
                    player.sendMessage(ChatColor.RED + Log.getMessage("setsize_invalid_param", key, value));
                    return true;
                }
            }

            saveMobConfig(mobType, scale, jumpHeight, stepHeight, damage, maxHealth);

            plugin.getConfigManager().loadAll();

            player.sendMessage(ChatColor.GREEN + Log.getMessage("setsize_success", mobType.name(), scale));

            if (jumpHeight != null) {
                player.sendMessage(ChatColor.GRAY + "  " + Log.getMessage("setsize_jump_set", jumpHeight));
            }
            if (stepHeight != null) {
                player.sendMessage(ChatColor.GRAY + "  " + Log.getMessage("setsize_step_set", stepHeight));
            }
            if (damage != null) {
                player.sendMessage(ChatColor.GRAY + "  " + Log.getMessage("setsize_damage_set", damage));
            }
            if (maxHealth != null) {
                player.sendMessage(ChatColor.GRAY + "  " + Log.getMessage("setsize_health_set", maxHealth));
            }

            player.sendMessage(ChatColor.GREEN + Log.getMessage("setsize_reload_hint"));
            return true;
        }

        sender.sendMessage(ChatColor.RED + Log.getMessage("reload_usage"));
        return false;
    }

    private EntityType getMobTypeFromEgg(ItemStack egg) {
        try {
            // 1.13+
            String eggName = egg.getType().name();
            String mobName = eggName.replace("_SPAWN_EGG", "");

            if (mobName.equals("PIGLIN_BRUTE")) return EntityType.PIGLIN_BRUTE;
            if (mobName.equals("ZOMBIFIED_PIGLIN")) return EntityType.ZOMBIFIED_PIGLIN;
            if (mobName.equals("SKELETON_HORSE")) return EntityType.SKELETON_HORSE;
            if (mobName.equals("ZOMBIE_VILLAGER")) return EntityType.ZOMBIE_VILLAGER;
            if (mobName.equals("TRADER_LLAMA")) return EntityType.TRADER_LLAMA;

            return EntityType.valueOf(mobName);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private void saveMobConfig(EntityType mobType, double scale, Double jumpHeight, Double stepHeight, Double damage, Double maxHealth) {
        String path = "mobs." + mobType.name();

        plugin.getConfig().set(path + ".scale", scale);

        if (jumpHeight != null) {
            plugin.getConfig().set(path + ".jump_height", jumpHeight);
        } else {
            plugin.getConfig().set(path + ".jump_height", "default");
        }

        if (stepHeight != null) {
            plugin.getConfig().set(path + ".step_height", stepHeight);
        } else {
            plugin.getConfig().set(path + ".step_height", "default");
        }

        if (damage != null) {
            plugin.getConfig().set(path + ".damage", damage);
        } else {
            plugin.getConfig().set(path + ".damage", "default");
        }

        if (maxHealth != null) {
            plugin.getConfig().set(path + ".max_health", maxHealth);
        } else {
            plugin.getConfig().set(path + ".max_health", "default");
        }

        plugin.saveConfig();

        Log.debug("Сохранены настройки для моба " + mobType.name() + ": scale=" + scale);
    }
}