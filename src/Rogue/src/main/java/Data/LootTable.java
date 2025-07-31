package Data;

import Domain.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LootTable {
    private static final Random random = new Random();
    private static final List<Item> commonItems = new ArrayList<>();
    private static final List<Item> rareItems = new ArrayList<>();
    private static final List<Item> epicItems = new ArrayList<>();
    public static final int INVENTORY_CAPACITY = 20;

    static {
        initializeCommonItems();
        initializeRareItems();
        initializeEpicItems();
    }

    private static void initializeCommonItems() {
        commonItems.add(new Food("Хлеб", "Восстанавливает 10 HP", 10));
        commonItems.add(new Food("Яблоко", "Восстанавливает 15 HP", 15));
        commonItems.add(new Potion("Малое зелье здоровья", "Восстанавливает 20 HP", 20, "health"));
    }

    private static void initializeRareItems() {
        rareItems.add(new Weapon("Кинжал", "Простой кинжал", 5));
        rareItems.add(new Weapon("Деревянный меч", "Тренировочный меч", 8));
        rareItems.add(new Potion("Зелье силы", "+5 к силе на 10 ударов", 5, "strength"));
    }

    private static void initializeEpicItems() {
        epicItems.add(new Weapon("Стальной меч", "Острое оружие", 15));
        epicItems.add(new Scroll("Свиток огня", "Огненный шар", "fireball"));
        epicItems.add(new Potion("Эликсир героя", "+10 ко всем характеристикам", 10, "all"));
    }

    public static Item generateRandomItem(int level) {
        int rarityRoll = random.nextInt(100);
        Item baseItem;

        if (rarityRoll < 60) {
            baseItem = commonItems.get(random.nextInt(commonItems.size()));
        } else if (rarityRoll < 90) {
            baseItem = rareItems.get(random.nextInt(rareItems.size()));
        } else {
            baseItem = epicItems.get(random.nextInt(epicItems.size()));
        }

        Item item = baseItem.copy();
        scaleItemWithLevel(item, level);
        return item;
    }

    private static void scaleItemWithLevel(Item item, int level) {
        if (item instanceof Weapon) {
            Weapon weapon = (Weapon) item;
            weapon.setDamage(weapon.getDamage() + level / 3);
        } else if (item instanceof Food) {
            Food food = (Food) item;
            food.setHealthRestore(food.getHealthRestore() + level / 2);
        } else if (item instanceof Potion) {
            Potion potion = (Potion) item;
            potion.setEffectValue(potion.getEffectValue() + level / 4);
        }
    }

    public static Item createItemFromData(ItemData itemData) {
        if (itemData == null) return null;

        String type = itemData.getType();
        if (type == null) return null;

        switch (type) {
            case "food":
                return new Food(
                        checkNotNull(itemData.getName()),
                        checkNotNull(itemData.getDescription()),
                        itemData.getValue()
                );
            case "weapon":
                Weapon weapon = new Weapon(
                        checkNotNull(itemData.getName()),
                        checkNotNull(itemData.getDescription()),
                        itemData.getValue()
                );
                weapon.setDamage(Integer.parseInt(checkNotNull(String.valueOf(itemData.getDamage()))));
                return weapon;
            case "potion":
                Potion potion = new Potion(
                        checkNotNull(itemData.getName()),
                        checkNotNull(itemData.getDescription()),
                        itemData.getValue(),
                        checkNotNull(itemData.getEffectType())
                );
                potion.setEffectValue(Integer.parseInt(checkNotNull(String.valueOf(itemData.getEffectValue()))));
                return potion;
            case "scroll":
                return new Scroll(
                        checkNotNull(itemData.getName()),
                        checkNotNull(itemData.getDescription()),
                        checkNotNull(itemData.getEffectType())
                );
            default:
                return null;
        }
    }

    private static String checkNotNull(String value) {
        if (value == null) throw new IllegalArgumentException("Value cannot be null");
        return value.trim().isEmpty() ? "Unknown" : value;
    }

    public static List<Item> convertItemData(List<ItemData> itemsData) {
        List<Item> items = new ArrayList<>();
        if (itemsData == null) return items;

        for (ItemData data : itemsData) {
            Item item = createItemFromData(data);
            if (item != null) {
                item.setPosition(data.getX(), data.getY());
                items.add(item);
            }
        }
        return items;
    }

    public static ItemData convertItemToData(Item item) {
        if (item == null) return null;

        ItemData itemData = new ItemData();
        itemData.setX(item.getX());
        itemData.setY(item.getY());

        if (item instanceof Weapon) {
            Weapon weapon = (Weapon) item;
            itemData.setType("weapon");
            itemData.setName(weapon.getName());
            itemData.setDescription(weapon.getDescription());
            itemData.setDamage(weapon.getDamage());
        } else if (item instanceof Food) {
            Food food = (Food) item;
            itemData.setType("food");
            itemData.setName(food.getName());
            itemData.setDescription(food.getDescription());
            itemData.setValue(food.getHealthRestore());
        } else if (item instanceof Potion) {
            Potion potion = (Potion) item;
            itemData.setType("potion");
            itemData.setName(potion.getName());
            itemData.setDescription(potion.getDescription());
            itemData.setEffectType(potion.getEffectType());
            itemData.setEffectValue(potion.getEffectValue());
        } else if (item instanceof Scroll) {
            Scroll scroll = (Scroll) item;
            itemData.setType("scroll");
            itemData.setName(scroll.getName());
            itemData.setDescription(scroll.getDescription());
            itemData.setEffectType(scroll.getEffectType());
        }

        return itemData;
    }
}