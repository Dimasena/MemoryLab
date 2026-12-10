package strategy;

import model.Card;
import model.Deck;
import model.Rating;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class LeitnerStrategy implements StudyStrategy {
    private static final int[] DAYS = {0, 1, 2, 4, 8, 16};

    @Override
    public String getName() {
        return "Leitner boxes";
    }

    @Override
    public List<Card> chooseCards(Deck deck, LocalDate today) {
        List<Card> due = new ArrayList<>();
        for (Card card : deck.getCards()) {
            if (card.isDue(today)) {
                due.add(card);
            }
        }
        due.sort(Comparator.comparingInt(Card::getBox));
        return due;
    }

    @Override
    public void applyRating(Card card, Rating rating, LocalDate today) {
        int box = switch (rating) {
            case AGAIN -> 0;
            case GOOD -> card.getBox() + 1;
            case EASY -> card.getBox() + 2;
        };
        card.setBox(box);
        card.setNextReview(today.plusDays(daysForBox(card.getBox())));
    }

    public static int daysForBox(int box) {
        return DAYS[box];
    }

    @Override
    public String toString() {
        return getName();
    }
}
