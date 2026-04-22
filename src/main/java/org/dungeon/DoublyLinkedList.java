package org.dungeon;

public class DoublyLinkedList<T> {
    // Here we track the start and end of our list
    private Node<T> head;
    private Node<T> tail;
    private int size;

    // A single element in our list
    public static class Node<T> {
        public T data;
        public Node<T> next;
        public Node<T> prev;

        public Node(T data) {
            this.data = data;
        }
    }

    // Simply append to the end
    public void add(T data) {
        Node<T> newNode = new Node<>(data);
        if (head == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }
        size++;
    }

    public int getSize() {
        return size;
    }

    public Node<T> getHead() {
        return head;
    }

    public Node<T> getTail() {
        return tail;
    }

    // Cut everything after a certain point - useful for Undo/Redo
    public void truncateAfter(Node<T> node) {
        if (node == null) {
            head = tail = null;
            size = 0;
        } else {
            node.next = null;
            tail = node;
            // We need to recount the size now
            int newSize = 0;
            Node<T> current = head;
            while (current != null) {
                newSize++;
                current = current.next;
            }
            size = newSize;
        }
    }

    @Override
    public String toString() {
        if (head == null) return "[]";
        StringBuilder sb = new StringBuilder("[");
        Node<T> current = head;
        while (current != null) {
            sb.append(current.data);
            if (current.next != null) {
                sb.append(", ");
            }
            current = current.next;
        }
        sb.append("]");
        return sb.toString();
    }
}
