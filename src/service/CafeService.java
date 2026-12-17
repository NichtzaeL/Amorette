package service;

import database.MenuDAO;
import database.OrderDAO;
import model.*;
import java.util.ArrayList;
import java.util.List;

public class CafeService {

    private MenuDAO menuDAO;
    private OrderDAO orderDAO;

    public CafeService() {
        menuDAO = new MenuDAO();
        orderDAO = new OrderDAO();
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
        order.setStatus("Menunggu");
        orderDAO.saveOrder(order);
    }

    public List<Order> getActiveOrders() {
        List<Order> list = new ArrayList<>();
        list.addAll(orderDAO.getOrdersByStatus("Menunggu"));
        list.addAll(orderDAO.getOrdersByStatus("Diproses"));
        list.addAll(orderDAO.getOrdersByStatus("Siap"));
        list.sort((a, b) -> a.getId() - b.getId());
        return list;
    }

    public List<Order> getOrderHistory() {
        return orderDAO.getOrdersByStatus("Selesai");
    }

    public void updateOrderStatus(int id, String status) {
        orderDAO.updateStatus(id, status);
    }
}
