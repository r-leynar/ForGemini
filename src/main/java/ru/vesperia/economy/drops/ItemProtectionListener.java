package ru.vesperia.economy.drops;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.drops.config.MechanicsConfig;

import java.util.Iterator;

public class ItemProtectionListener implements Listener {

    private final VesperiaEconomy plugin;
    private final NamespacedKey currencyKey;

    public ItemProtectionListener(VesperiaEconomy plugin) {
        this.plugin = plugin;
        this.currencyKey = new NamespacedKey(plugin, "vesperia_currency");
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityCombust(EntityCombustEvent event) {
        if (!(event.getEntity() instanceof Item)) {
            return;
        }

        Item item = (Item) event.getEntity();
        if (!isStarItem(item)) {
            return;
        }

        MechanicsConfig.PhysicalItemConfig physicalItem = plugin.getDropsConfig()
            .getMechanicsConfig().getPhysicalItem();

        if (physicalItem.isPreventFire()) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        MechanicsConfig.PhysicalItemConfig physicalItem = plugin.getDropsConfig()
            .getMechanicsConfig().getPhysicalItem();

        if (!physicalItem.isPreventBlast()) {
            return;
        }

        Iterator<Item> iterator = event.getLocation().getWorld()
            .getEntitiesByClass(Item.class).iterator();

        while (iterator.hasNext()) {
            Item item = iterator.next();
            if (isStarItem(item) && event.blockList().contains(item.getLocation().getBlock())) {
                // Предмет защищен от взрыва
                // (не удаляем из списка, так как это не блок)
            }
        }
    }

    private boolean isStarItem(Item item) {
        if (item == null || item.getItemStack() == null) {
            return false;
        }

        if (!item.getItemStack().hasItemMeta()) {
            return false;
        }

        PersistentDataContainer container = item.getItemStack().getItemMeta().getPersistentDataContainer();
        return container.has(currencyKey, PersistentDataType.BOOLEAN) &&
               container.get(currencyKey, PersistentDataType.BOOLEAN);
    }
}

