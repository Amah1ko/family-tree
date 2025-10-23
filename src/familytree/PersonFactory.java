package familytree;

/**
 * Simple Factory (Pattern #3 used optionally): centralizes creation & validation.
 * Chooses Adult vs Minor based on CURRENT_YEAR.
 */
public final class PersonFactory {
    public static final int CURRENT_YEAR = 2025;

    private PersonFactory() {}

    public static Person create(String fullName, Gender gender, int birthYear, Integer deathYear) {
        String id = IdGenerator.getInstance().nextPersonId();
        int age = CURRENT_YEAR - birthYear;
        if (age >= 18) {
            return new Adult(id, fullName, gender, birthYear, deathYear);
        } else {
            return new Minor(id, fullName, gender, birthYear, deathYear);
        }
    }
}