package ru.vesperia.economy.cosmetics.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class ShopInventoryHolder implements InventoryHolder {
    
    private final ShopGUI shopGUI;
    private final String menuType; // "main" or "category"
    
    public ShopInventoryHolder(ShopGUI shopGUI, String menuType) {
        this.shopGUI = shopGUI;
        this.menuType = menuType;
    }
    
    @Override
    public Inventory getInventory() {
        return null; // GUI создается динамически
    }
    
    public ShopGUI getShopGUI() {
        return shopGUI;
    }
    
    public String getMenuType() {
        return menuType;
    }
}

