package structures;

import model.EmergencyHelicopter;
import java.util.NoSuchElementException;

public class TarmacFleetLinkedList {

    private static class Node {
        private EmergencyHelicopter helicopter;
        private Node next;

        public Node(EmergencyHelicopter helicopter) {
            this.helicopter = helicopter;
            this.next = null;
        }
    }

    //fields
    private Node head;
    private int size;

    //empty ctor
    public TarmacFleetLinkedList() {
        head = null;
        size = 0;
    }

    //getters
    public boolean isEmpty() {
        return head == null;
    }
    public int getSize() {
        return size;
    }

    // Add a helicopter to the tarmac list
    public void add(EmergencyHelicopter helicopter) {
        Node newNode = new Node(helicopter);
        if (isEmpty()) head = newNode;
        else {
            Node current = head;
            while (current.next != null) current = current.next;
            current.next = newNode;
        }
        size++;
    }

    // Search for a helicopter by tail number (returns null if not found)
    public EmergencyHelicopter searchByTailNumber(String tailNumber) {
        if (isEmpty() || tailNumber == null) return null;
        Node current = head;
        while (current != null) {
            if (current.helicopter.getTailNumber().equals(tailNumber))
                return current.helicopter;
            current = current.next;
        }
        return null;
    }

    // Remove a helicopter by tail number when it departs; handles empty list
    public EmergencyHelicopter removeByTailNumber(String tailNumber) {
        if (isEmpty())
            throw new NoSuchElementException("Tarmac fleet list is empty. Cannot remove helicopter.");
        if (head.helicopter.getTailNumber().equals(tailNumber)) {
            EmergencyHelicopter removed = head.helicopter;
            head = head.next;
            size--;
            return removed;
        }

        Node current = head;
        while (current.next != null) {
            if (current.next.helicopter.getTailNumber().equals(tailNumber)) {
                EmergencyHelicopter removed = current.next.helicopter;
                current.next = current.next.next;
                size--;
                return removed;
            }
            current = current.next;
        }
        return null; // Not found in list
    }

    public void printAllHelicopters() {
        if (isEmpty()) {
            System.out.println("  [No helicopters currently on the tarmac]");
            return;
        }
        Node current = head;
        while (current != null) {
            System.out.println("  - " + current.helicopter);
            current = current.next;
        }
    }
}