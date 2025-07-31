package Domain;

import java.util.ArrayList;
import java.util.List;

public class Inventory {
    private final List<Item> items;
    private final int capacity;
    private Weapon equippedWeapon;

    public Inventory(int capacity) {
        this.items = new ArrayList<>();
        this.capacity = capacity;
    }

    public boolean addItem(Item item) {
        if (items.size() < capacity) {
            items.add(item);
            return true;
        }
        return false;
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public List<Item> getItemsByType(Class<?> type) {
        List<Item> result = new ArrayList<>();
        for (Item item : items) {
            if (type.isInstance(item)) {
                result.add(item);
            }
        }
        return result;
    }

    public void equipWeapon(Weapon weapon) {
        if (equippedWeapon != null) {
            equippedWeapon.setEquipped(false);
        }
        equippedWeapon = weapon;
        weapon.setEquipped(true);
    }

    public void unequipWeapon() {
        if (equippedWeapon != null) {
            equippedWeapon.setEquipped(false);
            equippedWeapon = null;
        }
    }

    public List<Item> getItems() { return items; }
    public Weapon getEquippedWeapon() { return equippedWeapon; }
    public int getCapacity() { return capacity; }
    public int size() { return items.size(); }
}