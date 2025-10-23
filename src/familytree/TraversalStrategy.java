package familytree;

import java.util.List;
import java.util.function.Function;

/**
 * Strategy pattern for traversing a tree of nodes.
 */
public interface TraversalStrategy {
    <T> List<T> traverse(TreeNode root, Function<TreeNode, T> mapper);
}