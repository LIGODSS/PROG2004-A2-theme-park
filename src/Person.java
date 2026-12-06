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

    /** Identifier; it never changes once the person exists. */
    public final String getId() {
        return id;
    }

    /** Display name, always trimmed and free of the record delimiter. */
    public final String getName() {
        return name;
    }

    /** Age in years, always between the minimum and the maximum. */
    public final int getAge() {
        return age;
    }

    /**
     * Renames this person after validation and logs the change, because the
     * console is the only window into a running park.
     *
     * @param name the new display name
     */
    public final void setName(String name) {
        String previous = this.name;
        this.name = validateName(name);
        reportChange("name", previous, this.name);
    }

    /**
     * Changes the age after validation and logs the change.
     *
     * @param age the new age, between the minimum and the maximum
     */
    public final void setAge(int age) {
        int previous = this.age;
        this.age = validateAge(age);
        reportChange("age", Integer.valueOf(previous), Integer.valueOf(this.age));
    }

    /** One line saying which field of which person changed, and to what. */
    private void reportChange(String field, Object before, Object after) {
        System.out.println("[" + kindLabel() + "] " + id + ": " + field
                + " changed from " + before + " to " + after);
    }

    /**
     * The word this object uses for itself in log lines, for example "Visitor".
     * Each concrete subclass answers it, which is polymorphism in its simplest form.
     */
    protected abstract String kindLabel();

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
