package familytree;

/** Concrete subtype decided by factory based on current year. */
public final class Adult extends Person {
    public Adult(String id, String fullName, Gender gender, int birthYear, Integer deathYear) {
        super(id, fullName, gender, birthYear, deathYear);
    }

    @Override
    public String roleLabel() {
        return "ADULT";
    }
}