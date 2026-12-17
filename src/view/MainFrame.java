package view;

import service.CafeService;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;


public class MainFrame extends JFrame {

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private MenuPanel menuPanel;
    private OrderPanel orderPanel;
    private QueuePanel queuePanel;
    private CafeService service;

    public MainFrame() {
        setTitle("AMORETTE - Coffee Shop Management System");
        setSize(1050, 650);
        setMinimumSize(new Dimension(900, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        service = new CafeService();
        menuPanel = new MenuPanel(service);
        orderPanel = new OrderPanel(service);
        queuePanel = new QueuePanel(service);

        // ----- Area konten dengan CardLayout -----
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.add(menuPanel, "MENU");
        contentPanel.add(orderPanel, "ORDER");
        contentPanel.add(queuePanel, "QUEUE");

        // ----- Sidebar -----
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.DARK_BROWN);
        sidebar.setPreferredSize(new Dimension(200, 0));

        JLabel logo = new JLabel("<html><center>AMORETTE<br><small>cozy coffee &amp; bites</small></center></html>",
                SwingConstants.CENTER);
        logo.setFont(Theme.TITLE);
        logo.setForeground(Theme.CREAM);
        logo.setBorder(BorderFactory.createEmptyBorder(25, 10, 25, 10));
        sidebar.add(logo, BorderLayout.NORTH);

        JButton menuButton = new JButton("Kelola Menu");
        JButton orderButton = new JButton("Buat Pesanan");
        JButton queueButton = new JButton("Antrean & Riwayat");
        Theme.styleButton(menuButton);
        Theme.styleButton(orderButton);
        Theme.styleButton(queueButton);
        menuButton.addActionListener(e -> showMenu());
        orderButton.addActionListener(e -> showOrders());
        queueButton.addActionListener(e -> showQueue());

        JPanel navigation = new JPanel(new GridLayout(3, 1, 0, 10));
        navigation.setBackground(Theme.DARK_BROWN);
        navigation.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        navigation.add(menuButton);
        navigation.add(orderButton);
        navigation.add(queueButton);

        JPanel navigationWrapper = new JPanel(new BorderLayout());
        navigationWrapper.setBackground(Theme.DARK_BROWN);
        navigationWrapper.add(navigation, BorderLayout.NORTH);
        sidebar.add(navigationWrapper, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        // Thread antrean dihentikan saat jendela ditutup
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                queuePanel.stopAutoRefresh();
            }
        });

        queuePanel.startAutoRefresh();
        showMenu();
    }

    public void showMenu() {
        menuPanel.loadMenu();
        cardLayout.show(contentPanel, "MENU");
    }

    public void showOrders() {
        orderPanel.loadMenu(); // agar menu baru langsung muncul
        cardLayout.show(contentPanel, "ORDER");
    }

    public void showQueue() {
        queuePanel.loadHistory();
        cardLayout.show(contentPanel, "QUEUE");
    }
}
