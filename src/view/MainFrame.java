package view;

import service.CafeService;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private MenuPanel menuPanel;
    private OrderPanel orderPanel;
    private QueuePanel queuePanel;
    private CafeService service;

    private static final String CARD_MENU = "MENU";
    private static final String CARD_ORDER = "ORDER";
    private static final String CARD_QUEUE = "QUEUE";

    public MainFrame() {
        service = new CafeService();

        setTitle("Amorette Cafe");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        navPanel.setBackground(Theme.MOCHA);

        JLabel brand = new JLabel("Amorette");
        brand.setFont(Theme.TITLE);
        brand.setForeground(Theme.WHITE);
        brand.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 20));

        navPanel.add(brand);
        navPanel.add(createNavButton("Menu", this::showMenu));
        navPanel.add(createNavButton("Pesan", this::showOrders));
        navPanel.add(createNavButton("Antrean", this::showQueue));
        add(navPanel, BorderLayout.NORTH);

        menuPanel = new MenuPanel(service);
        orderPanel = new OrderPanel(service);
        queuePanel = new QueuePanel(service);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.add(menuPanel, CARD_MENU);
        contentPanel.add(orderPanel, CARD_ORDER);
        contentPanel.add(queuePanel, CARD_QUEUE);
        add(contentPanel, BorderLayout.CENTER);
    }

    public void showMenu() {
        queuePanel.stopAutoRefresh();
        menuPanel.loadMenu();
        cardLayout.show(contentPanel, CARD_MENU);
    }

    public void showOrders() {
        queuePanel.stopAutoRefresh();
        orderPanel.loadMenu();
        cardLayout.show(contentPanel, CARD_ORDER);
    }

    public void showQueue() {
        queuePanel.loadHistory();
        queuePanel.startAutoRefresh();
        cardLayout.show(contentPanel, CARD_QUEUE);
    }

    private JButton createNavButton(String text, Runnable action) {
        JButton button = new JButton(text);
        button.setFont(Theme.NORMAL);
        button.setBackground(Theme.DUSTY_ROSE);
        button.setForeground(Theme.DARK_BROWN);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        button.addActionListener(e -> action.run());
        return button;
    }
}