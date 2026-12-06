import java.util.ArrayList;
import java.util.List;

/**
 * A member of park staff. Staff operate attractions and, some of them, carry out
 * safety inspections.
 *
 * <p>Because {@link Inspectable} is an interface rather than a superclass, the
 * same {@code performInspection} method can inspect a ride and a toilet - two
 * types that share nothing else - without the Staff class knowing either type.</p>
 */
public class Staff extends Person {

    /** Role used when the caller does not supply one. */
    public static final String DEFAULT_ROLE = "Attraction Operator";

    private String role;

    /** Every inspection this staff member has performed, as short summary lines. */
    private final List<String> inspectionLog = new ArrayList<String>();

    /**
     * Creates a staff member.
     *
     * @param id   identifier, digits only
     * @param name display name, not blank
     * @param age  age in years, between 0 and 120
     * @param role the job this person performs, for example "Ride Operator"
     */
    public Staff(String id, String name, int age, String role) {
        super(id, name, age);
        this.role = validateRole(role);
    }

    /** Convenience constructor: most staff start as attraction operators. */
    public Staff(String id, String name, int age) {
        this(id, name, age, DEFAULT_ROLE);
    }

    /** The job this person performs. */
    public String getRole() {
        return role;
    }

    /**
     * Changes this staff member's role and logs the change.
     *
     * @param role the new role, not blank
     */
    public void setRole(String role) {
        String previous = this.role;
        this.role = validateRole(role);
        System.out.println("[Staff] " + getId() + ": role changed from " + previous
                + " to " + this.role);
    }

    private static String validateRole(String role) {
        if (role == null || role.trim().isEmpty()) {
            throw new IllegalArgumentException("A role must not be blank");
        }
        return role.trim();
    }

    /**
     * Inspects anything that honours the Inspectable contract, assuming the
     * item passes. A failed inspection can be simulated with the overload below.
     */
    public boolean performInspection(Inspectable target) {
        return performInspection(target, true);
    }

    /**
     * Carries out one complete inspection: announces it, closes the target for
     * the duration, records the outcome, reopens the target and logs the result.
     *
     * @param target the ride, toilet or other inspectable item
     * @param passed the simulated outcome of the safety check
     * @return true when the inspection really took place and passed
     */
    public boolean performInspection(Inspectable target, boolean passed) {
        if (target == null) {
            throw new IllegalArgumentException("An inspection needs an inspectable target");
        }
        System.out.println("[Inspection] " + getName() + " (" + role + ") is inspecting "
                + target.getInspectionDescription());
        if (target.isUnderInspection()) {
            System.out.println("[Inspection] Refused: " + target.getInspectionDescription()
                    + " is already under inspection.");
            return false;
        }
        target.beginInspection();
        System.out.println("[Inspection] " + target.getInspectionDescription()
                + " is now CLOSED for use while the inspection runs (state: "
                + target.getInspectionState() + ").");
        target.completeInspection(passed, this);
        String record = "inspection #" + (inspectionLog.size() + 1) + " of "
                + target.getInspectionDescription() + " -> " + (passed ? "PASSED" : "FAILED");
        inspectionLog.add(record);
        System.out.println("[Inspection] Outcome " + (passed ? "PASSED" : "FAILED")
                + " recorded; " + target.getInspectionDescription() + " has been reopened.");
        System.out.println("[Inspection] My log now holds " + inspectionLog.size()
                + " record(s); last entry: " + record);
        return passed;
    }

    /** How many inspections this staff member has completed. */
    public int getInspectionCount() {
        return inspectionLog.size();
    }

    /** Prints every inspection this staff member has carried out, oldest first. */
    public void displayInspectionLog() {
        System.out.println("[Inspection] Log of " + getName() + " - " + inspectionLog.size() + " record(s):");
        for (String record : inspectionLog) {
            System.out.println("   " + record);
        }
    }

    @Override
    /** Staff members label their log lines with "Staff". */
    protected String kindLabel() {
        return "Staff";
    }

    @Override
    /** Full state of the staff member, including the size of the inspection log. */
    public String toString() {
        return "Staff[" + identityText() + ", role=" + role
                + ", inspections=" + inspectionLog.size() + "]";
    }
}
