package Data;

import com.fasterxml.jackson.annotation.JsonProperty;

class EnemyData {
    @JsonProperty("x") private int x;
    @JsonProperty("y") private int y;
    @JsonProperty("hp") private int hp;
    @JsonProperty("maxHp") private int maxHp;
    @JsonProperty("damage") private int damage;
    @JsonProperty("type") private String type;

    public int getMaxHp() {
        return maxHp;
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }

    public int getDamage() {
        return damage;
    }

    public void setDamage(int damage) {
        this.damage = damage;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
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

}