package Domain;

import java.util.ArrayList;

public class Backpack {
    ArrayList<Item> items = new ArrayList<>();

    public void addItem(Item item) {
        this.items.add(item);
    }

    public boolean removeItem(Item item) {
      return this.items.remove(item);
    }
}
