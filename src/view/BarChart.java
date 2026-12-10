package view;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class BarChart extends JPanel {
    private final Color color;
    private String[] labels = new String[0];
    private int[] values = new int[0];

    public BarChart(Color color) {
        this.color = color;
        setOpaque(false);
        setPreferredSize(new Dimension(400, 200));
    }

    public void setData(String[] labels, int[] values) {
        this.labels = labels.clone();
        this.values = values.clone();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (values.length == 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setFont(Theme.font(Font.PLAIN, 11));
            FontMetrics fm = g2.getFontMetrics();
            int max = 1;
            for (int value : values) {
                max = Math.max(max, value);
            }
            int bottom = getHeight() - 22;
            int chartHeight = bottom - 22;
            int slot = getWidth() / values.length;
            int barWidth = Math.max(8, slot - 16);
            for (int i = 0; i < values.length; i++) {
                int x = i * slot + (slot - barWidth) / 2;
                int height = (int) Math.round(values[i] / (double) max * chartHeight);
                g2.setColor(color);
                g2.fillRoundRect(x, bottom - height, barWidth, Math.max(height, 2), 8, 8);
                g2.setColor(Theme.TEXT);
                String value = String.valueOf(values[i]);
                g2.drawString(value, x + (barWidth - fm.stringWidth(value)) / 2, bottom - height - 5);
                g2.setColor(Theme.MUTED);
                g2.drawString(labels[i], x + (barWidth - fm.stringWidth(labels[i])) / 2, bottom + 16);
            }
        } finally {
            g2.dispose();
        }
    }
}
