package ru.vesperia.economy.cosmetics.config;

import org.bukkit.Particle;
import java.util.List;

public class CosmeticItemConfig {
    private final String id;
    private final boolean enabled;
    private final String name;
    private final Rarity rarity;
    private final List<String> description;
    private final IconConfig icon;
    private final Particle particle;
    private final Particle particleSecondary;
    private final String shape;
    private final PriceConfig price;

    public CosmeticItemConfig(String id, boolean enabled, String name, Rarity rarity,
                             List<String> description, IconConfig icon, Particle particle,
                             Particle particleSecondary, String shape, PriceConfig price) {
        this.id = id;
        this.enabled = enabled;
        this.name = name;
        this.rarity = rarity;
        this.description = description;
        this.icon = icon;
        this.particle = particle;
        this.particleSecondary = particleSecondary;
        this.shape = shape;
        this.price = price;
    }

    public String getId() {
        return id;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public String getName() {
        return name;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public List<String> getDescription() {
        return description;
    }

    public IconConfig getIcon() {
        return icon;
    }

    public Particle getParticle() {
        return particle;
    }

    public Particle getParticleSecondary() {
        return particleSecondary;
    }

    public String getShape() {
        return shape;
    }

    public PriceConfig getPrice() {
        return price;
    }
}

