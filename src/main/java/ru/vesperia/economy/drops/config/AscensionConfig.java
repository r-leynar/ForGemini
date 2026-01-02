package ru.vesperia.economy.drops.config;

import org.bukkit.Sound;
import org.bukkit.Particle;

public class AscensionConfig {
    
    private final boolean enabled;
    private final int durationTicks;
    private final double liftHeight;
    private final int spinSpeed;
    private final int protectionDuration;
    private final Sound soundCharge;
    private final Sound soundFinish;
    private final Particle particleFinish;

    public AscensionConfig(boolean enabled, int durationTicks, double liftHeight, 
                          int spinSpeed, int protectionDuration, Sound soundCharge, 
                          Sound soundFinish, Particle particleFinish) {
        this.enabled = enabled;
        this.durationTicks = durationTicks;
        this.liftHeight = liftHeight;
        this.spinSpeed = spinSpeed;
        this.protectionDuration = protectionDuration;
        this.soundCharge = soundCharge;
        this.soundFinish = soundFinish;
        this.particleFinish = particleFinish;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getDurationTicks() {
        return durationTicks;
    }

    public double getLiftHeight() {
        return liftHeight;
    }

    public int getSpinSpeed() {
        return spinSpeed;
    }

    public int getProtectionDuration() {
        return protectionDuration;
    }

    public Sound getSoundCharge() {
        return soundCharge;
    }

    public Sound getSoundFinish() {
        return soundFinish;
    }

    public Particle getParticleFinish() {
        return particleFinish;
    }
}

