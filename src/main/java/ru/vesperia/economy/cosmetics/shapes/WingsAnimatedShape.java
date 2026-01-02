package ru.vesperia.economy.cosmetics.shapes;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import java.util.List;

public class WingsAnimatedShape implements ShapeRenderer {
    
    @Override
    public List<Location> render(Player player, int frame) {
        List<Location> locations = new ArrayList<>();
        Location playerLoc = player.getLocation();
        
        double yaw = Math.toRadians(playerLoc.getYaw());
        double cos = Math.cos(yaw);
        double sin = Math.sin(yaw);
        
        // Анимация взмаха крыльев (синусоида)
        double wingOffset = Math.sin(frame * 0.2) * 0.3;
        
        // Левое крыло
        for (int i = 0; i < 6; i++) {
            double x = -0.5 - (i * 0.25) + wingOffset;
            double y = 0.4 + (i * 0.15) + Math.abs(wingOffset) * 0.5;
            double z = -0.3;
            
            Location loc = playerLoc.clone();
            loc.add(x * cos - z * sin, y, x * sin + z * cos);
            locations.add(loc);
        }
        
        // Правое крыло
        for (int i = 0; i < 6; i++) {
            double x = 0.5 + (i * 0.25) - wingOffset;
            double y = 0.4 + (i * 0.15) + Math.abs(wingOffset) * 0.5;
            double z = -0.3;
            
            Location loc = playerLoc.clone();
            loc.add(x * cos - z * sin, y, x * sin + z * cos);
            locations.add(loc);
        }
        
        return locations;
    }
}

