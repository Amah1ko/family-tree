package familytree;

import java.util.Objects;

/**
 * Abstract base type for people.
 * Demonstrates encapsulation (private fields + validation), inheritance.
 */
public abstract class Person {
    private final String id;
    private String fullName;
    private final Gender gender;
    private final int birthYear;
    private Integer deathYear; // nullable

    protected Person(String id, String fullName, Gender gender, int birthYear, Integer deathYear) {
        validateName(fullName);
        validateYears(birthYear, deathYear);
        this.id = Objects.requireNonNull(id, "id");
        this.fullName = fullName.trim();
        this.gender = Objects.requireNonNull(gender, "gender");
        this.birthYear = birthYear;
        this.deathYear = deathYear;
    }

    protected static void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Full name must be non-blank");
        }
    }

    protected static void validateYears(int birthYear, Integer deathYear) {
        if (birthYear < 1000 || birthYear > 2100) {
            throw new IllegalArgumentException("Birth year out of plausible range: " + birthYear);
        }
        if (deathYear != null && deathYear < birthYear) {
            throw new IllegalArgumentException("Death year cannot be before birth year");
        }
    }

    public String getId() { return id; }
    public String getFullName() { return fullName; }
    public Gender getGender() { return gender; }
    public int getBirthYear() { return birthYear; }
    public Integer getDeathYear() { return deathYear; }

    public void setFullName(String newName) {
        validateName(newName);
        this.fullName = newName.trim();
    }

    public void setDeathYear(Integer newDeathYear) {
        validateYears(this.birthYear, newDeathYear);
        this.deathYear = newDeathYear;
    }

    public boolean isAlive() {
        return deathYear == null;
    }

    public int ageIn(int year) {
        if (year < birthYear) throw new IllegalArgumentException("Year before birth");
        int end = (deathYear == null || year < deathYear) ? year : deathYear;
        return end - birthYear;
    }

    /** A small hook to demonstrate runtime polymorphism in rendering/CLI. */
    public abstract String roleLabel();
}