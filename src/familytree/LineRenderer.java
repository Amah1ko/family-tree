package familytree;

import java.util.stream.Collectors;

public final class LineRenderer implements Renderer {
    @Override
    public String render(TreeNode root) {
        return root.flattenLabels().stream().collect(Collectors.joining(" | "));
    }
}