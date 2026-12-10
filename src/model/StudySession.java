package model;

import strategy.StudyStrategy;

import java.time.LocalDate;
import java.util.ArrayDeque;
import java.util.Deque;

public class StudySession {
    private final Deque<Card> queue = new ArrayDeque<>();
    private final StudyStrategy strategy;
    private final int total;
    private Card current;
    private boolean answerShown;
    private int known;
    private int again;

    public StudySession(Deck deck, StudyStrategy strategy, LocalDate today) {
        this.strategy = strategy;
        queue.addAll(strategy.chooseCards(deck, today));
        total = queue.size();
        current = queue.pollFirst();
    }

    public void showAnswer() {
        if (current != null) {
            answerShown = true;
        }
    }

    public void rate(Rating rating, Library library, LocalDate today) {
        if (current == null || !answerShown) {
            return;
        }
        library.rate(current, rating, strategy, today);
        if (rating == Rating.AGAIN) {
            again++;
            queue.addLast(current);
        } else {
            known++;
        }
        current = queue.pollFirst();
        answerShown = false;
    }

    public boolean isFinished() {
        return current == null;
    }

    public Card getCurrent() {
        return current;
    }

    public boolean isAnswerShown() {
        return answerShown;
    }

    public int getTotal() {
        return total;
    }

    public int getKnown() {
        return known;
    }

    public int getAgain() {
        return again;
    }

    public StudyStrategy getStrategy() {
        return strategy;
    }
}
