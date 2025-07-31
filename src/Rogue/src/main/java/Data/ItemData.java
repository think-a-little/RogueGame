package Data;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ItemData {
    @JsonProperty("x")
    private int x;

    @JsonProperty("y")
    private int y;

    @JsonProperty("type")
    private String type;

    @JsonProperty("name")
    private String name;

    @JsonProperty("description")
    private String description;

    @JsonProperty("value")
    private int value;

    @JsonProperty("damage")
    private int damage;

    @JsonProperty("effectType")
    private String effectType;

    @JsonProperty("effectValue")
    private int effectValue;

    public ItemData(int x, int y, String type, String name, String description,
                    int value, int damage, String effectType, int effectValue) {
        this.x = x;
        this.y = y;
        this.type = type;
        this.name = name;
        this.description = description;
        this.value = value;
        this.damage = damage;
        this.effectType = effectType;
        this.effectValue = effectValue;
    }

    public ItemData(int x, int y, String type) {
        this(x, y, type, "", "", 0, 0, "", 0);
    }

    public ItemData() {}

    // Геттеры
    public int getX() { return x; }
    public int getY() { return y; }
    public String getType() { return type; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getValue() { return value; }
    public int getDamage() { return damage; }
    public String getEffectType() { return effectType; }
    public int getEffectValue() { return effectValue; }

    public void setX(int x) { this.x = x; }
    public void setY(int y) { this.y = y; }
    public void setType(String type) { this.type = type; }
    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setValue(int value) { this.value = value; }
    public void setDamage(int damage) { this.damage = damage; }
    public void setEffectType(String effectType) { this.effectType = effectType; }
    public void setEffectValue(int effectValue) { this.effectValue = effectValue; }

    @Override
    public String toString() {
        return "ItemData{" +
                "x=" + x +
                ", y=" + y +
                ", type='" + type + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", value=" + value +
                ", damage=" + damage +
                ", effectType='" + effectType + '\'' +
                ", effectValue=" + effectValue +
                '}';
    }
}