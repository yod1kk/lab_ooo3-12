public class DishBinaryTree {

    private static class Node {
        Dish data;
        Node left;
        Node right;

        Node(Dish data) {
            this.data = data;
        }
    }

    private Node root;

    public void insert(Dish dish) {
        if (dish != null) {
            root = insertRecursive(root, dish);
        }
    }

    private Node insertRecursive(Node current, Dish dish) {
        if (current == null) {
            return new Node(dish);
        }
        if (dish.getPrice() < current.data.getPrice() ||
                (dish.getPrice() == current.data.getPrice() && dish.getId() < current.data.getId())) {
            current.left = insertRecursive(current.left, dish);
        } else if (dish.getPrice() > current.data.getPrice() ||
                (dish.getPrice() == current.data.getPrice() && dish.getId() > current.data.getId())) {
            current.right = insertRecursive(current.right, dish);
        }
        return current;
    }

    public void printInOrder() {
        System.out.println("   [In-Order обхід — за зростанням ціни]:");
        inOrderRecursive(root);
    }

    private void inOrderRecursive(Node node) {
        if (node != null) {
            inOrderRecursive(node.left);
            System.out.printf("     - %-20s : %7.2f грн\n", node.data.getName(), node.data.getPrice());
            inOrderRecursive(node.right);
        }
    }

    public void printPreOrder() {
        System.out.println("   [Pre-Order обхід — структура дерева від кореня]:");
        preOrderRecursive(root);
    }

    private void preOrderRecursive(Node node) {
        if (node != null) {
            System.out.printf("     * %-20s : %7.2f грн\n", node.data.getName(), node.data.getPrice());
            preOrderRecursive(node.left);
            preOrderRecursive(node.right);
        }
    }
}