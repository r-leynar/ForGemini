package ru.vesperia.economy.cosmetics.shapes;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import java.util.List;

public class WingsStaticShape implements ShapeRenderer {
    
    @Override
    public List<Location> render(Player player, int frame) {
        List<Location> locations = new ArrayList<>();
        Location playerLoc = player.getLocation();
        
        // Базовая форма статичных крыльев (упрощенная версия)
        double yaw = Math.toRadians(playerLoc.getYaw());
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        
        // Левое крыло
        for (int i = 0; i < 5; i++) {
            double x = -0.5 - (i * 0.2);
            double y = 0.5 + (i * 0.1);
            double z = -0.3;
            
            Location loc = playerLoc.clone();
            loc.add(x * cos - z * sin, y, x * sin + z * cos);
            locations.add(loc);
        }
        
        // Правое крыло
        for (int i = 0; i < 5; i++) {
            double x = 0.5 + (i * 0.2);
            double y = 0.5 + (i * 0.1);
            double z = -0.3;
            
            Location loc = playerLoc.clone();
            loc.add(x * cos - z * sin, y, x * sin + z * cos);
            locations.add(loc);
        }
        
        return locations;
    }
}

