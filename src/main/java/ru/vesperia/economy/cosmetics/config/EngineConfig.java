package ru.vesperia.economy.cosmetics.config;

public class EngineConfig {
    private final int updateRateTicks;
    private final int maxActiveEffects;
    private final boolean hideOnVanish;
    private final boolean hideOnSpectate;

    public EngineConfig(int updateRateTicks, int maxActiveEffects, boolean hideOnVanish, boolean hideOnSpectate) {
        this.updateRateTicks = updateRateTicks;
        this.maxActiveEffects = maxActiveEffects;
        this.hideOnVanish = hideOnVanish;
        this.hideOnSpectate = hideOnSpectate;
    }

    public int getUpdateRateTicks() {
        return updateRateTicks;
    }

    public int getMaxActiveEffects() {
        return maxActiveEffects;
    }

    public boolean isHideOnVanish() {
        return hideOnVanish;
    }

    public boolean isHideOnSpectate() {
        return hideOnSpectate;
    }
}

