import java.util.*;

class TreeNode {
    int val;
    TreeNode left;
    TreeNode right;

    TreeNode() {
    }

    TreeNode(int val) {
        this.val = val;
    }

    TreeNode(int val, TreeNode left, TreeNode right) {
        this.val = val;
        this.left = left;
        this.right = right;
    }
}

public class LinkList {

    static double myPow(double x, int n) {
        if (n == 1)
            return x;
        return

        myPow(x, n - 1);
    }

    class Node {
        TreeNode treeNode;
        int level;

        Node(TreeNode treeNode, int level) {
            this.treeNode = treeNode;
            this.level = level;
        }

    }

    public static void main(String[] args) {
        System.out.println(myPow(2, 10));
    }

    public List<List<Integer>> levelOrder(TreeNode root) {
        List<List<Integer>> ans = new ArrayList<>();
        Queue<Node> q = new LinkedList<>();
        int index = -1;
        q.add(new Node(root, 0));

        while (!q.isEmpty()) {
            int level = q.peek().level;
            TreeNode node = q.peek().treeNode;
            if (level != index) {
                ans.add(new ArrayList<>());
                index++;
            }
            ans.get(level).add(node.val);
            q.add(new Node(node.left, level+1));
            q.add(new Node(node.right, level+1));
        }
        return ans;

    }
}
