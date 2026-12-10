package util;

import exceptions.CorruptedDataException;
import exceptions.InvalidInputException;
import model.Card;
import model.Deck;
import model.Library;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

// Pattern: Singleton
public final class FileManager {
    private static FileManager instance;

    private final Path dataDir;
    private final Path libraryFile;
    private final Path backupFile;
    private final Path settingsFile;
    private final Path logFile;

    private FileManager(Path dataDir) {
        this.dataDir = dataDir;
        libraryFile = dataDir.resolve("library.txt");
        backupFile = dataDir.resolve("library.txt.bak");
        settingsFile = dataDir.resolve("settings.properties");
        logFile = dataDir.resolve("app.log");
    }

    public static synchronized FileManager getInstance() {
        if (instance == null) {
            instance = new FileManager(findDataDir());
        }
        return instance;
    }

    public static FileManager forFolder(Path dataDir) {
        return new FileManager(dataDir);
    }

    private static Path findDataDir() {
        Path here = Path.of("data");
        Path parent = Path.of("..", "data");
        if (!Files.isDirectory(here) && Files.isDirectory(parent)) {
            return parent;
        }
        return here;
    }

    public Path getLibraryFile() {
        return libraryFile;
    }

    public LoadResult loadLibrary() throws IOException, CorruptedDataException {
        if (Files.notExists(libraryFile)) {
            return new LoadResult(DemoData.create(), List.of(), true);
        }
        Library library = new Library();
        List<String> warnings = new ArrayList<>();
        int goodLines = 0;
        int badLines = 0;
        try (BufferedReader in = Files.newBufferedReader(libraryFile, StandardCharsets.UTF_8)) {
            Deck deck = null;
            String line;
            int lineNo = 0;
            while ((line = in.readLine()) != null) {
                lineNo++;
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("\t", -1);
                try {
                    if (parts[0].equals("DECK") && parts.length == 2) {
                        deck = null;
                        deck = library.addDeck(parts[1]);
                    } else if (parts[0].equals("CARD") && parts.length == 5) {
                        if (deck == null) {
                            throw new InvalidInputException("card without a deck");
                        }
                        deck.addCard(parseCard(parts));
                    } else if (parts[0].equals("DAY") && parts.length == 3) {
                        library.loadHistory(parseDate(parts[1]), parseNumber(parts[2]));
                    } else {
                        throw new InvalidInputException("unknown line format");
                    }
                    goodLines++;
                } catch (InvalidInputException e) {
                    badLines++;
                    warnings.add("Line " + lineNo + ": " + e.getMessage());
                }
            }
        }
        if (goodLines == 0 && badLines > 0) {
            Path moved = quarantine();
            throw new CorruptedDataException("The library file is damaged and was renamed to "
                    + moved.getFileName() + ".");
        }
        return new LoadResult(library, warnings, false);
    }

    private Card parseCard(String[] parts) throws InvalidInputException {
        if (parts[1].isBlank() || parts[2].isBlank()) {
            throw new InvalidInputException("empty question or answer");
        }
        int box = parseNumber(parts[3]);
        if (box > Card.MAX_BOX) {
            throw new InvalidInputException("box must be from 0 to " + Card.MAX_BOX);
        }
        return new Card(parts[1].trim(), parts[2].trim(), box, parseDate(parts[4]));
    }

    private int parseNumber(String text) throws InvalidInputException {
        try {
            int number = Integer.parseInt(text.trim());
            if (number < 0) {
                throw new InvalidInputException("\"" + text + "\" is negative");
            }
            return number;
        } catch (NumberFormatException e) {
            throw new InvalidInputException("\"" + text + "\" is not a number");
        }
    }

    private LocalDate parseDate(String text) throws InvalidInputException {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("date \"" + text + "\" is not like 2026-12-31");
        }
    }

    private Path quarantine() throws IOException {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        Path target = dataDir.resolve("library.txt.corrupted-" + time);
        Files.move(libraryFile, target, StandardCopyOption.REPLACE_EXISTING);
        return target;
    }

    public void saveLibrary(Library library) throws IOException {
        Files.createDirectories(dataDir);
        if (Files.exists(libraryFile)) {
            Files.copy(libraryFile, backupFile, StandardCopyOption.REPLACE_EXISTING);
        }
        try (BufferedWriter out = Files.newBufferedWriter(libraryFile, StandardCharsets.UTF_8)) {
            out.write("# MemoryLab library. DECK<TAB>name / CARD<TAB>question<TAB>answer<TAB>box<TAB>next review / DAY<TAB>date<TAB>reviews");
            out.newLine();
            for (Deck deck : library.getDecks()) {
                out.write("DECK\t" + deck.getName());
                out.newLine();
                for (Card card : deck.getCards()) {
                    out.write("CARD\t" + card.getQuestion() + "\t" + card.getAnswer() + "\t"
                            + card.getBox() + "\t" + card.getNextReview());
                    out.newLine();
                }
            }
            for (Map.Entry<LocalDate, Integer> day : library.getHistory().entrySet()) {
                out.write("DAY\t" + day.getKey() + "\t" + day.getValue());
                out.newLine();
            }
        }
    }

    public ImportResult readImportFile(Path file) throws IOException, CorruptedDataException {
        List<String[]> cards = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        try (BufferedReader in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            int lineNo = 0;
            while ((line = in.readLine()) != null) {
                lineNo++;
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                String separator = line.contains("\t") ? "\t" : ";";
                String[] parts = line.split(separator, 2);
                if (parts.length < 2 || parts[0].isBlank() || parts[1].isBlank()) {
                    warnings.add("Line " + lineNo + ": needs question;answer");
                } else if (!seen.add(parts[0].trim().toLowerCase())) {
                    warnings.add("Line " + lineNo + ": same question twice in the file");
                } else {
                    cards.add(new String[]{parts[0].trim(), parts[1].trim()});
                }
            }
        }
        if (cards.isEmpty()) {
            throw new CorruptedDataException(file.getFileName() + " has no cards. Each line must be question;answer.");
        }
        return new ImportResult(cards, warnings);
    }

    public void exportDeck(List<Card> cards, Path file) throws IOException {
        try (Writer out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            for (Card card : cards) {
                out.write(card.getQuestion() + ";" + card.getAnswer() + System.lineSeparator());
            }
        }
    }

    public Properties loadSettings() {
        Properties settings = new Properties();
        if (Files.exists(settingsFile)) {
            try (Reader in = Files.newBufferedReader(settingsFile, StandardCharsets.UTF_8)) {
                settings.load(in);
            } catch (IOException e) {
                log("Could not read settings", e);
            }
        }
        return settings;
    }

    public void saveSettings(Properties settings) {
        try {
            Files.createDirectories(dataDir);
            try (Writer out = Files.newBufferedWriter(settingsFile, StandardCharsets.UTF_8)) {
                settings.store(out, "MemoryLab settings");
            }
        } catch (IOException e) {
            log("Could not save settings", e);
        }
    }

    public void log(String message, Throwable error) {
        try {
            Files.createDirectories(dataDir);
            try (PrintWriter out = new PrintWriter(Files.newBufferedWriter(logFile, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND))) {
                out.println(LocalDateTime.now().withNano(0) + "  " + message);
                if (error != null) {
                    error.printStackTrace(out);
                }
            }
        } catch (IOException e) {
            System.err.println("Log failed: " + message);
        }
    }
}
