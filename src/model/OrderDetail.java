package model;

public class OrderDetail implements Orderable {
    private int id;
    private MenuItem menuItem;
    private int quantity;
    private double unitPrice;

    public OrderDetail(MenuItem menuItem, int quantity) {
        this.menuItem = menuItem;
        this.quantity = quantity;
        this.unitPrice = menuItem.calculatePrice();
    }

    public OrderDetail(int id, MenuItem menuItem, int quantity, double unitPrice) {
        this.id = id;
        this.menuItem = menuItem;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    @Override
    public double calculateSubtotal() {
        return unitPrice * quantity;
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getId() {
        return id;
    }

    public double getUnitPrice() {
        return unitPrice;
    }
}