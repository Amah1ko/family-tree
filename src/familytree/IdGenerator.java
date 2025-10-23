package familytree;

/**
 * IdGenerator - Singleton (Pattern #2)
 * Generates deterministic person IDs like P001, P002, ...
 */
public final class IdGenerator {
    private static final IdGenerator INSTANCE = new IdGenerator();
    private int counter = 1;

    private IdGenerator() {}

    public static IdGenerator getInstance() {
        return INSTANCE;
    }

    public synchronized String nextPersonId() {
        return String.format("P%03d", counter++);
    }
}