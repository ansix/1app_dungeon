# Dungeon Crawler Project

Welcome to the **Dungeon Crawler** project! This is a terminal-based game designed to help you practice core Java concepts, including object-oriented programming, data structures (specifically Linked Lists), and basic game engine logic.

## 🎮 Overview

In this game, you navigate a brave adventurer through multiple levels of a dangerous dungeon. Your goal is to collect treasures, avoid or defeat enemies, and find the stairs to descend deeper into the dungeon.

### Key Features
- **Exploration**: Multi-level dungeon generation with walls, floors, treasures, and enemies.
- **Undo/Redo System**: A robust history system that allows you to undo mistakes and redo actions.
- **Visual Path Tracking**: See exactly where you've been with a dynamic path-drawing system.
- **Interactive Combat**: Face enemies that challenge your quick-thinking skills.
- **Statistics**: Keep track of your HP, Gold, and collected treasures.

## 🕹️ How to Play

### Controls
| Key | Action |
|-----|--------|
| `w` | Move Up |
| `a` | Move Left |
| `s` | Move Down |
| `d` | Move Right |
| `u` | **Undo**: Jump back one step in time |
| `r` | **Redo**: Repeat an undone step |
| `t` | **History**: Toggle the display of your move history |
| `l` | **Path**: Toggle path visualization on the map |
| `h` | **Help**: Show the in-game help menu |
| `q` | **Quit**: Exit the game |

### Map Legend
- `▓` : Wall (Impassable)
- `.` : Floor (Walkable)
- `T` : Treasure (Collect gold!)
- `P` : Player (You)
- `E` : Enemy (Prepare for a challenge!)
- `▲` : Stairs Up (Move to the level above)
- `▼` : Stairs Down (Move to the level below)

## 🛠️ Technical Details

### Project Structure
- `src/main/java/org/dungeon/Main.java`: The main entry point and game loop logic.
- `src/main/java/org/dungeon/DoublyLinkedList.java`: A custom implementation of a Doubly Linked List, essential for the Undo/Redo functionality.
- `src/main/java/org/dungeon/PlayerMove.java`: A class representing a single state in the player's history.
- `src/test/java/org/dungeon/`: Contains JUnit 5 tests to ensure everything is working correctly.

### Technologies
- **Java 25**: Leveraging modern Java features.
- **Maven**: For dependency management and building.
- **JUnit 5**: For unit testing the core components.

## 🚀 Getting Started

### Prerequisites
- JDK 25 or higher
- Apache Maven

### Commands
- **Compile**: `mvn compile`
- **Run the Game**: `mvn exec:java -Dexec.mainClass="org.dungeon.Main"`
- **Run Tests**: `mvn test`

## 🎓 Student Assignments

As you work through this project, pay close attention to:

1.  **Data Structures**: How does the `DoublyLinkedList` manage the move history? Why is a doubly linked list better for Undo/Redo than a singly linked list?
2.  **Algorithm Design**: Examine `calculatePath` in `Main.java`. How are the box-drawing characters determined based on the move sequence?
3.  **Encapsulation**: Look at how `PlayerMove` and `playerStats` (Map) are used to maintain the game state.
4.  **Input Handling**: Observe the `readChar` method. Why is it useful to wrap input logic in its own method, and how does it improve the main game loop's readability?

---
*Happy Coding, and may your treasures be many!*
