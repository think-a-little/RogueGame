package Presentation;

import Domain.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CreateEnemy {
    private List<Room> rooms;
    private int currentLevel;

    public CreateEnemy(List<Room> rooms, int currentLevel) {
        this.rooms = rooms;
        this.currentLevel = currentLevel;
    }

    public List<Enemy> listEnemy() {
        List<Enemy> enemies = new ArrayList<>();
        Random random = new Random();

        int enemyCount = Math.min(2 + currentLevel, 10);

        Room firstRoom = rooms.get(0);

        for (int i = 0; i < enemyCount; i++) {
            Room randomRoom;
            do {
                randomRoom = rooms.get(random.nextInt(rooms.size()));
            } while (randomRoom == firstRoom);

            int x = randomRoom.x + 1 + random.nextInt(randomRoom.width - 2);
            int y = randomRoom.y + 1 + random.nextInt(randomRoom.height - 2);

            Enemy enemy = createEnemyBasedOnLevel(x, y, currentLevel);
            enemies.add(enemy);
        }

        return enemies;
    }

    private Enemy createEnemyBasedOnLevel(int x, int y, int level) {
        Random random = new Random();
        if (level < 3) {
            return new Zombie(x, y);
        }
        else if (level < 6) {
            return random.nextBoolean() ? new Zombie(x, y) : new Ghost(x, y);
        }
        else if (level < 10) {
            int type = random.nextInt(3);
            return switch (type) {
                case 0 -> new Ghost(x, y);
                case 1 -> new Vampire(x, y);
                default -> new Zombie(x, y);
            };
        }
        else {
            int type = random.nextInt(4);
            return switch (type) {
                case 0 -> new Ghost(x, y);
                case 1 -> new Vampire(x, y);
                case 2 -> new Ogre(x, y);
                default -> new Zombie(x, y);
            };
        }
    }
}