package familytree;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.List;
import java.util.Locale;

public final class Cli {
    private final FamilyTree tree = new FamilyTree();
    private final Renderer indented = new IndentedTreeRenderer();
    private final Renderer line = new LineRenderer();

    public static void main(String[] args) throws Exception {
        new Cli().run();
    }

    private void run() throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
        String line;
        System.out.println("Family Tree CLI (Java 17) — enter commands, CTRL+D to exit");
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            try {
                dispatch(line);
            } catch (IllegalArgumentException iae) {
                System.out.println("ERROR: " + iae.getMessage());
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getClass().getSimpleName() + ": " + e.getMessage());
            }
        }
    }

    private void dispatch(String raw) {
        String cmd = raw.split("\s+", 2)[0].toUpperCase(Locale.ROOT);
        switch (cmd) {
            case "ADD_PERSON" -> addPerson(raw.substring(cmd.length()).trim());
            case "ADD_PARENT_CHILD" -> addParentChild(raw.substring(cmd.length()).trim());
            case "MARRY" -> marry(raw.substring(cmd.length()).trim());
            case "ANCESTORS" -> ancestors(raw.substring(cmd.length()).trim());
            case "DESCENDANTS" -> descendants(raw.substring(cmd.length()).trim());
            case "SIBLINGS" -> siblings(raw.substring(cmd.length()).trim());
            case "SHOW" -> show(raw.substring(cmd.length()).trim());
            default -> System.out.println("Unknown command: " + cmd);
        }
    }

    // ADD_PERSON "Full Name" GENDER BirthYear [DeathYear]
    private void addPerson(String args) {
        args = args.trim();
        if (!args.startsWith("\"")) {
            throw new IllegalArgumentException("Name must be in quotes");
        }
        int endQ = args.indexOf("\"", 1);
        if (endQ < 0) throw new IllegalArgumentException("Unclosed quote for name");
        String name = args.substring(1, endQ);
        String rest = args.substring(endQ + 1).trim();
        String[] toks = rest.split("\\s+");
        if (toks.length < 2) throw new IllegalArgumentException("Usage: ADD_PERSON \"Full Name\" GENDER BirthYear [DeathYear]");
        Gender g = Gender.valueOf(toks[0].toUpperCase(Locale.ROOT));
        int birth = Integer.parseInt(toks[1]);
        Integer death = null;
        if (toks.length >= 3) death = Integer.valueOf(toks[2]);
        Person p = tree.addPerson(name, g, birth, death);
        System.out.println("-> " + p.getId());
    }

    // ADD_PARENT_CHILD parentId childId
    private void addParentChild(String args) {
        String[] toks = args.trim().split("\s+");
        if (toks.length != 2) throw new IllegalArgumentException("Usage: ADD_PARENT_CHILD <parentId> <childId>");
        tree.addParentChild(toks[0], toks[1]);
        System.out.println("OK");
    }

    // MARRY personA personB year
    private void marry(String args) {
        String[] toks = args.trim().split("\s+");
        if (toks.length != 3) throw new IllegalArgumentException("Usage: MARRY <personAId> <personBId> <Year>");
        tree.marry(toks[0], toks[1], Integer.parseInt(toks[2]));
        System.out.println("OK");
    }

    // ANCESTORS personId generations
    private void ancestors(String args) {
        String[] toks = args.trim().split("\s+");
        if (toks.length != 2) throw new IllegalArgumentException("Usage: ANCESTORS <personId> <generations>");
        String id = toks[0];
        int gen = Integer.parseInt(toks[1]);
        TreeNode root = tree.buildAncestorTree(id, gen);
        System.out.println(indented.render(root));
    }

    // DESCENDANTS personId generations
    private void descendants(String args) {
        String[] toks = args.trim().split("\s+");
        if (toks.length != 2) throw new IllegalArgumentException("Usage: DESCENDANTS <personId> <generations>");
        String id = toks[0];
        int gen = Integer.parseInt(toks[1]);
        TreeNode root = tree.buildDescendantTree(id, gen);
        System.out.println(indented.render(root));
    }

    // SIBLINGS personId
    private void siblings(String args) {
        String id = args.trim();
        if (id.isEmpty()) throw new IllegalArgumentException("Usage: SIBLINGS <personId>");
        List<String> sibIds = tree.siblingsOf(id);
        if (sibIds.isEmpty()) {
            System.out.println("<none>");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (String s : sibIds) {
            sb.append(tree.showLine(s)).append(System.lineSeparator());
        }
        System.out.print(sb.toString());
    }

    // SHOW personId
    private void show(String args) {
        String id = args.trim();
        if (id.isEmpty()) throw new IllegalArgumentException("Usage: SHOW <personId>");
        System.out.println(tree.showLine(id));
    }
}