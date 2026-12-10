# MemoryLab UML

## Classes
```
            <<interface>>                         <<interface>>
           LibraryObserver                        StudyStrategy
           + libraryChanged()                     + getName()
              ^         ^                         + chooseCards(Deck, LocalDate)
              |         |                         + applyRating(Card, Rating, LocalDate)
        MainFrame   AppController                     ^               ^
                         |                            |               |
                         | uses                LeitnerStrategy    CramStrategy
                         v
  Library  1 ---- * Deck  1 ---- * Card            FileManager  (Singleton)
  - decks: LinkedHashMap                           - instance: FileManager
  - observers: List<LibraryObserver>               + getInstance()
  + addDeck / addCard / editCard / rate            + loadLibrary() / saveLibrary()
                                                   + readImportFile() / exportDeck()
  StudySession
  - queue: ArrayDeque<Card>
  - strategy: StudyStrategy

  AppException <- InvalidInputException
  AppException <- CorruptedDataException
```

## MVC
```
 View (view/*)  --user action-->  Controller (AppController)  --calls-->  Model (Library)
      ^                                                                     |
      +-------------------- libraryChanged() (Observer) --------------------+
```
