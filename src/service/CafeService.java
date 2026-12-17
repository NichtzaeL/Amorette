package service;

import database.MenuDAO;
import database.OrderDAO;
import model.*;
import java.util.*;

public class CafeService {
    private MenuDAO menuDAO;
    private OrderDAO orderDAO;

    public CafeService() {
        this.menuDAO = new MenuDAO();
        this.orderDAO = new OrderDAO();
    }

    public List<MenuItem> getMenu() {
        return menuDAO.getAllMenu();
    }

    public void addMenu(MenuItem item) {
        menuDAO.addMenu(item);
    }

    public void updateMenu(MenuItem item) {
        menuDAO.updateMenu(item);
    }

    public void deleteMenu(int id) {
        menuDAO.deleteMenu(id);
    }

    public void updateAvailability(int id, boolean available) {
        menuDAO.updateAvailability(id, available);
    }

    public void saveOrder(Order order) {
        if (order.getDetails().isEmpty()) {
            throw new IllegalArgumentException("Pesanan masih kosong.");
        }
        order.calculateTotal();
        orderDAO.saveOrder(order);
    }

    public List<Order> getActiveOrders() {
        List<Order> result = new ArrayList<>();
        result.addAll(orderDAO.getOrdersByStatus(Order.MENUNGGU));
        result.addAll(orderDAO.getOrdersByStatus(Order.DIPROSES));
        result.addAll(orderDAO.getOrdersByStatus(Order.SIAP));
        result.sort(Comparator.comparingInt(Order::getId));
        return result;
    }

    public List<Order> getOrderHistory() {
        return orderDAO.getOrdersByStatus(Order.SELESAI);
    }

    public void updateOrderStatus(int id, String status) {
        orderDAO.updateStatus(id, status);
    }
}