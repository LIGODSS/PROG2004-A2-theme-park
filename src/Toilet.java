/**
 * A park facility that staff must inspect but which is not an attraction.
 *
 * <p>It is inspected exactly like a ride - through the same Inspectable
 * interface and the same {@link InspectionLog} - even though it shares no
 * superclass with Ride. Toilets, and later car parks and first-aid stations,
 * therefore reuse the inspection machinery without being attractions.</p>
 */
public class Toilet implements Inspectable {

    private final String id;
    private final String location;

    private final InspectionLog inspectionLog = new InspectionLog();

    /**
     * Creates a facility and validates its identity and location.
     *
     * @param id       identifier, not blank
     * @param location where the facility stands, for example "Near the main gate"
     * @throws IllegalArgumentException if either value is blank
     */
    public Toilet(String id, String location) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("A facility needs an identifier");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("A facility needs a location");
        }
        this.id = id.trim();
        this.location = location.trim();
    }

    /** Identifier of this facility. */
    public String getId() {
        return id;
    }

    /** Where this facility stands. */
    public String getLocation() {
        return location;
    }

    @Override
    /** Text the inspection log uses to name this facility. */
    public String getInspectionDescription() {
        return "Toilet[id=" + id + ", location=" + location + "]";
    }

    @Override
    /** True while the facility is closed for inspection. */
    public boolean isUnderInspection() {
        return inspectionLog.isUnderInspection();
    }

    @Override
    /** Closes the facility for an inspection; refuses to start a second one. */
    public void beginInspection() {
        inspectionLog.begin(getInspectionDescription());
    }

    @Override
    /**
     * Records the outcome of the current inspection and reopens the facility.
     *
     * @param passed    true when the facility passed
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
    /** Full state of the facility, including its inspection state. */
    public String toString() {
        return "Toilet[id=" + id + ", location=" + location + ", state=" + inspectionLog.describeState() + "]";
    }
}
