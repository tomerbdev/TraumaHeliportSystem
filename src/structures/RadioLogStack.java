package structures;

import java.util.NoSuchElementException;

public class RadioLogStack implements LogStackADT {

    private static class Node {
        private String logEntry;
        private Node next;

        public Node(String logEntry) {
            this.logEntry = logEntry;
            next = null;
        }
    }

    private Node top;
    private int size;

    public RadioLogStack() {
        top = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() { return this.top == null; }

    @Override
    public int getSize() { return this.size; }

    @Override
    public void push(String logEntry) {
        if (logEntry == null || logEntry.trim().isEmpty()) {
            throw new IllegalArgumentException("Radio log entry cannot be null or empty.");
        }
        Node newNode = new Node(logEntry);
        newNode.next = this.top;
        this.top = newNode;
        this.size++;
    }

    @Override
    public String pop() {
        if (isEmpty()) throw new NoSuchElementException("Radio log stack is empty. Nothing to pop.");
        String removed = top.logEntry;
        top = top.next;
        size--;
        return removed;
    }

    @Override
    public String peek() {
        if (isEmpty()) throw new NoSuchElementException("Radio log stack is empty. Nothing to peek.");
        return top.logEntry;
    }

    @Override
    public void printAllLogs() {
        if (isEmpty()) {
            System.out.println("  [Radio Log Stack is currently empty]");
            return;
        }
        Node current = top;
        int index = 1;
        while (current != null) {
            System.out.println("  " + index + ". " + current.logEntry);
            current = current.next;
            index++;
        }
    }
}