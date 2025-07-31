package Data;

public class PlayerStatistics {
    private int levelsCompleted;
    private int enemiesDefeated;
    private int itemsCollected;
    private int treasuresCollected;

    public PlayerStatistics() {
        this.levelsCompleted = 0;
        this.enemiesDefeated = 0;
        this.itemsCollected = 0;
        this.treasuresCollected = 0;
    }

    public PlayerStatistics(PlayerStatistics other) {
        this.levelsCompleted = other.levelsCompleted;
        this.enemiesDefeated = other.enemiesDefeated;
        this.itemsCollected = other.itemsCollected;
        this.treasuresCollected = other.treasuresCollected;
    }

    public int getLevelsCompleted() {
        return levelsCompleted;
    }

    public void setLevelsCompleted(int levelsCompleted) {
        this.levelsCompleted = levelsCompleted;
    }

    public void incrementLevelsCompleted() {
        this.levelsCompleted++;
    }

    public int getEnemiesDefeated() {
        return enemiesDefeated;
    }

    public void setEnemiesDefeated(int enemiesDefeated) {
        this.enemiesDefeated = enemiesDefeated;
    }

    public void incrementEnemiesDefeated() {
        this.enemiesDefeated++;
    }

    public int getItemsCollected() {
        return itemsCollected;
    }

    public void setItemsCollected(int itemsCollected) {
        this.itemsCollected = itemsCollected;
    }

    public void incrementItemsCollected() {
        this.itemsCollected++;
    }

    public int getTreasuresCollected() {
        return treasuresCollected;
    }

    public void setTreasuresCollected(int treasuresCollected) {
        this.treasuresCollected = treasuresCollected;
    }

    public void incrementTreasuresCollected() {
        this.treasuresCollected++;
    }

    // Метод для сброса статистики
    public void reset() {
        this.levelsCompleted = 0;
        this.enemiesDefeated = 0;
        this.itemsCollected = 0;
        this.treasuresCollected = 0;
    }

    @Override
    public String toString() {
        return String.format(
                "Уровней пройдено: %d\nПротивников побеждено: %d\nПредметов собрано: %d\nСокровищ найдено: %d",
                levelsCompleted, enemiesDefeated, itemsCollected, treasuresCollected
        );
    }
}