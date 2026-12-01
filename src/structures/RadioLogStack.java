package structures;

import java.util.NoSuchElementException;

public class RadioLogStack {

    private static class Node {
        private String logEntry;
        private Node next;

        public Node(String logEntry) {
            this.logEntry = logEntry;
            next = null;
        }
    }

    //fields
    private Node top;
    private int size;

    //empty ctor
    public RadioLogStack() {
        top = null;
        size = 0;
    }

    public boolean isEmpty() {return this.top == null;}
    public int getSize() {return this.size;}

    // Push a new radio log onto the top of the stack
    public void push(String logEntry) {
        Node newNode = new Node(logEntry);
        newNode.next = this.top;
        this.top = newNode;
        this.size++;
    }

    // Pop and return the most recent log entry; handles empty stack safely
    public String pop() {
        if (isEmpty())throw new NoSuchElementException("Radio log stack is empty. Nothing to pop.");
        String removed = top.logEntry;
        top = top.next;
        size--;
        return removed;
    }

    // Peek at the top log entry without removing it; handles empty stack safely
    public String peek() {
        if (isEmpty()) throw new NoSuchElementException("Radio log stack is empty. Nothing to peek.");
        return top.logEntry;
    }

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