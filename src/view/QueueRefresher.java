package view;

import model.*;
import service.CafeService;
import java.util.List;
import javax.swing.SwingUtilities;

public class QueueRefresher implements Runnable {

    private static final int INTERVAL_MS = 5000; // 5 detik

    private QueuePanel queuePanel;
    private CafeService service;
    private volatile boolean running;

    public QueueRefresher(QueuePanel queuePanel, CafeService service) {
        this.queuePanel = queuePanel;
        this.service = service;
        this.running = true;
    }

    @Override
    public void run() {
        while (running) {
            try {
                List<Order> orders = service.getActiveOrders();
                SwingUtilities.invokeLater(() -> queuePanel.updateQueueTable(orders));
            } catch (RuntimeException e) {
                // Database sedang bermasalah, coba lagi pada putaran berikutnya
                System.out.println("Gagal memuat antrean: " + e.getMessage());
            }

            try {
                Thread.sleep(INTERVAL_MS);
            } catch (InterruptedException e) {
                running = false;
            }
        }
    }

    public void stop() {
        running = false;
    }
}
