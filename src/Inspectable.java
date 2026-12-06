/**
 * The single contract shared by everything park staff may inspect for safety.
 *
 * <p>It deliberately contains nothing about running an attraction: a toilet
 * must be able to honour exactly the same contract as a ride, so only the
 * inspection lifecycle appears here.</p>
 */
public interface Inspectable {

    /** Human readable description of the item, used in console messages. */
    String getInspectionDescription();

    /** True while an inspection is in progress and the item may not be used. */
    boolean isUnderInspection();

    /** Closes the item so that it cannot be used until the inspection ends. */
    void beginInspection();

    /**
     * Records the outcome and reopens the item.
     *
     * @param passed    whether the item passed the safety check
     * @param inspector the staff member who carried out the inspection
     */
    void completeInspection(boolean passed, Staff inspector);

    /** The outcome of the most recent inspection, for reporting. */
    String getLastInspectionResult();

    /** Text describing whether the item may currently be used, e.g. "open" or "CLOSED for inspection". */
    String getInspectionState();
}
