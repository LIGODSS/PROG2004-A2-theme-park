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

    public String getId() {
        return id;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public String getInspectionDescription() {
        return "Toilet[id=" + id + ", location=" + location + "]";
    }

    @Override
    public boolean isUnderInspection() {
        return inspectionLog.isUnderInspection();
    }

    @Override
    public void beginInspection() {
        inspectionLog.begin(getInspectionDescription());
    }

    @Override
    public void completeInspection(boolean passed, Staff inspector) {
        inspectionLog.complete(getInspectionDescription(), passed, inspector.getName());
    }

    @Override
    public String getLastInspectionResult() {
        return inspectionLog.getLastResult();
    }

    @Override
    public String getInspectionState() {
        return inspectionLog.describeState();
    }

    @Override
    public String toString() {
        return "Toilet[id=" + id + ", location=" + location + ", state=" + inspectionLog.describeState() + "]";
    }
}
