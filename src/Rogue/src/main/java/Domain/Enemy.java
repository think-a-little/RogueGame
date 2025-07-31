package Domain;

import Data.LootTable;
import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.TextColor;

import java.util.List;
import java.util.Random;

public abstract class Enemy {
    protected int x;
    protected int y;
    protected int HP;
    protected int maxHp;
    protected int damage;
    protected int agility;
    protected char displayChar;
    protected TextColor color;
    protected int aggressionRange;
    protected boolean inCombat = false;
    protected boolean isVisible = true;
    private Item dropItem;
    private boolean hasDrop;
    Random random = new Random();


    public Enemy(int x, int y, int HP, int damage, int agility,
                 char displayChar, TextColor color, int aggressionRange) {
        this.x = x;
        this.y = y;
        this.HP = HP;
        this.maxHp = HP;
        this.damage = damage;
        this.agility = agility;
        this.displayChar = displayChar;
        this.color = color;
        this.aggressionRange = aggressionRange;
        this.hasDrop = random.nextDouble() < 0.7;
        if (hasDrop) {
            this.dropItem = LootTable.generateRandomItem(1);
        }
    }


    public Enemy(int x, int y, int hp, int maxHp, int damage) {
        this.x = x;
        this.y = y;
        this.HP = hp;
        this.maxHp = maxHp;
        this.damage = damage;
    }

    public abstract void movePattern(List<Room> rooms, List<int[]> corridors, Hero hero);
    public abstract void specialAbility();
    protected abstract void specialAttackEffect(Hero hero);


    protected void moveTowardsPlayer(int playerX, int playerY, List<Room> rooms, List<int[]> corridors) {
        int oldX = x;
        int oldY = y;

        int dx = Integer.compare(playerX, x);
        int dy = Integer.compare(playerY, y);

        if (dx != 0 && isWalkable(x + dx, y, rooms, corridors)) {
            x += dx;
        }
        else if (dy != 0 && isWalkable(x, y + dy, rooms, corridors)) {
            y += dy;
        }

        if (x == oldX && y == oldY) {
            tryAlternativeDirections(playerX, playerY, rooms, corridors);
        }
    }

    protected void tryAlternativeDirections(int playerX, int playerY, List<Room> rooms, List<int[]> corridors) {
        int[][] directions = {{0,1}, {1,0}, {0,-1}, {-1,0}};
        shuffleDirections(directions);

        for (int[] dir : directions) {
            if (isWalkable(x + dir[0], y + dir[1], rooms, corridors)) {
                x += dir[0];
                y += dir[1];
                break;
            }
        }
    }

    protected void randomWander(List<Room> rooms, List<int[]> corridors) {
        int oldX = x;
        int oldY = y;

        int[][] directions = {{0,1}, {1,0}, {0,-1}, {-1,0}};
        shuffleDirections(directions);

        for (int[] dir : directions) {
            if (isWalkable(x + dir[0], y + dir[1], rooms, corridors)) {
                x += dir[0];
                y += dir[1];
                break;
            }
        }
    }

    private void shuffleDirections(int[][] directions) {
        for (int i = directions.length - 1; i > 0; i--) {
            int index = random.nextInt(i + 1);
            int[] temp = directions[index];
            directions[index] = directions[i];
            directions[i] = temp;
        }
    }

    public boolean canSeePlayer(int playerX, int playerY, List<Room> rooms, List<int[]> corridors) {
        int dx = Math.abs(x - playerX);
        int dy = Math.abs(y - playerY);
        if (dx > aggressionRange || dy > aggressionRange) {
            return false;
        }

        if (isInSameRoom(playerX, playerY, rooms)) {
            return true;
        }

        return hasClearPathTo(playerX, playerY, rooms, corridors);
    }

    protected boolean isInSameRoom(int playerX, int playerY, List<Room> rooms) {
        Room enemyRoom = getCurrentRoom(x, y, rooms);
        Room playerRoom = getCurrentRoom(playerX, playerY, rooms);
        return enemyRoom != null && playerRoom != null && enemyRoom.equals(playerRoom);
    }

    protected Room getCurrentRoom(int x, int y, List<Room> rooms) {
        for (Room room : rooms) {
            if (x > room.x && x < room.x + room.width - 1 &&
                    y > room.y && y < room.y + room.height - 1) {
                return room;
            }
        }
        return null;
    }

    protected boolean hasClearPathTo(int playerX, int playerY, List<Room> rooms, List<int[]> corridors) {
        Room enemyRoom = getCurrentRoom(x, y, rooms);
        Room playerRoom = getCurrentRoom(playerX, playerY, rooms);

        if (enemyRoom == null || playerRoom == null) {
            return false;
        }

        boolean horizontalFirst = checkHorizontalThenVertical(enemyRoom, playerRoom, rooms, corridors);
        boolean verticalFirst = checkVerticalThenHorizontal(enemyRoom, playerRoom, rooms, corridors);

        return horizontalFirst || verticalFirst;
    }

    private boolean checkHorizontalThenVertical(Room start, Room end, List<Room> rooms, List<int[]> corridors) {
        int stepX = Integer.compare(end.centerX, start.centerX);
        for (int x = start.centerX; x != end.centerX; x += stepX) {
            if (!isWalkable(x, start.centerY, rooms, corridors)) {
                return false;
            }
        }

        int stepY = Integer.compare(end.centerY, start.centerY);
        for (int y = start.centerY; y != end.centerY; y += stepY) {
            if (!isWalkable(end.centerX, y, rooms, corridors)) {
                return false;
            }
        }

        return true;
    }

    private boolean checkVerticalThenHorizontal(Room start, Room end, List<Room> rooms, List<int[]> corridors) {
        int stepY = Integer.compare(end.centerY, start.centerY);
        for (int y = start.centerY; y != end.centerY; y += stepY) {
            if (!isWalkable(start.centerX, y, rooms, corridors)) {
                return false;
            }
        }

        int stepX = Integer.compare(end.centerX, start.centerX);
        for (int x = start.centerX; x != end.centerX; x += stepX) {
            if (!isWalkable(x, end.centerY, rooms, corridors)) {
                return false;
            }
        }

        return true;
    }

    boolean isWalkable(int x, int y, List<Room> rooms, List<int[]> corridors) {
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

    public void attack(Hero hero) {
        hero.takeDamage(this.damage);
        specialAttackEffect(hero);
    }

    public boolean isInAttackRange(int playerX, int playerY) {
        return Math.abs(x - playerX) <= 1 && Math.abs(y - playerY) <= 1;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public char getDisplayChar() { return displayChar; }
    public TextColor getColor() { return color; }
    public boolean isVisible() { return isVisible; }


    public void setX(int x) {
        this.x = x;
    }

    public void setY(int y) {
        this.y = y;
    }


    public void takeDamage(int damage) {
        this.HP -= damage;
        if (this.HP < 0) {
            this.HP = 0;
        }
    }

    public boolean isAlive() {
        return HP > 0;
    }

    public Item getDropItem() {
        return dropItem;
    }

    public boolean hasDrop() {
        return random.nextDouble() < 0.7;
    }

    protected abstract TextCharacter getDisplayCharacter();
}