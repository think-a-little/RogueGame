package Domain;

import java.util.List;
import java.util.Random;

public class EnemyLogic {
    private List<Enemy> enemies;
    private List<Room>rooms;
    private List<int[]> corridors;
    private int moveCounter = 0;

    public EnemyLogic(List<Enemy> enemies, List<Room> rooms, List<int[]> corridors) {
        this.enemies = enemies;
        this.rooms = rooms;
        this.corridors = corridors;
    }


    public void actionEnemy(List<Enemy> enemies, List<Room> rooms, List<int[]> corridors, Hero hero) {
        for (Enemy enemy : enemies) {

            Random random = new Random();
            if (random.nextInt(3) == 0) {
                enemy.movePattern(rooms, corridors, hero);
            }
        }
    }
}
