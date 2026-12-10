package model;

public enum Rating {
    AGAIN("Again", "1"),
    GOOD("Good", "2"),
    EASY("Easy", "3");

    private final String label;
    private final String key;

    Rating(String label, String key) {
        this.label = label;
        this.key = key;
    }

    public String getLabel() {
        return label;
    }

    public String getKey() {
        return key;
    }
}
