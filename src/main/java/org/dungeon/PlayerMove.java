package org.dungeon;

// This class stores a single step taken by the player
public class PlayerMove {
    private String movement; // Which key was pressed?
    private int posX;        // Where is the player on the X-axis now?
    private int posY;        // And on the Y-axis?
    private int level;       // On which level are we?

    public PlayerMove(String movement, int posX, int posY, int level) {
        this.movement = movement;
        this.posX = posX;
        this.posY = posY;
        this.level = level;
    }

    public String getMovement() { return movement; }
    public int getPosX() { return posX; }
    public int getPosY() { return posY; }
    public int getLevel() { return level; }

    @Override
    public String toString() {
        // So we can print the history nicely
        return "{" + movement + " -> Lvl " + level + " (" + posX + ", " + posY + ")}";
    }
}
