package model;

public class Drink extends MenuItem {
    private String size;

    public Drink(int id, String name, double price, boolean isAvailable, String size) {
        super(id, name, price, isAvailable);
        this.size = size;
    }

    public String getSize() {
        return size;
    }

    @Override
    public double calculatePrice() {
        return price;
    }

    @Override
    public String getCategory() {
        return "Drink";
    }

    @Override
    public String displayInfo() {
        return "Drink: " + name + " (" + size + ") - Rp " + String.format("%,.0f", price);
    }
}