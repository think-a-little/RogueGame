package Domain;

import com.googlecode.lanterna.TextCharacter;
import com.googlecode.lanterna.TextColor;
import java.util.List;
import java.util.Random;

public class Ghost extends Enemy {
    private Random random = new Random();
    private boolean invisible = false;
    private int teleportCooldown = 0;
    private int invisibleCooldown = 0;

    public Ghost(int x, int y) {
        super(x, y, 60, 10, 10, 'g', TextColor.ANSI.WHITE, 4);
    }

    @Override
    public void movePattern(List<Room> rooms, List<int[]> corridors, Hero hero) {
        if (teleportCooldown > 0) {
            teleportCooldown--;
            return;
        }
        if (random.nextInt(3) == 0) {
            teleport(rooms);
            teleportCooldown = 3;
            invisible = random.nextBoolean();
            return;
        }

        if (!invisible && canSeePlayer(hero.getX(), hero.getY(), rooms, corridors)) {
            moveTowardsPlayer(hero.getX(), hero.getY(), rooms, corridors);
        } else {
            randomWander(rooms, corridors);
        }
    }

    @Override
    public void specialAbility() {

    }

    @Override
    protected void specialAttackEffect(Hero hero) {

    }

    private void teleport(List<Room> rooms) {
        Room currentRoom = getCurrentRoom(x, y, rooms);
        if (currentRoom != null) {
            x = currentRoom.x + 1 + random.nextInt(currentRoom.width - 2);
            y = currentRoom.y + 1 + random.nextInt(currentRoom.height - 2);
        }
    }

    @Override
    protected TextCharacter getDisplayCharacter() {
        if (invisible) {
            return null;
        }
        return TextCharacter.fromCharacter(displayChar, TextColor.ANSI.WHITE, TextColor.ANSI.BLACK)[0];
    }


}