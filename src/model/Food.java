package model;

public class Food extends MenuItem {
    public Food(int id, String name, double price,
                boolean isAvailable) {
        super(id, name, "Food", price, isAvailable);
    }

    public Food(String name, double price) {
        super(0, name, "Food", price, true);
    }

    @Override
    public String displayInfo() {
        return "[FOOD] " + getName() + " - Rp" + getPrice();
    }
}