package view;

import controller.AppController;
import model.Deck;
import model.Library;
import model.LibraryObserver;

import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.nio.file.Path;

public class MainFrame extends JFrame implements LibraryObserver {
    private final AppController controller;
    private final DecksPanel decksPanel;
    private final StudyPanel studyPanel;
    private final GardenPanel gardenPanel;
    private final StatsPanel statsPanel;
    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel status = new JLabel("Ready");

    public MainFrame(AppController controller, Library library) {
        super("MemoryLab - flashcards that remember for you");
        this.controller = controller;
        decksPanel = new DecksPanel(controller, library, this);
        studyPanel = new StudyPanel(controller, library);
        gardenPanel = new GardenPanel(library);
        statsPanel = new StatsPanel(library);

        tabs.addTab("  Decks  ", decksPanel);
        tabs.addTab("  Study  ", studyPanel);
        tabs.addTab("  Statistics  ", statsPanel);
        JScrollPane garden = new JScrollPane(gardenPanel);
        garden.setBorder(null);
        tabs.addTab("  Memory Garden  ", garden);
        tabs.setFont(Theme.font(Font.BOLD, 13));

        status.setBorder(BorderFactory.createEmptyBorder(5, 12, 5, 12));
        status.setFont(Theme.font(Font.PLAIN, 12));
        status.setForeground(Theme.MUTED);
        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        setJMenuBar(createMenu());

        library.addObserver(this);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exit();
            }
        });
        setSize(1100, 680);
        setLocationRelativeTo(null);
    }

    private JMenuBar createMenu() {
        JMenu file = new JMenu("File");
        file.add(item("Import cards into selected deck...", 'I', e -> importCards()));
        file.add(item("Export selected deck...", 'E', e -> exportDeck()));
        file.add(item("Save", 'S', e -> controller.save()));
        file.addSeparator();
        file.add(item("Exit", 'Q', e -> exit()));
        JMenu help = new JMenu("Help");
        JMenuItem how = new JMenuItem("How to use");
        how.addActionListener(e -> showInfo("""
                1. Decks: make a deck and add cards (question + answer).
                2. Study: press Space to see the answer, then 1 = Again, 2 = Good, 3 = Easy.
                3. Leitner boxes: a known card moves to a higher box and comes back later.
                4. Memory Garden: every card is a plant. Learn it and it grows into a flower."""));
        help.add(how);
        JMenuBar bar = new JMenuBar();
        bar.add(file);
        bar.add(help);
        return bar;
    }

    private JMenuItem item(String text, char key, ActionListener action) {
        JMenuItem item = new JMenuItem(text);
        int shortcut = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        item.setAccelerator(KeyStroke.getKeyStroke(key, shortcut));
        item.addActionListener(action);
        return item;
    }

    @Override
    public void libraryChanged() {
        decksPanel.refresh();
        studyPanel.refreshDecks();
        gardenPanel.refresh();
        statsPanel.refresh();
    }

    public void openStudy(Deck deck) {
        tabs.setSelectedComponent(studyPanel);
        studyPanel.start(deck);
    }

    private void importCards() {
        Deck deck = decksPanel.getSelectedDeck();
        if (deck == null) {
            showError("Select a deck first (Decks tab).");
            return;
        }
        JFileChooser chooser = new JFileChooser(new File("samples"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            controller.importInto(deck, chooser.getSelectedFile().toPath());
        }
    }

    private void exportDeck() {
        Deck deck = decksPanel.getSelectedDeck();
        if (deck == null) {
            showError("Select a deck first (Decks tab).");
            return;
        }
        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setSelectedFile(new File(deck.getName() + ".txt"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            Path file = chooser.getSelectedFile().toPath();
            controller.exportDeck(deck, file);
        }
    }

    private void exit() {
        controller.save();
        dispose();
        System.exit(0);
    }

    public void setStatus(String text) {
        status.setText(text);
    }

    public void showInfo(String text) {
        JOptionPane.showMessageDialog(this, text, "MemoryLab", JOptionPane.INFORMATION_MESSAGE);
    }

    public void showWarning(String text) {
        JOptionPane.showMessageDialog(this, text, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    public void showError(String text) {
        JOptionPane.showMessageDialog(this, text, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
