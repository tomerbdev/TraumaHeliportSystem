package structures;

import model.EmergencyHelicopter;
import java.util.NoSuchElementException;

public class AirspaceLandingQueue {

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

    public boolean isEmpty() {return front == null;}
    public int getSize() {return size;}

    // Add an inbound helicopter to the back of the landing queue
    public void enqueue(EmergencyHelicopter helicopter) {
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

    // Remove and return the next helicopter cleared to land; handles empty queue
    public EmergencyHelicopter dequeue() {
        if (isEmpty()) throw new NoSuchElementException("Airspace landing queue is empty. No helicopters waiting.");
        EmergencyHelicopter nextChopper = front.helicopter;
        front = front.next;
        if (front == null) rear = null;
        size--;
        return nextChopper;
    }

    // View the next helicopter in line without removing it; handles empty queue
    public EmergencyHelicopter peek() {
        if (isEmpty()) throw new NoSuchElementException("Airspace landing queue is empty. No helicopter at front.");
        return this.front.helicopter;
    }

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