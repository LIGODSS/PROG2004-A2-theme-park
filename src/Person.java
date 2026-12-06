/**
 * The identity that every person in the park shares - staff and visitors alike.
 *
 * <p>Encapsulation: every field is private, the identifier can never change once
 * an object exists, and every value that reaches a field has been validated.
 * Other classes can read a person's data but can never put the object into an
 * invalid state.</p>
 */
public abstract class Person {

    /** Ages outside this range are rejected as invalid input. */
    private static final int MIN_AGE = 0;
    private static final int MAX_AGE = 120;

    /** Character used by the storage layer to separate fields in a record. */
    private static final String RECORD_DELIMITER = "|";

    private final String id;
    private String name;
    private int age;

    /**
     * Builds a person and validates the three identity values.
     *
     * @param id   identifier, digits only
     * @param name display name, not blank and free of the record delimiter
     * @param age  age in years, between 0 and 120
     * @throws IllegalArgumentException if any value is invalid
     */
    protected Person(String id, String name, int age) {
        this.id = validateId(id);
        this.name = validateName(name);
        this.age = validateAge(age);
    }

    public final String getId() {
        return id;
    }

    public final String getName() {
        return name;
    }

    public final int getAge() {
        return age;
    }

    public final void setName(String name) {
        this.name = validateName(name);
    }

    public final void setAge(int age) {
        this.age = validateAge(age);
    }

    /** Shared detail text used by the toString() methods of the subclasses. */
    protected final String identityText() {
        return "id=" + id + ", name=" + name + ", age=" + age;
    }

    private static String validateId(String id) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("An id must not be empty");
        }
        for (int i = 0; i < id.length(); i++) {
            if (!Character.isDigit(id.charAt(i))) {
                throw new IllegalArgumentException("An id may contain digits only, but was: " + id);
            }
        }
        return id;
    }

    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("A name must not be blank");
        }
        if (name.indexOf(RECORD_DELIMITER) >= 0) {
            throw new IllegalArgumentException("A name must not contain the '|' record delimiter: " + name);
        }
        return name.trim();
    }

    private static int validateAge(int age) {
        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException("An age must be between " + MIN_AGE + " and " + MAX_AGE + ", but was: " + age);
        }
        return age;
    }
}
