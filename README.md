# Library Management System

Simple in-memory Library Management System in Java covering book management, patron management, lending, multi-branch transfers, reservations with notifications, and book recommendations.

## Features
- Add, update, and remove books
- Search books by title, author, or ISBN
- Register and update patrons (Regular and Premium) with borrowing history
- Check out and return books with borrow-limit checks
- Track available and borrowed books per branch
- Transfer available books between branches
- Reserve borrowed books and notify the next patron on return
- Recommend books based on preferred genres and borrowing history

## OOP & Patterns Used
- **OOP**: Abstraction (`Person`, `Patron`), inheritance (`RegularPatron`, `PremiumPatron`), encapsulation, polymorphism
- **SOLID**: Separate models, services, and focused interfaces (`SearchStrategy`, `RecommendationStrategy`, `NotificationObserver`)
- **Factory**: `PatronFactory`
- **Strategy**: `SearchStrategy` and `RecommendationStrategy`
- **Observer**: `ReservationService` and `ConsoleNotifier`
- **Logging**: `java.util.logging.Logger`

## Class Diagram

```mermaid
classDiagram
    Person <|-- Patron
    Patron <|-- RegularPatron
    Patron <|-- PremiumPatron
    Patron o-- LoanRecord
    Book --> BookStatus
    Branch o-- Book
    PatronFactory ..> Patron : creates
    NotificationObserver <|.. ConsoleNotifier
    SearchStrategy <|.. TitleSearchStrategy
    SearchStrategy <|.. AuthorSearchStrategy
    SearchStrategy <|.. IsbnSearchStrategy
    RecommendationStrategy <|.. GenreRecommendationStrategy
    RecommendationStrategy <|.. AuthorRecommendationStrategy
    ReservationService o-- NotificationObserver
    ReservationService o-- Patron
    RecommendationService o-- RecommendationStrategy
    LibrarySystem o-- Branch
    LibrarySystem o-- Patron
    LibrarySystem --> ReservationService
    LibrarySystem ..> SearchStrategy : uses
```

## How to Run

Requires Java 17+.

```bash
cd library-management-system
javac -d out src/com/library/*.java src/com/library/*/*.java
java -cp out com.library.Main
```
