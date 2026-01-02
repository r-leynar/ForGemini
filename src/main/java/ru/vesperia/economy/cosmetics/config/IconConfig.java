package ru.vesperia.economy.cosmetics.config;

import org.bukkit.Material;

public class IconConfig {
    private final Material type;
    private final String texture;

    public IconConfig(Material type, String texture) {
        this.type = type;
        this.texture = texture;
    }

    public Material getType() {
        return type;
    }

    public String getTexture() {
        return texture;
    }
}

