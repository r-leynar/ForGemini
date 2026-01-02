package ru.vesperia.economy.drops.config;

import org.bukkit.entity.EntityType;

public class DropSourceConfig {
    
    private final EntityType entityType;
    private final boolean enabled;
    private final int minAmount;
    private final int maxAmount;
    private final double chance;
    private final String broadcastMessage;

    public DropSourceConfig(EntityType entityType, boolean enabled, int minAmount, 
                          int maxAmount, double chance, String broadcastMessage) {
        this.entityType = entityType;
        this.enabled = enabled;
        this.minAmount = minAmount;
        this.maxAmount = maxAmount;
        this.chance = chance;
        this.broadcastMessage = broadcastMessage;
    }

    public EntityType getEntityType() {
        return entityType;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getMinAmount() {
        return minAmount;
    }

    public int getMaxAmount() {
        return maxAmount;
    }

    public double getChance() {
        return chance;
    }

    public String getBroadcastMessage() {
        return broadcastMessage;
    }

    public int getRandomAmount() {
        if (minAmount == maxAmount) {
            return minAmount;
        }
        return minAmount + (int) (Math.random() * (maxAmount - minAmount + 1));
    }
}

