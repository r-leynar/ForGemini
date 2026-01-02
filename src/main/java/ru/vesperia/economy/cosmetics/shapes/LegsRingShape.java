package ru.vesperia.economy.cosmetics.shapes;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import java.util.List;

public class LegsRingShape implements ShapeRenderer {
    
    @Override
    public List<Location> render(Player player, int frame) {
        List<Location> locations = new ArrayList<>();
        Location playerLoc = player.getLocation();
        
        // Кольцо на уровне ног
        double radius = 0.8;
        int points = 12;
        double angleStep = (2 * Math.PI) / points;
        double rotation = frame * 0.1;
        
        for (int i = 0; i < points; i++) {
            double angle = i * angleStep + rotation;
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            
            Location loc = playerLoc.clone();
            loc.add(x, 0.1, z);
            locations.add(loc);
        }
        
        return locations;
    }
}

