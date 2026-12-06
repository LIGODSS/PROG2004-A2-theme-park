/**
 * A mechanical attraction that must pass safety inspections.
 *
 * <p>A ride only runs for a paying audience, so an empty queue is a reason to
 * refuse a cycle. It also cannot be used while staff are inspecting it.</p>
 */
public class Ride extends Attraction implements Inspectable {

    private final InspectionLog inspectionLog = new InspectionLog();

    public Ride(String id, String name, int visitorsPerCycle) {
        super(id, name, visitorsPerCycle);
    }

    @Override
    public String getKind() {
        return "Ride";
    }

    @Override
    protected boolean isReadyForCycle() {
        return !inspectionLog.isUnderInspection() && getWaitingCount() > 0;
    }

    @Override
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
    public String getInspectionDescription() {
        return "Ride[id=" + getId() + ", name=" + getName() + "]";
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
        return "Ride[id=" + getId() + ", name=" + getName() + ", perCycle=" + getVisitorsPerCycle()
                + ", operator=" + (getOperator() == null ? "none" : getOperator().getName())
                + ", state=" + inspectionLog.describeState() + "]";
    }
}
