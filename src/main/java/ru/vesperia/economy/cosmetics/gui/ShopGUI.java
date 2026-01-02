package ru.vesperia.economy.cosmetics.gui;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.cosmetics.config.Category;
import ru.vesperia.economy.cosmetics.config.CosmeticItemConfig;
import ru.vesperia.economy.cosmetics.config.ShopConfig;

import java.lang.reflect.Field;
import java.util.*;
import java.util.UUID;

public class ShopGUI {

    private final VesperiaEconomy plugin;
    private final MiniMessage miniMessage;
    private final ShopConfig shopConfig;
    private final NamespacedKey cosmeticIdKey;
    private final NamespacedKey cosmeticCategoryKey;

    public ShopGUI(VesperiaEconomy plugin) {
        this.plugin = plugin;
        this.miniMessage = MiniMessage.miniMessage();
        this.shopConfig = plugin.getCosmeticsConfig().getShopConfig();
        this.cosmeticIdKey = new NamespacedKey(plugin, "shop_cosmetic_id");
        this.cosmeticCategoryKey = new NamespacedKey(plugin, "shop_cosmetic_category");
    }

    /**
     * Открывает главное меню магазина с выбором категорий
     */
    public void openMainMenu(Player player) {
        Component title = miniMessage.deserialize(shopConfig.getTitle());
        ShopInventoryHolder holder = new ShopInventoryHolder(this, "main");
        Inventory inventory = Bukkit.createInventory(holder, 54, title);

        // Заполнение фона
        fillBorders(inventory);

        // Кнопки категорий (централизованы в центре)
        int[] categorySlots = {19, 21, 23, 25};
        Category[] categories = {Category.WINGS, Category.LEGS, Category.BODY, Category.TRAIL};
        
        for (int i = 0; i < categories.length && i < categorySlots.length; i++) {
            Category category = categories[i];
            ItemStack categoryItem = createCategoryItem(category);
            inventory.setItem(categorySlots[i], categoryItem);
        }

        // Кнопка закрытия
        ItemStack closeButton = createCloseButton();
        inventory.setItem(49, closeButton);

        player.openInventory(inventory);
    }

    /**
     * Открывает меню категории с товарами
     */
    public void openCategoryMenu(Player player, Category category, int page) {
        Map<String, CosmeticItemConfig> categoryCosmetics = 
            plugin.getCosmeticsConfig().getCosmeticsByCategory(category);
        
        if (categoryCosmetics == null || categoryCosmetics.isEmpty()) {
            player.sendMessage("В этой категории нет товаров!");
            return;
        }

        // Фильтрация только включенных товаров
        List<CosmeticItemConfig> enabledCosmetics = new ArrayList<>();
        for (CosmeticItemConfig cosmetic : categoryCosmetics.values()) {
            if (cosmetic.isEnabled()) {
                enabledCosmetics.add(cosmetic);
            }
        }

        // Сортировка по редкости и цене
        enabledCosmetics.sort((a, b) -> {
            int rarityCompare = a.getRarity().compareTo(b.getRarity());
            if (rarityCompare != 0) return rarityCompare;
            return Integer.compare(a.getPrice().getDailyPrice(), b.getPrice().getDailyPrice());
        });

        // Пагинация (по 28 товаров на страницу)
        int itemsPerPage = 28;
        int totalPages = (int) Math.ceil((double) enabledCosmetics.size() / itemsPerPage);
        
        if (page < 1) page = 1;
        if (page > totalPages) page = totalPages;

        int startIndex = (page - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, enabledCosmetics.size());

        Component title = miniMessage.deserialize(
            shopConfig.getTitle() + " - " + getCategoryDisplayName(category) + 
            " (Страница " + page + "/" + totalPages + ")"
        );
        ShopInventoryHolder holder = new ShopInventoryHolder(this, "category");
        Inventory inventory = Bukkit.createInventory(holder, 54, title);

        // Заполнение фона
        fillBorders(inventory);

        // Размещение товаров (слоты 10-16, 19-25, 28-34, 37-43)
        int[] itemSlots = {
            10, 11, 12, 13, 14, 15, 16,
            19, 20, 21, 22, 23, 24, 25,
            28, 29, 30, 31, 32, 33, 34,
            37, 38, 39, 40, 41, 42, 43
        };

        int slotIndex = 0;
        for (int i = startIndex; i < endIndex && slotIndex < itemSlots.length; i++) {
            CosmeticItemConfig cosmetic = enabledCosmetics.get(i);
            ItemStack cosmeticItem = createCosmeticItem(player, cosmetic, category);
            inventory.setItem(itemSlots[slotIndex], cosmeticItem);
            slotIndex++;
        }

        // Кнопка "Назад"
        ItemStack backButton = createBackButton();
        inventory.setItem(45, backButton);

        // Кнопки пагинации
        if (page > 1) {
            ItemStack prevButton = createPageButton(page - 1, false);
            inventory.setItem(48, prevButton);
        }

        if (page < totalPages) {
            ItemStack nextButton = createPageButton(page + 1, true);
            inventory.setItem(50, nextButton);
        }

        // Кнопка закрытия
        ItemStack closeButton = createCloseButton();
        inventory.setItem(49, closeButton);

        player.openInventory(inventory);
    }

    /**
     * Создаёт предмет категории для главного меню
     */
    private ItemStack createCategoryItem(Category category) {
        Material material = getCategoryMaterial(category);
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        
        if (meta != null) {
            Component displayName = miniMessage.deserialize(
                "<gradient:#9F00FF:#8000FF>" + getCategoryDisplayName(category) + "</gradient>"
            );
            meta.displayName(displayName);
            
            List<Component> lore = new ArrayList<>();
            lore.add(miniMessage.deserialize("<gray>Нажмите, чтобы открыть"));
            lore.add(miniMessage.deserialize("<gray>категорию " + getCategoryDisplayName(category)));
            meta.lore(lore);
            
            item.setItemMeta(meta);
        }
        
        return item;
    }

    /**
     * Создаёт предмет косметики для меню категории
     */
    private ItemStack createCosmeticItem(Player player, CosmeticItemConfig cosmetic, Category category) {
        ItemStack item;
        
        // Использование Custom Head если есть текстура
        if (cosmetic.getIcon().getType() == Material.PLAYER_HEAD) {
            String texture = cosmetic.getIcon().getTexture();
            if (texture != null && !texture.isEmpty()) {
                // Используем Base64 текстуру
                item = createCustomHeadFromBase64(texture);
            } else {
                // Если текстуры нет, используем разные материалы по редкости/категории
                item = createFallbackIcon(cosmetic, category);
            }
        } else {
            item = new ItemStack(cosmetic.getIcon().getType());
        }
        
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        // Имя с градиентом по редкости
        Component displayName = miniMessage.deserialize(cosmetic.getName());
        meta.displayName(displayName);

        // Лор
        List<Component> lore = new ArrayList<>();
        
        // Описание
        for (String descLine : cosmetic.getDescription()) {
            if (!descLine.isEmpty()) {
                lore.add(miniMessage.deserialize(descLine));
            }
        }
        
        lore.add(miniMessage.deserialize(""));
        lore.add(miniMessage.deserialize("<gray>Редкость: " + getRarityColor(cosmetic.getRarity()) + cosmetic.getRarity().name()));
        lore.add(miniMessage.deserialize(""));
        
        // Цены
        int dailyPrice = cosmetic.getPrice().getDailyPrice();
        int weeklyPrice = cosmetic.getPrice().getWeeklyPrice(shopConfig.getWeeklyDiscount(), shopConfig.getRoundingMode());
        
        lore.add(miniMessage.deserialize("<yellow>Цена за 1 день: <gradient:#FFD700:#FFA500>" + dailyPrice + " ✯</gradient>"));
        lore.add(miniMessage.deserialize("<yellow>Цена за 7 дней: <gradient:#FFD700:#FFA500>" + weeklyPrice + " ✯</gradient>"));
        lore.add(miniMessage.deserialize("<gray>(Скидка " + shopConfig.getWeeklyDiscount() + "%)"));
        lore.add(miniMessage.deserialize(""));
        
        // Статус (проверяем только БД для отображения)
        boolean hasPurchased = plugin.getPermissionChecker().hasPurchased(player, category, cosmetic.getId());
        boolean hasAccess = plugin.getPermissionChecker().hasAccess(player, category, cosmetic.getId());
        String activeCosmeticId = plugin.getActiveEffectsManager().getActiveCosmeticId(player.getUniqueId(), category);
        boolean isActive = activeCosmeticId != null && activeCosmeticId.equals(cosmetic.getId());
        
        if (hasPurchased) {
            // Куплено в БД
            if (isActive) {
                lore.add(miniMessage.deserialize("<green>✓ Надето"));
                lore.add(miniMessage.deserialize(""));
                lore.add(miniMessage.deserialize("<yellow>ЛКМ - Снять косметику"));
            } else {
                lore.add(miniMessage.deserialize("<green>✓ Куплено"));
                lore.add(miniMessage.deserialize(""));
                lore.add(miniMessage.deserialize("<yellow>ЛКМ - Надеть на 1 день"));
                lore.add(miniMessage.deserialize("<yellow>ПКМ - Надеть на 7 дней"));
                lore.add(miniMessage.deserialize("<gray>Кликните, чтобы применить!"));
            }
        } else if (hasAccess) {
            // Доступ через права (но не куплено)
            if (isActive) {
                lore.add(miniMessage.deserialize("<blue>✓ Доступно (Права)"));
                lore.add(miniMessage.deserialize("<green>✓ Надето"));
                lore.add(miniMessage.deserialize(""));
                lore.add(miniMessage.deserialize("<yellow>ЛКМ - Снять косметику"));
            } else {
                lore.add(miniMessage.deserialize("<blue>✓ Доступно (Права)"));
                lore.add(miniMessage.deserialize(""));
                lore.add(miniMessage.deserialize("<yellow>ЛКМ - Надеть на 1 день"));
                lore.add(miniMessage.deserialize("<yellow>ПКМ - Надеть на 7 дней"));
                lore.add(miniMessage.deserialize("<gray>Кликните, чтобы применить!"));
            }
        } else {
            // Не куплено
            lore.add(miniMessage.deserialize("<red>✗ Не куплено"));
            lore.add(miniMessage.deserialize(""));
            lore.add(miniMessage.deserialize("<yellow>ЛКМ - Купить на 1 день"));
            lore.add(miniMessage.deserialize("<yellow>ПКМ - Купить на 7 дней"));
            lore.add(miniMessage.deserialize("<gray>После покупки кликните еще раз,"));
            lore.add(miniMessage.deserialize("<gray>чтобы применить косметику!"));
        }

        meta.lore(lore);

        // Эффект зачарования если куплено в БД или есть доступ
        if (hasPurchased || hasAccess) {
            meta.addEnchant(org.bukkit.enchantments.Enchantment.UNBREAKING, 1, true);
        }

        // Добавляем NBT теги для идентификации косметики
        PersistentDataContainer container = meta.getPersistentDataContainer();
        container.set(cosmeticIdKey, PersistentDataType.STRING, cosmetic.getId());
        container.set(cosmeticCategoryKey, PersistentDataType.STRING, category.name());

        item.setItemMeta(meta);
        return item;
    }

    /**
     * Создаёт Custom Head из Base64 текстуры
     */
    private ItemStack createCustomHeadFromBase64(String base64Texture) {
        if (base64Texture == null || base64Texture.isEmpty()) {
            return new ItemStack(Material.PLAYER_HEAD);
        }
        
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        
        if (meta == null) return head;
        
        try {
            // Используем Reflection для работы с GameProfile (встроен в Paper)
            Class<?> gameProfileClass = Class.forName("com.mojang.authlib.GameProfile");
            Class<?> propertyClass = Class.forName("com.mojang.authlib.properties.Property");
            Class<?> propertyMapClass = Class.forName("com.mojang.authlib.properties.PropertyMap");
            
            // Создаем GameProfile
            UUID uuid = UUID.randomUUID();
            Object profile = gameProfileClass.getConstructor(UUID.class, String.class)
                .newInstance(uuid, null);
            
            // Получаем PropertyMap
            Object properties = gameProfileClass.getMethod("getProperties").invoke(profile);
            
            // Создаем Property с текстурой
            Object property = propertyClass.getConstructor(String.class, String.class)
                .newInstance("textures", base64Texture);
            
            // Добавляем Property в PropertyMap
            properties.getClass().getMethod("put", Object.class, Object.class)
                .invoke(properties, "textures", property);
            
            // Устанавливаем GameProfile в SkullMeta через Reflection
            Field profileField = null;
            Class<?> metaClass = meta.getClass();
            
            // Ищем поле profile в классе или его суперклассах
            while (metaClass != null) {
                try {
                    profileField = metaClass.getDeclaredField("profile");
                    break;
                } catch (NoSuchFieldException e) {
                    metaClass = metaClass.getSuperclass();
                }
            }
            
            if (profileField != null) {
                profileField.setAccessible(true);
                profileField.set(meta, profile);
                head.setItemMeta(meta);
            } else {
                plugin.getLogger().warning("Не найдено поле 'profile' в SkullMeta");
                return new ItemStack(Material.PLAYER_HEAD);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Не удалось создать Custom Head из Base64: " + e.getMessage());
            if (plugin.getConfigManager().isDebug()) {
                e.printStackTrace();
            }
            // Fallback: стандартная голова
            return new ItemStack(Material.PLAYER_HEAD);
        }
        
        return head;
    }

    /**
     * Создаёт fallback иконку если нет Base64 текстуры
     * Использует разные материалы в зависимости от ID косметики для разнообразия
     */
    private ItemStack createFallbackIcon(CosmeticItemConfig cosmetic, Category category) {
        String cosmeticId = cosmetic.getId().toLowerCase();
        Material material = Material.PLAYER_HEAD; // По умолчанию
        
        // Определяем материал по ID косметики для максимального разнообразия
        switch (category) {
            case WINGS:
                material = getWingsIcon(cosmeticId, cosmetic.getRarity());
                break;
            case LEGS:
                material = getLegsIcon(cosmeticId, cosmetic.getRarity());
                break;
            case BODY:
                material = getBodyIcon(cosmeticId, cosmetic.getRarity());
                break;
            case TRAIL:
                material = getTrailIcon(cosmeticId, cosmetic.getRarity());
                break;
        }
        
        return new ItemStack(material);
    }
    
    private Material getWingsIcon(String id, ru.vesperia.economy.cosmetics.config.Rarity rarity) {
        // Разные материалы для разных крыльев
        if (id.contains("angel")) return Material.FEATHER;
        if (id.contains("demon")) return Material.BLAZE_ROD;
        if (id.contains("fairy")) return Material.ALLIUM;
        if (id.contains("butterfly")) return Material.SUNFLOWER;
        if (id.contains("bat")) return Material.COAL;
        if (id.contains("ice")) return Material.ICE;
        if (id.contains("phoenix")) return Material.FIRE_CHARGE;
        if (id.contains("vampire")) return Material.REDSTONE;
        if (id.contains("nature")) return Material.OAK_LEAVES;
        if (id.contains("cyber")) return Material.REDSTONE_LAMP;
        if (id.contains("bone")) return Material.BONE;
        if (id.contains("void")) return Material.ENDER_PEARL;
        if (id.contains("clockwork")) return Material.CLOCK;
        if (id.contains("glitch")) return Material.AMETHYST_SHARD;
        if (id.contains("infected")) return Material.SLIME_BALL;
        if (id.contains("vesperia") || id.contains("god")) return Material.BEACON;
        if (id.contains("seraphim")) return Material.GLOWSTONE;
        if (id.contains("galaxy")) return Material.NETHER_STAR;
        
        // Fallback по редкости
        switch (rarity) {
            case COMMON: return Material.FEATHER;
            case RARE: return Material.ELYTRA;
            case EPIC: return Material.PHANTOM_MEMBRANE;
            case MYTHIC: return Material.NETHER_STAR;
            case DIVINE: return Material.BEACON;
        }
        return Material.PLAYER_HEAD;
    }
    
    private Material getLegsIcon(String id, ru.vesperia.economy.cosmetics.config.Rarity rarity) {
        if (id.contains("dust")) return Material.GUNPOWDER;
        if (id.contains("water")) return Material.WATER_BUCKET;
        if (id.contains("grass")) return Material.GRASS_BLOCK;
        if (id.contains("sparks")) return Material.FIREWORK_STAR;
        if (id.contains("slime")) return Material.SLIME_BALL;
        if (id.contains("lava")) return Material.LAVA_BUCKET;
        if (id.contains("frozen")) return Material.PACKED_ICE;
        if (id.contains("runes")) return Material.ENCHANTED_BOOK;
        if (id.contains("shadow")) return Material.INK_SAC;
        if (id.contains("flowers")) return Material.POPPY;
        if (id.contains("pentagram")) return Material.NETHER_STAR;
        if (id.contains("radar")) return Material.COMPASS;
        if (id.contains("shockwave")) return Material.TNT;
        if (id.contains("toxic")) return Material.POISONOUS_POTATO;
        if (id.contains("disco")) return Material.MUSIC_DISC_STAL;
        if (id.contains("black_hole")) return Material.ENDER_CHEST;
        if (id.contains("golden")) return Material.GOLD_BLOCK;
        if (id.contains("nebula")) return Material.END_CRYSTAL;
        
        switch (rarity) {
            case COMMON: return Material.LEATHER_BOOTS;
            case RARE: return Material.IRON_BOOTS;
            case EPIC: return Material.GOLDEN_BOOTS;
            case MYTHIC: return Material.DIAMOND_BOOTS;
            case DIVINE: return Material.NETHERITE_BOOTS;
        }
        return Material.PLAYER_HEAD;
    }
    
    private Material getBodyIcon(String id, ru.vesperia.economy.cosmetics.config.Rarity rarity) {
        if (id.contains("love")) return Material.PINK_DYE;
        if (id.contains("music")) return Material.NOTE_BLOCK;
        if (id.contains("bubble")) return Material.GLASS;
        if (id.contains("smoke")) return Material.GRAY_DYE;
        if (id.contains("angry")) return Material.RED_DYE;
        if (id.contains("helix")) return Material.END_ROD;
        if (id.contains("shield")) return Material.SHIELD;
        if (id.contains("tornado")) return Material.WHITE_WOOL;
        if (id.contains("orbit")) return Material.END_CRYSTAL;
        if (id.contains("solar")) return Material.SUNFLOWER;
        if (id.contains("necromancer")) return Material.WITHER_SKELETON_SKULL;
        if (id.contains("radioactive")) return Material.YELLOW_DYE;
        if (id.contains("crystal")) return Material.AMETHYST_CLUSTER;
        if (id.contains("fire")) return Material.BLAZE_POWDER;
        if (id.contains("time")) return Material.CLOCK;
        if (id.contains("vesperia") || id.contains("essence")) return Material.PURPLE_DYE;
        if (id.contains("ascension")) return Material.BEACON;
        
        switch (rarity) {
            case COMMON: return Material.LEATHER_CHESTPLATE;
            case RARE: return Material.IRON_CHESTPLATE;
            case EPIC: return Material.GOLDEN_CHESTPLATE;
            case MYTHIC: return Material.DIAMOND_CHESTPLATE;
            case DIVINE: return Material.NETHERITE_CHESTPLATE;
        }
        return Material.PLAYER_HEAD;
    }
    
    private Material getTrailIcon(String id, ru.vesperia.economy.cosmetics.config.Rarity rarity) {
        if (id.contains("clouds")) return Material.WHITE_WOOL;
        if (id.contains("breadcrumbs") || id.contains("bread")) return Material.BREAD;
        if (id.contains("rain")) return Material.WATER_BUCKET;
        if (id.contains("ash")) return Material.GUNPOWDER;
        if (id.contains("ink")) return Material.INK_SAC;
        if (id.contains("fire")) return Material.BLAZE_POWDER;
        if (id.contains("sparkles")) return Material.GLOWSTONE_DUST;
        if (id.contains("blood")) return Material.REDSTONE;
        if (id.contains("emerald")) return Material.EMERALD;
        if (id.contains("snow")) return Material.SNOWBALL;
        if (id.contains("matrix")) return Material.GREEN_DYE;
        if (id.contains("rainbow")) return Material.ORANGE_DYE;
        if (id.contains("void")) return Material.ENDER_PEARL;
        if (id.contains("souls")) return Material.SOUL_SAND;
        if (id.contains("hearts")) return Material.PINK_DYE;
        if (id.contains("starfall")) return Material.NETHER_STAR;
        if (id.contains("nyan")) return Material.MUSIC_DISC_CAT;
        if (id.contains("reality") || id.contains("break")) return Material.AMETHYST_SHARD;
        
        switch (rarity) {
            case COMMON: return Material.SUGAR;
            case RARE: return Material.GLOWSTONE_DUST;
            case EPIC: return Material.BLAZE_POWDER;
            case MYTHIC: return Material.END_CRYSTAL;
            case DIVINE: return Material.TOTEM_OF_UNDYING;
        }
        return Material.PLAYER_HEAD;
    }

    /**
     * Заполняет границы инвентаря фоновыми предметами
     */
    private void fillBorders(Inventory inventory) {
        Material filler1 = shopConfig.getFillerStyle1();
        Material filler2 = shopConfig.getFillerStyle2();
        
        // Верхняя и нижняя границы
        for (int i = 0; i < 9; i++) {
            inventory.setItem(i, new ItemStack(filler1));
            inventory.setItem(i + 45, new ItemStack(filler1));
        }
        
        // Боковые границы
        for (int i = 9; i < 45; i += 9) {
            inventory.setItem(i, new ItemStack(filler2));
            inventory.setItem(i + 8, new ItemStack(filler2));
        }
    }

    /**
     * Создаёт кнопку "Назад"
     */
    private ItemStack createBackButton() {
        ItemStack item = new ItemStack(Material.ARROW);
        ItemMeta meta = item.getItemMeta();
        
        if (meta != null) {
            meta.displayName(miniMessage.deserialize("<yellow>← Назад"));
            List<Component> lore = new ArrayList<>();
            lore.add(miniMessage.deserialize("<gray>Вернуться в главное меню"));
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        
        return item;
    }

    /**
     * Создаёт кнопку пагинации
     */
    private ItemStack createPageButton(int page, boolean next) {
        ItemStack item = new ItemStack(next ? Material.ARROW : Material.ARROW);
        ItemMeta meta = item.getItemMeta();
        
        if (meta != null) {
            String direction = next ? "→" : "←";
            meta.displayName(miniMessage.deserialize("<yellow>" + direction + " Страница " + page));
            item.setItemMeta(meta);
        }
        
        return item;
    }

    /**
     * Создаёт кнопку закрытия
     */
    private ItemStack createCloseButton() {
        ItemStack item = new ItemStack(Material.BARRIER);
        ItemMeta meta = item.getItemMeta();
        
        if (meta != null) {
            meta.displayName(miniMessage.deserialize("<red>Закрыть"));
            item.setItemMeta(meta);
        }
        
        return item;
    }

    /**
     * Получает Material для категории
     */
    private Material getCategoryMaterial(Category category) {
        switch (category) {
            case WINGS: return Material.ELYTRA;
            case LEGS: return Material.IRON_BOOTS;
            case BODY: return Material.CHEST;
            case TRAIL: return Material.FIREWORK_ROCKET;
            default: return Material.BARRIER;
        }
    }

    /**
     * Получает отображаемое имя категории
     */
    private String getCategoryDisplayName(Category category) {
        switch (category) {
            case WINGS: return "Крылья";
            case LEGS: return "Ауры Ног";
            case BODY: return "Ауры Тела";
            case TRAIL: return "След";
            default: return "Неизвестно";
        }
    }

    /**
     * Получает цвет редкости
     */
    private String getRarityColor(ru.vesperia.economy.cosmetics.config.Rarity rarity) {
        switch (rarity) {
            case COMMON: return "<white>";
            case RARE: return "<blue>";
            case EPIC: return "<dark_purple>";
            case MYTHIC: return "<gold>";
            case DIVINE: return "<gradient:#FFD700:#FFA500>";
            default: return "<gray>";
        }
    }
}

