package ru.vesperia.economy.drops;

import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.drops.config.AscensionConfig;
import ru.vesperia.economy.drops.config.DropSourceConfig;
import ru.vesperia.economy.drops.config.MechanicsConfig;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class DropsConfig {

    private final VesperiaEconomy plugin;
    private MechanicsConfig mechanicsConfig;
    private final Map<EntityType, DropSourceConfig> sources;

    public DropsConfig(VesperiaEconomy plugin) {
        this.plugin = plugin;
        this.sources = new HashMap<>();
    }

    public boolean loadConfig() {
        File dropsFile = new File(plugin.getDataFolder(), "drops.yml");
        
        if (!dropsFile.exists()) {
            plugin.saveResource("drops.yml", false);
        }

        FileConfiguration config = YamlConfiguration.loadConfiguration(dropsFile);

        // Загрузка механики
        ConfigurationSection mechanicsSection = config.getConfigurationSection("mechanics");
        if (mechanicsSection == null) {
            plugin.getLogger().severe("Mechanics section not found in drops.yml!");
            return false;
        }

        mechanicsConfig = loadMechanicsConfig(mechanicsSection);

        // Загрузка источников дропа
        ConfigurationSection sourcesSection = config.getConfigurationSection("sources");
        if (sourcesSection != null) {
            for (String key : sourcesSection.getKeys(false)) {
                try {
                    EntityType entityType = EntityType.valueOf(key.toUpperCase());
                    ConfigurationSection sourceSection = sourcesSection.getConfigurationSection(key);
                    
                    if (sourceSection != null) {
                        DropSourceConfig sourceConfig = loadDropSourceConfig(entityType, sourceSection);
                        sources.put(entityType, sourceConfig);
                    }
                } catch (IllegalArgumentException e) {
                    plugin.getLogger().warning("Invalid entity type in drops.yml: " + key);
                }
            }
        }

        plugin.getLogger().info("Loaded " + sources.size() + " drop sources from drops.yml");
        return true;
    }

    private MechanicsConfig loadMechanicsConfig(ConfigurationSection section) {
        // Загрузка настроек физического предмета
        ConfigurationSection physicalItemSection = section.getConfigurationSection("physical_item");
        MechanicsConfig.PhysicalItemConfig physicalItem = null;
        
        if (physicalItemSection != null) {
            physicalItem = new MechanicsConfig.PhysicalItemConfig(
                physicalItemSection.getBoolean("prevent_fire", true),
                physicalItemSection.getBoolean("prevent_blast", true),
                physicalItemSection.getBoolean("prevent_despawn", true),
                physicalItemSection.getBoolean("glowing", true)
            );
        }

        // Загрузка настроек анимации вознесения
        ConfigurationSection ascensionSection = section.getConfigurationSection("ascension");
        AscensionConfig ascension = null;
        
        if (ascensionSection != null) {
            boolean enabled = ascensionSection.getBoolean("enabled", true);
            int durationTicks = ascensionSection.getInt("duration_ticks", 30);
            double liftHeight = ascensionSection.getDouble("lift_height", 2.0);
            int spinSpeed = ascensionSection.getInt("spin_speed", 20);
            int protectionDuration = ascensionSection.getInt("protection_duration", 30);

            Sound soundCharge;
            try {
                soundCharge = Sound.valueOf(ascensionSection.getString("sound_charge", "BLOCK_NOTE_BLOCK_CHIME").toUpperCase());
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid sound_charge, using default");
                soundCharge = Sound.BLOCK_NOTE_BLOCK_CHIME;
            }

            Sound soundFinish;
            try {
                soundFinish = Sound.valueOf(ascensionSection.getString("sound_finish", "ENTITY_PLAYER_LEVELUP").toUpperCase());
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid sound_finish, using default");
                soundFinish = Sound.ENTITY_PLAYER_LEVELUP;
            }

            Particle particleFinish;
            try {
                String particleName = ascensionSection.getString("particle_finish", "EXPLOSION").toUpperCase();
                // EXPLOSION_LARGE был заменен на EXPLOSION в новых версиях
                if (particleName.equals("EXPLOSION_LARGE")) {
                    particleName = "EXPLOSION";
                }
                particleFinish = Particle.valueOf(particleName);
            } catch (IllegalArgumentException e) {
                plugin.getLogger().warning("Invalid particle_finish, using default");
                particleFinish = Particle.EXPLOSION;
            }

            ascension = new AscensionConfig(enabled, durationTicks, liftHeight, spinSpeed, 
                                          protectionDuration, soundCharge, soundFinish, particleFinish);
        }

        if (physicalItem == null) {
            physicalItem = new MechanicsConfig.PhysicalItemConfig(true, true, true, true);
        }
        if (ascension == null) {
            ascension = new AscensionConfig(true, 30, 2.0, 20, 30, 
                                          Sound.BLOCK_NOTE_BLOCK_CHIME, 
                                          Sound.ENTITY_PLAYER_LEVELUP, 
                                          Particle.EXPLOSION);
        }

        return new MechanicsConfig(physicalItem, ascension);
    }

    private DropSourceConfig loadDropSourceConfig(EntityType entityType, ConfigurationSection section) {
        boolean enabled = section.getBoolean("enabled", true);
        int minAmount = section.getInt("min_amount", 1);
        int maxAmount = section.getInt("max_amount", 1);
        double chance = section.getDouble("chance", 100.0);
        String broadcastMessage = section.getString("broadcast_message", "");

        return new DropSourceConfig(entityType, enabled, minAmount, maxAmount, chance, broadcastMessage);
    }

    public MechanicsConfig getMechanicsConfig() {
        return mechanicsConfig;
    }

    public Map<EntityType, DropSourceConfig> getSources() {
        return sources;
    }

    public DropSourceConfig getSourceConfig(EntityType entityType) {
        return sources.get(entityType);
    }
}

