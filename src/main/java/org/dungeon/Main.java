package org.dungeon;

import java.util.HashMap;
import java.util.Random;
import java.util.Scanner;

public class Main {
    // Adding some color for the console output
    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_PURPLE = "\u001B[35m";
    private static final String ANSI_GOLD = "\u001B[33m"; // A nice golden yellow
    private static final String ANSI_LIGHT_BLUE = "\u001B[94m";
    private static final String ANSI_GREEN = "\u001B[32m";

    // Symbols for our dungeon world
    private static final char WALL = '▓';
    private static final char FLOOR = '.';
    private static final char TREASURE = 'T';
    private static final char PLAYER = 'P';
    private static final char ENEMY = 'E';
    private static final char STAIRS_UP = '▲';
    private static final char STAIRS_DOWN = '▼';

    public static void main(String[] args) {
        int rows = 10;
        int cols = 20;
        int levels = 3;
        char[][][] dungeonMap = new char[levels][rows][cols];
        Random random = new Random();
        Scanner scanner = new Scanner(System.in);

        int totalTreasures = 0;
        int currentLevel = 0;

        // We put the stats in a Map to stay flexible for future changes
        HashMap<String, Integer> playerStats = new HashMap<>();
        playerStats.put("hp", 100);
        playerStats.put("gold", 0);
        playerStats.put("collectedTreasures", 0);

        // History for moves to enable Undo/Redo functionality
        DoublyLinkedList<PlayerMove> moveHistory = new DoublyLinkedList<>();
        DoublyLinkedList.Node<PlayerMove> currentMoveNode = null;

        // Map generation
        totalTreasures = generateMap(dungeonMap, random);

        // Start position of the player on Level 0
        // and check if it is the floor!!!
        int playerRow, playerCol;
        do {
            playerRow = random.nextInt(rows - 2) + 1;
            playerCol = random.nextInt(cols - 2) + 1;
        } while (dungeonMap[currentLevel][playerRow][playerCol] != FLOOR);

        // Log the starting point in the history
        moveHistory.add(new PlayerMove("Start", playerCol, playerRow, currentLevel));
        currentMoveNode = moveHistory.getTail();

        boolean running = true;
        boolean showHistory = false;
        boolean showPath = false;

        // game loop
        while (running) {
            // First, display the status report
            System.out.println("\nStatus: Level=" + (currentLevel + 1) + ", HP=" + playerStats.get("hp") +
                    ", Gold=" + playerStats.get("gold") +
                    ", Treasures: " + playerStats.get("collectedTreasures") + "/" + totalTreasures);

            // History
            if (showHistory) {
                printHistory(moveHistory, currentMoveNode);
            }

            // Path calculation
            char[][] pathSymbols = calculatePath(currentLevel, rows, cols, moveHistory, currentMoveNode, showPath);

            // Print the current dungeon level
            printDungeonLevel(currentLevel, playerRow, playerCol, dungeonMap, pathSymbols, showPath);

            // What does the player want to do?
            System.out.print("Action (w,a,s,d, u=Undo, r=Redo, t=History, l=Path, h=Help, q=Quit): ");
            char action = readChar(scanner);

            if (action == '\0') continue;
            int nextRow = playerRow;
            int nextCol = playerCol;

            switch (action) {
                case 'q':
                    running = false;
                    System.out.println("Goodbye! Game ended.");
                    continue;
                case 'h':
                    System.out.println("\n--- Quick Help ---");
                    System.out.println("w - Move up");
                    System.out.println("a - Move left");
                    System.out.println("s - Move down");
                    System.out.println("d - Move right");
                    System.out.println("u - Go back one step (Undo)");
                    System.out.println("r - Redo that step (Redo)");
                    System.out.println("t - History on/off");
                    System.out.println("l - Path on/off");
                    System.out.println("h - This help");
                    System.out.println("q - Give up");
                    continue;
                case 'u':
                    if (currentMoveNode != null && currentMoveNode.prev != null) {
                        // We travel back in time
                        currentMoveNode = currentMoveNode.prev;

                        currentLevel = currentMoveNode.data.getLevel();
                        playerRow = currentMoveNode.data.getPosY();
                        playerCol = currentMoveNode.data.getPosX();

                        System.out.println("Undo: We jumped back one step.");
                    } else {
                        System.out.println("Can't go back any further!");
                    }
                    continue;
                case 'r':
                    if (currentMoveNode != null && currentMoveNode.next != null) {
                        // And forward again
                        currentMoveNode = currentMoveNode.next;

                        currentLevel = currentMoveNode.data.getLevel();
                        playerRow = currentMoveNode.data.getPosY();
                        playerCol = currentMoveNode.data.getPosX();

                        System.out.println("Redo: Step was repeated.");
                    } else {
                        System.out.println("Nothing left to repeat!");
                    }
                    continue;
                case 't':
                    showHistory = !showHistory;
                    System.out.println("History is now " + (showHistory ? "on." : "off."));
                    continue;
                case 'l':
                    showPath = !showPath;
                    System.out.println("Path display is now " + (showPath ? "on." : "off."));
                    continue;
                case 'w':
                    nextRow--;
                    break;
                case 's':
                    nextRow++;
                    break;
                case 'a':
                    nextCol--;
                    break;
                case 'd':
                    nextCol++;
                    break;
                default:
                    System.out.println("Unknown action, try again!");
                    continue;
            }

            // Can we move there?
            if (dungeonMap[currentLevel][nextRow][nextCol] != WALL) {
                boolean canMove = true;
                char targetTile = dungeonMap[currentLevel][nextRow][nextCol];

                // there is an enemy - ask a terribly impossible question!
                if (targetTile == ENEMY) {
                    int num1 = random.nextInt(10) + 1;
                    int num2 = random.nextInt(10) + 1;
                    System.out.print(ANSI_RED + "An enemy blocks the way! Quick, what is " + num1 + " + " + num2 + "? " + ANSI_RESET);
                    String answerStr = scanner.nextLine();
                    try {
                        int answer = Integer.parseInt(answerStr);
                        if (answer == (num1 + num2)) {
                            System.out.println("Nice! The enemy is history.");
                            dungeonMap[currentLevel][nextRow][nextCol] = FLOOR;
                            targetTile = FLOOR;
                        } else {
                            System.out.println("Ouch! That was wrong. The enemy hits you, and you lose 20 HP.");
                            playerStats.put("hp", playerStats.get("hp") - 20);
                            canMove = false;
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("In all the excitement, you made a typo. 20 HP penalty!");
                        playerStats.put("hp", playerStats.get("hp") - 20);
                        canMove = false;
                    }

                    if (playerStats.get("hp") <= 0) {
                        System.out.println(ANSI_RED + "That's it for you... GAME OVER!" + ANSI_RESET);
                        running = false;
                        canMove = false;
                    }
                }

                if (canMove) {
                    // A treasure! We'll take that, obviously.
                    if (targetTile == TREASURE) {
                        playerStats.put("collectedTreasures", playerStats.get("collectedTreasures") + 1);
                        dungeonMap[currentLevel][nextRow][nextCol] = FLOOR;
                    }

                    // If we start moving after an undo, we cut off the "future"
                    if (currentMoveNode != moveHistory.getTail()) {
                        moveHistory.truncateAfter(currentMoveNode);
                    }

                    playerRow = nextRow;
                    playerCol = nextCol;

                    // Handle stairs
                    int[] pos = {currentLevel, playerRow, playerCol};
                    targetTile = handleStairs(targetTile, pos, levels, dungeonMap);
                    currentLevel = pos[0];
                    playerRow = pos[1];
                    playerCol = pos[2];

                    // Add Movement to history
                    moveHistory.add(new PlayerMove(String.valueOf(action), playerCol, playerRow, currentLevel));
                    currentMoveNode = moveHistory.getTail();

                    // Have we won yet?
                    if (playerStats.get("collectedTreasures") == totalTreasures) {
                        System.out.println("\nAmazing! You found all " + totalTreasures + " treasures. You won!");
                        running = false;
                    }
                }
            } else {
                System.out.println("Bam! You walked into a wall.");
            }
        }
        System.out.println("\n--- Here is your entire journey again: ---");
        System.out.println(moveHistory.toString());
        scanner.close();
    }


    /**
     * Prints the movement history of the player to the console.
     * The current position in history is highlighted.
     */
    private static void printHistory(DoublyLinkedList<PlayerMove> moveHistory, DoublyLinkedList.Node<PlayerMove> currentMoveNode) {
        System.out.println("--- Your path so far (current position highlighted in purple) ---");
        DoublyLinkedList.Node<PlayerMove> current = moveHistory.getHead();
        while (current != null) {
            if (current == currentMoveNode) {
                System.out.print(ANSI_PURPLE + ">> " + current.data + " <<" + ANSI_RESET);
            } else {
                System.out.print(current.data);
            }
            if (current.next != null) {
                System.out.print(", ");
            }
            current = current.next;
        }
        System.out.println("\n---------------------------------------------------");
    }

    /**
     * Prints the current dungeon level map to the console, including player,
     * enemies, treasures, stairs, and the movement path if enabled.
     * Walls are rendered using fancy box-drawing characters.
     */
    private static void printDungeonLevel(int currentLevel, int playerRow, int playerCol, char[][][] dungeonMap, char[][] pathSymbols, boolean showPath) {
        int rows = dungeonMap[currentLevel].length;
        int cols = dungeonMap[currentLevel][0].length;

        System.out.println("Dungeon Map (Level " + (currentLevel + 1) + "):");
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (i == playerRow && j == playerCol) {
                    System.out.print(ANSI_PURPLE + PLAYER + ANSI_RESET + " ");
                } else {
                    char currentSymbol = dungeonMap[currentLevel][i][j];
                    if (showPath && pathSymbols[i][j] != 0) {
                        System.out.print(ANSI_LIGHT_BLUE + pathSymbols[i][j] + ANSI_RESET + " ");
                    } else if (currentSymbol == ENEMY) {
                        System.out.print(ANSI_RED + currentSymbol + ANSI_RESET + " ");
                    } else if (currentSymbol == TREASURE) {
                        System.out.print(ANSI_GOLD + currentSymbol + ANSI_RESET + " ");
                    } else if (currentSymbol == STAIRS_UP || currentSymbol == STAIRS_DOWN) {
                        System.out.print(ANSI_LIGHT_BLUE + currentSymbol + ANSI_RESET + " ");
                    } else if (currentSymbol == WALL) {
                        // Build fancy walls with Box-Drawing characters
                        boolean u = (i > 0 && dungeonMap[currentLevel][i - 1][j] == WALL);
                        boolean d = (i < rows - 1 && dungeonMap[currentLevel][i + 1][j] == WALL);
                        boolean l = (j > 0 && dungeonMap[currentLevel][i][j - 1] == WALL);
                        boolean r = (j < cols - 1 && dungeonMap[currentLevel][i][j + 1] == WALL);

                        char wallChar;
                        if (u && d && l && r) wallChar = '╬';
                        else if (u && d && l) wallChar = '╣';
                        else if (u && d && r) wallChar = '╠';
                        else if (u && l && r) wallChar = '╩';
                        else if (d && l && r) wallChar = '╦';
                        else if (u && d) wallChar = '║';
                        else if (l && r) wallChar = '═';
                        else if (u && l) wallChar = '╝';
                        else if (u && r) wallChar = '╚';
                        else if (d && l) wallChar = '╗';
                        else if (d && r) wallChar = '╔';
                        else if (u || d) wallChar = '║';
                        else wallChar = '═';

                        System.out.print(ANSI_GREEN + wallChar + ANSI_RESET + " ");
                    } else {
                        System.out.print(currentSymbol + " ");
                    }
                }
            }
            System.out.println();
        }
    }

    /**
     * Calculates the ASCII/Unicode box-drawing characters for the movement path.
     * Returns a 2D array representing the symbols to be drawn on the map.
     */
    private static char[][] calculatePath(int level, int rows, int cols, DoublyLinkedList<PlayerMove> moveHistory,
                                          DoublyLinkedList.Node<PlayerMove> currentMoveNode, boolean showPath) {
        char[][] pathSymbols = new char[rows][cols];
        if (!showPath) return pathSymbols;

        // If the path is enabled, we calculate the fancy lines
        DoublyLinkedList.Node<PlayerMove> node = moveHistory.getHead();
        while (node != null && node != currentMoveNode) {
            if (node.data.getLevel() == level) {
                int x = node.data.getPosX();
                int y = node.data.getPosY();
                DoublyLinkedList.Node<PlayerMove> next = node.next;

                if (next != null && next.data.getLevel() == level) {
                    // We check where we came from and where we are going
                    // Where did we come from?
                    int fromDX = 0, fromDY = 0;
                    if (node.prev != null && node.prev.data.getLevel() == level) {
                        fromDX = x - node.prev.data.getPosX();
                        fromDY = y - node.prev.data.getPosY();
                    }

                    // And where is the journey headed?
                    int toDX = next.data.getPosX() - x;
                    int toDY = next.data.getPosY() - y;

                    if (node.prev == null || node.prev.data.getLevel() != level || node.data.getMovement().equals("Start")) {
                        // At the starting point of this level, we simply point in the first direction
                        if (toDX != 0) pathSymbols[y][x] = '─';
                        else if (toDY != 0) pathSymbols[y][x] = '│';
                    } else {
                        // In the middle: either straight ahead or a fancy curve
                        if (fromDX == toDX && fromDY == toDY) {
                            // Straight ahead
                            if (toDX != 0) pathSymbols[y][x] = '─';
                            else if (toDY != 0) pathSymbols[y][x] = '│';
                        } else {
                            // Here we turn - Corner detection
                            if ((fromDX == 1 && toDY == 1) || (fromDY == -1 && toDX == -1)) pathSymbols[y][x] = '┐';
                            else if ((fromDX == 1 && toDY == -1) || (fromDY == 1 && toDX == -1)) pathSymbols[y][x] = '┘';
                            else if ((fromDX == -1 && toDY == 1) || (fromDY == -1 && toDX == 1)) pathSymbols[y][x] = '┌';
                            else if ((fromDX == -1 && toDY == -1) || (fromDY == 1 && toDX == 1)) pathSymbols[y][x] = '└';
                        }
                    }
                }
            }
            node = node.next;
        }
        return pathSymbols;
    }

    /**
     * Fills the dungeon map with walls, treasures, enemies, and floor tiles.
     */
    public static int generateMap(char[][][] dungeon, Random random) {
        int totalTreasures = 0;
        int levels = dungeon.length;
        int rows = dungeon[0].length;
        int cols = dungeon[0][0].length;

        for (int l = 0; l < levels; l++) {
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    if (i == 0 || i == rows - 1 || j == 0 || j == cols - 1) {
                        dungeon[l][i][j] = WALL;
                    } else {
                        int chance = random.nextInt(100);
                        if (chance < 25) {
                            dungeon[l][i][j] = WALL;
                        } else if (chance < 30) {
                            dungeon[l][i][j] = TREASURE;
                            totalTreasures++;
                        } else if (chance < 35) {
                            dungeon[l][i][j] = ENEMY;
                        } else {
                            dungeon[l][i][j] = FLOOR;
                        }
                    }
                }
            }
            // Place stairs
            if (l < levels - 1) {
                placeSpecialTile(dungeon[l], STAIRS_DOWN, random);
            }
            if (l > 0) {
                placeSpecialTile(dungeon[l], STAIRS_UP, random);
            }
        }
        return totalTreasures;
    }

    private static void placeSpecialTile(char[][] levelMap, char tile, Random random) {
        int r, c;
        do {
            r = random.nextInt(levelMap.length - 2) + 1;
            c = random.nextInt(levelMap[0].length - 2) + 1;
        } while (levelMap[r][c] != FLOOR);
        levelMap[r][c] = tile;
    }

    /**
     * Checks if the player is on a stairs tile and moves them to the next/previous level if so.
     * Updates the level and player coordinates in the provided position array.
     * Returns the target tile (the stairs on the new level) to be stored in history.
     */
    private static char handleStairs(char targetTile, int[] pos, int levels, char[][][] dungeonMap) {
        int currentLevel = pos[0];
        int playerRow = pos[1];
        int playerCol = pos[2];
        int rows = dungeonMap[0].length;
        int cols = dungeonMap[0][0].length;

        if (targetTile == STAIRS_DOWN && currentLevel < levels - 1) {
            currentLevel++;
            System.out.println("You descend deeper into the dungeon...");
            // Find the STAIRS_UP on the next level
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    if (dungeonMap[currentLevel][i][j] == STAIRS_UP) {
                        playerRow = i;
                        playerCol = j;
                        targetTile = STAIRS_UP;
                        break;
                    }
                }
            }
        } else if (targetTile == STAIRS_UP && currentLevel > 0) {
            currentLevel--;
            System.out.println("You climb back up a level.");
            // Find the STAIRS_DOWN on the previous level
            for (int i = 0; i < rows; i++) {
                for (int j = 0; j < cols; j++) {
                    if (dungeonMap[currentLevel][i][j] == STAIRS_DOWN) {
                        playerRow = i;
                        playerCol = j;
                        targetTile = STAIRS_DOWN;
                        break;
                    }
                }
            }
        }

        pos[0] = currentLevel;
        pos[1] = playerRow;
        pos[2] = playerCol;
        return targetTile;
    }

    /**
     * Reads a single character from the console.
     * This makes it easier to handle single-key actions.
     */
    private static char readChar(Scanner scanner) {
        if (!scanner.hasNextLine()) return 'q'; // Treat end of input as quit
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? '\0' : input.toLowerCase().charAt(0);
    }
}
