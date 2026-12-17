package database;

import model.*;
import java.sql.*;
import java.util.*;

public class OrderDAO {
    private DBConnection dbConnection;

    public OrderDAO() {
        this.dbConnection = new DBConnection();
    }

    public void saveOrder(Order order) {
        String sqlOrder = "INSERT INTO orders (order_date, total, status) VALUES (?, ?, ?)";
        String sqlDetail = "INSERT INTO order_detail (order_id, menu_id, quantity, unit_price) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int orderId;

                try (PreparedStatement ps = conn.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setTimestamp(1, Timestamp.valueOf(order.getOrderDate()));
                    ps.setDouble(2, order.getTotal());
                    ps.setString(3, order.getStatus());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("ID order baru tidak didapat dari database");
                        }
                        orderId = keys.getInt(1);
                    }
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlDetail)) {
                    for (OrderDetail detail : order.getDetails()) {
                        ps.setInt(1, orderId);
                        ps.setInt(2, detail.getMenuItem().getId());
                        ps.setInt(3, detail.getQuantity());
                        ps.setDouble(4, detail.getUnitPrice());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                conn.commit();
                order.setId(orderId);
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menyimpan order: " + e.getMessage(), e);
        }
    }

    public List<Order> getOrdersByStatus(String status) {
        List<Order> list = new ArrayList<>();
        String sql = "SELECT id, order_date, status FROM orders WHERE status = ? ORDER BY id";

        try (Connection conn = dbConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Order(
                            rs.getInt("id"),
                            rs.getTimestamp("order_date").toLocalDateTime(),
                            rs.getString("status")));
                }
            }

            for (Order order : list) {
                loadDetails(conn, order);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil data order: " + e.getMessage(), e);
        }
        return list;
    }

    public void updateStatus(int id, String status) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah status order: " + e.getMessage(), e);
        }
    }

    private void loadDetails(Connection conn, Order order) throws SQLException {
        String sql = "SELECT d.id, d.quantity, d.unit_price, "
                + "m.id AS menu_id, m.name, m.category, m.price, m.detail, m.is_available "
                + "FROM order_detail d JOIN menu m ON d.menu_id = m.id "
                + "WHERE d.order_id = ? ORDER BY d.id";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, order.getId());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int menuId = rs.getInt("menu_id");
                    String name = rs.getString("name");
                    double price = rs.getDouble("price");
                    String detail = rs.getString("detail");
                    boolean available = rs.getBoolean("is_available");

                    MenuItem item;
                    if ("Drink".equalsIgnoreCase(rs.getString("category"))) {
                        item = new Drink(menuId, name, price, available, detail);
                    } else {
                        item = new Food(menuId, name, price, available, detail);
                    }

                    order.addDetail(new OrderDetail(
                            rs.getInt("id"), item, rs.getInt("quantity"), rs.getDouble("unit_price")));
                }
            }
        }
    }
}