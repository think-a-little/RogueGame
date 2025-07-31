package Domain;

import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.TextColor;
import java.util.List;
import java.util.Random;

public class Vampire extends Enemy {
    private Random random = new Random();
    private boolean firstAttackMiss = true;

    public Vampire(int x, int y) {
        super(x, y, 120, 20, 8, 'v', TextColor.ANSI.RED, 7);
    }

    @Override
    public void movePattern(List<Room> rooms, List<int[]> corridors, Hero hero) {
        if (random.nextInt(3) != 0) return; // 33% chance to move (высокая ловкость)

        if (canSeePlayer(hero.getX(), hero.getY(), rooms, corridors)) {
            moveTowardsPlayer(hero.getX(), hero.getY(), rooms, corridors);
        } else {
            randomWander(rooms, corridors);
        }
    }

    @Override
    public void attack(Hero hero) {
        if (firstAttackMiss) {
            firstAttackMiss = false;
            return;
        }

        hero.setMaxHp(hero.getMaxHp() - 5);
        hero.takeDamage(damage);
    }

    @Override
    public void specialAbility() {
        HP = Math.min(HP + 5, 120);
    }

    @Override
    protected void specialAttackEffect(Hero hero) {

    }

    @Override
    protected TextCharacter getDisplayCharacter() {
        return TextCharacter.fromCharacter(displayChar, TextColor.ANSI.RED, TextColor.ANSI.BLACK)[0];
    }
}