package ru.vesperia.economy.api;

import ru.vesperia.economy.VesperiaEconomy;
import ru.vesperia.economy.cosmetics.config.Category;

import java.util.UUID;

public class VesperiaEconomyAPIImpl implements VesperiaEconomyAPI {

    private final VesperiaEconomy plugin;

    public VesperiaEconomyAPIImpl(VesperiaEconomy plugin) {
        this.plugin = plugin;
    }

    @Override
    public long getBalance(UUID player) {
        return plugin.getCurrencyManager().getBalance(player);
    }

    @Override
    public void addBalance(UUID player, int amount) {
        plugin.getCurrencyManager().addBalance(player, amount);
    }

    @Override
    public boolean removeBalance(UUID player, int amount) {
        return plugin.getCurrencyManager().removeBalance(player, amount);
    }

    @Override
    public void setBalance(UUID player, int amount) {
        plugin.getCurrencyManager().setBalance(player, amount);
    }

    @Override
    public boolean hasCosmetic(UUID player, String category, String cosmeticId) {
        // TODO: реализовать проверку через CosmeticsDAO
        return false;
    }

    @Override
    public void activateCosmetic(UUID player, String category, String cosmeticId) {
        // TODO: реализовать активацию через ActiveEffectsManager
    }

    @Override
    public void deactivateCosmetic(UUID player, String category) {
        // TODO: реализовать деактивацию через ActiveEffectsManager
    }
}

