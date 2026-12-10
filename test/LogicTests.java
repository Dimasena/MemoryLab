import exceptions.CorruptedDataException;
import exceptions.InvalidInputException;
import model.Card;
import model.Deck;
import model.Library;
import model.Rating;
import model.StudySession;
import strategy.CramStrategy;
import strategy.LeitnerStrategy;
import util.FileManager;
import util.ImportResult;
import util.LoadResult;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

public class LogicTests {
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 10);
    private static int passed;
    private static int failed;

    interface Test {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        test("Good moves a card up one box", () -> {
            Card card = new Card("q", "a", 1, TODAY);
            new LeitnerStrategy().applyRating(card, Rating.GOOD, TODAY);
            check(card.getBox() == 2, "box 2");
            check(card.getNextReview().equals(TODAY.plusDays(2)), "next review in 2 days");
        });
        test("Again sends a card back to box 0", () -> {
            Card card = new Card("q", "a", 4, TODAY);
            new LeitnerStrategy().applyRating(card, Rating.AGAIN, TODAY);
            check(card.getBox() == 0 && card.isDue(TODAY), "box 0, due today");
        });
        test("Easy never goes above box 5", () -> {
            Card card = new Card("q", "a", 4, TODAY);
            new LeitnerStrategy().applyRating(card, Rating.EASY, TODAY);
            check(card.getBox() == Card.MAX_BOX, "box 5");
        });
        test("Leitner picks only due cards, weakest first", () -> {
            Deck deck = new Deck("d");
            deck.addCard(new Card("later", "a", 3, TODAY.plusDays(5)));
            deck.addCard(new Card("strong", "a", 4, TODAY));
            deck.addCard(new Card("weak", "a", 1, TODAY.minusDays(1)));
            var cards = new LeitnerStrategy().chooseCards(deck, TODAY);
            check(cards.size() == 2 && cards.get(0).getQuestion().equals("weak"), "weak first, later skipped");
        });
        test("Cram picks all cards and changes nothing", () -> {
            Deck deck = new Deck("d");
            deck.addCard(new Card("q", "a", 2, TODAY.plusDays(9)));
            check(new CramStrategy().chooseCards(deck, TODAY).size() == 1, "all cards");
            new CramStrategy().applyRating(deck.getCards().get(0), Rating.AGAIN, TODAY);
            check(deck.getCards().get(0).getBox() == 2, "box unchanged");
        });
        test("Empty deck name is rejected", () -> expectError(() -> new Library().addDeck("   ")));
        test("Duplicate deck name is rejected", () -> {
            Library library = new Library();
            library.addDeck("Java");
            expectError(() -> library.addDeck("Java"));
        });
        test("Empty answer and duplicate question are rejected", () -> {
            Library library = new Library();
            Deck deck = library.addDeck("Java");
            expectError(() -> library.addCard(deck, "What is MVC?", ""));
            library.addCard(deck, "What is MVC?", "Model View Controller");
            expectError(() -> library.addCard(deck, "what is mvc?", "again"));
        });
        test("Observers are told about every change", () -> {
            Library library = new Library();
            int[] calls = {0};
            library.addObserver(() -> calls[0]++);
            Deck deck = library.addDeck("Java");
            library.addCard(deck, "q", "a");
            check(calls[0] == 2, "2 notifications, got " + calls[0]);
        });
        test("Again puts the card back at the end of the session", () -> {
            Library library = new Library();
            Deck deck = library.addDeck("Java");
            library.addCard(deck, "q1", "a1");
            library.addCard(deck, "q2", "a2");
            StudySession session = new StudySession(deck, new LeitnerStrategy(), LocalDate.now());
            Card first = session.getCurrent();
            session.showAnswer();
            session.rate(Rating.AGAIN, library, LocalDate.now());
            session.showAnswer();
            session.rate(Rating.GOOD, library, LocalDate.now());
            check(session.getCurrent() == first, "first card comes back");
            session.showAnswer();
            session.rate(Rating.GOOD, library, LocalDate.now());
            check(session.isFinished() && session.getKnown() == 2 && session.getAgain() == 1, "finished 2 known 1 again");
        });
        test("Save and load give the same library", () -> {
            Path dir = Files.createTempDirectory("memorylab");
            FileManager files = FileManager.forFolder(dir);
            Library library = new Library();
            Deck deck = library.addDeck("Spanish");
            library.addCard(deck, "dog", "perro");
            deck.getCards().get(0).setBox(3);
            files.saveLibrary(library);
            LoadResult result = files.loadLibrary();
            Card card = result.library().getDeck("Spanish").getCards().get(0);
            check(card.getAnswer().equals("perro") && card.getBox() == 3, "same card");
            check(result.warnings().isEmpty() && !result.firstRun(), "no warnings");
        });
        test("Statistics: reviews per day, streak and forecast are saved", () -> {
            Path dir = Files.createTempDirectory("memorylab");
            Library library = new Library();
            Deck deck = library.addDeck("Java");
            Card card = library.addCard(deck, "q", "a");
            library.loadHistory(TODAY.minusDays(1), 5);
            library.rate(card, Rating.GOOD, new LeitnerStrategy(), TODAY);
            check(library.reviewsOn(TODAY) == 1 && library.streak(TODAY) == 2, "1 review today, streak 2");
            check(library.dueForecast(TODAY, 7)[1] == 1, "card due tomorrow");
            FileManager.forFolder(dir).saveLibrary(library);
            Library loaded = FileManager.forFolder(dir).loadLibrary().library();
            check(loaded.reviewsOn(TODAY.minusDays(1)) == 5 && loaded.streak(TODAY) == 2, "history loaded");
        });
        test("Bad lines are skipped with a reason", () -> {
            Path dir = Files.createTempDirectory("memorylab");
            Files.writeString(dir.resolve("library.txt"),
                    "DECK\tJava\nCARD\tq\ta\t1\t2026-12-10\nCARD\tq2\ta2\tseven\t2026-12-10\nhello\n");
            LoadResult result = FileManager.forFolder(dir).loadLibrary();
            check(result.library().getDeck("Java").getCards().size() == 1, "1 good card");
            check(result.warnings().size() == 2, "2 warnings");
        });
        test("A fully broken file is renamed and reported", () -> {
            Path dir = Files.createTempDirectory("memorylab");
            Files.writeString(dir.resolve("library.txt"), "this is not\na library\n");
            try {
                FileManager.forFolder(dir).loadLibrary();
                check(false, "should throw");
            } catch (CorruptedDataException e) {
                check(Files.notExists(dir.resolve("library.txt")), "file was moved away");
            }
        });
        test("Missing file means first run with demo decks", () -> {
            Path dir = Files.createTempDirectory("memorylab");
            LoadResult result = FileManager.forFolder(dir).loadLibrary();
            check(result.firstRun() && result.library().getDecks().size() == 3, "3 demo decks");
        });
        test("Import skips bad and repeated lines", () -> {
            Path file = Files.createTempFile("import", ".txt");
            Files.writeString(file, "2 + 2;4\nno separator\n2 + 2;four\n7 * 8\t56\n");
            ImportResult result = FileManager.forFolder(file.getParent()).readImportFile(file);
            check(result.cards().size() == 2 && result.warnings().size() == 2, "2 cards, 2 warnings");
        });

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }

    private static void test(String name, Test test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Exception | AssertionError e) {
            failed++;
            System.out.println("FAIL  " + name + "  ->  " + e.getMessage());
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expectError(Test test) throws Exception {
        try {
            test.run();
        } catch (InvalidInputException e) {
            return;
        }
        throw new AssertionError("expected InvalidInputException");
    }
}
