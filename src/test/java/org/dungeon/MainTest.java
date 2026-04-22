package org.dungeon;

import org.junit.jupiter.api.Test;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

public class MainTest {

    @Test
    public void testGenerateMap() {
        int levels = 2;
        int rows = 5;
        int cols = 5;
        char[][][] dungeon = new char[levels][rows][cols];
        Random random = new Random(42); // Seed for reproducibility

        int treasures = Main.generateMap(dungeon, random);

        assertTrue(treasures >= 0);
        
        // Check boundaries
        for (int l = 0; l < levels; l++) {
            for (int i = 0; i < rows; i++) {
                assertEquals('▓', dungeon[l][i][0]);
                assertEquals('▓', dungeon[l][i][cols - 1]);
            }
            for (int j = 0; j < cols; j++) {
                assertEquals('▓', dungeon[l][0][j]);
                assertEquals('▓', dungeon[l][rows - 1][j]);
            }
        }
    }
}
