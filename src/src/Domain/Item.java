package Domain;

public class Item {
    private String type;
    private String subType;
    private int healHP;
    private int healHpUpMaxHp;
    private int upDexterity;
    private int upPower;
    private int price;
    private int upSpeed;

    public Item(String type, String subType, int healHP, int healHpUpMaxHp, int upDexterity, int upPower, int price, int upSpeed) {
        this.type = type;
        this.subType = subType;
        this.healHP = healHP;
        this.healHpUpMaxHp = healHpUpMaxHp;
        this.upDexterity = upDexterity;
        this.upPower = upPower;
        this.price = price;
        this.upSpeed = upSpeed;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSubType() {
        return subType;
    }

    public void setSubType(String subType) {
        this.subType = subType;
    }

    public int getHealHP() {
        return healHP;
    }

    public void setHealHP(int healHP) {
        this.healHP = healHP;
    }

    public int getHealHpUpMaxHp() {
        return healHpUpMaxHp;
    }

    public void setHealHpUpMaxHp(int healHpUpMaxHp) {
        this.healHpUpMaxHp = healHpUpMaxHp;
    }

    public int getUpDexterity() {
        return upDexterity;
    }

    public void setUpDexterity(int upDexterity) {
        this.upDexterity = upDexterity;
    }

    public int getUpPower() {
        return upPower;
    }

    public void setUpPower(int upPower) {
        this.upPower = upPower;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getUpSpeed() {
        return upSpeed;
    }

    public void setUpSpeed(int upSpeed) {
        this.upSpeed = upSpeed;
    }
}
