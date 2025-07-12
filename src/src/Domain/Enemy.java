package Domain;

public class Enemy {
    private String type;
    private int hp;
    private int maxHp;
    private int dexterity;
    private int strength;
    private int hostility;

    public Enemy(String type, int hp, int maxHp, int dexterity, int strength, int hostility) {
        this.type = type;
        this.hp = hp;
        this.maxHp = maxHp;
        this.dexterity = dexterity;
        this.strength = strength;
        this.hostility = hostility;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }

    public int getDexterity() {
        return dexterity;
    }

    public void setDexterity(int dexterity) {
        this.dexterity = dexterity;
    }

    public int getStrength() {
        return strength;
    }

    public void setStrength(int strength) {
        this.strength = strength;
    }

    public int getHostility() {
        return hostility;
    }

    public void setHostility(int hostility) {
        this.hostility = hostility;
    }
}
