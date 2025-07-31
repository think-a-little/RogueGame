package Domain;

import com.googlecode.lanterna.TextColor;

public class Food extends Item {
    private int healthRestore;

    public Food(String name, String description, int healthRestore) {
        super(name, description, 'F', TextColor.ANSI.GREEN, true);
        this.healthRestore = healthRestore;
    }

    @Override
    public void use(Hero hero) {
        hero.restoreHealth(healthRestore);
    }

    @Override
    public Item copy() {
        return new Food(name, description, healthRestore);
    }

    public int getHealthRestore() {
        return healthRestore;
    }

    public void setHealthRestore(int healthRestore) {
        this.healthRestore = healthRestore;
    }
}