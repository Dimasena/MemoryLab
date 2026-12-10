package view;

import controller.AppController;
import model.Deck;
import model.Library;
import model.Rating;
import model.StudySession;
import strategy.StudyStrategy;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.util.EnumMap;
import java.util.Map;

public class StudyPanel extends JPanel {
    private final AppController controller;
    private final Library library;
    private final JComboBox<Deck> deckBox = new JComboBox<>();
    private final JComboBox<StudyStrategy> modeBox;
    private final JLabel questionLabel = new JLabel("", SwingConstants.CENTER);
    private final JLabel answerLabel = new JLabel("", SwingConstants.CENTER);
    private final JButton showButton = Theme.button("Show answer  (Space)", Theme.ACCENT);
    private final Map<Rating, JButton> ratingButtons = new EnumMap<>(Rating.class);
    private final JProgressBar progress = new JProgressBar();
    private StudySession session;

    public StudyPanel(AppController controller, Library library) {
        this.controller = controller;
        this.library = library;
        modeBox = new JComboBox<>(controller.getStrategies().toArray(new StudyStrategy[0]));
        modeBox.setSelectedItem(controller.getStrategy());
        modeBox.addActionListener(e -> controller.setStrategy((StudyStrategy) modeBox.getSelectedItem()));

        setLayout(new BorderLayout(14, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        add(createTopBar(), BorderLayout.NORTH);
        add(createCard(), BorderLayout.CENTER);
        add(createBottomBar(), BorderLayout.SOUTH);
        setFocusable(true);
        bindKeys();
        showMessage("Choose a deck and press Start.", "");
    }

    private JPanel createTopBar() {
        JButton start = Theme.button("Start", Theme.ACCENT);
        start.addActionListener(e -> {
            Deck deck = (Deck) deckBox.getSelectedItem();
            if (deck != null) {
                start(deck);
            }
        });
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        top.add(Theme.label("Deck", Font.BOLD, 13, Theme.TEXT));
        top.add(deckBox);
        top.add(Theme.label("    Mode", Font.BOLD, 13, Theme.TEXT));
        top.add(modeBox);
        top.add(start);
        return top;
    }

    private JPanel createCard() {
        JPanel card = new JPanel(new GridLayout(2, 1)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(91, 75, 219, 35));
                g2.fillRoundRect(6, 8, getWidth() - 8, getHeight() - 10, 30, 30);
                g2.setColor(Theme.SURFACE);
                g2.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 10, 30, 30);
                g2.setColor(Theme.ACCENT);
                g2.fillRoundRect(40, 0, getWidth() - 88, 6, 6, 6);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(30, 40, 40, 48));
        questionLabel.setFont(Theme.font(Font.BOLD, 26));
        questionLabel.setForeground(Theme.TEXT);
        answerLabel.setFont(Theme.font(Font.PLAIN, 22));
        answerLabel.setForeground(Theme.GREEN);
        card.add(questionLabel);
        card.add(answerLabel);
        return card;
    }

    private JPanel createBottomBar() {
        showButton.addActionListener(e -> showAnswer());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttons.setOpaque(false);
        buttons.add(showButton);
        for (Rating rating : Rating.values()) {
            JButton button = Theme.button(rating.getLabel() + "  (" + rating.getKey() + ")", colorOf(rating));
            button.addActionListener(e -> rate(rating));
            ratingButtons.put(rating, button);
            buttons.add(button);
        }
        progress.setStringPainted(true);
        progress.setForeground(Theme.ACCENT);
        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(buttons, BorderLayout.CENTER);
        bottom.add(progress, BorderLayout.SOUTH);
        return bottom;
    }

    private static Color colorOf(Rating rating) {
        return switch (rating) {
            case AGAIN -> Theme.RED;
            case GOOD -> Theme.GREEN;
            case EASY -> Theme.BLUE;
        };
    }

    private void bindKeys() {
        addKey("SPACE", "show", this::showAnswer);
        for (Rating rating : Rating.values()) {
            addKey(rating.getKey(), rating.name(), () -> rate(rating));
        }
    }

    private void addKey(String key, String name, Runnable action) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(key), name);
        getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (isShowing()) {
                    action.run();
                }
            }
        });
    }

    public void refreshDecks() {
        Object selected = deckBox.getSelectedItem();
        deckBox.removeAllItems();
        for (Deck deck : library.getDecks()) {
            deckBox.addItem(deck);
        }
        if (selected != null) {
            deckBox.setSelectedItem(selected);
        }
    }

    public void start(Deck deck) {
        deckBox.setSelectedItem(deck);
        session = controller.startSession(deck);
        requestFocusInWindow();
        if (session.isFinished()) {
            session = null;
            showMessage("Nothing to review in \"" + deck.getName() + "\" today.",
                    "Come back tomorrow, or choose Cram mode.");
            return;
        }
        update();
    }

    private void showAnswer() {
        if (session != null) {
            session.showAnswer();
            update();
        }
    }

    private void rate(Rating rating) {
        if (session != null && session.isAnswerShown()) {
            controller.rate(session, rating);
            update();
        }
    }

    private void update() {
        if (session.isFinished()) {
            showMessage("Well done! Session finished.",
                    "Known: " + session.getKnown() + "   /   Again: " + session.getAgain());
            progress.setValue(progress.getMaximum());
            session = null;
            return;
        }
        questionLabel.setText(html(session.getCurrent().getQuestion()));
        answerLabel.setText(session.isAnswerShown() ? html(session.getCurrent().getAnswer()) : "?");
        showButton.setEnabled(!session.isAnswerShown());
        for (JButton button : ratingButtons.values()) {
            button.setEnabled(session.isAnswerShown());
        }
        progress.setMaximum(session.getTotal());
        progress.setValue(session.getKnown());
        progress.setString(session.getKnown() + " of " + session.getTotal() + " known   |   box "
                + session.getCurrent().getBox() + "   |   " + session.getStrategy().getName());
    }

    private void showMessage(String title, String text) {
        questionLabel.setText(html(title));
        answerLabel.setText(html(text));
        showButton.setEnabled(false);
        for (JButton button : ratingButtons.values()) {
            button.setEnabled(false);
        }
        progress.setString(" ");
    }

    private static String html(String text) {
        String safe = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<html><div style='text-align:center;width:560px'>" + safe + "</div></html>";
    }
}
