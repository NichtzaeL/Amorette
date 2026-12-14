package model;

public class Drink extends MenuItem {
    public Drink(int id, String name, double price,
                boolean isAvailable) {
        super(id, name, "Drink", price, isAvailable);
    }

    public Drink(String name, double price) {
        super(0, name, "Drink", price, true);
    }

    @Override
    public String displayInfo() {
        return "[DRINK] " + getName() + " - Rp" + getPrice();
    }
}