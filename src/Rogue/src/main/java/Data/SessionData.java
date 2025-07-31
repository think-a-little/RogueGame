package Data;

import Presentation.GameStatistics;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SessionData {
    @JsonProperty("level") private int level;
    @JsonProperty("hero") private HeroData hero;
    @JsonProperty("rooms") private List<RoomData> rooms = new ArrayList<>();
    @JsonProperty("corridors") private List<int[]> corridors = new ArrayList<>();
    @JsonProperty("enemies") private List<EnemyData> enemies = new ArrayList<>();
    @JsonProperty("items") private List<ItemData> items = new ArrayList<>();
    @JsonProperty("statistics") private GameStatistics statistics;
    @JsonProperty("exitX") private int exitX;
    @JsonProperty("exitY") private int exitY;
    @JsonProperty("timestamp") private LocalDateTime timestamp = LocalDateTime.now();
    @JsonProperty("player_name")
    private String playerName;

    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public HeroData getHero() { return hero; }
    public void setHero(HeroData hero) { this.hero = hero; }

    public List<RoomData> getRooms() { return rooms; }
    public void setRooms(List<RoomData> rooms) { this.rooms = rooms; }

    public List<int[]> getCorridors() { return corridors; }
    public void setCorridors(List<int[]> corridors) { this.corridors = corridors; }

    public List<EnemyData> getEnemies() { return enemies; }
    public void setEnemies(List<EnemyData> enemies) { this.enemies = enemies; }

    public List<ItemData> getItems() { return items; }
    public void setItems(List<ItemData> items) { this.items = items; }

    public GameStatistics getStatistics() { return statistics; }
    public void setStatistics(GameStatistics statistics) { this.statistics = statistics; }

    public int getExitX() { return exitX; }
    public void setExitX(int exitX) { this.exitX = exitX; }

    public int getExitY() { return exitY; }
    public void setExitY(int exitY) { this.exitY = exitY; }

    public LocalDateTime getTimestamp() { return timestamp; }


}