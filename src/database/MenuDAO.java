package view;

import model.*;
import model.MenuItem;
import service.CafeService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MenuDAO {
    private DBConnection dbConnection;

    public MenuDAO() {
        this.dbConnection = new DBConnection();
    }

    public List<MenuItem> getAllMenu() {
        List<MenuItem> list = new ArrayList<>();
        String sql = "SELECT id, name, category, price, detail, is_available FROM menu ORDER BY id";

        try (Connection conn = dbConnection.getConnection();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String category = rs.getString("category");
                double price = rs.getDouble("price");
                String detail = rs.getString("detail");
                boolean available = rs.getBoolean("is_available");

                if ("Drink".equalsIgnoreCase(category)) {
                    list.add(new Drink(id, name, price, available, detail));
                } else {
                    list.add(new Food(id, name, price, available, detail));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengambil data menu: " + e.getMessage(), e);
        }
        return list;
    }

    public void addMenu(MenuItem item) {
        String sql = "INSERT INTO menu (name, category, price, detail, is_available) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = dbConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, item.getName());
            ps.setString(2, item.getCategory());
            ps.setDouble(3, item.getPrice());
            ps.setString(4, getDetail(item));
            ps.setBoolean(5, item.isAvailable());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menambah menu: " + e.getMessage(), e);
        }
    }

    public void updateMenu(MenuItem item) {
        String sql = "UPDATE menu SET name = ?, category = ?, price = ?, detail = ?, is_available = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, item.getName());
            ps.setString(2, item.getCategory());
            ps.setDouble(3, item.getPrice());
            ps.setString(4, getDetail(item));
            ps.setBoolean(5, item.isAvailable());
            ps.setInt(6, item.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah menu: " + e.getMessage(), e);
        }
    }

    public void deleteMenu(int id) {
        String sql = "DELETE FROM menu WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal menghapus menu: " + e.getMessage(), e);
        }
    }

    public void updateAvailability(int id, boolean available) {
        String sql = "UPDATE menu SET is_available = ? WHERE id = ?";

        try (Connection conn = dbConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, available);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Gagal mengubah ketersediaan: " + e.getMessage(), e);
        }
    }

    private String getDetail(MenuItem item) {
        if (item instanceof Food) {
            return ((Food) item).getPortion();
        } else if (item instanceof Drink) {
            return ((Drink) item).getSize();
        }
        return "";
    }
}