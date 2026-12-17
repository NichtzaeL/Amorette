package view;

import model.Order;
import service.CafeService;
import java.util.List;
import javax.swing.SwingUtilities;

public class QueueRefresher implements Runnable {
    private static final int INTERVAL_MS = 5000;

    private QueuePanel queuePanel;
    private CafeService service;
    private volatile boolean running = true;

    public QueueRefresher(QueuePanel queuePanel, CafeService service) {
        this.queuePanel = queuePanel;
        this.service = service;
    }

    @Override
    public void run() {
        while (running) {
            try {
                List<Order> orders = service.getActiveOrders();
                SwingUtilities.invokeLater(() -> queuePanel.updateQueueTable(orders));
            } catch (RuntimeException e) {
                System.err.println("Auto-refresh antrean gagal: " + e.getMessage());
            }

            try {
                Thread.sleep(INTERVAL_MS);
            } catch (InterruptedException e) {
                running = false;
                Thread.currentThread().interrupt();
            }
        }
    }

    public void stop() {
        running = false;
    }
}