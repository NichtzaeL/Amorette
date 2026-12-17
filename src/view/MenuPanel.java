package view;

import model.*;
import service.CafeService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class MenuPanel extends JPanel {
    private CafeService service;
    private JTable menuTable;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;

    private DefaultTableModel tableModel;

    private static final int COL_ID = 0;
    private static final int COL_NAME = 1;
    private static final int COL_CATEGORY = 2;
    private static final int COL_PRICE = 3;
    private static final int COL_DETAIL = 4;
    private static final int COL_AVAILABLE = 5;

    public MenuPanel(CafeService service) {
        this.service = service;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.CREAM);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Kelola Menu");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.DARK_BROWN);
        title.setAlignmentX(LEFT_ALIGNMENT);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Nama", "Kategori", "Harga", "Porsi / Ukuran", "Tersedia"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == COL_AVAILABLE;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return column == COL_AVAILABLE ? Boolean.class : Object.class;
            }
        };

        menuTable = new JTable(tableModel);
        menuTable.setFont(Theme.NORMAL);
        menuTable.setRowHeight(28);
        menuTable.setBackground(Theme.WHITE);
        menuTable.setForeground(Theme.DARK_BROWN);
        menuTable.setSelectionBackground(Theme.DUSTY_ROSE);
        menuTable.setSelectionForeground(Theme.DARK_BROWN);
        menuTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        menuTable.getTableHeader().setBackground(Theme.MOCHA);
        menuTable.getTableHeader().setForeground(Theme.WHITE);
        menuTable.getTableHeader().setFont(Theme.NORMAL);

        tableModel.addTableModelListener(e -> {
            if (e.getColumn() == COL_AVAILABLE) {
                updateAvailability();
            }
        });

        JScrollPane scrollPane = new JScrollPane(menuTable);
        scrollPane.getViewport().setBackground(Theme.WHITE);
        scrollPane.setAlignmentX(LEFT_ALIGNMENT);

        addButton = new JButton("Tambah");
        editButton = new JButton("Ubah");
        deleteButton = new JButton("Hapus");
        styleButton(addButton);
        styleButton(editButton);
        styleButton(deleteButton);

        addButton.addActionListener(e -> addMenu());
        editButton.addActionListener(e -> editMenu());
        deleteButton.addActionListener(e -> deleteMenu());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
        buttonPanel.setBackground(Theme.CREAM);
        buttonPanel.add(addButton);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(editButton);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(deleteButton);
        buttonPanel.setAlignmentX(LEFT_ALIGNMENT);
        buttonPanel.setMaximumSize(buttonPanel.getPreferredSize());

        add(title);
        add(Box.createVerticalStrut(10));
        add(scrollPane);
        add(Box.createVerticalStrut(10));
        add(buttonPanel);

        loadMenu();
    }

    public void loadMenu() {
        try {
            tableModel.setRowCount(0);
            for (MenuItem item : service.getMenu()) {
                tableModel.addRow(new Object[]{
                        item.getId(),
                        item.getName(),
                        item.getCategory(),
                        "Rp " + String.format("%,.0f", item.getPrice()),
                        getDetail(item),
                        item.isAvailable()
                });
            }
        } catch (RuntimeException ex) {
            showError("Gagal memuat menu", ex);
        }
    }

    public void addMenu() {
        MenuItem newItem = showItemDialog(null);
        if (newItem == null) {
            return; 
        }
        try {
            service.addMenu(newItem);
            loadMenu();
        } catch (RuntimeException ex) {
            showError("Gagal menambah menu", ex);
        }
    }

    public void editMenu() {
        int row = menuTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih dulu menu yang mau diubah.",
                    "Belum ada yang dipilih", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(row, COL_ID);
        try {
            MenuItem existing = findMenuById(id);
            if (existing == null) {
                loadMenu();
                return;
            }
            MenuItem updated = showItemDialog(existing);
            if (updated == null) {
                return;
            }
            service.updateMenu(updated);
            loadMenu();
        } catch (RuntimeException ex) {
            showError("Gagal mengubah menu", ex);
        }
    }

    public void deleteMenu() {
        int row = menuTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih dulu menu yang mau dihapus.",
                    "Belum ada yang dipilih", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int id = (int) tableModel.getValueAt(row, COL_ID);
        String name = (String) tableModel.getValueAt(row, COL_NAME);

        int answer = JOptionPane.showConfirmDialog(this,
                "Yakin mau menghapus \"" + name + "\"?",
                "Konfirmasi hapus", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            service.deleteMenu(id);
            loadMenu();
        } catch (RuntimeException ex) {
            showError("Gagal menghapus menu", ex);
        }
    }

    public void updateAvailability() {
        int row = menuTable.getSelectedRow();
        if (row == -1) {
            return;
        }

        int id = (int) tableModel.getValueAt(row, COL_ID);
        boolean available = (boolean) tableModel.getValueAt(row, COL_AVAILABLE);

        try {
            service.updateAvailability(id, available);
        } catch (RuntimeException ex) {
            showError("Gagal mengubah ketersediaan", ex);
            SwingUtilities.invokeLater(this::loadMenu);
        }
    }

    // ---------------------------------------------------------------
    // Method bantu (private): hanya dipakai di dalam kelas ini.
    // ---------------------------------------------------------------
    private String getDetail(MenuItem item) {
        if (item instanceof Food) {
            return ((Food) item).getPortion();
        } else if (item instanceof Drink) {
            return ((Drink) item).getSize();
        }
        return "";
    }

    private MenuItem findMenuById(int id) {
        for (MenuItem item : service.getMenu()) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null;
    }

    private MenuItem createItem(int id, String name, double price, boolean available,
                                String category, String detail) {
        if ("Drink".equals(category)) {
            return new Drink(id, name, price, available, detail);
        }
        return new Food(id, name, price, available, detail);
    }

    private MenuItem showItemDialog(MenuItem existing) {
        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JComboBox<String> categoryBox = new JComboBox<>(new String[]{"Food", "Drink"});
        JTextField detailField = new JTextField();
        JCheckBox availableBox = new JCheckBox("Tersedia", true);

        if (existing != null) {
            nameField.setText(existing.getName());
            double p = existing.getPrice();
            priceField.setText(p % 1 == 0 ? String.valueOf((long) p) : String.valueOf(p));
            categoryBox.setSelectedItem(existing.getCategory());
            detailField.setText(getDetail(existing));
            availableBox.setSelected(existing.isAvailable());
        }

        Object[] form = {
                "Nama:", nameField,
                "Kategori:", categoryBox,
                "Harga (angka):", priceField,
                "Porsi / Ukuran:", detailField,
                availableBox
        };

        String dialogTitle = (existing == null) ? "Tambah Menu" : "Ubah Menu";
        int result = JOptionPane.showConfirmDialog(this, form, dialogTitle,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }

        String name = nameField.getText().trim();
        String detail = detailField.getText().trim();
        if (name.isEmpty()) {
            showMessage("Nama tidak boleh kosong.");
            return null;
        }

        double price;
        try {
            price = Double.parseDouble(priceField.getText().trim());
        } catch (NumberFormatException ex) {
            showMessage("Harga harus berupa angka, contoh: 25000");
            return null;
        }
        if (price <= 0) {
            showMessage("Harga harus lebih dari 0.");
            return null;
        }

        int id = (existing == null) ? 0 : existing.getId();
        String category = (String) categoryBox.getSelectedItem();
        return createItem(id, name, price, availableBox.isSelected(), category, detail);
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

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "Input tidak valid", JOptionPane.WARNING_MESSAGE);
    }

    private void showError(String title, RuntimeException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), title, JOptionPane.ERROR_MESSAGE);
    }
}