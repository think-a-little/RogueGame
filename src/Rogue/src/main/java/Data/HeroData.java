package Data;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.ArrayList;

public class HeroData {
    @JsonProperty("x") private int x;
    @JsonProperty("y") private int y;
    @JsonProperty("hp") private int hp;
    @JsonProperty("max_hp") private int maxHp;
    @JsonProperty("damage") private int damage;
    @JsonProperty("agility") private int agility;
    @JsonProperty("inventory") private List<ItemData> inventory = new ArrayList<>();

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = hp; }

    public int getMaxHp() { return maxHp; }
    public void setMaxHp(int maxHp) { this.maxHp = maxHp; }

    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }

    public int getAgility() { return agility; }
    public void setAgility(int agility) { this.agility = agility; }

    public List<ItemData> getInventory() { return inventory; }
    public void setInventory(List<ItemData> inventory) {
        this.inventory = inventory != null ? inventory : new ArrayList<>();
    }
}