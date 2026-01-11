# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a Progressive Chess Android application written in Java. Progressive Chess is a chess variant where each player gets an increasing number of moves per turn (White gets 1 move on turn 1, Black gets 2 moves on turn 2, White gets 3 moves on turn 3, etc.).

The project was originally built in 2017 and has been modernized to work with current Android Studio (Gradle 8.2, AGP 8.1.0, AndroidX, API 34).

## Build Commands

```bash
# Build the project
gradlew build

# Build debug APK
gradlew assembleDebug

# Build release APK
gradlew assembleRelease

# Clean build artifacts
gradlew clean

# Run unit tests
gradlew test

# Run instrumented tests (requires emulator/device)
gradlew connectedAndroidTest
```

## Code Architecture

### Package Structure

The codebase is organized into four main packages under `si.jsi.vito`:

#### 1. `rules` - Chess Logic & Board Representation
- **Chessboard.java**: Object-oriented board representation using 2D int array
- **Bitboard.java**: Performance-optimized board representation using bitboards (64-bit longs)
- **Move.java**: Object-oriented move representation
- **BitMove.java**: Compact move representation for bitboard operations
- **Rules.java**: Progressive chess rule validation and move generation
- **ZobristHashing.java**: Transposition table hashing for AI

The engine maintains two parallel board representations:
- `Chessboard` for UI and game logic
- `Bitboard` for AI search (much faster for position evaluation)

#### 2. `gameflow` - UI & Game Management
- **MainActivity.java**: Entry point, sets up GameController and ChessboardView
- **GameController.java**: Central coordinator managing:
  - Game state (board, turn management, difficulty)
  - Player configuration (PvP, vs AI, which color)
  - AI thread management (spawns AIRunnable on opponent turns)
  - Move validation and execution
  - Undo functionality
- **ChessboardView.java**: Custom View for rendering the chess board
- **NewGameDialog.java**: Dialog for game setup
- **SelectPieceDialog.java**: Dialog for pawn promotion selection

#### 3. `ai` - Chess AI
- **AStar.java**: Best-first search algorithm for move calculation
  - Uses priority queue to explore most promising positions first
  - Maintains explored set using Zobrist hashing
  - Time-limited search with interrupt support
- **BitHeuristic.java**: Position evaluation function
  - Material counting, piece positioning, king safety
  - Progressive chess specific heuristics (turn advantage)
- **OpeningBook.java**: Opening move database
- **Settings.java**: AI configuration (difficulty, mode, variation)
- **Statistics.java**: Search statistics and move sequences

AI runs on separate thread (AIRunnable) with configurable time limits:
- Easy: 500ms
- Medium: 2000ms  
- Hard: 30000ms

#### 4. `notes` - Game History & Persistence
- **GameHistory.java**: Records moves for undo/notation display
- **GameStatus.java**: UI status updates (turn counter, game result)
- **Notebook.java**: Saves completed games to external storage

### Key Architectural Patterns

**Dual Board Representation**: The system maintains synchronized `Chessboard` and `Bitboard` instances. UI operations use Chessboard, while AI search uses Bitboard for performance.

**Progressive Chess Turn Management**: The `movesLeft` and `movesMax` fields track multi-move turns. When `movesLeft` reaches 0, `changeTurn()` increments `movesMax` and starts the next turn.

**AI Threading**: AI calculations run on background thread to prevent UI blocking. The thread is interruptible to support undo during AI thinking.

**Move Validation**: All moves go through `GameController.legal()` which validates against the current board's legal move list before execution.

## Code Migration Notes

This project has been migrated from Android Support Library to AndroidX. When modifying code:

- Use `androidx.appcompat.app.AppCompatActivity` instead of `android.support.v7.app.AppCompatActivity`
- Use `androidx.test.*` for testing imports
- The namespace is declared in app/build.gradle, not in AndroidManifest.xml

The app requires storage permissions (WRITE_EXTERNAL_STORAGE, READ_EXTERNAL_STORAGE) for saving game history via Notebook.java.

## Testing

Unit tests are located in `app/src/test/java/com/ijs/vito/progressivechess/`
Instrumented tests are in `app/src/androidTest/java/com/ijs/vito/progressivechess/`

Currently only example tests exist. Consider adding tests for:
- Rules.java move generation
- Progressive chess turn mechanics
- BitHeuristic evaluation function
- GameController state management
