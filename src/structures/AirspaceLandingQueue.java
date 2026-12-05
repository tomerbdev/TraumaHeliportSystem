package structures;

import model.EmergencyHelicopter;
import java.util.NoSuchElementException;

public class AirspaceLandingQueue implements LandingQueueADT {

    private static class Node {
        private EmergencyHelicopter helicopter;
        private Node next;

        public Node(EmergencyHelicopter helicopter) {
            this.helicopter = helicopter;
            next = null;
        }
    }

    private Node front;
    private Node rear;
    private int size;

    public AirspaceLandingQueue() {
        front = null;
        rear = null;
        size = 0;
    }

    @Override
    public boolean isEmpty() { return front == null; }

    @Override
    public int getSize() { return size; }

    @Override
    public void enqueue(EmergencyHelicopter helicopter) {
        if (helicopter == null) {
            throw new IllegalArgumentException("Cannot enqueue null helicopter.");
        }
        Node newNode = new Node(helicopter);
        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            rear = newNode;
        }
        size++;
    }

    @Override
    public EmergencyHelicopter dequeue() {
        if (isEmpty()) throw new NoSuchElementException("Airspace landing queue is empty. No helicopters waiting.");
        EmergencyHelicopter nextChopper = front.helicopter;
        front = front.next;
        if (front == null) rear = null;
        size--;
        return nextChopper;
    }

    @Override
    public EmergencyHelicopter peek() {
        if (isEmpty()) throw new NoSuchElementException("Airspace landing queue is empty. No helicopter at front.");
        return this.front.helicopter;
    }

    @Override
    public boolean containsTailNumber(String tailNumber) {
        if (isEmpty() || tailNumber == null) return false;
        Node current = front;
        while (current != null) {
            if (current.helicopter.getTailNumber().equals(tailNumber)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    @Override
    public void printQueue() {
        if (isEmpty()) {
            System.out.println("  [Airspace Landing Queue is empty]");
            return;
        }
        Node current = front;
        int position = 1;
        while (current != null) {
            System.out.println("  Position " + position + ": " + current.helicopter);
            current = current.next;
            position++;
        }
    }
}