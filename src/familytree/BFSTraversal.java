package familytree;

import java.util.*;
import java.util.function.Function;

public final class BFSTraversal implements TraversalStrategy {
    @Override
    public <T> List<T> traverse(TreeNode root, Function<TreeNode, T> mapper) {
        List<T> result = new ArrayList<>();
        Deque<TreeNode> q = new ArrayDeque<>();
        q.add(root);
        while (!q.isEmpty()) {
            TreeNode n = q.removeFirst();
            result.add(mapper.apply(n));
            q.addAll(n.getChildren());
        }
        return result;
    }
}