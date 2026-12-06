/**
 * A person who comes to the park to enjoy its attractions.
 *
 * <p>A visitor is naturally ordered by age, and two visitor objects are the
 * same person when they carry the same identifier. Those two decisions are
 * what allow a HashSet, a HashMap and Collections.sort to behave correctly
 * later in the program (Parts 1, 4 and 6).</p>
 */
public class Visitor extends Person implements Comparable<Visitor> {

    /** Ticket type used when the caller does not supply one. */
    public static final String DEFAULT_TICKET_TYPE = "Day Pass";

    private String ticketType;

    /**
     * Creates a visitor.
     *
     * @param id         identifier, digits only
     * @param name       display name, not blank
     * @param age        age in years, between 0 and 120
     * @param ticketType the ticket this visitor holds, not blank
     */
    public Visitor(String id, String name, int age, String ticketType) {
        super(id, name, age);
        this.ticketType = validateTicketType(ticketType);
    }

    /** Convenience constructor: most visitors simply hold a day pass. */
    public Visitor(String id, String name, int age) {
        this(id, name, age, DEFAULT_TICKET_TYPE);
    }

    /** The ticket this visitor holds. */
    public String getTicketType() {
        return ticketType;
    }

    /**
     * Upgrades or changes this visitor's ticket and logs the change.
     *
     * @param ticketType the new ticket type, not blank
     */
    public void setTicketType(String ticketType) {
        String previous = this.ticketType;
        this.ticketType = validateTicketType(ticketType);
        System.out.println("[Visitor] " + getId() + ": ticket changed from " + previous
                + " to " + this.ticketType);
    }

    private static String validateTicketType(String ticketType) {
        if (ticketType == null || ticketType.trim().isEmpty()) {
            throw new IllegalArgumentException("A ticket type must not be blank");
        }
        return ticketType.trim();
    }

    /**
     * Orders visitors by age first, then by name, then by id.
     *
     * <p>Age is the attribute the park cares about; the other two are tie-breakers
     * that keep the order stable and repeatable when several visitors share an age.</p>
     */
    @Override
    public int compareTo(Visitor other) {
        if (other == null) {
            throw new IllegalArgumentException("Cannot compare a visitor with null");
        }
        int result = Integer.compare(this.getAge(), other.getAge());
        if (result != 0) {
            return result;
        }
        result = this.getName().compareToIgnoreCase(other.getName());
        if (result != 0) {
            return result;
        }
        return this.getId().compareTo(other.getId());
    }

    /** Two visitor objects describe the same person when their ids are equal. */
    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Visitor)) {
            return false;
        }
        Visitor that = (Visitor) other;
        return this.getId().equals(that.getId());
    }

    @Override
    /**
     * Hash code consistent with equals: both are derived from the identifier alone,
     * so a HashSet or a HashMap treats two objects with the same id as one person.
     */
    public int hashCode() {
        return getId().hashCode();
    }

    @Override
    /** Visitors label their log lines with "Visitor". */
    protected String kindLabel() {
        return "Visitor";
    }

    @Override
    /** Full state of the visitor, including the ticket type. */
    public String toString() {
        return "Visitor[" + identityText() + ", ticket=" + ticketType + "]";
    }
}
