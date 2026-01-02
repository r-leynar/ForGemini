package ru.vesperia.economy.api;

import java.util.UUID;

public interface VesperiaEconomyAPI {
    long getBalance(UUID player);
    void addBalance(UUID player, int amount);
    boolean removeBalance(UUID player, int amount);
    void setBalance(UUID player, int amount);
    boolean hasCosmetic(UUID player, String category, String cosmeticId);
    void activateCosmetic(UUID player, String category, String cosmeticId);
    void deactivateCosmetic(UUID player, String category);
}

