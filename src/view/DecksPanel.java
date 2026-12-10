package view;

import controller.AppController;
import model.Card;
import model.Deck;
import model.Library;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class DecksPanel extends JPanel {
    private static final String[] COLUMNS = {"Question", "Answer", "Box", "Next review"};

    private final AppController controller;
    private final Library library;
    private final MainFrame frame;
    private final DefaultListModel<Deck> deckModel = new DefaultListModel<>();
    private final JList<Deck> deckList = new JList<>(deckModel);
    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField search = new JTextField(20);
    private final JLabel deckTitle = Theme.label(" ", Font.BOLD, 22, Theme.TEXT);
    private final JLabel deckInfo = Theme.label(" ", Font.PLAIN, 13, Theme.MUTED);
    private final List<Card> shownCards = new ArrayList<>();
    private boolean refreshing;

    public DecksPanel(AppController controller, Library library, MainFrame frame) {
        this.controller = controller;
        this.library = library;
        this.frame = frame;
        setLayout(new BorderLayout(14, 14));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        add(createDeckSide(), BorderLayout.WEST);
        add(createCardSide(), BorderLayout.CENTER);
    }

    private JPanel createDeckSide() {
        deckList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        deckList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                Deck deck = (Deck) value;
                String text = "<html><b>" + deck.getName() + "</b><br><font color='#7A7890'>"
                        + deck.getCards().size() + " cards &middot; " + deck.countDue(LocalDate.now()) + " due</font></html>";
                super.getListCellRendererComponent(list, text, index, selected, focus);
                setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
                setBackground(selected ? Theme.ACCENT_LIGHT : Theme.SURFACE);
                setForeground(Theme.TEXT);
                return this;
            }
        });
        deckList.addListSelectionListener(e -> {
            if (!refreshing && !e.getValueIsAdjusting()) {
                showCards();
            }
        });

        JButton newDeck = Theme.button("+ New deck", Theme.ACCENT);
        JButton deleteDeck = Theme.button("Delete", Theme.RED);
        newDeck.addActionListener(e -> newDeck());
        deleteDeck.addActionListener(e -> deleteDeck());
        JPanel buttons = new JPanel(new GridLayout(1, 2, 6, 0));
        buttons.add(newDeck);
        buttons.add(deleteDeck);

        buttons.setOpaque(false);
        JPanel side = Theme.card(new BorderLayout(0, 10));
        side.add(Theme.label("My decks", Font.BOLD, 16, Theme.TEXT), BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(deckList);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        scroll.setPreferredSize(new Dimension(240, 300));
        side.add(scroll, BorderLayout.CENTER);
        side.add(buttons, BorderLayout.SOUTH);
        return side;
    }

    private JPanel createCardSide() {
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                showCards();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                showCards();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                showCards();
            }
        });
        JPanel titles = new JPanel(new GridLayout(2, 1));
        titles.setOpaque(false);
        titles.add(deckTitle);
        titles.add(deckInfo);
        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchBox.setOpaque(false);
        searchBox.add(Theme.label("Search", Font.PLAIN, 13, Theme.MUTED));
        searchBox.add(search);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(titles, BorderLayout.CENTER);
        top.add(searchBox, BorderLayout.EAST);

        table.setRowHeight(28);
        table.setShowGrid(false);
        table.setSelectionBackground(Theme.ACCENT_LIGHT);
        table.setSelectionForeground(Theme.TEXT);
        table.getTableHeader().setFont(Theme.font(Font.BOLD, 12));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(2).setMaxWidth(50);
        table.getColumnModel().getColumn(3).setMinWidth(105);
        table.getColumnModel().getColumn(3).setMaxWidth(105);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editCard();
                }
            }
        });
        table.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE || e.getKeyCode() == KeyEvent.VK_BACK_SPACE) {
                    deleteCard();
                }
            }
        });

        JButton add = Theme.button("+ Add card", Theme.ACCENT);
        JButton edit = Theme.button("Edit", Theme.BLUE);
        JButton delete = Theme.button("Delete", Theme.RED);
        JButton study = Theme.button("Study this deck  >", Theme.GREEN);
        add.addActionListener(e -> addCard());
        edit.addActionListener(e -> editCard());
        delete.addActionListener(e -> deleteCard());
        study.addActionListener(e -> {
            Deck deck = getSelectedDeck();
            if (deck != null) {
                frame.openStudy(deck);
            }
        });
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bottom.setOpaque(false);
        bottom.add(add);
        bottom.add(edit);
        bottom.add(delete);
        bottom.add(study);

        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        tableScroll.getViewport().setBackground(Theme.SURFACE);
        JPanel side = Theme.card(new BorderLayout(0, 12));
        side.add(top, BorderLayout.NORTH);
        side.add(tableScroll, BorderLayout.CENTER);
        side.add(bottom, BorderLayout.SOUTH);
        return side;
    }

    public Deck getSelectedDeck() {
        return deckList.getSelectedValue();
    }

    public void refresh() {
        Deck selected = getSelectedDeck();
        refreshing = true;
        deckModel.clear();
        for (Deck deck : library.getDecks()) {
            deckModel.addElement(deck);
        }
        if (selected != null && deckModel.contains(selected)) {
            deckList.setSelectedValue(selected, true);
        } else if (!deckModel.isEmpty()) {
            deckList.setSelectedIndex(0);
        }
        refreshing = false;
        showCards();
    }

    private void showCards() {
        tableModel.setRowCount(0);
        shownCards.clear();
        Deck deck = getSelectedDeck();
        if (deck == null) {
            deckTitle.setText("No deck yet");
            deckInfo.setText("Press \"+ New deck\" to start.");
            return;
        }
        String text = search.getText().trim().toLowerCase();
        for (Card card : deck.getCards()) {
            if (card.getQuestion().toLowerCase().contains(text) || card.getAnswer().toLowerCase().contains(text)) {
                shownCards.add(card);
                tableModel.addRow(new Object[]{card.getQuestion(), card.getAnswer(), card.getBox(), card.getNextReview()});
            }
        }
        deckTitle.setText(deck.getName());
        deckInfo.setText(deck.getCards().size() + " cards  ·  " + deck.countDue(LocalDate.now()) + " due today  ·  "
                + deck.countLearned() + " learned");
    }

    private Card getSelectedCard() {
        int row = table.getSelectedRow();
        return row < 0 ? null : shownCards.get(row);
    }

    private void newDeck() {
        String name = JOptionPane.showInputDialog(this, "Name of the new deck:");
        if (name != null) {
            controller.addDeck(name);
        }
    }

    private void deleteDeck() {
        Deck deck = getSelectedDeck();
        if (deck == null) {
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete \"" + deck.getName() + "\" and all its cards?",
                "Delete deck", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) {
            controller.deleteDeck(deck);
        }
    }

    private void addCard() {
        Deck deck = getSelectedDeck();
        if (deck == null) {
            frame.showError("Create or select a deck first.");
            return;
        }
        String[] input = CardDialog.ask(this, "New card", "", "");
        while (input != null && !controller.addCard(deck, input[0], input[1])) {
            input = CardDialog.ask(this, "New card", input[0], input[1]);
        }
    }

    private void editCard() {
        Deck deck = getSelectedDeck();
        Card card = getSelectedCard();
        if (deck == null || card == null) {
            return;
        }
        String[] input = CardDialog.ask(this, "Edit card", card.getQuestion(), card.getAnswer());
        while (input != null && !controller.editCard(deck, card, input[0], input[1])) {
            input = CardDialog.ask(this, "Edit card", input[0], input[1]);
        }
    }

    private void deleteCard() {
        Deck deck = getSelectedDeck();
        Card card = getSelectedCard();
        if (deck != null && card != null) {
            controller.deleteCard(deck, card);
        }
    }
}
