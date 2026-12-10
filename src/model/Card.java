package model;

import java.time.LocalDate;

public class Card {
    public static final int MAX_BOX = 5;

    private String question;
    private String answer;
    private int box;
    private LocalDate nextReview;

    public Card(String question, String answer) {
        this(question, answer, 0, LocalDate.now());
    }

    public Card(String question, String answer, int box, LocalDate nextReview) {
        this.question = question;
        this.answer = answer;
        this.box = box;
        this.nextReview = nextReview;
    }

    public boolean isDue(LocalDate today) {
        return !nextReview.isAfter(today);
    }

    public boolean isForgotten(LocalDate today) {
        return nextReview.plusDays(3).isBefore(today);
    }

    public String getQuestion() {
        return question;
    }

    public String getAnswer() {
        return answer;
    }

    public int getBox() {
        return box;
    }

    public LocalDate getNextReview() {
        return nextReview;
    }

    public void setText(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    public void setBox(int box) {
        this.box = Math.max(0, Math.min(MAX_BOX, box));
    }

    public void setNextReview(LocalDate nextReview) {
        this.nextReview = nextReview;
    }
}
