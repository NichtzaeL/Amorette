package view;

import java.awt.Color;
import java.awt.Font;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JTable;

public final class Theme {

    public static final Color CREAM = new Color(255, 248, 238);
    public static final Color WHITE = new Color(255, 255, 255);
    public static final Color DUSTY_ROSE = new Color(214, 166, 166);
    public static final Color MOCHA = new Color(150, 111, 89);
    public static final Color DARK_BROWN = new Color(92, 64, 51);

    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font NORMAL = new Font("SansSerif", Font.PLAIN, 13);

    private Theme() {
    }

    public static void styleButton(JButton button) {
        button.setBackground(MOCHA);
        button.setForeground(WHITE);
        button.setFont(NORMAL);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
    }

    public static void styleTable(JTable table) {
        table.setFont(NORMAL);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setBackground(WHITE);
        table.setSelectionBackground(DUSTY_ROSE);
        table.setSelectionForeground(DARK_BROWN);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        table.getTableHeader().setBackground(DARK_BROWN);
        table.getTableHeader().setForeground(WHITE);
    }

    public static String formatRupiah(double value) {
        return "Rp " + String.format(Locale.US, "%,.0f", value).replace(',', '.');
    }
}
