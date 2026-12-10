package strategy;

import model.Card;
import model.Deck;
import model.Rating;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CramStrategy implements StudyStrategy {
    @Override
    public String getName() {
        return "Cram (all cards)";
    }

    @Override
    public List<Card> chooseCards(Deck deck, LocalDate today) {
        List<Card> all = new ArrayList<>(deck.getCards());
        Collections.shuffle(all);
        return all;
    }

    @Override
    public void applyRating(Card card, Rating rating, LocalDate today) {
    }

    @Override
    public String toString() {
        return getName();
    }
}
