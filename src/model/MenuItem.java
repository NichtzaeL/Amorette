package model;

public abstract class MenuItem {
    protected int id;
    protected String name;
    protected double price;
    protected boolean isAvailable;

    public MenuItem(int id, String name, double price, boolean isAvailable) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.isAvailable = isAvailable;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    // Method abstract: tidak ada isinya di sini, wajib diisi oleh Food dan Drink.
    public abstract double calculatePrice();

    public abstract String getCategory();

    public abstract String displayInfo();
}