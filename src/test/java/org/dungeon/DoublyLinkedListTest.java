package org.dungeon;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DoublyLinkedListTest {

    @Test
    public void testAddAndSize() {
        DoublyLinkedList<Integer> list = new DoublyLinkedList<>();
        assertEquals(0, list.getSize());
        assertNull(list.getHead());
        assertNull(list.getTail());

        list.add(10);
        assertEquals(1, list.getSize());
        assertNotNull(list.getHead());
        assertEquals(10, list.getHead().data);
        assertEquals(list.getHead(), list.getTail());

        list.add(20);
        assertEquals(2, list.getSize());
        assertEquals(10, list.getHead().data);
        assertEquals(20, list.getTail().data);
        assertEquals(list.getHead().next, list.getTail());
        assertEquals(list.getTail().prev, list.getHead());
    }

    @Test
    public void testTruncateAfter() {
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        list.add("A");
        list.add("B");
        list.add("C");
        list.add("D");

        DoublyLinkedList.Node<String> nodeB = list.getHead().next;
        list.truncateAfter(nodeB);

        assertEquals(2, list.getSize());
        assertEquals("B", list.getTail().data);
        assertNull(nodeB.next);
    }

    @Test
    public void testTruncateAfterNull() {
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        list.add("A");
        list.add("B");

        list.truncateAfter(null);

        assertEquals(0, list.getSize());
        assertNull(list.getHead());
        assertNull(list.getTail());
    }

    @Test
    public void testToString() {
        DoublyLinkedList<Integer> list = new DoublyLinkedList<>();
        assertEquals("[]", list.toString());

        list.add(1);
        assertEquals("[1]", list.toString());

        list.add(2);
        assertEquals("[1, 2]", list.toString());
    }
}
