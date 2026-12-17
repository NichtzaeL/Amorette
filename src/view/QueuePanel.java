package view;

import model.*;
import service.CafeService;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class QueuePanel extends JPanel {
    private CafeService service;
    private JTable queueTable;
    private JTable historyTable;
    private JComboBox<String> statusBox;
    private QueueRefresher refresher;
    private Thread refreshThread;

    private DefaultTableModel queueModel;
    private DefaultTableModel historyModel;

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    public QueuePanel(CafeService service) {
        this.service = service;

        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.CREAM);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel title = new JLabel("Antrean Pesanan");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.DARK_BROWN);
        add(title, BorderLayout.NORTH);

        queueModel = createReadOnlyModel(new Object[]{"No. Order", "Waktu", "Pesanan", "Total", "Status"});
        historyModel = createReadOnlyModel(new Object[]{"No. Order", "Waktu", "Pesanan", "Total"});
        queueTable = createTable(queueModel);
        historyTable = createTable(historyModel);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 0, 12));
        centerPanel.setBackground(Theme.CREAM);
        centerPanel.add(createSection("Antrean Aktif", queueTable));
        centerPanel.add(createSection("Riwayat (Selesai)", historyTable));
        add(centerPanel, BorderLayout.CENTER);

        statusBox = new JComboBox<>(new String[]{
                Order.MENUNGGU, Order.DIPROSES, Order.SIAP, Order.SELESAI});
        statusBox.setFont(Theme.NORMAL);

        JButton changeButton = new JButton("Ubah Status");
        styleButton(changeButton);
        changeButton.addActionListener(e -> changeStatus());

        JLabel statusLabel = new JLabel("Ubah status pesanan terpilih ke:");
        statusLabel.setFont(Theme.NORMAL);
        statusLabel.setForeground(Theme.DARK_BROWN);

        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        controlPanel.setBackground(Theme.CREAM);
        controlPanel.add(statusLabel);
        controlPanel.add(statusBox);
        controlPanel.add(changeButton);
        add(controlPanel, BorderLayout.SOUTH);
    }

    public void updateQueueTable(List<Order> orders) {
        int selectedId = getSelectedQueueId();

        queueModel.setRowCount(0);
        for (Order order : orders) {
            queueModel.addRow(new Object[]{
                    order.getId(),
                    order.getOrderDate().format(TIME_FORMAT),
                    summarize(order),
                    rupiah(order.getTotal()),
                    order.getStatus()
            });
        }

        if (selectedId != -1) {
            for (int row = 0; row < queueModel.getRowCount(); row++) {
                if ((int) queueModel.getValueAt(row, 0) == selectedId) {
                    queueTable.setRowSelectionInterval(row, row);
                    break;
                }
            }
        }
    }

    public void loadHistory() {
        try {
            List<Order> history = service.getOrderHistory();
            historyModel.setRowCount(0);
            for (int i = history.size() - 1; i >= 0; i--) {
                Order order = history.get(i);
                historyModel.addRow(new Object[]{
                        order.getId(),
                        order.getOrderDate().format(TIME_FORMAT),
                        summarize(order),
                        rupiah(order.getTotal())
                });
            }
        } catch (RuntimeException ex) {
            showError("Gagal memuat riwayat", ex);
        }
    }

    public void changeStatus() {
        int id = getSelectedQueueId();
        if (id == -1) {
            JOptionPane.showMessageDialog(this, "Pilih dulu pesanan di antrean aktif.",
                    "Belum ada yang dipilih", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String status = (String) statusBox.getSelectedItem();
        try {
            service.updateOrderStatus(id, status);
            updateQueueTable(service.getActiveOrders());
            loadHistory();
        } catch (RuntimeException ex) {
            showError("Gagal mengubah status", ex);
        }
    }

    public void startAutoRefresh() {
        if (refreshThread != null && refreshThread.isAlive()) {
            return; 
        }
        refresher = new QueueRefresher(this, service);
        refreshThread = new Thread(refresher);
        refreshThread.setDaemon(true); 
        refreshThread.start();
    }

    public void stopAutoRefresh() {
        if (refresher != null) {
            refresher.stop();
        }
        if (refreshThread != null) {
            refreshThread.interrupt();
        }
        refresher = null;
        refreshThread = null;
    }

    private int getSelectedQueueId() {
        int row = queueTable.getSelectedRow();
        if (row == -1) {
            return -1;
        }
        return (int) queueModel.getValueAt(row, 0);
    }

    private String summarize(Order order) {
        StringBuilder sb = new StringBuilder();
        for (OrderDetail detail : order.getDetails()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(detail.getQuantity()).append("x ").append(detail.getMenuItem().getName());
        }
        return sb.toString();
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

    private JPanel createSection(String titleText, JTable table) {
        JLabel label = new JLabel(titleText);
        label.setFont(Theme.NORMAL.deriveFont(Font.BOLD, 16f));
        label.setForeground(Theme.DARK_BROWN);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.getViewport().setBackground(Theme.WHITE);

        JPanel section = new JPanel(new BorderLayout(0, 8));
        section.setBackground(Theme.CREAM);
        section.add(label, BorderLayout.NORTH);
        section.add(scrollPane, BorderLayout.CENTER);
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

    private void showError(String title, RuntimeException ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), title, JOptionPane.ERROR_MESSAGE);
    }
}