package Domain;

import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.TextColor;
import java.util.List;
import java.util.Random;

public class SnakeMage extends Enemy {
    private Random random = new Random();
    private boolean movingDiagonally = true;
    private int animationFrame = 0;

    public SnakeMage(int x, int y) {
        super(x, y, 80, 15, 12, 's', TextColor.ANSI.WHITE, 8);
    }

    @Override
    public void movePattern(List<Room> rooms, List<int[]> corridors, Hero hero) {
        movingDiagonally = !movingDiagonally;

        if (canSeePlayer(hero.getX(), hero.getY(), rooms, corridors)) {
            if (movingDiagonally) {
                moveDiagonallyTowardsPlayer(hero.getX(), hero.getY(), rooms, corridors);
            } else {
                moveTowardsPlayer(hero.getX(), hero.getY(), rooms, corridors);
            }
        } else {
            if (movingDiagonally) {
                randomDiagonalWander(rooms, corridors);
            } else {
                randomWander(rooms, corridors);
            }
        }
    }

    @Override
    public void specialAbility() {

    }

    @Override
    protected void specialAttackEffect(Hero hero) {
        hero.setMaxHp(hero.getMaxHp() - 2);
    }

    private void moveDiagonallyTowardsPlayer(int px, int py, List<Room> rooms, List<int[]> corridors) {
        int dx = Integer.compare(px, x);
        int dy = Integer.compare(py, y);

        if (isWalkable(x + dx, y + dy, rooms, corridors)) {
            x += dx;
            y += dy;
        }
    }

    private void randomDiagonalWander(List<Room> rooms, List<int[]> corridors) {
        int[][] directions = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
        int[] dir = directions[random.nextInt(4)];

        if (isWalkable(x + dir[0], y + dir[1], rooms, corridors)) {
            x += dir[0];
            y += dir[1];
        }
    }

    @Override
    public void attack(Hero hero) {
        super.attack(hero);
        if (random.nextInt(100) < 30) {
            hero.setAsleep(1);
        }
    }


    @Override
    protected TextCharacter getDisplayCharacter() {
        animationFrame++;
        char[] animChars = {'s', 'S', 'ṡ', 'Ṡ'};
        char display = animChars[animationFrame % animChars.length];

        return TextCharacter.fromCharacter(display, TextColor.ANSI.WHITE, TextColor.ANSI.WHITE)[0];
    }
}