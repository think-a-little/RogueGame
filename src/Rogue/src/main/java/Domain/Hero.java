package Domain;

import Data.HeroData;
import Data.ItemData;
import Data.LootTable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Hero {
    private int x;
    private int y;
    private int hp;
    private int maxHp;
    private int sleepTurns = 0;
    private int damage;
    private int agility;
    private final char displayChar = 'A';
    private int lastDamageTaken;
    private int attackRange = 1;
    private Inventory inventory;

    public Hero(int x, int y, int HP, int maxHp, int damage, int agility) {
        this.x = x;
        this.y = y;
        this.hp = HP;
        this.maxHp = maxHp;
        this.damage = damage;
        this.agility = agility;
        this.inventory = new Inventory(LootTable.INVENTORY_CAPACITY);
    }


    public Hero(Hero other) {
        this(other.getX(), other.getY(),
                other.getHP(), other.getMaxHp(),
                other.getDamage(), other.getAgility());
    }
    public static Hero convertHeroData(HeroData data) {
        if (data == null) return null;
        Hero hero = new Hero(data.getX(), data.getY(), data.getHp(),
                data.getMaxHp(), data.getDamage(), data.getAgility());
        // Восстановление инвентаря
        for (ItemData itemData : data.getInventory()) {
            hero.getInventory().addItem(LootTable.createItemFromData(itemData));
        }
        return hero;
    }

    public static HeroData convertToHeroData(Hero hero) {
        if (hero == null) return null;

        HeroData heroData = new HeroData();
        heroData.setX(hero.getX());
        heroData.setY(hero.getY());
        heroData.setHp(hero.getHP());
        heroData.setMaxHp(hero.getMaxHp());
        heroData.setDamage(hero.getDamage());
        heroData.setAgility(hero.getAgility());

        List<ItemData> inventoryData = new ArrayList<>();
        for (Item item : hero.getInventory().getItems()) {
            inventoryData.add(LootTable.convertItemToData(item));
        }
        heroData.setInventory(inventoryData);

        return heroData;
    }


    public boolean attack(Enemy enemy) {
        if (isInAttackRange(enemy)) {
            int finalDamage = calculateDamage();
            enemy.takeDamage(finalDamage);
            return true;
        }
        return false;
    }

    private boolean isInAttackRange(Enemy enemy) {
        int dx = Math.abs(x - enemy.getX());
        int dy = Math.abs(y - enemy.getY());
        return dx <= attackRange && dy <= attackRange;
    }

    private int calculateDamage() {
        Random random = new Random();
        if (random.nextInt(100) < agility) {
            return (int)(damage * 1.5);
        }
        return damage;
    }


    public void takeDamage(int damage) {
        this.lastDamageTaken = damage;
        this.hp = Math.max(0, this.hp - damage);
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = Math.max(10, maxHp);
        this.hp = Math.min(this.hp, this.maxHp);
    }

    public void setAsleep(int turns) {
        this.sleepTurns = turns;
    }




    public int getX() { return x; }
    public int getY() { return y; }
    public int getHP() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getDamage() { return damage; }
    public int getAgility() { return agility; }
    public char getDisplayChar() { return displayChar; }


    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }

    public void equipWeapon(Weapon weapon) {
        if (this.inventory.getEquippedWeapon() != null) {
            unequipWeapon();
        }
        this.inventory.equipWeapon(weapon);
        this.damage += weapon.getDamage();
    }

    public void unequipWeapon() {
        Weapon currentWeapon = this.inventory.getEquippedWeapon();
        if (currentWeapon != null) {
            this.damage -= currentWeapon.getDamage();
            this.inventory.unequipWeapon();
        }
    }

    public void restoreHealth(int healthRestore) {
        this.hp = Math.min(this.maxHp, this.hp + healthRestore);
    }

    public Inventory getInventory() {
        return this.inventory;
    }

    public void useItem(Item item) {
        item.use(this);
        if (item.isConsumable()) {
            inventory.removeItem(item);
        }
    }

    public void increaseStrength(int effectValue) {
        this.damage +=5;
    }

    public void increaseAgility(int effectValue) {
        this.agility +=5;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public int getSleepTurns() {
        return sleepTurns;
    }

    public void setSleepTurns(int sleepTurns) {
        this.sleepTurns = sleepTurns;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public void setAgility(int agility) {
        this.agility = agility;
    }

    public int getLastDamageTaken() {
        return lastDamageTaken;
    }

    public void setLastDamageTaken(int lastDamageTaken) {
        this.lastDamageTaken = lastDamageTaken;
    }

    public int getAttackRange() {
        return attackRange;
    }

    public void setAttackRange(int attackRange) {
        this.attackRange = attackRange;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }
}