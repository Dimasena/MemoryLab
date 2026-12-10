# MemoryLab - flashcards with spaced repetition (Java Swing)

Make decks of flashcards, study them with the **Leitner box** method and watch every card grow
as a plant in the **Memory Garden**. The **Statistics** tab shows totals, a day streak and bar charts. Data is saved to `data/library.txt` and loaded on the next start.

- Java 17 or newer, no external libraries
- Run: `./run.sh` (Mac/Linux) or `run.bat` (Windows)
- IntelliJ: open the `MemoryLab` folder, mark `src` as Sources Root, run `main.Main`
- Tests: `./test.sh` or `test.bat` (16 tests, no JUnit needed)

## Structure (26 classes)
```
src/
  main/        Main                                    start, creates Model + View + Controller
  model/       Card, Deck, Library, StudySession, Rating, LibraryObserver
  strategy/    StudyStrategy, LeitnerStrategy, CramStrategy
  controller/  AppController
  view/        MainFrame, DecksPanel, StudyPanel, StatsPanel, BarChart, GardenPanel, CardDialog, Theme
  exceptions/  AppException, InvalidInputException, CorruptedDataException
  util/        FileManager, DemoData, LoadResult, ImportResult
test/          LogicTests
samples/       test_cards.txt, cards_with_errors.txt, not_flashcards.txt, broken_library.txt
```

## Requirements
| Requirement | Where |
|---|---|
| Swing GUI: JFrame, JTabbedPane, JMenuBar, JList, JTable, JTextField, JComboBox, JButton, JProgressBar, JDialog, JFileChooser, JOptionPane | `view/*` |
| Layouts: BorderLayout, FlowLayout, GridLayout | `view/*` |
| Listeners: Action, ListSelection, Document, Mouse, Key, Window + key bindings | `DecksPanel`, `StudyPanel`, `MainFrame` |
| SwingWorker (load, import, export), `invokeLater` | `AppController`, `Main` |
| Custom drawing (`paintComponent`) | `GardenPanel`, `BarChart`, `StudyPanel` |
| Collections: ArrayList, LinkedHashMap, TreeMap, HashSet, ArrayDeque, EnumMap | `Deck`, `Library`, `FileManager`, `StudySession`, `StudyPanel` |
| Patterns: MVC, Observer, Strategy, Singleton (marked `// Pattern:`) | see `docs/UML.md` |
| Own exceptions + validation + specific catches + try-with-resources + log file | `exceptions/*`, `Library`, `FileManager` |
| File I/O: own text format, Properties, import/export, .bak backup, broken file handling | `FileManager` |

## File format (`data/library.txt`, TAB-separated)
```
DECK    Spanish A1
CARD    dog    perro    2    2026-12-12
DAY     2026-12-09    14
```
CARD = question, answer, Leitner box (0-5), next review date. DAY = date and number of reviews (for statistics).
Import file: one card per line, `question;answer`.
