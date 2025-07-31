package Domain;

import com.googlecode.lanterna.TextColor;

public abstract class Item {
    protected String name;
    protected String description;
    private char displayChar;
    private TextColor color;
    private boolean consumable;
    private int x;
    private int y;

    public Item(String name, String description, char displayChar, TextColor color, boolean consumable) {
        this.name = name;
        this.description = description;
        this.displayChar = displayChar;
        this.color = color;
        this.consumable = consumable;
        this.x = -1;
        this.y = -1;
    }

    public abstract void use(Hero hero);
    public abstract Item copy();

    public String getName() { return name; }
    public String getDescription() { return description; }
    public char getDisplayChar() { return displayChar; }
    public TextColor getColor() { return color; }

    @Override
    public String toString() {
        return name + " - " + description;
    }
    public boolean isConsumable() {
        return consumable;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}











