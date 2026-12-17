package view;

import model.*;
import service.CafeService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman antrean pesanan (atas) dan riwayat pesanan selesai (bawah).
 * Penanggung jawab: Yola
 *
 * Tabel antrean diperbarui otomatis oleh QueueRefresher yang berjalan
 * di thread terpisah.
 * Konsep: GUI (extends JPanel) dan Multithreading.
 */
public class QueuePanel extends JPanel {

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private CafeService service;
    private JTable queueTable;
    private JTable historyTable;
    private JComboBox<String> statusBox;
    private QueueRefresher refresher;
    private Thread refreshThread;

    private DefaultTableModel queueModel;
    private DefaultTableModel historyModel;
    private List<Order> activeOrders = new ArrayList<>();

    public QueuePanel(CafeService service) {
        this.service = service;

        setLayout(new BorderLayout(10, 10));
        setBackground(Theme.CREAM);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Antrean dan Riwayat Pesanan");
        title.setFont(Theme.TITLE);
        title.setForeground(Theme.DARK_BROWN);
        add(title, BorderLayout.NORTH);

        String[] columns = {"No. Pesanan", "Waktu", "Item", "Total", "Status"};

        // ----- Antrean (atas) -----
        queueModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        queueTable = new JTable(queueModel);
        Theme.styleTable(queueTable);
        setColumnWidths(queueTable);

        statusBox = new JComboBox<>(new String[]{"Menunggu", "Diproses", "Siap", "Selesai"});
        JButton changeButton = new JButton("Ubah Status");
        Theme.styleButton(changeButton);
        changeButton.addActionListener(e -> changeStatus());

        JPanel queueButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        queueButtons.setBackground(Theme.CREAM);
        queueButtons.add(new JLabel("Status baru:"));
        queueButtons.add(statusBox);
        queueButtons.add(changeButton);
        queueButtons.add(new JLabel("  (antrean diperbarui otomatis setiap 5 detik)"));

        JPanel queueSection = new JPanel(new BorderLayout(5, 5));
        queueSection.setBackground(Theme.CREAM);
        queueSection.setBorder(BorderFactory.createTitledBorder("Antrean Aktif"));
        queueSection.add(new JScrollPane(queueTable), BorderLayout.CENTER);
        queueSection.add(queueButtons, BorderLayout.SOUTH);

        // ----- Riwayat (bawah) -----
        historyModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        historyTable = new JTable(historyModel);
        Theme.styleTable(historyTable);
        setColumnWidths(historyTable);

        JPanel historySection = new JPanel(new BorderLayout(5, 5));
        historySection.setBackground(Theme.CREAM);
        historySection.setBorder(BorderFactory.createTitledBorder("Riwayat Pesanan Selesai"));
        historySection.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        JPanel center = new JPanel(new GridLayout(2, 1, 0, 10));
        center.setBackground(Theme.CREAM);
        center.add(queueSection);
        center.add(historySection);
        add(center, BorderLayout.CENTER);
    }

    // Dipanggil oleh QueueRefresher melalui SwingUtilities.invokeLater
    public void updateQueueTable(List<Order> orders) {
        // Simpan baris yang sedang dipilih agar pilihan tidak hilang saat tabel diperbarui
        int selectedId = -1;
        int row = queueTable.getSelectedRow();
        if (row != -1) {
            selectedId = activeOrders.get(row).getId();
        }

        activeOrders = orders;
        fillTable(queueModel, orders);

        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getId() == selectedId) {
                queueTable.setRowSelectionInterval(i, i);
            }
        }
    }

    public void loadHistory() {
        try {
            fillTable(historyModel, service.getOrderHistory());
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void changeStatus() {
        int row = queueTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih pesanan di tabel antrean terlebih dahulu.");
            return;
        }
        Order order = activeOrders.get(row);
        String newStatus = (String) statusBox.getSelectedItem();
        try {
            service.updateOrderStatus(order.getId(), newStatus);
            // Langsung segarkan tanpa menunggu putaran thread berikutnya
            updateQueueTable(service.getActiveOrders());
            loadHistory();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void startAutoRefresh() {
        if (refreshThread != null && refreshThread.isAlive()) {
            return; // thread sudah berjalan
        }
        refresher = new QueueRefresher(this, service);
        refreshThread = new Thread(refresher);
        refreshThread.setDaemon(true); // thread ikut berhenti saat aplikasi ditutup
        refreshThread.start();
    }

    public void stopAutoRefresh() {
        if (refresher != null) {
            refresher.stop();
            refreshThread.interrupt();
        }
    }

    // Kolom Item dibuat paling lebar karena berisi ringkasan pesanan
    private void setColumnWidths(JTable table) {
        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(360);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
    }

    private void fillTable(DefaultTableModel model, List<Order> orders) {
        model.setRowCount(0);
        for (Order o : orders) {
            model.addRow(new Object[]{
                "#" + o.getId(),
                o.getOrderDate().format(TIME_FORMAT),
                o.getItemSummary(),
                Theme.formatRupiah(o.getTotal()),
                o.getStatus()
            });
        }
    }
}
