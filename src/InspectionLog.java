/**
 * The inspection state that a ride and a toilet both need.
 *
 * <p>Ride and Toilet have nothing in common apart from being inspectable, so
 * they cannot share this behaviour through inheritance. Instead they share it
 * through composition: each holds one InspectionLog and delegates the four
 * Inspectable lifecycle methods to it. The lifecycle is therefore written once
 * and stays consistent everywhere.</p>
 */
public class InspectionLog {

    private boolean underInspection;
    private int inspectionCount;
    private String lastResult = "no inspection recorded yet";

    /** True while an inspection is in progress and the item must stay closed. */
    public boolean isUnderInspection() {
        return underInspection;
    }

    /** Closes the item for the duration of an inspection. */
    public void begin(String targetDescription) {
        if (underInspection) {
            throw new IllegalStateException(targetDescription + " is already under inspection");
        }
        underInspection = true;
    }

    /**
     * Records the outcome and reopens the item.
     *
     * @throws IllegalStateException when no inspection was in progress
     */
    public void complete(String targetDescription, boolean passed, String inspectorName) {
        if (!underInspection) {
            throw new IllegalStateException(targetDescription + " is not under inspection");
        }
        underInspection = false;
        inspectionCount++;
        lastResult = "inspection #" + inspectionCount + " by " + inspectorName
                + ": " + (passed ? "PASSED" : "FAILED");
    }

    /** How many inspections have been completed on this item. */
    public int getInspectionCount() {
        return inspectionCount;
    }

    /** Result text of the most recent completed inspection. */
    public String getLastResult() {
        return lastResult;
    }

    /** Short state text for toString() methods. */
    public String describeState() {
        return underInspection ? "CLOSED for inspection" : "open";
    }
}
