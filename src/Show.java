/**
 * A live performance. A show runs to a seated audience and needs no mechanical
 * safety inspection, so it deliberately does not implement Inspectable.
 *
 * <p>The performance goes ahead whether or not anybody is waiting: an empty
 * house is still a performance, and the cycle still counts as having run.</p>
 */
public class Show extends Attraction {

    /**
     * Creates a show.
     *
     * @param id               identifier, not blank
     * @param name             display name, not blank
     * @param visitorsPerCycle how many seats one performance fills
     */
    public Show(String id, String name, int visitorsPerCycle) {
        super(id, name, visitorsPerCycle);
    }

    @Override
    /** A show reports itself as a Show, in logs and in the backup file. */
    public String getKind() {
        return "Show";
    }

    /** A show runs whenever it has an operator, even with an empty house. */
    @Override
    protected boolean isReadyForCycle() {
        return true;
    }

    @Override
    /** The only way a show refuses a cycle: nobody is operating it. */
    public String getRefusalReason() {
        return "there is no staff member operating it";
    }

    @Override
    /** Full state of the show. */
    public String toString() {
        return "Show[id=" + getId() + ", name=" + getName() + ", perCycle=" + getVisitorsPerCycle()
                + ", operator=" + (getOperator() == null ? "none" : getOperator().getName()) + "]";
    }
}
