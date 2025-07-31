package Data;

import Domain.Enemy;
import Domain.Hero;
import Domain.Item;
import Domain.Room;

import java.util.ArrayList;
import java.util.List;

public class GameState {
    private int currentLevel;
    private Hero hero;
    private List<Room> rooms;
    private List<int[]> corridors;
    private List<Enemy> enemies;
    private List<Item> worldItems;
    private PlayerStatistics statistics;
    private int exitX;
    private int exitY;

    public GameState(int currentLevel, Hero hero, ArrayList<Room> rooms,
                     ArrayList<int[]> corridors, ArrayList<Enemy> enemies,
                     ArrayList<Item> worldItems) {
        this(currentLevel, hero, rooms, corridors, enemies, worldItems, new PlayerStatistics());
    }

    public GameState(int currentLevel, Hero hero, ArrayList<Room> rooms,
                     ArrayList<int[]> corridors, ArrayList<Enemy> enemies,
                     ArrayList<Item> worldItems, PlayerStatistics statistics) {
        this.currentLevel = currentLevel;
        this.hero = new Hero(hero);
        this.rooms = new ArrayList<>(rooms);
        this.corridors = new ArrayList<>(corridors);
        this.enemies = new ArrayList<>(enemies);
        this.worldItems = new ArrayList<>(worldItems);
        this.statistics = new PlayerStatistics(statistics);
    }

    public static List<int[]> convertCorridorData(List<int[]> corridorData) {
        return new ArrayList<>(corridorData);
    }
    // Геттеры
    public int getExitX() { return exitX; }
    public void setExitX(int exitX) { this.exitX = exitX; }

    public int getExitY() { return exitY; }
    public void setExitY(int exitY) { this.exitY = exitY; }
    public int getCurrentLevel() {
        return currentLevel;
    }

    public Hero getHero() {
        return new Hero(hero);
    }

    public List<Room> getRooms() {
        return new ArrayList<>(rooms);
    }

    public List<int[]> getCorridors() {
        return new ArrayList<>(corridors);
    }

    public List<Enemy> getEnemies() {
        return new ArrayList<>(enemies);
    }

    public List<Item> getWorldItems() {
        return new ArrayList<>(worldItems);
    }

    public PlayerStatistics getStatistics() {
        return new PlayerStatistics(statistics);
    }

    public void enemyDefeated() {
        statistics.setEnemiesDefeated(statistics.getEnemiesDefeated() + 1);
    }

    public void itemCollected() {
        statistics.setItemsCollected(statistics.getItemsCollected() + 1);
    }

    public static Hero convertHeroData(HeroData data) {
        if (data == null) return null;

        Hero hero = new Hero(data.getX(), data.getY(),
                data.getHp(), data.getMaxHp(),
                data.getDamage(), data.getAgility());

        if (data.getInventory() != null) {
            for (ItemData itemData : data.getInventory()) {
                Item item = LootTable.createItemFromData(itemData);
                hero.getInventory().addItem(item);
            }
        }

        return hero;
    }
}