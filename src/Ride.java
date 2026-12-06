/**
 * A mechanical attraction that must pass safety inspections.
 *
 * <p>A ride only runs for a paying audience, so an empty queue is a reason to
 * refuse a cycle. It also cannot be used while staff are inspecting it.</p>
 */
public class Ride extends Attraction implements Inspectable {

    private final InspectionLog inspectionLog = new InspectionLog();

    /**
     * Creates a ride.
     *
     * @param id               identifier, not blank
     * @param name             display name, not blank
     * @param visitorsPerCycle how many visitors one cycle may take
     */
    public Ride(String id, String name, int visitorsPerCycle) {
        super(id, name, visitorsPerCycle);
    }

    @Override
    /** A ride reports itself as a Ride, in logs and in the backup file. */
    public String getKind() {
        return "Ride";
    }

    @Override
    /** A ride runs only when it is open for use and somebody is waiting. */
    protected boolean isReadyForCycle() {
        return !inspectionLog.isUnderInspection() && getWaitingCount() > 0;
    }

    @Override
    /** Explains which of the three rules stopped this cycle. */
    public String getRefusalReason() {
        if (getOperator() == null) {
            return "there is no staff member operating it";
        }
        if (inspectionLog.isUnderInspection()) {
            return "it is closed for inspection";
        }
        return "nobody is waiting in the queue";
    }

    @Override
    /** Text the inspection log uses to name this ride. */
    public String getInspectionDescription() {
        return "Ride[id=" + getId() + ", name=" + getName() + "]";
    }

    @Override
    /** True while the ride is closed for inspection. */
    public boolean isUnderInspection() {
        return inspectionLog.isUnderInspection();
    }

    @Override
    /** Closes the ride for an inspection; refuses to start a second one. */
    public void beginInspection() {
        inspectionLog.begin(getInspectionDescription());
    }

    @Override
    /**
     * Records the outcome of the current inspection and reopens the ride.
     *
     * @param passed   true when the ride passed
     * @param inspector the staff member who carried out the inspection
     */
    public void completeInspection(boolean passed, Staff inspector) {
        inspectionLog.complete(getInspectionDescription(), passed, inspector.getName());
    }

    @Override
    /** Result text of the most recent completed inspection. */
    public String getLastInspectionResult() {
        return inspectionLog.getLastResult();
    }

    @Override
    /** One-line inspection state, for example "open" or "CLOSED for inspection". */
    public String getInspectionState() {
        return inspectionLog.describeState();
    }

    @Override
    /** Full state of the ride, including its inspection state. */
    public String toString() {
        return "Ride[id=" + getId() + ", name=" + getName() + ", perCycle=" + getVisitorsPerCycle()
                + ", operator=" + (getOperator() == null ? "none" : getOperator().getName())
                + ", state=" + inspectionLog.describeState() + "]";
    }
}
