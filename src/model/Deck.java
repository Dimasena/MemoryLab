package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {
    private final String name;
    private final List<Card> cards = new ArrayList<>();

    public Deck(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public List<Card> getCards() {
        return Collections.unmodifiableList(cards);
    }

    public void addCard(Card card) {
        cards.add(card);
    }

    public void removeCard(Card card) {
        cards.remove(card);
    }

    public boolean hasQuestion(String question, Card except) {
        for (Card card : cards) {
            if (card != except && card.getQuestion().equalsIgnoreCase(question)) {
                return true;
            }
        }
        return false;
    }

    public int countDue(LocalDate today) {
        int count = 0;
        for (Card card : cards) {
            if (card.isDue(today)) {
                count++;
            }
        }
        return count;
    }

    public int countLearned() {
        int count = 0;
        for (Card card : cards) {
            if (card.getBox() >= 3) {
                count++;
            }
        }
        return count;
    }

    @Override
    public String toString() {
        return name;
    }
}
