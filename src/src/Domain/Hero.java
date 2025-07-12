package Domain;

public class Hero {
   private int maxHp;
   private int hp;
   private int power;
   private int speed;
   private int lucky;
   private int dexterity;
   private int lvl;
   private int currentWeapon;

    public Hero(int maxHp, int hp, int power, int speed, int lucky, int dexterity, int lvl, int currentWeapon) {
        this.maxHp = maxHp;
        this.hp = hp;
        this.power = power;
        this.speed = speed;
        this.lucky = lucky;
        this.dexterity = dexterity;
        this.lvl = lvl;
        this.currentWeapon = currentWeapon;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public int getPower() {
        return power;
    }

    public void setPower(int power) {
        this.power = power;
    }

    public int getSpeed() {
        return speed;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }

    public int getLucky() {
        return lucky;
    }

    public void setLucky(int lucky) {
        this.lucky = lucky;
    }

    public int getDexterity() {
        return dexterity;
    }

    public void setDexterity(int dexterity) {
        this.dexterity = dexterity;
    }

    public int getLvl() {
        return lvl;
    }

    public void setLvl(int lvl) {
        this.lvl = lvl;
    }

    public int getCurrentWeapon() {
        return currentWeapon;
    }

    public void setCurrentWeapon(int currentWeapon) {
        this.currentWeapon = currentWeapon;
    }
}
