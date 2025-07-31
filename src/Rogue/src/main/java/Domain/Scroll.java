package Domain;

import com.googlecode.lanterna.TextColor;

public class Scroll extends Item {
    private String spellType;

    public Scroll(String name, String description, String spellType) {
        super(name, description, 'S', TextColor.ANSI.MAGENTA, true);
        this.spellType = spellType;
    }

    @Override
    public void use(Hero hero) {
        switch (spellType) {
            case "fireball": castFireball(hero); break;
            case "heal": castHeal(hero); break;
            case "teleport": castTeleport(hero); break;
        }
    }

    @Override
    public Item copy() {
        return new Scroll(getName(), getDescription(), spellType);
    }

    private void castFireball(Hero hero) {
        System.out.println("Casting fireball!");
    }

    private void castHeal(Hero hero) {
        hero.restoreHealth(50);
        System.out.println("Healing for 50 HP");
    }

    private void castTeleport(Hero hero) {
        System.out.println("Teleporting!");
    }

    public String getEffectType() {
        return "";
    }
}