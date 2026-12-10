package view;

import model.Card;
import model.Deck;
import model.Library;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GardenPanel extends JPanel {
    private static final int BED_HEIGHT = 140;
    private static final int PLANT_STEP = 46;
    private static final Color GREEN = new Color(60, 150, 70);
    private static final Color DRY = new Color(150, 120, 70);
    private static final Color SOIL = new Color(120, 85, 55);
    private static final Color[] PETALS = {new Color(240, 90, 120), new Color(250, 170, 40), new Color(150, 110, 230)};

    private record Spot(Rectangle area, Card card) {
    }

    private final Library library;
    private final List<Spot> spots = new ArrayList<>();

    public GardenPanel(Library library) {
        this.library = library;
        setToolTipText("");
    }

    public void refresh() {
        int maxCards = 1;
        for (Deck deck : library.getDecks()) {
            maxCards = Math.max(maxCards, deck.getCards().size());
        }
        setPreferredSize(new Dimension(Math.max(900, 60 + maxCards * PLANT_STEP),
                110 + library.getDecks().size() * BED_HEIGHT + 60));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            paintSky(g2);
            spots.clear();
            LocalDate today = LocalDate.now();
            int y = 90;
            for (Deck deck : library.getDecks()) {
                paintBed(g2, deck, y, today);
                y += BED_HEIGHT;
            }
            paintLegend(g2, y + 20);
        } finally {
            g2.dispose();
        }
    }

    private void paintSky(Graphics2D g2) {
        g2.setPaint(new GradientPaint(0, 0, new Color(190, 225, 250), 0, getHeight(), new Color(235, 248, 230)));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(new Color(255, 210, 60));
        g2.fillOval(getWidth() - 110, 15, 60, 60);
        g2.setColor(new Color(40, 60, 40));
        g2.setFont(new Font("SansSerif", Font.BOLD, 22));
        g2.drawString("Memory Garden", 30, 40);
        g2.setFont(new Font("SansSerif", Font.PLAIN, 13));
        g2.drawString("Every card is a plant. Learn it and it grows. Forget to review it and it dries out.", 30, 62);
    }

    private void paintBed(Graphics2D g2, Deck deck, int top, LocalDate today) {
        int ground = top + BED_HEIGHT - 30;
        g2.setColor(new Color(40, 60, 40));
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString(deck.getName() + "   " + deck.countLearned() + "/" + deck.getCards().size() + " learned", 30, top + 14);
        g2.setColor(SOIL);
        g2.fillRoundRect(20, ground, Math.max(200, 20 + deck.getCards().size() * PLANT_STEP), 14, 10, 10);
        int x = 45;
        for (Card card : deck.getCards()) {
            paintPlant(g2, x, ground, card, today);
            spots.add(new Spot(new Rectangle(x - 20, ground - 75, 40, 85), card));
            x += PLANT_STEP;
        }
    }

    private void paintPlant(Graphics2D g2, int x, int ground, Card card, LocalDate today) {
        boolean dry = card.isForgotten(today);
        Color leaf = dry ? DRY : GREEN;
        int box = card.getBox();
        if (box == 0) {
            g2.setColor(dry ? DRY : new Color(110, 75, 40));
            g2.fillOval(x - 5, ground - 6, 10, 8);
            return;
        }
        int height = 12 + box * 11;
        g2.setColor(leaf);
        g2.setStroke(new BasicStroke(3));
        g2.drawLine(x, ground, x, ground - height);
        g2.fillOval(x - 12, ground - height / 2 - 4, 12, 7);
        g2.fillOval(x, ground - height / 2 - 8, 12, 7);
        if (box >= 3 && box < Card.MAX_BOX) {
            g2.fillOval(x - 11, ground - height - 10, 22, 20);
        }
        if (box == Card.MAX_BOX) {
            g2.setColor(dry ? DRY : PETALS[Math.abs(card.getQuestion().hashCode()) % PETALS.length]);
            for (int i = 0; i < 5; i++) {
                double angle = Math.toRadians(i * 72);
                int px = x + (int) (Math.cos(angle) * 8);
                int py = ground - height + (int) (Math.sin(angle) * 8);
                g2.fillOval(px - 6, py - 6, 12, 12);
            }
            g2.setColor(new Color(255, 220, 70));
            g2.fillOval(x - 4, ground - height - 4, 8, 8);
        }
    }

    private void paintLegend(Graphics2D g2, int y) {
        Map<Integer, Integer> perBox = library.cardsPerBox();
        int seeds = perBox.get(0);
        int sprouts = perBox.get(1) + perBox.get(2);
        int bushes = perBox.get(3) + perBox.get(4);
        int flowers = perBox.get(Card.MAX_BOX);
        g2.setColor(new Color(40, 60, 40));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
        g2.drawString("Seeds (box 0): " + seeds + "     Sprouts (box 1-2): " + sprouts
                + "     Bushes (box 3-4): " + bushes + "     Flowers (box 5): " + flowers, 30, y);
    }

    @Override
    public String getToolTipText(MouseEvent event) {
        for (Spot spot : spots) {
            if (spot.area().contains(event.getPoint())) {
                Card card = spot.card();
                return card.getQuestion() + "  |  box " + card.getBox() + "  |  next: " + card.getNextReview();
            }
        }
        return null;
    }
}
