package structures;

import exceptions.ResponderUnavailableException;
import model.Responder;
import java.util.NoSuchElementException;

public class ResponderBST implements ResponderTreeADT {

    private static class TreeNode {
        private Responder responder;
        private TreeNode left;
        private TreeNode right;

        public TreeNode(Responder responder) {
            this.responder = responder;
        }
    }

    private TreeNode root;

    public ResponderBST() { root = null; }

    @Override
    public boolean isEmpty() { return root == null; }

    private int compareIds(String id1, String id2) {
        int minLen = Math.min(id1.length(), id2.length());
        for (int i = 0; i < minLen; i++) {
            char c1 = id1.charAt(i);
            char c2 = id2.charAt(i);
            if (c1 != c2) return c1 - c2;
        }
        return id1.length() - id2.length();
    }

    @Override
    public void insert(Responder responder) throws ResponderUnavailableException {
        if (responder == null || responder.getResponderId() == null) {
            throw new IllegalArgumentException("Cannot insert null responder into BST.");
        }
        root = insertRecursive(root, responder);
    }

    private TreeNode insertRecursive(TreeNode current, Responder responder) throws ResponderUnavailableException {
        if (current == null) return new TreeNode(responder);
        int cmp = compareIds(responder.getResponderId(), current.responder.getResponderId());
        if (cmp < 0) {
            current.left = insertRecursive(current.left, responder);
        } else if (cmp > 0) {
            current.right = insertRecursive(current.right, responder);
        } else {
            throw new ResponderUnavailableException("Duplicate Responder ID '" + responder.getResponderId() + "' already exists in directory.");
        }
        return current;
    }

    @Override
    public Responder search(String responderId) {
        if (responderId == null || responderId.trim().isEmpty()) {
            throw new IllegalArgumentException("Search ID cannot be empty.");
        }
        if (isEmpty()) {
            throw new NoSuchElementException("Responder directory BST is empty. Cannot search.");
        }
        return searchRecursive(root, responderId.trim().toUpperCase());
    }

    private Responder searchRecursive(TreeNode current, String responderId) {
        if (current == null) return null;
        int cmp = compareIds(responderId, current.responder.getResponderId());
        if (cmp == 0) return current.responder;
        else if (cmp < 0) return searchRecursive(current.left, responderId);
        else return searchRecursive(current.right, responderId);
    }

    @Override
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