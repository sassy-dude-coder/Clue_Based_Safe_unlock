# Clue-Based Safe Unlock

A polished single-window Mastermind-style code-breaking puzzle built with **Java 17** and **Swing** only.

---

## Quick Start

### Requirements
- **JDK 17** or later ([download](https://adoptium.net))
- No external libraries — pure Java SE + Swing

### Windows
```bat
build_run.bat           :: compile and launch
build_run.bat test      :: compile and run tests
```

### macOS / Linux
```bash
chmod +x build_run.sh
./build_run.sh          # compile and launch
./build_run.sh test     # compile and run tests
```

### Manual commands (any OS)
```bash
# 1. Compile (from project root)
mkdir -p out
find src -name "*.java" > sources.txt          # macOS/Linux
dir /S /B src\*.java > sources.txt             # Windows
javac --release 17 -d out @sources.txt

# 2. Run the game
java -cp out safe.Main

# 3. Run tests
java -cp out safe.tests.SafeTests
```

---

## Project Structure

```
src/
├── safe/
│   ├── Main.java                   Entry point
│   ├── model/
│   │   ├── Clue.java               Clue data class (sample + feedback)
│   │   ├── EvalResult.java         wellPlaced / misplaced result
│   │   ├── Difficulty.java         EASY / MEDIUM / HARD enum
│   │   ├── PuzzleModel.java        Active puzzle state (M in MVC)
│   │   └── PuzzleLibrary.java      8 bundled puzzles + fluent builder
│   ├── solver/
│   │   ├── ClueSolver.java         evaluate() + uniqueness brute-force
│   │   └── RandomPuzzleGenerator.java  Generates unique random puzzles
│   ├── ui/
│   │   ├── Theme.java              All colors, fonts, sizes, timings
│   │   ├── GameFrame.java          Main window + MVC controller
│   │   ├── ResultDialog.java       Win/lose summary + star rating
│   │   └── panels/
│   │       ├── DialWidget.java     Single animated 0-9 dial
│   │       ├── DialPanel.java      Row of DialWidgets
│   │       ├── CluePanel.java      Vertical stack of clue cards
│   │       ├── SafePanel.java      Animated vault door (Graphics2D)
│   │       └── HudPanel.java       Attempts, timer, buttons
│   └── tests/
│       └── SafeTests.java          Plain-main evaluate + uniqueness tests
```

---

## How to Play

1. Read the **clue cards** on the left — each shows a sample code and dot/X feedback:
   - 🟢 **Green dot** = digit correct and in the right position
   - 🟡 **Amber dot** = digit correct but in the wrong position
   - ✖ **Gray X**   = digit not in the code at all
2. Use the **dials** to set your guess:
   - Click a dial and use ↑/↓ keys, arrow buttons, or mouse wheel
   - ←/→ moves focus between dials
3. Press **Try Code** to submit. You have **5 attempts**.
4. Use **Hint** (max 2) to reveal the parity of a digit.
5. Toggle **Show feedback** to see per-attempt placed/misplaced counts.
6. **Next Puzzle** advances to the next puzzle; **Random Puzzle** generates one on the fly.

---

## Adding New Puzzles

Edit [`PuzzleLibrary.java`](src/safe/model/PuzzleLibrary.java) — add a call inside the `static { }` block using the fluent builder:

```java
list.add(build(new int[]{1, 2, 3, 4, 5})       // secret code
    .clue(new int[]{1, 0, 0, 0, 5}, 2, 0)       // 1,5 placed
    .clue(new int[]{0, 2, 0, 4, 0}, 0, 2)       // 2,4 misplaced
    .clue(new int[]{3, 0, 2, 0, 0}, 0, 2)       // 3,2 misplaced
    .finish("My New Puzzle", Difficulty.HARD));
```

The solver **automatically validates uniqueness at startup** and logs a warning if your clue set is ambiguous.

---

## Extending the Game

| Goal | Where to change |
|------|-----------------|
| Different code lengths | Add a new `Difficulty` enum value (or just pass custom length to `PuzzleModel`) |
| Letter codes (A-Z) | Replace `int[]` with `char[]` in `Clue` / `ClueSolver`; update `DialWidget` to cycle A-Z |
| Time-attack mode | Add a countdown `Timer` to `HudPanel`; auto-submit or end the game when it hits 0 |
| Different clue styles | Subclass `Clue` or add a `ClueStyle` enum; update `CluePanel` renderer |
| Persistent high scores | Serialize `{title, score, stars, time}` to a `scores.json` file using `java.nio` |
| Difficulty selection UI | Add a `JComboBox<Difficulty>` in the title bar and call `loadByDifficulty()` |
| More puzzles | Any number can be added to `PuzzleLibrary`; the catalog is just a `List<PuzzleModel>` |

---

## Architecture (MVC)

```
PuzzleModel  ←─────────── ClueSolver.evaluate()
     │                         │
     │  state (attempts,        │  ClueSolver.isUnique()
     │  solved, locked)         │  RandomPuzzleGenerator
     ▼                         │
GameFrame (Controller)  ──────►│
     │                         │
     ├── CluePanel   (View)     │
     ├── DialPanel   (View)     │
     ├── SafePanel   (View)     │
     └── HudPanel    (View)     │
```

- **Model** (`safe.model`) — no Swing imports; purely logic + data.
- **Solver** (`safe.solver`) — stateless utilities; testable without a display.
- **View** (`safe.ui.panels`) — reads from model, delegates events back to `GameFrame`.
- **Controller** (`GameFrame`) — wires listeners, calls model mutators, triggers view updates.

---

## Tests

`SafeTests` covers:
- `evaluate()` basic cases (from the classic Mastermind example)
- All bundled puzzle clue rows verified against their secret
- Repeated-digit edge cases (secret has duplicates, guess has duplicates)
- Length-mismatch exception
- Uniqueness: all 8 puzzles have exactly one solution matching their secret

Run with `build_run.bat test` or `./build_run.sh test`.
