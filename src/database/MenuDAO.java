package database;

import model.MenuItem;
import model.Drink;
import model.Food;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MenuDAO {
    public List<MenuItem> getAllMenu() {

        List<MenuItem> menuList = new ArrayList<>();

        String sql = "SELECT * FROM menu_items";

        try (Connection conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                int id = rs.getInt("id");
                String name = rs.getString("name");
                String category = rs.getString("category");
                double price = rs.getDouble("price");
                boolean isAvailable = rs.getBoolean("is_available");

                MenuItem item;

                if (category.equalsIgnoreCase("Drink")) {
                    item = new Drink(id, name, price, isAvailable);
                } else {
                    item = new Food(id, name, price, isAvailable);
                }

                menuList.add(item);
            }

        } catch (SQLException e) {
            System.out.println("Failed to retrieve menu data.");
            e.printStackTrace();
        }

        return menuList;
    }

    public boolean addMenu(MenuItem item) {

        String sql = "INSERT INTO menu_items "
                   + "(name, category, price, is_available) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, item.getName());
            stmt.setString(2, item.getCategory());
            stmt.setDouble(3, item.getPrice());
            stmt.setBoolean(4, item.isAvailable());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Failed to add menu item.");
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteMenu(int id) {

        String sql = "DELETE FROM menu_items WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Failed to delete menu item.");
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateAvailability(int id, boolean isAvailable) {

        String sql = "UPDATE menu_items "
                   + "SET is_available = ? "
                   + "WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, isAvailable);
            stmt.setInt(2, id);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Failed to update menu availability.");
            e.printStackTrace();
        }

        return false;
    }
}