package org.dungeon;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PlayerMoveTest {

    @Test
    public void testConstructorAndGetters() {
        PlayerMove move = new PlayerMove("w", 5, 10, 1);
        assertEquals("w", move.getMovement());
        assertEquals(5, move.getPosX());
        assertEquals(10, move.getPosY());
        assertEquals(1, move.getLevel());
    }

    @Test
    public void testToString() {
        PlayerMove move = new PlayerMove("s", 3, 4, 0);
        assertEquals("{s -> Lvl 0 (3, 4)}", move.toString());
    }
}
