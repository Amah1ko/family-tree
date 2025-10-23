package familytree;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Composite Pattern (required)
 * TreeNode is the component; PersonTreeNode is the composite/leaf.
 * We create immutable tree snapshots for queries (ancestors/descendants).
 */
public interface TreeNode {
    String getLabel();
    List<TreeNode> getChildren();

    default List<String> flattenLabels() {
        List<String> out = new ArrayList<>();
        flatten(this, out);
        return out;
    }

    private static void flatten(TreeNode n, List<String> out) {
        out.add(n.getLabel());
        for (TreeNode c : n.getChildren()) flatten(c, out);
    }

    static TreeNode leaf(String label) {
        return new SimpleNode(label, Collections.emptyList());
    }

    static TreeNode of(String label, List<TreeNode> children) {
        return new SimpleNode(label, children);
    }

    final class SimpleNode implements TreeNode {
        private final String label;
        private final List<TreeNode> children;

        public SimpleNode(String label, List<TreeNode> children) {
            this.label = label;
            this.children = List.copyOf(children);
        }

        @Override public String getLabel() { return label; }
        @Override public List<TreeNode> getChildren() { return children; }
    }
}