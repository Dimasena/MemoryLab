package view;

import model.Card;
import model.Library;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;
import java.util.Map;

public class StatsPanel extends JPanel {
    private static final int DAYS = 7;

    private final Library library;
    private final JLabel cards = number(Theme.ACCENT);
    private final JLabel due = number(Theme.RED);
    private final JLabel learned = number(Theme.GREEN);
    private final JLabel today = number(Theme.BLUE);
    private final JLabel streak = number(new Color(0xF1A10D));
    private final BarChart boxChart = new BarChart(Theme.ACCENT);
    private final BarChart forecastChart = new BarChart(new Color(0xA898FF));

    public StatsPanel(Library library) {
        this.library = library;
        setLayout(new BorderLayout(14, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel tiles = new JPanel(new GridLayout(1, 5, 12, 0));
        tiles.setOpaque(false);
        tiles.add(tile(cards, "cards in total"));
        tiles.add(tile(due, "due today"));
        tiles.add(tile(learned, "learned (box 3+)"));
        tiles.add(tile(today, "reviews today"));
        tiles.add(tile(streak, "day streak"));

        JPanel charts = new JPanel(new GridLayout(1, 2, 12, 0));
        charts.setOpaque(false);
        charts.add(section("Cards in each Leitner box", boxChart));
        charts.add(section("Cards due in the next " + DAYS + " days", forecastChart));

        add(tiles, BorderLayout.NORTH);
        add(charts, BorderLayout.CENTER);
    }

    private static JLabel number(Color color) {
        return Theme.label("0", Font.BOLD, 30, color);
    }

    private static JPanel tile(JLabel number, String caption) {
        JPanel tile = Theme.card(new BorderLayout());
        tile.add(number, BorderLayout.CENTER);
        tile.add(Theme.label(caption, Font.PLAIN, 12, Theme.MUTED), BorderLayout.SOUTH);
        return tile;
    }

    private static JPanel section(String title, JPanel chart) {
        JPanel panel = Theme.card(new BorderLayout(0, 10));
        panel.add(Theme.label(title, Font.BOLD, 14, Theme.TEXT), BorderLayout.NORTH);
        panel.add(chart, BorderLayout.CENTER);
        return panel;
    }

    public void refresh() {
        LocalDate now = LocalDate.now();
        cards.setText(String.valueOf(library.countCards()));
        due.setText(String.valueOf(library.countDue(now)));
        learned.setText(String.valueOf(library.countLearned()));
        today.setText(String.valueOf(library.reviewsOn(now)));
        streak.setText(library.streak(now) + " days");

        Map<Integer, Integer> perBox = library.cardsPerBox();
        String[] boxLabels = new String[Card.MAX_BOX + 1];
        int[] boxValues = new int[Card.MAX_BOX + 1];
        for (int box = 0; box <= Card.MAX_BOX; box++) {
            boxLabels[box] = "Box " + box;
            boxValues[box] = perBox.get(box);
        }
        boxChart.setData(boxLabels, boxValues);

        String[] dayLabels = new String[DAYS];
        for (int i = 0; i < DAYS; i++) {
            dayLabels[i] = i == 0 ? "Today"
                    : now.plusDays(i).getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        }
        forecastChart.setData(dayLabels, library.dueForecast(now, DAYS));
    }
}
