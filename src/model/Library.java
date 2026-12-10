package model;

import exceptions.InvalidInputException;
import strategy.StudyStrategy;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Pattern: Observer (this class is the subject)
public class Library {
    public static final int MAX_TEXT = 200;

    private final Map<String, Deck> decks = new LinkedHashMap<>();
    private final List<LibraryObserver> observers = new ArrayList<>();
    private final TreeMap<LocalDate, Integer> history = new TreeMap<>();

    public void addObserver(LibraryObserver observer) {
        observers.add(observer);
    }

    private void notifyObservers() {
        for (LibraryObserver observer : observers) {
            observer.libraryChanged();
        }
    }

    public Collection<Deck> getDecks() {
        return Collections.unmodifiableCollection(decks.values());
    }

    public Deck getDeck(String name) {
        return decks.get(name);
    }

    public Deck addDeck(String name) throws InvalidInputException {
        String clean = cleanText(name, "Deck name");
        if (decks.containsKey(clean)) {
            throw new InvalidInputException("A deck called \"" + clean + "\" already exists.");
        }
        Deck deck = new Deck(clean);
        decks.put(clean, deck);
        notifyObservers();
        return deck;
    }

    public void loadDeck(Deck deck) {
        decks.put(deck.getName(), deck);
    }

    public void removeDeck(Deck deck) {
        decks.remove(deck.getName());
        notifyObservers();
    }

    public Card addCard(Deck deck, String question, String answer) throws InvalidInputException {
        String q = cleanText(question, "Question");
        String a = cleanText(answer, "Answer");
        if (deck.hasQuestion(q, null)) {
            throw new InvalidInputException("This deck already has the question \"" + q + "\".");
        }
        Card card = new Card(q, a);
        deck.addCard(card);
        notifyObservers();
        return card;
    }

    public void editCard(Deck deck, Card card, String question, String answer) throws InvalidInputException {
        String q = cleanText(question, "Question");
        String a = cleanText(answer, "Answer");
        if (deck.hasQuestion(q, card)) {
            throw new InvalidInputException("This deck already has the question \"" + q + "\".");
        }
        card.setText(q, a);
        notifyObservers();
    }

    public void removeCard(Deck deck, Card card) {
        deck.removeCard(card);
        notifyObservers();
    }

    public void rate(Card card, Rating rating, StudyStrategy strategy, LocalDate today) {
        strategy.applyRating(card, rating, today);
        history.merge(today, 1, Integer::sum);
        notifyObservers();
    }

    public void replaceWith(Library other) {
        decks.clear();
        decks.putAll(other.decks);
        history.clear();
        history.putAll(other.history);
        notifyObservers();
    }

    public void loadHistory(LocalDate day, int reviews) {
        history.put(day, reviews);
    }

    public Map<LocalDate, Integer> getHistory() {
        return Collections.unmodifiableMap(history);
    }

    public int reviewsOn(LocalDate day) {
        return history.getOrDefault(day, 0);
    }

    public int streak(LocalDate today) {
        LocalDate day = reviewsOn(today) > 0 ? today : today.minusDays(1);
        int streak = 0;
        while (reviewsOn(day) > 0) {
            streak++;
            day = day.minusDays(1);
        }
        return streak;
    }

    public int[] dueForecast(LocalDate today, int days) {
        int[] counts = new int[days];
        for (Deck deck : decks.values()) {
            for (Card card : deck.getCards()) {
                int inDays = (int) Math.max(0, ChronoUnit.DAYS.between(today, card.getNextReview()));
                if (inDays < days) {
                    counts[inDays]++;
                }
            }
        }
        return counts;
    }

    public int countLearned() {
        int count = 0;
        for (Deck deck : decks.values()) {
            count += deck.countLearned();
        }
        return count;
    }

    public Map<Integer, Integer> cardsPerBox() {
        Map<Integer, Integer> result = new TreeMap<>();
        for (int box = 0; box <= Card.MAX_BOX; box++) {
            result.put(box, 0);
        }
        for (Deck deck : decks.values()) {
            for (Card card : deck.getCards()) {
                result.merge(card.getBox(), 1, Integer::sum);
            }
        }
        return result;
    }

    public int countCards() {
        int count = 0;
        for (Deck deck : decks.values()) {
            count += deck.getCards().size();
        }
        return count;
    }

    public int countDue(LocalDate today) {
        int count = 0;
        for (Deck deck : decks.values()) {
            count += deck.countDue(today);
        }
        return count;
    }

    private static String cleanText(String text, String field) throws InvalidInputException {
        String clean = text == null ? "" : text.replace('\t', ' ').replace('\n', ' ').trim();
        if (clean.isEmpty()) {
            throw new InvalidInputException(field + " cannot be empty.");
        }
        if (clean.length() > MAX_TEXT) {
            throw new InvalidInputException(field + " is too long (max " + MAX_TEXT + " characters).");
        }
        return clean;
    }
}
