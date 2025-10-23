package familytree;

import java.util.*;
import java.util.function.Function;

public final class DFSTraversal implements TraversalStrategy {
    @Override
    public <T> List<T> traverse(TreeNode root, Function<TreeNode, T> mapper) {
        List<T> result = new ArrayList<>();
        Deque<TreeNode> stack = new ArrayDeque<>();
        stack.push(root);
        while (!stack.isEmpty()) {
            TreeNode n = stack.pop();
            result.add(mapper.apply(n));
            List<TreeNode> children = n.getChildren();
            for (int i = children.size() - 1; i >= 0; i--) {
                stack.push(children.get(i));
            }
        }
        return result;
    }
}