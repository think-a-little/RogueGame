package Domain;

import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.TextColor;
import java.util.List;
import java.util.Random;

public class Ogre extends Enemy {
    private Random random = new Random();
    private boolean resting = false;
    private boolean willCounter = false;

    public Ogre(int x, int y) {
        super(x, y, 200, 30, 2, 'O', TextColor.ANSI.YELLOW, 6);
    }

    @Override
    public void movePattern(List<Room> rooms, List<int[]> corridors, Hero hero) {
        if (resting) {
            resting = false;
            willCounter = true;
            return;
        }

        for (int i = 0; i < 2; i++) {
            if (canSeePlayer(hero.getX(), hero.getY(), rooms, corridors)) {
                moveTowardsPlayer(hero.getX(), hero.getY(), rooms, corridors);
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

    }

    @Override
    public void attack(Hero hero) {
        hero.takeDamage(damage);
        resting = true;
    }

    @Override
    public void takeDamage(int damage) {
        if (willCounter) {
            willCounter = false;
        }
        super.takeDamage(damage);
    }


    @Override
    protected TextCharacter getDisplayCharacter() {
        return TextCharacter.fromCharacter(displayChar,
                resting ? TextColor.ANSI.YELLOW : TextColor.ANSI.YELLOW,
                TextColor.ANSI.BLACK)[0];
    }
}