package util;

import model.Card;
import model.Deck;
import model.Library;
import strategy.LeitnerStrategy;

import java.time.LocalDate;

public final class DemoData {
    private static final String[][] JAVA = {
            {"What does the Observer pattern do?", "A subject keeps a list of observers and tells them when it changes."},
            {"What does the Strategy pattern do?", "Puts each algorithm in its own class behind one interface, so they can be swapped."},
            {"What is a Singleton?", "A class with a private constructor and one shared instance from getInstance()."},
            {"MVC stands for?", "Model (data + logic), View (windows), Controller (handles user actions)."},
            {"HashMap vs ArrayList for lookup by key?", "HashMap: O(1) on average. ArrayList: O(n) search."},
            {"Why a TreeMap?", "It keeps its keys sorted."},
            {"Checked vs unchecked exception?", "Checked must be caught or declared (IOException). Unchecked extend RuntimeException."},
            {"Why try-with-resources?", "It closes the file automatically, even when an exception happens."},
            {"Why SwingWorker?", "Slow work runs in the background, so the window does not freeze."},
            {"Which thread may update Swing components?", "Only the Event Dispatch Thread."}
    };
    private static final String[][] SPANISH = {
            {"hello", "hola"}, {"thank you", "gracias"}, {"please", "por favor"}, {"water", "agua"},
            {"house", "casa"}, {"dog", "perro"}, {"cat", "gato"}, {"book", "libro"},
            {"friend", "amigo"}, {"good morning", "buenos días"}
    };
    private static final String[][] CAPITALS = {
            {"Capital of Kazakhstan", "Astana"}, {"Capital of Japan", "Tokyo"}, {"Capital of Canada", "Ottawa"},
            {"Capital of Australia", "Canberra"}, {"Capital of Brazil", "Brasília"}, {"Capital of Turkey", "Ankara"},
            {"Capital of Germany", "Berlin"}, {"Capital of Egypt", "Cairo"}, {"Capital of South Korea", "Seoul"},
            {"Capital of Uzbekistan", "Tashkent"}
    };
    private static final int[] BOXES = {0, 1, 3, 5, 2, 4, 1, 5, 0, 3};
    private static final int[] DAYS_AGO = {0, 1, 1, 6, 9, 2, 0, 3, 0, 4};

    private DemoData() {
    }

    public static Library create() {
        Library library = new Library();
        addDeck(library, "Java OOP Endterm", JAVA, 0);
        addDeck(library, "Spanish A1", SPANISH, 3);
        addDeck(library, "World Capitals", CAPITALS, 6);
        int[] pastReviews = {14, 9, 21, 0, 12, 7};
        for (int i = 0; i < pastReviews.length; i++) {
            if (pastReviews[i] > 0) {
                library.loadHistory(LocalDate.now().minusDays(i + 1), pastReviews[i]);
            }
        }
        return library;
    }

    private static void addDeck(Library library, String name, String[][] cards, int shift) {
        Deck deck = new Deck(name);
        LocalDate today = LocalDate.now();
        for (int i = 0; i < cards.length; i++) {
            int box = BOXES[(i + shift) % BOXES.length];
            int ago = DAYS_AGO[(i + shift) % DAYS_AGO.length];
            LocalDate next = today.minusDays(ago).plusDays(box == 0 ? 0 : LeitnerStrategy.daysForBox(box) - 1);
            deck.addCard(new Card(cards[i][0], cards[i][1], box, next));
        }
        library.loadDeck(deck);
    }
}
