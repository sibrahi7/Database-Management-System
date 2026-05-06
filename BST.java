import java.util.*;

public class BST {
    Node root;

    public boolean insert(int key, Record r) {
        if (contains(key)) {
            return false;
        }
        root = insertRec(root, key, r);
        return true;
    }

    private Node insertRec(Node root, int key, Record r) {
        if (root == null) return new Node(key, r);

        if (key < root.key) {
            root.left = insertRec(root.left, key, r);
        } else if (key > root.key) {
            root.right = insertRec(root.right, key, r);
        }
        return root;
    }

    public Record search(int key) {
        Node curr = root;
        while (curr != null) {
            if (key == curr.key) return curr.record;
            if (key < curr.key) curr = curr.left;
            else curr = curr.right;
        }
        return null;
    }

    public boolean contains(int key) {
        return search(key) != null;
    }

    public void inorder(Node root, List<Record> result) {
        if (root != null) {
            inorder(root.left, result);
            result.add(root.record);
            inorder(root.right, result);
        }
    }

    public List<Record> getAllRecords() {
        List<Record> result = new ArrayList<>();
        inorder(root, result);
        return result;
    }
}