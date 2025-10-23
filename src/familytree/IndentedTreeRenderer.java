package familytree;

import java.util.List;

public final class IndentedTreeRenderer implements Renderer {

    @Override
    public String render(TreeNode root) {
        StringBuilder sb = new StringBuilder();
        renderRec(root, sb, 0);
        return sb.toString();
    }

    private void renderRec(TreeNode node, StringBuilder sb, int indent) {
        sb.append("  ".repeat(indent))
          .append("- ")
          .append(node.getLabel())
          .append(System.lineSeparator());
        List<TreeNode> kids = node.getChildren();
        for (TreeNode k : kids) {
            renderRec(k, sb, indent + 1);
        }
    }
}