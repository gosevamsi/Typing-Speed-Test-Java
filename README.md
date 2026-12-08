# Typing Speed Test

**Java Programming (Object Oriented Programming in Java) – Project-Based Learning**
A JavaFX desktop application that measures typing speed and accuracy, saves every result and shows the progress over time.

**University:** Vasireddy Venkatadri International Technological University, Guntur
**Guide:** Mr. K. Mohan Krishna | **Class:** II Year B.Tech, I Semester (2026-27)

## Team Members

| Roll Number | Name |
|---|---|
| 2025DCSBT10358 | Gose Vamsi (Team Leader) |
| 2025DCSBT10332 | Gantyada Srinu |
| 2025DCSBT10402 | Javvadula Shashank Arya |
| 2025DCSBT10371 | Gundimeda Mohith Naga Vidvesh |

## Features
- Passages are read from `passages.txt` (created with default passages if missing); one is chosen at random per test
- Colour feedback while typing: green = correct, red = wrong, yellow = next letter, grey = not typed
- Timer of 15, 30 or 60 seconds that starts on the first key press
- Live cards: time left, speed (WPM), accuracy, errors and best speed
- Result banner with a rating: Beginner, Average, Good, Fast, Expert
- History table (saved in `results.csv`) and a line chart of the last 10 tests
- Paste is blocked, Esc starts a new test, Clear History asks for confirmation
- No database is used

## Formulas
```
Errors   = Typed characters - Correct characters
WPM      = (Correct characters / 5) / time in minutes
Accuracy = (Correct characters / Typed characters) x 100
```
Rating: below 20 Beginner, 20-39 Average, 40-59 Good, 60-79 Fast, 80+ Expert.

## Tech Stack
JDK 25, JavaFX SDK 27, Visual Studio Code, Windows. Concepts: classes and objects, encapsulation, exception handling, event-driven programming, JavaFX (Stage, Scene, layouts, TableView, LineChart, Timeline, CSS), Java file I/O.

## Repository Structure
```
.
├── Documentation/   Project report (PDF)
├── Presentation/    Project PPT
├── Source-Code/     TypingResult.java, TypingTestApp.java
├── Screenshots/     Output screenshots
└── README.md
```

## How to Run
Download the JavaFX SDK, then from the `Source-Code` folder:
```bash
javac --module-path <path-to-javafx-sdk>/lib --add-modules javafx.controls *.java
java  --module-path <path-to-javafx-sdk>/lib --add-modules javafx.controls TypingTestApp
```

## Screenshots
![Main window](Screenshots/1_main_window.png)
![Test in progress](Screenshots/2_test_in_progress.png)
![Result](Screenshots/3_result.png)
![History and chart](Screenshots/4_history_and_chart.png)
