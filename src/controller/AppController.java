package controller;

import exceptions.CorruptedDataException;
import exceptions.InvalidInputException;
import model.Card;
import model.Deck;
import model.Library;
import model.LibraryObserver;
import model.Rating;
import model.StudySession;
import strategy.CramStrategy;
import strategy.LeitnerStrategy;
import strategy.StudyStrategy;
import util.DemoData;
import util.FileManager;
import util.ImportResult;
import util.LoadResult;
import view.MainFrame;

import javax.swing.SwingWorker;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.ExecutionException;

public class AppController implements LibraryObserver {
    private final Library library;
    private final FileManager files = FileManager.getInstance();
    private final List<StudyStrategy> strategies = List.of(new LeitnerStrategy(), new CramStrategy());
    private final Properties settings;
    private StudyStrategy strategy;
    private MainFrame view;
    private boolean loaded;

    public AppController(Library library) {
        this.library = library;
        library.addObserver(this);
        settings = files.loadSettings();
        strategy = strategies.get(0);
        for (StudyStrategy s : strategies) {
            if (s.getName().equals(settings.getProperty("strategy"))) {
                strategy = s;
            }
        }
    }

    public void setView(MainFrame view) {
        this.view = view;
    }

    @Override
    public void libraryChanged() {
        if (loaded) {
            save();
        }
    }

    public void loadInBackground() {
        view.setStatus("Loading...");
        new SwingWorker<LoadResult, Void>() {
            @Override
            protected LoadResult doInBackground() throws Exception {
                return files.loadLibrary();
            }

            @Override
            protected void done() {
                try {
                    LoadResult result = get();
                    loaded = true;
                    library.replaceWith(result.library());
                    if (result.firstRun()) {
                        view.showInfo("Welcome to MemoryLab!\nThree demo decks were created for you.");
                    }
                    if (!result.warnings().isEmpty()) {
                        view.showWarning("Some lines of the library file were skipped:\n"
                                + String.join("\n", result.warnings()));
                    }
                    view.setStatus("Loaded " + library.countCards() + " cards. Due today: "
                            + library.countDue(LocalDate.now()));
                } catch (ExecutionException e) {
                    handleLoadError(e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private void handleLoadError(Throwable error) {
        if (error instanceof CorruptedDataException) {
            loaded = true;
            library.replaceWith(DemoData.create());
            view.showError(error.getMessage() + "\nMemoryLab started with the demo decks.");
        } else {
            files.log("Could not load the library", error);
            view.showError("Could not read " + files.getLibraryFile() + ":\n" + error.getMessage()
                    + "\nChanges will not be saved, so your file stays safe.");
        }
        view.setStatus("Ready");
    }

    public void addDeck(String name) {
        try {
            library.addDeck(name);
        } catch (InvalidInputException e) {
            view.showError(e.getMessage());
        }
    }

    public void deleteDeck(Deck deck) {
        library.removeDeck(deck);
    }

    public boolean addCard(Deck deck, String question, String answer) {
        try {
            library.addCard(deck, question, answer);
            return true;
        } catch (InvalidInputException e) {
            view.showError(e.getMessage());
            return false;
        }
    }

    public boolean editCard(Deck deck, Card card, String question, String answer) {
        try {
            library.editCard(deck, card, question, answer);
            return true;
        } catch (InvalidInputException e) {
            view.showError(e.getMessage());
            return false;
        }
    }

    public void deleteCard(Deck deck, Card card) {
        library.removeCard(deck, card);
    }

    public StudySession startSession(Deck deck) {
        return new StudySession(deck, strategy, LocalDate.now());
    }

    public void rate(StudySession session, Rating rating) {
        session.rate(rating, library, LocalDate.now());
    }

    public List<StudyStrategy> getStrategies() {
        return strategies;
    }

    public StudyStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(StudyStrategy strategy) {
        this.strategy = strategy;
        settings.setProperty("strategy", strategy.getName());
        files.saveSettings(settings);
    }

    public void importInto(Deck deck, Path file) {
        view.setStatus("Importing " + file.getFileName() + "...");
        new SwingWorker<ImportResult, Void>() {
            @Override
            protected ImportResult doInBackground() throws Exception {
                return files.readImportFile(file);
            }

            @Override
            protected void done() {
                try {
                    ImportResult result = get();
                    List<String> problems = new ArrayList<>(result.warnings());
                    int added = 0;
                    for (String[] pair : result.cards()) {
                        try {
                            library.addCard(deck, pair[0], pair[1]);
                            added++;
                        } catch (InvalidInputException e) {
                            problems.add(pair[0] + ": " + e.getMessage());
                        }
                    }
                    String text = added + " cards imported into \"" + deck.getName() + "\".";
                    if (!problems.isEmpty()) {
                        text += "\n" + problems.size() + " skipped:\n" + String.join("\n", problems);
                    }
                    view.showInfo(text);
                    view.setStatus(added + " cards imported");
                } catch (ExecutionException e) {
                    showFileError("Import failed", e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    public void exportDeck(Deck deck, Path file) {
        List<Card> copy = new ArrayList<>(deck.getCards());
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws IOException {
                files.exportDeck(copy, file);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    view.showInfo(copy.size() + " cards exported to " + file.getFileName());
                } catch (ExecutionException e) {
                    showFileError("Export failed", e.getCause());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }.execute();
    }

    private void showFileError(String title, Throwable error) {
        if (error instanceof CorruptedDataException) {
            view.showError(error.getMessage());
        } else {
            files.log(title, error);
            view.showError(title + ": " + error.getMessage());
        }
        view.setStatus(title);
    }

    public void save() {
        if (!loaded) {
            return;
        }
        try {
            files.saveLibrary(library);
            view.setStatus("Saved");
        } catch (IOException e) {
            files.log("Could not save", e);
            view.setStatus("Could not save: " + e.getMessage());
        }
    }
}
