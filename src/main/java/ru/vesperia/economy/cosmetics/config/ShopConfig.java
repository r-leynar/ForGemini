package ru.vesperia.economy.cosmetics.config;

import org.bukkit.Material;
import java.math.RoundingMode;

public class ShopConfig {
    private final String title;
    private final Material fillerStyle1;
    private final Material fillerStyle2;
    private final int weeklyDiscount;
    private final RoundingMode roundingMode;

    public ShopConfig(String title, Material fillerStyle1, Material fillerStyle2, 
                     int weeklyDiscount, RoundingMode roundingMode) {
        this.title = title;
        this.fillerStyle1 = fillerStyle1;
        this.fillerStyle2 = fillerStyle2;
        this.weeklyDiscount = weeklyDiscount;
        this.roundingMode = roundingMode;
    }

    public String getTitle() {
        return title;
    }

    public Material getFillerStyle1() {
        return fillerStyle1;
    }

    public Material getFillerStyle2() {
        return fillerStyle2;
    }

    public int getWeeklyDiscount() {
        return weeklyDiscount;
    }

    public RoundingMode getRoundingMode() {
        return roundingMode;
    }
}

