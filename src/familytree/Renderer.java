package familytree;

/** Strategy for rendering a tree as text. */
public interface Renderer {
    String render(TreeNode root);
}