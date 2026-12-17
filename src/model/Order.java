package model;

import java.time.LocalDateTime;
import java.util.*;

public class Order {
    public static final String MENUNGGU = "Menunggu";
    public static final String DIPROSES = "Diproses";
    public static final String SIAP = "Siap";
    public static final String SELESAI = "Selesai";

    private int id;
    private LocalDateTime orderDate;
    private double total;
    private String status;
    private List<OrderDetail> details;

    public Order() {
        this.orderDate = LocalDateTime.now();
        this.status = MENUNGGU;
        this.details = new ArrayList<>();
    }

    public Order(int id, LocalDateTime orderDate, String status) {
        this.id = id;
        this.orderDate = orderDate;
        this.status = status;
        this.details = new ArrayList<>();
    }

    public void addDetail(OrderDetail detail) {
        details.add(detail);
        calculateTotal();
    }

    public void removeDetail(int index) {
        if (index >= 0 && index < details.size()) {
            details.remove(index);
            calculateTotal();
        }
    }

    public void calculateTotal() {
        total = 0;
        for (OrderDetail detail : details) {
            total += detail.calculateSubtotal();
        }
    }

    public String getItemSummary() {
        String text = "";
        for (int i = 0; i < details.size(); i++) {
            OrderDetail d = details.get(i);
            if (i > 0) {
                text += ", ";
            }
            text += d.getMenuItem().displayInfo() + " x" + d.getQuantity();
        }
        return text;
    }

    public double getTotal() {
        return total;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<OrderDetail> getDetails() {
        return details;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }
}