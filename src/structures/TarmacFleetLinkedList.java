package structures;

import model.EmergencyHelicopter;
import java.util.NoSuchElementException;

public class TarmacFleetLinkedList implements FleetListADT {

    private static class Node {
        private EmergencyHelicopter helicopter;
        private Node next;

        public Node(EmergencyHelicopter helicopter) {
            this.helicopter = helicopter;
            this.next = null;
        }
    }

    private Node head;
    private int size;

    public TarmacFleetLinkedList() {
        head = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() { return head == null; }

    @Override
    public int getSize() { return size; }

    @Override
    public void add(EmergencyHelicopter helicopter) {
        if (helicopter == null) {
            throw new IllegalArgumentException("Cannot add null helicopter to tarmac fleet.");
        }
        Node newNode = new Node(helicopter);
        if (isEmpty()) head = newNode;
        else {
            Node current = head;
            while (current.next != null) current = current.next;
            current.next = newNode;
        }
        size++;
    }

    @Override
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

    @Override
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
        return null;
    }

    @Override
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