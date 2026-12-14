package model;

public abstract class MenuItem {
    private int id;
    private String name;
    private String category;
    private double price;
    private boolean isAvailable;

    public MenuItem(int id, String name, String category,
                    double price, boolean isAvailable) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.isAvailable = isAvailable;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        this.isAvailable = available;
    }

    public abstract String displayInfo();
}