package Domain;

import com.googlecode.lanterna.TextColor;

public class Potion extends Item {
    private int effectValue;
    private String effectType;

    public Potion(String name, String description, int effectValue, String effectType) {
        super(name, description, 'P', TextColor.ANSI.BLUE, true);
        this.effectValue = effectValue;
        this.effectType = effectType;
    }

    @Override
    public void use(Hero hero) {
        switch (effectType) {
            case "health":
                hero.restoreHealth(effectValue);
                break;
            case "strength":
                hero.increaseStrength(effectValue);
                break;
            case "agility":
                hero.increaseAgility(effectValue);
                break;
        }
    }

    @Override
    public Item copy() {
        return new Potion(getName(), getDescription(), effectValue, effectType);
    }

    public int getEffectValue() {
        return effectValue;
    }

    public void setEffectValue(int effectValue) {
        this.effectValue = effectValue;
    }

    public String getEffectType() {
        return effectType;
    }

    public void setEffectType(String effectType) {
        this.effectType = effectType;
    }
}