# Family Tree OOP (Java 17, Console)

**Goal:** In‑memory family tree with people & relationships, queries, and CLI.

## How to Run

```bash
# Compile
javac -d out $(find src -name "*.java")

# Run
java -cp out familytree.Cli
```

## Commands

- `ADD_PERSON "Full Name" <Gender> <BirthYear> [DeathYear]` → prints new id  
- `ADD_PARENT_CHILD <parentId> <childId>`  
- `MARRY <personAId> <personBId> <Year>`  
- `ANCESTORS <personId> <generations>` (0=self)  
- `DESCENDANTS <personId> <generations>`  
- `SIBLINGS <personId>`  
- `SHOW <personId>`

### Example

```
ADD_PERSON "Aizada Toktobekova" FEMALE 1975
ADD_PERSON "Nurlan Shaidullaev" MALE 1983
ADD_PERSON "Aman Shaidullaev" MALE 2010
MARRY P001 P002 2009
ADD_PARENT_CHILD P001 P003
ADD_PARENT_CHILD P002 P003
ANCESTORS P003 2
SIBLINGS P003
SHOW P001
```

## OOP & Patterns

- **Encapsulation:** All fields private; validation in constructors/setters. Clear `IllegalArgumentException` on invalid ops.
- **Inheritance/Polymorphism:** `Person` (abstract) with concrete `Adult` and `Minor`. CLI output uses `roleLabel()` (runtime polymorphism). Creation logic is decoupled via factory.
- **Interfaces/Abstraction:** `TraversalStrategy`, `Renderer`, `TreeNode`.
- **Design Patterns:**
  - **Composite (required):** `TreeNode` + immutable `SimpleNode`; `FamilyTree.buildAncestorTree` / `buildDescendantTree` build trees for rendering/iteration.
  - **Strategy:** Two families:
    - Traversal strategies: `TraversalStrategy` with `DFSTraversal`, `BFSTraversal`.
    - Rendering strategies: `Renderer` with `IndentedTreeRenderer`, `LineRenderer`.
  - **Factory (optional third):** `PersonFactory` centralizes creation and ID assignment via **Singleton** `IdGenerator`.

## Correctness Rules Implemented

- Max **2 parents** per child (reject third).
- **Cycle prevention**: cannot link if it would make a parent a descendant of their child.
- **Marriage**: at most one active spouse per person; marrying someone already actively married → error.
- Input validation for names and years; `deathYear >= birthYear` enforced.
- Clear messages for unknown IDs.

## UML

PlantUML source in `uml/family-tree.puml` (marks patterns). Export to PNG/PDF using PlantUML.

## Notes

- In‑memory only, deterministic behavior, no external libraries.
- Scales to ~100 people comfortably.
- Extendable: add divorce, cousin queries, custom iterators, etc.