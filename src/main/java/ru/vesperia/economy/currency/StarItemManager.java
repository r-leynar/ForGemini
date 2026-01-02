package ru.vesperia.economy.currency;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.config.CurrencyConfig;

import java.util.ArrayList;
import java.util.List;

public class StarItemManager {

    private final VesperiaEconomy plugin;
    private final CurrencyConfig.PhysicalItemConfig physicalItemConfig;
    private final MiniMessage miniMessage;
    private final NamespacedKey currencyKey;
    private final NamespacedKey amountKey;

    public StarItemManager(VesperiaEconomy plugin) {
        this.plugin = plugin;
        this.physicalItemConfig = plugin.getConfigManager().getCurrencyConfig().getStarsConfig().getPhysicalItem();
        this.miniMessage = MiniMessage.miniMessage();
        this.currencyKey = new NamespacedKey(plugin, "vesperia_currency");
        this.amountKey = new NamespacedKey(plugin, "vesperia_amount");
    }

    public ItemStack createStarItem(int amount) {
        ItemStack item = new ItemStack(physicalItemConfig.getMaterial());
        ItemMeta meta = item.getItemMeta();
        
        if (meta == null) {
            return item;
        }

        // Установка имени
        Component displayName = miniMessage.deserialize(physicalItemConfig.getName());
        meta.displayName(displayName);

        // Установка лора
        List<Component> lore = new ArrayList<>();
        for (String loreLine : physicalItemConfig.getLore()) {
            lore.add(miniMessage.deserialize(loreLine));
        }
        meta.lore(lore);

        // Свечение (Enchant effect)
        if (physicalItemConfig.isGlow()) {
            meta.addEnchant(Enchantment.UNBREAKING, 1, true);
        }

        // Custom Model Data
        if (physicalItemConfig.getCustomModelData() > 0) {
            meta.setCustomModelData(physicalItemConfig.getCustomModelData());
        }

        // NBT теги через PersistentDataContainer
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(currencyKey, PersistentDataType.BOOLEAN, true);
        container.set(amountKey, PersistentDataType.INTEGER, amount);

        item.setItemMeta(meta);
        return item;
    }

    public boolean isStarItem(ItemStack item) {
        if (item == null || item.getType() != physicalItemConfig.getMaterial()) {
            return false;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return false;
        }

        PersistentDataContainer container = meta.getPersistentDataContainer();
        return container.has(currencyKey, PersistentDataType.BOOLEAN) &&
               container.get(currencyKey, PersistentDataType.BOOLEAN);
    }

    public int getStarAmount(ItemStack item) {
        if (!isStarItem(item)) {
            return 0;
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return 0;
        }

        PersistentDataContainer container = meta.getPersistentDataContainer();
        return container.getOrDefault(amountKey, PersistentDataType.INTEGER, 1);
    }

    public boolean depositStar(Player player, ItemStack item) {
        if (!isStarItem(item)) {
            return false;
        }

        int amount = getStarAmount(item);
        if (amount <= 0) {
            return false;
        }

        // Зачисление баланса
        plugin.getCurrencyManager().addBalance(player, amount);

        // Удаление предмета из инвентаря полностью (независимо от количества в NBT)
        // Проверяем предмет в руке
        ItemStack itemInHand = player.getInventory().getItemInMainHand();
        if (itemInHand != null && isStarItem(itemInHand)) {
            // Это предмет в руке - удаляем его полностью
            player.getInventory().setItemInMainHand(null);
            return true;
        }
        
        // Ищем предмет в инвентаре
        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack slot = player.getInventory().getItem(i);
            if (slot != null && isStarItem(slot)) {
                // Удаляем весь предмет полностью
                player.getInventory().setItem(i, null);
                return true;
            }
        }

        return false;
    }

    public ItemStack withdrawStar(Player player, int amount) {
        // Проверка баланса
        if (!plugin.getCurrencyManager().hasBalance(player, amount)) {
            return null;
        }

        // Проверка свободных слотов (нужно учесть, что один предмет = 1 звезда)
        int emptySlots = 0;
        for (int i = 0; i < player.getInventory().getSize(); i++) {
            ItemStack slot = player.getInventory().getItem(i);
            if (slot == null || slot.getType() == Material.AIR) {
                emptySlots++;
            }
        }
        
        if (emptySlots < 1) {
            return null;
        }

        // Снятие баланса
        if (!plugin.getCurrencyManager().removeBalance(player, amount)) {
            return null;
        }

        // Создание предмета с правильным количеством
        // Если amount > 64, создаем один предмет с amount = 64 и остаток в NBT
        // Но по логике, каждая звезда - отдельный предмет с NBT amount = 1
        // Поэтому создаем один предмет с NBT amount = amount
        ItemStack item = createStarItem(amount);
        item.setAmount(1); // Всегда один предмет, количество хранится в NBT
        
        return item;
    }
}

