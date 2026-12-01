package structures;

import model.Responder;
import java.util.NoSuchElementException;

public class ResponderBST {

    private static class TreeNode {
        private Responder responder;
        private TreeNode left;
        private TreeNode right;

        public TreeNode(Responder responder) {
            this.responder = responder;
            left = null;
            right = null;
        }
    }

    private TreeNode root;

    public ResponderBST() {root = null;}

    public boolean isEmpty() { return root == null;}

    // Lexicographical comparison using length() and charAt()
    private int compareIds(String id1, String id2) {
        int minLen = Math.min(id1.length(), id2.length());
        for (int i = 0; i < minLen; i++) {
            char c1 = id1.charAt(i);
            char c2 = id2.charAt(i);
            if (c1 != c2) {
                return c1 - c2;
            }
        }
        return id1.length() - id2.length();
    }

    //Insert a responder into the BST sorted by responderId
    public void insert(Responder responder) {
        if (responder == null || responder.getResponderId() == null) {
            return; // Safely ignore invalid null input instead of crashing
        }
        root = insertRecursive(root, responder);
    }

    private TreeNode insertRecursive(TreeNode current, Responder responder) {
        if (current == null) return new TreeNode(responder);
        int cmp = compareIds(responder.getResponderId(), current.responder.getResponderId());
        if (cmp < 0) current.left = insertRecursive(current.left, responder);
        else if (cmp > 0) current.right = insertRecursive(current.right, responder);
        else {
            System.out.println("  [Notice] Existing responder ID '" + responder.getResponderId() + "' updated.");
            current.responder = responder;
        }
        return current;
    }

    //Search for a responder by ID; handles empty tree and null input safely
    public Responder search(String responderId) {
        if (responderId == null) return null;
        if (isEmpty()) throw new NoSuchElementException("Responder directory BST is empty. Cannot search.");
        return searchRecursive(root, responderId);
    }

    private Responder searchRecursive(TreeNode current, String responderId) {
        if (current == null) return null;
        int cmp = compareIds(responderId, current.responder.getResponderId());
        if (cmp == 0) return current.responder;
        else if (cmp < 0) return searchRecursive(current.left, responderId);
        else return searchRecursive(current.right, responderId);
    }

    // In-order traversal prints all responders sorted alphabetically/numerically by ID
    public void printInOrder() {
        if (isEmpty()) {
            System.out.println("  [Responder BST is empty]");
            return;
        }
        inOrderRecursive(root);
    }

    private void inOrderRecursive(TreeNode node) {
        if (node != null) {
            inOrderRecursive(node.left);
            System.out.println("  - " + node.responder);
            inOrderRecursive(node.right);
        }
    }
}