package net.oshifugo.realisticSizeMobs.config;

import org.bukkit.entity.EntityType;

public class MobSettings {

    private final EntityType mobType;
    private Double scale;
    private Double jumpHeight;
    private Double stepHeight;
    private Double damage;
    private Double maxHealth;

    public MobSettings(EntityType mobType) {
        this.mobType = mobType;
        this.scale = null;
        this.jumpHeight = null;
        this.stepHeight = null;
        this.damage = null;
        this.maxHealth = null;
    }

    public EntityType getMobType() {
        return mobType;
    }

    public Double getScale() {
        return scale;
    }

    public void setScale(Double scale) {
        this.scale = scale;
    }

    public Double getJumpHeight() {
        return jumpHeight;
    }

    public void setJumpHeight(Double jumpHeight) {
        this.jumpHeight = jumpHeight;
    }

    public Double getStepHeight() {
        return stepHeight;
    }

    public void setStepHeight(Double stepHeight) {
        this.stepHeight = stepHeight;
    }

    public Double getDamage() {
        return damage;
    }

    public void setDamage(Double damage) {
        this.damage = damage;
    }

    public Double getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(Double maxHealth) {
        this.maxHealth = maxHealth;
    }

    public boolean hasScale() {
        return scale != null;
    }

    public boolean hasJumpHeight() {
        return jumpHeight != null;
    }

    public boolean hasStepHeight() {
        return stepHeight != null;
    }

    public boolean hasDamage() {
        return damage != null;
    }

    public boolean hasMaxHealth() {
        return maxHealth != null;
    }

    @Override
    public String toString() {
        return String.format("MobSettings{mob=%s, scale=%s, jump=%s, step=%s, damage=%s, health=%s}",
                mobType, scale, jumpHeight, stepHeight, damage, maxHealth);
    }
}