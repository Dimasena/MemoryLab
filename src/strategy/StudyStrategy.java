package strategy;

import model.Card;
import model.Deck;
import model.Rating;

import java.time.LocalDate;
import java.util.List;

// Pattern: Strategy
public interface StudyStrategy {
    String getName();

    List<Card> chooseCards(Deck deck, LocalDate today);

    void applyRating(Card card, Rating rating, LocalDate today);
}
