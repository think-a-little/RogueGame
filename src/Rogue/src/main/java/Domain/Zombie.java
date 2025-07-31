package Domain;

import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.TextColor;

import java.util.List;
import java.util.Random;

public class Zombie extends Enemy {
    Random random = new Random();
    public Zombie(int x, int y) {
        super(x, y,
                100,
                5,
                3,
                'z',
                TextColor.ANSI.GREEN,
                4
        );
    }


    public void movePattern(List<Room> rooms, List<int[]> corridors, Hero hero) {
        if (random.nextInt(4) != 0) return;

        if (canSeePlayer(hero.getX(), hero.getY(), rooms, corridors)) {
            moveTowardsPlayer(hero.getX(), hero.getY(), rooms, corridors);
        } else {
            randomWander(rooms, corridors);
        }
    }

    public void moveTowardsPlayer(int playerX, int playerY, List<Room> rooms, List<int[]> corridors) {
        int oldX = x;
        int oldY = y;

        int dx = Integer.compare(playerX, x);
        int dy = Integer.compare(playerY, y);

        if (dx != 0 && isWalkable(x + dx, y, rooms, corridors)) {
            x += dx;
        } else if (dy != 0 && isWalkable(x, y + dy, rooms, corridors)) {
            y += dy;
        }

        if (x == oldX && y == oldY) {
            if (dy != 0 && isWalkable(x, y + dy, rooms, corridors)) {
                y += dy;
            } else if (dx != 0 && isWalkable(x + dx, y, rooms, corridors)) {
                x += dx;
            }
        }
    }

    protected void randomWander(List<Room> rooms, List<int[]> corridors) {
        int oldX = x;
        int oldY = y;

        int direction = random.nextInt(4);
        switch (direction) {
            case 0: x++; break;
            case 1: x--; break;
            case 2: y++; break;
            case 3: y--; break;
        }

        if (!isWalkable(x, y, rooms, corridors)) {
            x = oldX;
            y = oldY;
        }
    }

    protected boolean isWalkable(int x, int y, List<Room> rooms, List<int[]> corridors) {

        for (Room room : rooms) {
            if (x > room.x && x < room.x + room.width - 1 &&
                    y > room.y && y < room.y + room.height - 1) {
                return true;
            }
        }

        for (int[] corridor : corridors) {
            if (x == corridor[0] && y == corridor[1]) {
                return true;
            }
        }

        return false;
    }



    @Override
    public void specialAbility() {
    }

    @Override
    protected void specialAttackEffect(Hero hero) {

    }

    public boolean canSeePlayer(int playerX, int playerY, List<Room> rooms, List<int[]> corridors) {
        if (isInSameRoom(playerX, playerY, rooms)) {
            return true;
        }

        return hasClearPathTo(playerX, playerY, rooms, corridors);
    }

    public boolean isInSameRoom(int playerX, int playerY, List<Room> rooms) {
        Room enemyRoom = getCurrentRoom(x, y, rooms);
        Room playerRoom = getCurrentRoom(playerX, playerY, rooms);
        return enemyRoom != null && enemyRoom.equals(playerRoom);
    }

    public Room getCurrentRoom(int x, int y, List<Room> rooms) {
        for (Room room : rooms) {
            if (x > room.x && x < room.x + room.width - 1 &&
                    y > room.y && y < room.y + room.height - 1) {
                return room;
            }
        }
        return null;
    }

    public boolean hasClearPathTo(int playerX, int playerY, List<Room> rooms, List<int[]> corridors) {
        Room enemyRoom = getCurrentRoom(x, y, rooms);
        Room playerRoom = getCurrentRoom(playerX, playerY, rooms);

        if (enemyRoom == null || playerRoom == null) {
            return false;
        }

        int startX = Math.min(enemyRoom.centerX, playerRoom.centerX);
        int endX = Math.max(enemyRoom.centerX, playerRoom.centerX);
        int startY = Math.min(enemyRoom.centerY, playerRoom.centerY);
        int endY = Math.max(enemyRoom.centerY, playerRoom.centerY);

        for (int x = startX; x <= endX; x++) {
            if (!isWalkable(x, enemyRoom.centerY, rooms, corridors)) {
                return false;
            }
        }

        for (int y = startY; y <= endY; y++) {
            if (!isWalkable(playerRoom.centerX, y, rooms, corridors)) {
                return false;
            }
        }

        return true;
    }
    @Override
    protected TextCharacter getDisplayCharacter() {
        return TextCharacter.fromCharacter(displayChar, TextColor.ANSI.GREEN, TextColor.ANSI.BLACK)[0];
    }
}