package model;

public class Food extends MenuItem {
    private String portion;

    public Food(int id, String name, double price, boolean isAvailable, String portion) {
        super(id, name, price, isAvailable);
        this.portion = portion;
    }

    public String getPortion() {
        return portion;
    }

    @Override
    public double calculatePrice() {
        return price;
    }

    @Override
    public String getCategory() {
        return "Food";
    }

    @Override
    public String displayInfo() {
        return "Food: " + name + " (" + portion + ") - Rp " + String.format("%,.0f", price);
    }
}