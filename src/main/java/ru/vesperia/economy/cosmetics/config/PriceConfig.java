package ru.vesperia.economy.cosmetics.config;

import java.math.RoundingMode;
import java.math.BigDecimal;

public class PriceConfig {
    private final int oneDay;
    private final int sevenDays;

    public PriceConfig(int oneDay, int sevenDays) {
        this.oneDay = oneDay;
        this.sevenDays = sevenDays;
    }

    public int getOneDay() {
        return oneDay;
    }

    public int getSevenDays() {
        return sevenDays;
    }

    public int getDailyPrice() {
        return oneDay;
    }

    public int getWeeklyPrice(int discountPercent, RoundingMode roundingMode) {
        if (sevenDays > 0) {
            return sevenDays; // Если цена за 7 дней уже указана в конфиге
        }
        
        // Расчет скидки: (цена_за_день * 7) * (1 - скидка / 100)
        BigDecimal dailyPrice = BigDecimal.valueOf(oneDay);
        BigDecimal days = BigDecimal.valueOf(7);
        BigDecimal discount = BigDecimal.valueOf(100 - discountPercent).divide(BigDecimal.valueOf(100));
        
        BigDecimal weeklyPrice = dailyPrice.multiply(days).multiply(discount);
        
        // Округление
        if (roundingMode == RoundingMode.FLOOR) {
            return weeklyPrice.setScale(0, RoundingMode.FLOOR).intValue();
        } else if (roundingMode == RoundingMode.CEILING) {
            return weeklyPrice.setScale(0, RoundingMode.CEILING).intValue();
        } else {
            return weeklyPrice.setScale(0, RoundingMode.HALF_UP).intValue();
        }
    }
}

