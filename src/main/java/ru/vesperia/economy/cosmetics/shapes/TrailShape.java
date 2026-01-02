package ru.vesperia.economy.cosmetics.shapes;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import java.util.ArrayList;
import java.util.List;

public class TrailShape implements ShapeRenderer {
    
    private static final java.util.Map<java.util.UUID, java.util.List<Location>> trailHistory = new java.util.HashMap<>();
    private static final int MAX_TRAIL_POINTS = 10;
    
    @Override
    public List<Location> render(Player player, int frame) {
        List<Location> locations = new ArrayList<>();
        Location playerLoc = player.getLocation();
        
        // След за игроком
        java.util.UUID uuid = player.getUniqueId();
        List<Location> history = trailHistory.computeIfAbsent(uuid, k -> new ArrayList<>());
        
        // Добавляем текущую позицию
        history.add(playerLoc.clone());
        
        // Ограничиваем размер истории
        if (history.size() > MAX_TRAIL_POINTS) {
            history.remove(0);
        }
        
        // Возвращаем последние точки следа
        int startIndex = Math.max(0, history.size() - 5);
        for (int i = startIndex; i < history.size(); i++) {
            Location loc = history.get(i);
            // Добавляем небольшую высоту для видимости
            loc = loc.clone().add(0, 0.1, 0);
            locations.add(loc);
        }
        
        return locations;
    }
}

