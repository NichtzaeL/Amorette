package view;

import model.*;
import model.MenuItem;
import service.CafeService;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class OrderPanel extends JPanel {
    private CafeService service;
    private Order currentOrder;
    private JTable menuTable;
    private JTable cartTable;
    private JLabel totalLabel;

    private DefaultTableModel menuModel;
    private DefaultTableModel cartModel;
    private JSpinner quantitySpinner;
    private List<MenuItem> availableMenu = new ArrayList<>();

    public OrderPanel(CafeService service) {
        this.service = service;
        this.currentOrder = new Order();

        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.CREAM);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Buat Pesanan");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.DARK_BROWN);
        add(title, BorderLayout.NORTH);

        menuModel = createReadOnlyModel(new Object[]{"Nama", "Kategori", "Harga", "Porsi / Ukuran"});
        cartModel = createReadOnlyModel(new Object[]{"Nama", "Jumlah", "Harga", "Subtotal"});
        menuTable = createTable(menuModel);
        cartTable = createTable(cartModel);

        quantitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        JButton addButton = new JButton("Tambah ke Pesanan");
        styleButton(addButton);
        addButton.addActionListener(e -> addToOrder());

        JLabel quantityLabel = new JLabel("Jumlah:");
        quantityLabel.setFont(Theme.NORMAL);
        quantityLabel.setForeground(Theme.DARK_BROWN);

        JPanel leftBottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        leftBottom.setBackground(Theme.CREAM);
        leftBottom.add(quantityLabel);
        leftBottom.add(quantitySpinner);
        leftBottom.add(addButton);

        JButton removeButton = new JButton("Hapus dari Pesanan");
        styleButton(removeButton);
        removeButton.addActionListener(e -> removeFromOrder());

        JPanel rightBottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        rightBottom.setBackground(Theme.CREAM);
        rightBottom.add(removeButton);

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        centerPanel.setBackground(Theme.CREAM);
        centerPanel.add(createSection("Menu Tersedia", menuTable, leftBottom));
        centerPanel.add(createSection("Pesanan Saat Ini", cartTable, rightBottom));
        add(centerPanel, BorderLayout.CENTER);

        totalLabel = new JLabel("Total: Rp 0");
        totalLabel.setFont(Theme.TITLE);
        totalLabel.setForeground(Theme.DARK_BROWN);

        JButton resetButton = new JButton("Kosongkan");
        JButton saveButton = new JButton("Simpan Pesanan");
        styleButton(resetButton);
        styleButton(saveButton);
        resetButton.addActionListener(e -> resetOrder());
        saveButton.addActionListener(e -> saveOrder());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setBackground(Theme.CREAM);
        buttons.add(resetButton);
        buttons.add(saveButton);

        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(Theme.CREAM);
        bottomBar.add(totalLabel, BorderLayout.WEST);
        bottomBar.add(buttons, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);
    }

    public void loadMenu() {
        try {
            availableMenu.clear();
            menuModel.setRowCount(0);
            for (MenuItem item : service.getMenu()) {
                if (!item.isAvailable()) {
                    continue;
                }
                availableMenu.add(item);
                menuModel.addRow(new Object[]{
                        item.getName(),
                        item.getCategory(),
                        rupiah(item.getPrice()),
                        getDetail(item)
                });
            }
        } catch (RuntimeException ex) {
            showError("Gagal memuat menu", ex);
        }
    }

    public void addToOrder() {
        int row = menuTable.getSelectedRow();
        if (row == -1) {
            showInfo("Pilih dulu menu yang mau dipesan.");
            return;
        }

        MenuItem item = availableMenu.get(row);
        int quantity = (int) quantitySpinner.getValue();

        List<OrderDetail> details = currentOrder.getDetails();
        for (int i = 0; i < details.size(); i++) {
            if (details.get(i).getMenuItem().getId() == item.getId()) {
                quantity += details.get(i).getQuantity();
                currentOrder.removeDetail(i);
                break;
            }
        }

        currentOrder.addDetail(new OrderDetail(item, quantity));
        refreshCart();
    }

    public void removeFromOrder() {
        int row = cartTable.getSelectedRow();
        if (row == -1) {
            showInfo("Pilih dulu item di pesanan yang mau dihapus.");
            return;
        }
        currentOrder.removeDetail(row);
        refreshCart();
    }

    public void calculateTotal() {
        currentOrder.calculateTotal();
        totalLabel.setText("Total: " + rupiah(currentOrder.getTotal()));
    }

    public void saveOrder() {
        if (currentOrder.getDetails().isEmpty()) {
            showInfo("Pesanan masih kosong.");
            return;
        }
        try {
            service.saveOrder(currentOrder);
            JOptionPane.showMessageDialog(this,
                    "Pesanan #" + currentOrder.getId() + " berhasil disimpan.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
            resetOrder();
        } catch (RuntimeException ex) {
            showError("Gagal menyimpan pesanan", ex);
        }
    }

    public void resetOrder() {
        currentOrder = new Order();
        refreshCart();
    }

    private void refreshCart() {
        cartModel.setRowCount(0);
        for (OrderDetail detail : currentOrder.getDetails()) {
            cartModel.addRow(new Object[]{
                    detail.getMenuItem().getName(),
                    detail.getQuantity(),
                    rupiah(detail.getUnitPrice()),
                    rupiah(detail.calculateSubtotal())
            });
        }
        calculateTotal();
    }

    private String getDetail(MenuItem item) {
        if (item instanceof Food) {
            return ((Food) item).getPortion();
        } else if (item instanceof Drink) {
            return ((Drink) item).getSize();
        }
        return "";
    }

    private String rupiah(double value) {
        return "Rp " + String.format("%,.0f", value);
    }

    private DefaultTableModel createReadOnlyModel(Object[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(Theme.NORMAL);
        table.setRowHeight(28);
        table.setBackground(Theme.WHITE);
        table.setForeground(Theme.DARK_BROWN);
        table.setSelectionBackground(Theme.DUSTY_ROSE);
        table.setSelectionForeground(Theme.DARK_BROWN);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setBackground(Theme.MOCHA);
        table.getTableHeader().setForeground(Theme.WHITE);
        table.getTableHeader().setFont(Theme.NORMAL);
        return table;
    }

    private JPanel createSection(String titleText, JTable table, JPanel bottom) {
        JLabel label = new JLabel(titleText);
        label.setFont(Theme.NORMAL.deriveFont(Font.BOLD, 16f));
        label.setForeground(Theme.DARK_BROWN);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Theme.WHITE);

        JPanel section = new JPanel(new BorderLayout(0, 8));
        section.setBackground(Theme.CREAM);
        section.add(label, BorderLayout.NORTH);
        section.add(scrollPane, BorderLayout.CENTER);
        section.add(bottom, BorderLayout.SOUTH);
        return section;
    }

    private void styleButton(JButton button) {
        button.setFont(Theme.NORMAL);
        button.setBackground(Theme.MOCHA);
        button.setForeground(Theme.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
    }

    private void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String title, RuntimeException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), title, JOptionPane.ERROR_MESSAGE);
    }
}