package ru.vesperia.economy.drops;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.currency.StarItemManager;
import ru.vesperia.economy.drops.config.DropSourceConfig;

import java.util.UUID;

public class DropHandler implements Listener {

    private final VesperiaEconomy plugin;
    private final DamageTracker damageTracker;
    private final StarItemManager starItemManager;
    private final MiniMessage miniMessage;

    public DropHandler(VesperiaEconomy plugin, DamageTracker damageTracker) {
        this.plugin = plugin;
        this.damageTracker = damageTracker;
        this.starItemManager = new StarItemManager(plugin);
        this.miniMessage = MiniMessage.miniMessage();
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onEntityDeath(EntityDeathEvent event) {
        Entity entity = event.getEntity();
        EntityType entityType = entity.getType();

        DropSourceConfig sourceConfig = plugin.getDropsConfig().getSourceConfig(entityType);
        if (sourceConfig == null || !sourceConfig.isEnabled()) {
            return;
        }

        // Проверка шанса
        if (Math.random() * 100 > sourceConfig.getChance()) {
            return;
        }

        // Определение количества
        int amount = sourceConfig.getRandomAmount();

        // Определение топ дамагера
        UUID topDamagerUUID = damageTracker.getTopDamager(entity.getUniqueId());
        
        // Очистка данных урона
        damageTracker.clearDamage(entity.getUniqueId());

        // Создание звезды
        Location dropLocation = entity.getLocation();
        ItemStack starItem = starItemManager.createStarItem(amount);

        // Добавление NBT тегов для защиты
        ItemMeta meta = starItem.getItemMeta();
        if (meta != null) {
            PersistentDataContainer container = meta.getPersistentDataContainer();
            
            if (topDamagerUUID != null) {
                NamespacedKey ownerKey = new NamespacedKey(plugin, "vesperia_owner");
                NamespacedKey protectedUntilKey = new NamespacedKey(plugin, "vesperia_protected_until");
                
                container.set(ownerKey, PersistentDataType.STRING, topDamagerUUID.toString());
                
                long protectionDuration = plugin.getDropsConfig().getMechanicsConfig()
                    .getAscension().getProtectionDuration() * 1000L;
                long protectedUntil = System.currentTimeMillis() + protectionDuration;
                container.set(protectedUntilKey, PersistentDataType.LONG, protectedUntil);
            }
            
            starItem.setItemMeta(meta);
        }

        // Спавн предмета
        Item droppedItem = dropLocation.getWorld().dropItem(dropLocation, starItem);
        
        // Применение защиты от деспавна (через ItemProtectionListener)
        // Glow эффект уже применен в StarItemManager

        // Broadcast сообщение
        if (sourceConfig.getBroadcastMessage() != null && !sourceConfig.getBroadcastMessage().isEmpty()) {
            Component broadcastMessage = miniMessage.deserialize(sourceConfig.getBroadcastMessage());
            plugin.getServer().broadcast(broadcastMessage);
        }
    }
}

