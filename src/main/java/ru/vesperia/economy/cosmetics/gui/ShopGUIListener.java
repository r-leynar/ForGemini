package ru.vesperia.economy.cosmetics.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.cosmetics.config.Category;
import ru.vesperia.economy.cosmetics.config.CosmeticItemConfig;
import ru.vesperia.economy.permissions.PermissionChecker;

import java.util.HashMap;
import java.util.Map;

public class ShopGUIListener implements Listener {

    private final VesperiaEconomy plugin;
    private final ShopGUI shopGUI;
    private final MiniMessage miniMessage;
    private final Map<Player, Integer> playerPages; // Хранит текущую страницу для каждого игрока
    private final Map<Player, Category> playerCategories; // Хранит текущую категорию

    public ShopGUIListener(VesperiaEconomy plugin, ShopGUI shopGUI) {
        this.plugin = plugin;
        this.shopGUI = shopGUI;
        this.miniMessage = MiniMessage.miniMessage();
        this.playerPages = new HashMap<>();
        this.playerCategories = new HashMap<>();
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getWhoClicked();
        
        // Проверка, что это наш GUI через holder
        if (!(event.getInventory().getHolder() instanceof ShopInventoryHolder)) {
            return;
        }
        
        ShopInventoryHolder holder = (ShopInventoryHolder) event.getInventory().getHolder();
        String menuType = holder.getMenuType();

        event.setCancelled(true);

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) {
            return;
        }

        // Проверка на фоновые предметы
        if (clickedItem.getType() == Material.PURPLE_STAINED_GLASS_PANE || 
            clickedItem.getType() == Material.MAGENTA_STAINED_GLASS_PANE) {
            return;
        }

        // Обработка кнопки закрытия
        if (clickedItem.getType() == Material.BARRIER) {
            player.closeInventory();
            return;
        }

        // Обработка кнопки "Назад"
        if (clickedItem.getType() == Material.ARROW) {
            Component displayName = clickedItem.getItemMeta().displayName();
            if (displayName != null) {
                String name = miniMessage.serialize(displayName);
                if (name.contains("Назад")) {
                    shopGUI.openMainMenu(player);
                    playerCategories.remove(player);
                    playerPages.remove(player);
                    return;
                }
                
                // Обработка пагинации
                if (name.contains("Страница")) {
                    Category category = playerCategories.get(player);
                    if (category != null) {
                        int currentPage = playerPages.getOrDefault(player, 1);
                        int newPage = name.contains("→") ? currentPage + 1 : currentPage - 1;
                        playerPages.put(player, newPage);
                        shopGUI.openCategoryMenu(player, category, newPage);
                    }
                    return;
                }
            }
        }

        // Определение, главное меню или меню категории
        if ("category".equals(menuType)) {
            // Меню категории - обработка покупки
            handleCategoryMenuClick(player, event);
        } else {
            // Главное меню - открытие категории
            handleMainMenuClick(player, event);
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player) {
            Player player = (Player) event.getPlayer();
            playerPages.remove(player);
            playerCategories.remove(player);
        }
    }

    private void handleMainMenuClick(Player player, InventoryClickEvent event) {
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;

        Material material = clickedItem.getType();
        Category category = null;

        // Определение категории по материалу
        switch (material) {
            case ELYTRA:
                category = Category.WINGS;
                break;
            case IRON_BOOTS:
                category = Category.LEGS;
                break;
            case CHEST:
                category = Category.BODY;
                break;
            case FIREWORK_ROCKET:
                category = Category.TRAIL;
                break;
            default:
                return;
        }

        if (category != null) {
            playerCategories.put(player, category);
            playerPages.put(player, 1);
            shopGUI.openCategoryMenu(player, category, 1);
        }
    }

    private void handleCategoryMenuClick(Player player, InventoryClickEvent event) {
        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null) return;

        Category category = playerCategories.get(player);
        if (category == null) return;

        // Поиск косметики по кликнутому предмету (сначала по NBT тегам)
        Map<String, CosmeticItemConfig> cosmetics = plugin.getCosmeticsConfig().getCosmeticsByCategory(category);
        if (cosmetics == null) return;

        CosmeticItemConfig clickedCosmetic = null;
        
        // Пробуем найти по NBT тегам (надежный способ)
        if (clickedItem.hasItemMeta()) {
            org.bukkit.persistence.PersistentDataContainer container = clickedItem.getItemMeta().getPersistentDataContainer();
            org.bukkit.NamespacedKey idKey = new org.bukkit.NamespacedKey(plugin, "shop_cosmetic_id");
            
            if (container.has(idKey, org.bukkit.persistence.PersistentDataType.STRING)) {
                String cosmeticId = container.get(idKey, org.bukkit.persistence.PersistentDataType.STRING);
                clickedCosmetic = cosmetics.get(cosmeticId);
                
                if (plugin.getConfigManager().isDebug()) {
                    plugin.getLogger().info("Найдена косметика по NBT: " + cosmeticId);
                }
            }
        }
        
        // Если не нашли по NBT, пробуем по имени
        if (clickedCosmetic == null) {
            for (CosmeticItemConfig cosmetic : cosmetics.values()) {
                if (cosmetic.isEnabled()) {
                    Component cosmeticName = miniMessage.deserialize(cosmetic.getName());
                    Component clickedName = clickedItem.getItemMeta().displayName();
                    
                    if (clickedName != null) {
                        String cosmeticNameStr = miniMessage.serialize(cosmeticName);
                        String clickedNameStr = miniMessage.serialize(clickedName);
                        
                        // Сравниваем без учета форматирования
                        String cosmeticPlain = cosmeticNameStr.replaceAll("<[^>]+>", "").replaceAll("&[0-9a-fk-or]", "");
                        String clickedPlain = clickedNameStr.replaceAll("<[^>]+>", "").replaceAll("&[0-9a-fk-or]", "");
                        
                        if (cosmeticPlain.equalsIgnoreCase(clickedPlain) || cosmeticNameStr.equals(clickedNameStr)) {
                            clickedCosmetic = cosmetic;
                            
                            if (plugin.getConfigManager().isDebug()) {
                                plugin.getLogger().info("Найдена косметика по имени: " + cosmetic.getId());
                            }
                            break;
                        }
                    }
                }
            }
        }
        
        if (clickedCosmetic == null) {
            plugin.getLogger().warning("Не найдена косметика для клика игрока " + player.getName() + " в категории " + category);
            player.sendMessage("§cОшибка: косметика не найдена! Попробуйте перезагрузить меню.");
            return;
        }

        // Проверка доступа
        PermissionChecker permissionChecker = plugin.getPermissionChecker();
        boolean hasPurchased = permissionChecker.hasPurchased(player, category, clickedCosmetic.getId());
        boolean hasAccess = permissionChecker.hasAccess(player, category, clickedCosmetic.getId());
        
        // Проверка, надето ли уже
        String activeCosmeticId = plugin.getActiveEffectsManager().getActiveCosmeticId(player.getUniqueId(), category);
        boolean isActive = activeCosmeticId != null && activeCosmeticId.equals(clickedCosmetic.getId());
        
        // Если надето - снимаем
        if (isActive) {
            plugin.getActiveEffectsManager().deactivateCosmetic(player.getUniqueId(), category);
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("cosmetic", clickedCosmetic.getName().replaceAll("&[0-9a-fk-or]", ""));
            plugin.getMessageManager().sendMessage(player, "cosmetics.deactivated", placeholders);
            
            // Обновление GUI
            int currentPage = playerPages.getOrDefault(player, 1);
            shopGUI.openCategoryMenu(player, category, currentPage);
            return;
        }
        
        // Определение типа клика (ЛКМ или ПКМ)
        boolean isRightClick = event.isRightClick();
        int days = isRightClick ? 7 : 1;
        int price = isRightClick ? 
            clickedCosmetic.getPrice().getWeeklyPrice(
                plugin.getCosmeticsConfig().getShopConfig().getWeeklyDiscount(),
                plugin.getCosmeticsConfig().getShopConfig().getRoundingMode()
            ) : 
            clickedCosmetic.getPrice().getDailyPrice();

        // Если не куплено в БД - покупаем (даже если есть права)
        if (!hasPurchased) {
            // Проверка баланса
            long balance = plugin.getCurrencyManager().getBalance(player);
            if (balance < price) {
                Map<String, String> placeholders = new HashMap<>();
                placeholders.put("amount", String.valueOf(price));
                plugin.getMessageManager().sendMessage(player, "cosmetics.insufficient_balance", placeholders);
                return;
            }

            // Покупка косметики
            if (!plugin.getCurrencyManager().removeBalance(player, price)) {
                plugin.getMessageManager().sendMessage(player, "cosmetics.insufficient_balance", new HashMap<>());
                return;
            }

            // Запись покупки в БД
            long expiresAt = System.currentTimeMillis() + (days * 24L * 60L * 60L * 1000L);
            plugin.getCosmeticsDAO().recordPurchase(
                player.getUniqueId(), 
                category, 
                clickedCosmetic.getId(), 
                expiresAt
            );
            
            // Сообщение о покупке
            Map<String, String> placeholders = new HashMap<>();
            placeholders.put("cosmetic", clickedCosmetic.getName().replaceAll("&[0-9a-fk-or]", ""));
            placeholders.put("duration", days + " " + (days == 1 ? "день" : "дней"));
            plugin.getMessageManager().sendMessage(player, "cosmetics.purchased", placeholders);
        }

        // Активация косметики
        long expiresAt = System.currentTimeMillis() + (days * 24L * 60L * 60L * 1000L);
        
        // Логирование для отладки
        if (plugin.getConfigManager().isDebug()) {
            plugin.getLogger().info("Активация косметики: " + clickedCosmetic.getId() + " для " + player.getName() + 
                " в категории " + category + " на " + days + " дней");
        }
        
        plugin.getActiveEffectsManager().activateCosmetic(
            player.getUniqueId(), 
            category, 
            clickedCosmetic.getId(), 
            expiresAt
        );
        
        // Проверяем что активировалось
        String checkActive = plugin.getActiveEffectsManager().getActiveCosmeticId(player.getUniqueId(), category);
        if (plugin.getConfigManager().isDebug()) {
            plugin.getLogger().info("Проверка активации: " + checkActive + " (ожидалось: " + clickedCosmetic.getId() + ")");
        }

        // Сообщение об активации
        Map<String, String> placeholders = new HashMap<>();
        placeholders.put("cosmetic", clickedCosmetic.getName().replaceAll("&[0-9a-fk-or]", ""));
        placeholders.put("duration", days + " " + (days == 1 ? "день" : "дней"));
        plugin.getMessageManager().sendMessage(player, "cosmetics.activated", placeholders);

        // Обновление GUI
        int currentPage = playerPages.getOrDefault(player, 1);
        shopGUI.openCategoryMenu(player, category, currentPage);
    }

    public void setPlayerPage(Player player, int page) {
        playerPages.put(player, page);
    }

    public void setPlayerCategory(Player player, Category category) {
        playerCategories.put(player, category);
    }
}

