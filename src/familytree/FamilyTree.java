package familytree;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Aggregate/root registry. Stores people and relationships in memory.
 */
public final class FamilyTree {
    private final Map<String, Person> people = new LinkedHashMap<>();
    private final Map<String, Set<String>> parentsOf = new HashMap<>();   // childId -> {parentIds}
    private final Map<String, Set<String>> childrenOf = new HashMap<>();  // parentId -> {childIds}
    private final Map<String, SpouseRecord> spouseOf = new HashMap<>();   // personId -> spouse record (active or historical single latest)

    public Person addPerson(String fullName, Gender gender, int birthYear, Integer deathYear) {
        Person p = PersonFactory.create(fullName, gender, birthYear, deathYear);
        if (people.containsKey(p.getId())) throw new IllegalStateException("Duplicate id (should not happen): " + p.getId());
        people.put(p.getId(), p);
        parentsOf.putIfAbsent(p.getId(), new LinkedHashSet<>());
        childrenOf.putIfAbsent(p.getId(), new LinkedHashSet<>());
        return p;
    }

    public Person requirePerson(String id) {
        Person p = people.get(id);
        if (p == null) throw new IllegalArgumentException("Unknown person id: " + id);
        return p;
    }

    public void addParentChild(String parentId, String childId) {
        Person parent = requirePerson(parentId);
        Person child = requirePerson(childId);
        // max 2 parents
        Set<String> parents = parentsOf.get(childId);
        if (parents.size() >= 2 && !parents.contains(parentId)) {
            throw new IllegalArgumentException("Child already has 2 parents");
        }
        // prevent cycles (cannot make ancestor a child)
        if (isAncestorOf(childId, parentId)) {
            throw new IllegalArgumentException("Cycle detected: would make " + parentId + " a descendant of their child " + childId);
        }
        // link both ways
        parents.add(parentId);
        childrenOf.get(parentId).add(childId);
    }

    public void marry(String aId, String bId, int year) {
        Person a = requirePerson(aId);
        Person b = requirePerson(bId);
        SpouseRecord aRec = spouseOf.get(aId);
        SpouseRecord bRec = spouseOf.get(bId);
        if (aRec != null && aRec.divorceYear == null) {
            throw new IllegalArgumentException(aId + " is already married (active)");
        }
        if (bRec != null && bRec.divorceYear == null) {
            throw new IllegalArgumentException(bId + " is already married (active)");
        }
        spouseOf.put(aId, new SpouseRecord(bId, year, null));
        spouseOf.put(bId, new SpouseRecord(aId, year, null));
    }

    public Optional<String> spouseOf(String id) {
        SpouseRecord rec = spouseOf.get(id);
        if (rec == null) return Optional.empty();
        return Optional.ofNullable(rec.divorceYear == null ? rec.spouseId : null);
    }

    public List<String> childrenOf(String parentId) {
        return new ArrayList<>(childrenOf.getOrDefault(parentId, Set.of()));
    }

    public List<String> parentsOf(String childId) {
        return new ArrayList<>(parentsOf.getOrDefault(childId, Set.of()));
    }

    public List<String> siblingsOf(String personId) {
        Set<String> sibs = new LinkedHashSet<>();
        for (String par : parentsOf(personId)) {
            for (String c : childrenOf.getOrDefault(par, Set.of())) {
                if (!c.equals(personId)) sibs.add(c);
            }
        }
        return new ArrayList<>(sibs);
    }

    public List<String> ancestorsOf(String personId, int generations) {
        return traverseUp(personId, generations);
    }

    public List<String> descendantsOf(String personId, int generations) {
        return traverseDown(personId, generations);
    }

    public boolean isAncestorOf(String ancestorId, String targetId) {
        // ancestorId is ancestor of targetId?
        Deque<String> q = new ArrayDeque<>();
        q.addAll(parentsOf.getOrDefault(targetId, Set.of()));
        while (!q.isEmpty()) {
            String cur = q.removeFirst();
            if (cur.equals(ancestorId)) return true;
            q.addAll(parentsOf.getOrDefault(cur, Set.of()));
        }
        return false;
    }

    private List<String> traverseUp(String startId, int generations) {
        List<String> result = new ArrayList<>();
        Map<String, Integer> depth = new HashMap<>();
        Deque<String> q = new ArrayDeque<>();
        q.add(startId);
        depth.put(startId, 0);
        while (!q.isEmpty()) {
            String cur = q.removeFirst();
            int d = depth.get(cur);
            if (d > generations) continue;
            result.add(cur);
            if (d == generations) continue;
            for (String p : parentsOf.getOrDefault(cur, Set.of())) {
                if (!depth.containsKey(p)) {
                    depth.put(p, d + 1);
                    q.addLast(p);
                }
            }
        }
        return result;
    }

    private List<String> traverseDown(String startId, int generations) {
        List<String> result = new ArrayList<>();
        Map<String, Integer> depth = new HashMap<>();
        Deque<String> q = new ArrayDeque<>();
        q.add(startId);
        depth.put(startId, 0);
        while (!q.isEmpty()) {
            String cur = q.removeFirst();
            int d = depth.get(cur);
            if (d > generations) continue;
            result.add(cur);
            if (d == generations) continue;
            for (String c : childrenOf.getOrDefault(cur, Set.of())) {
                if (!depth.containsKey(c)) {
                    depth.put(c, d + 1);
                    q.addLast(c);
                }
            }
        }
        return result;
    }

    // --- Composite tree builders for rendering ---

    public TreeNode buildAncestorTree(String personId, int generations) {
        requirePerson(personId);
        return buildTree(personId, generations, true);
    }

    public TreeNode buildDescendantTree(String personId, int generations) {
        requirePerson(personId);
        return buildTree(personId, generations, false);
    }

    private TreeNode buildTree(String rootId, int generations, boolean up) {
        Person p = people.get(rootId);
        String label = labelOf(p);
        if (generations == 0) return TreeNode.leaf(label);

        List<TreeNode> kids = new ArrayList<>();
        if (up) {
            for (String par : parentsOf(rootId)) {
                kids.add(buildTree(par, generations - 1, true));
            }
        } else {
            for (String c : childrenOf(rootId)) {
                kids.add(buildTree(c, generations - 1, false));
            }
        }
        return TreeNode.of(label, kids);
    }

    public String labelOf(Person p) {
        String spouse = spouseOf(p.getId()).orElse(null);
        String sPart = spouse == null ? "" : (" | spouse=" + spouse);
        return p.getId() + " " + p.getFullName() + " (" + p.getGender() + ", b." + p.getBirthYear() + ")" + sPart;
    }

    public String showLine(String personId) {
        Person p = requirePerson(personId);
        String sp = spouseOf(personId).orElse("<none>");
        int childrenCount = childrenOf.getOrDefault(personId, Set.of()).size();
        return p.getId() + " | " + p.getFullName() + " | " + p.getGender() +
               " | b." + p.getBirthYear() +
               (p.getDeathYear() != null ? " d." + p.getDeathYear() : "") +
               " | role=" + p.roleLabel() +
               " | spouse=" + sp +
               " | children=" + childrenCount;
    }
}