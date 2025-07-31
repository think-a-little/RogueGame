package Domain;

import com.googlecode.lanterna.TextColor;

public class Weapon extends Item {
    private int damage;
    private int durability;
    private boolean equipped;


    public Weapon(String name, String description, int damage) {
        super(name, description, 'W', TextColor.ANSI.YELLOW, false);
        this.damage = damage;
        this.durability = 100;
        this.equipped = false;
    }
    @Override
    public Item copy() {
        return new Weapon(name, description, damage);
    }

    @Override
    public void use(Hero hero) {
        if (equipped) {
            hero.unequipWeapon();
            equipped = false;
        } else {
            hero.equipWeapon(this);
            equipped = true;
        }
    }

    public void reduceDurability() {
        if (durability > 0) durability--;
    }

    public int getDamage() { return damage; }
    public int getDurability() { return durability; }
    public boolean isEquipped() { return equipped; }
    public void setEquipped(boolean equipped) { this.equipped = equipped; }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public void setDurability(int durability) {
        this.durability = durability;
    }
}

