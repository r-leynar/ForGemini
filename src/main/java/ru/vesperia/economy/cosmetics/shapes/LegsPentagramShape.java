package ru.vesperia.economy.cosmetics.shapes;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import java.util.List;

public class LegsPentagramShape implements ShapeRenderer {
    
    @Override
    public List<Location> render(Player player, int frame) {
        List<Location> locations = new ArrayList<>();
        Location playerLoc = player.getLocation();
        
        double radius = 1.0;
        int points = 5;
        double rotation = frame * 0.05;
        
        // Пентаграмма (5 точек)
        for (int i = 0; i < points; i++) {
            double angle = (i * 2 * Math.PI / points) + rotation;
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            
            Location loc = playerLoc.clone();
            loc.add(x, 0.1, z);
            locations.add(loc);
        }
        
        // Соединяющие линии (упрощенно - дополнительные точки)
        for (int i = 0; i < points; i++) {
            double angle1 = (i * 2 * Math.PI / points) + rotation;
            double angle2 = ((i + 2) % points * 2 * Math.PI / points) + rotation;
            
            for (int j = 0; j < 3; j++) {
                double t = j / 3.0;
                double angle = angle1 + (angle2 - angle1) * t;
                double x = Math.cos(angle) * radius * 0.6;
                double z = Math.sin(angle) * radius * 0.6;
                
                Location loc = playerLoc.clone();
                loc.add(x, 0.1, z);
                locations.add(loc);
            }
        }
        
        return locations;
    }
}

