package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.LayoutManager;

public final class Theme {
    public static final Color ACCENT = new Color(0x5B4BDB);
    public static final Color ACCENT_LIGHT = new Color(0xEEEBFF);
    public static final Color BACKGROUND = new Color(0xF6F6FB);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(0x1F1D2B);
    public static final Color MUTED = new Color(0x7A7890);
    public static final Color BORDER = new Color(0xE2E0EE);
    public static final Color RED = new Color(0xE5484D);
    public static final Color GREEN = new Color(0x30A46C);
    public static final Color BLUE = new Color(0x0090FF);

    private Theme() {
    }

    public static void install() {
        UIManager.put("nimbusBase", ACCENT.darker());
        UIManager.put("nimbusFocus", ACCENT);
        UIManager.put("nimbusSelectionBackground", ACCENT);
        UIManager.put("nimbusOrange", ACCENT);
        UIManager.put("control", BACKGROUND);
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if (info.getName().equals("Nimbus")) {
                    UIManager.setLookAndFeel(info.getClassName());
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException
                 | UnsupportedLookAndFeelException e) {
            System.err.println("Nimbus is not available, using the default look: " + e.getMessage());
        }
    }

    public static Font font(int style, int size) {
        return new Font(Font.SANS_SERIF, style, size);
    }

    public static JLabel label(String text, int style, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font(style, size));
        label.setForeground(color);
        return label;
    }

    public static JButton button(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(font(Font.BOLD, 13));
        button.setFocusable(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JPanel card(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(SURFACE);
        panel.setBorder(cardBorder());
        return panel;
    }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(12, 14, 12, 14));
    }
}
