import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/**
 * The shared machinery of every attraction in the park.
 *
 * <p>An attraction owns the things that are identical for rides and shows: an
 * identifier, a name, a first-in-first-out waiting line, a record of who has
 * been served, the staff member operating it, how many visitors one cycle can
 * take, and how many cycles it has run. The two things that differ between a
 * ride and a show - when it may run, and why it may not - are left abstract so
 * that each subclass supplies its own rule.</p>
 *
 * <p>The class is abstract on purpose: there is no such thing as a generic
 * attraction, so no instance of Attraction itself can ever be created.</p>
 */
public abstract class Attraction {

    private final String id;
    private final String name;
    private final int visitorsPerCycle;

    private Staff operator;

    /** Part 3: visitors are served strictly in arrival order, so this is a queue. */
    private final Deque<Visitor> waitingLine = new ArrayDeque<Visitor>();

    /** Part 4: the history grows without limit and may legitimately repeat a visitor. */
    private final List<Visitor> servedHistory = new ArrayList<Visitor>();

    private int cyclesRun;

    /** Set by Park.registerAttraction so a cycle can update the park-wide total. */
    private Park park;

    /**
     * Creates an attraction and validates its identity and batch size.
     *
     * @param id               identifier, not blank
     * @param name             display name, not blank
     * @param visitorsPerCycle how many visitors one cycle may take; at least one
     * @throws IllegalArgumentException if any value is invalid
     */
    protected Attraction(String id, String name, int visitorsPerCycle) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("An attraction needs an identifier");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("An attraction needs a name");
        }
        if (visitorsPerCycle <= 0) {
            throw new IllegalArgumentException("An attraction must serve at least one visitor per cycle");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.visitorsPerCycle = visitorsPerCycle;
    }

    /** The kind of attraction, used for reporting and for restoring a backup. */
    public abstract String getKind();

    /** True when this attraction's own rule allows a cycle to start now. */
    protected abstract boolean isReadyForCycle();

    /** Explanation used in the console message when a cycle is refused. */
    public abstract String getRefusalReason();

    /** Identifier of this attraction, used as the key in the park registry. */
    public final String getId() {
        return id;
    }

    /** Display name of this attraction. */
    public final String getName() {
        return name;
    }

    /** How many visitors one cycle is allowed to take. */
    public final int getVisitorsPerCycle() {
        return visitorsPerCycle;
    }

    /** How many cycles have run since the park opened. */
    public final int getCyclesRun() {
        return cyclesRun;
    }

    /** True when staff have this attraction closed for an inspection. */
    public final boolean isClosedForInspection() {
        return this instanceof Inspectable && ((Inspectable) this).isUnderInspection();
    }

    /** The staff member currently running the cycles, or null when none is assigned. */
    public final Staff getOperator() {
        return operator;
    }

    /** Short one-line identity, for example {@code Ride[id=R001, name=Thunder Roller]}. */
    public final String describe() {
        return getKind() + "[id=" + id + ", name=" + name + "]";
    }

    /** Links this attraction to its park; called by Park.registerAttraction. */
    public final void attachToPark(Park park) {
        this.park = park;
    }

    /** Assigns the staff member who will run the cycles. */
    public final void setOperator(Staff staff) {
        if (staff == null) {
            throw new IllegalArgumentException("Use removeOperator() to unassign the operator");
        }
        this.operator = staff;
        System.out.println("[Staff] " + staff.getName() + " (" + staff.getRole()
                + ") is now operating " + describe());
    }

    /** Removes the operator, after which no cycle can run. */
    public final void removeOperator() {
        if (operator == null) {
            System.out.println("[Staff] " + describe() + " has no operator to remove.");
            return;
        }
        System.out.println("[Staff] " + operator.getName() + " no longer operates " + describe()
                + "; the attraction cannot run until someone is assigned.");
        this.operator = null;
    }

    // ---------------------------------------------------------------- Part 3

    /** Adds a visitor to the back of the waiting line. */
    public final void addVisitorToLine(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Cannot add a null visitor to the waiting line");
        }
        waitingLine.offerLast(visitor);
        System.out.println("[Line] " + visitor.getName() + " (id " + visitor.getId() + ") joined the line for "
                + describe() + "; " + waitingLine.size() + " waiting now, position " + waitingLine.size() + ".");
    }

    /** Removes and returns the visitor at the front of the line, the next to be served. */
    public final Visitor pollNextVisitor() {
        Visitor next = waitingLine.pollFirst();
        if (next == null) {
            System.out.println("[Line] " + describe() + " has nobody waiting, so no visitor can be taken.");
            return null;
        }
        System.out.println("[Line] " + next.getName() + " (id " + next.getId()
                + ") is next and has been removed from the front of the line for " + describe()
                + "; " + waitingLine.size() + " still waiting.");
        return next;
    }

    /** How many visitors are still waiting in the queue. */
    public final int getWaitingCount() {
        return waitingLine.size();
    }

    /** Defensive copy of the line, in arrival order. */
    public final List<Visitor> getWaitingVisitors() {
        return new ArrayList<Visitor>(waitingLine);
    }

    /** Displays the whole line in the order in which visitors joined it. */
    public final void displayWaitingLine() {
        System.out.println("[Line] " + describe() + " - " + waitingLine.size() + " visitor(s) waiting:");
        if (waitingLine.isEmpty()) {
            System.out.println("   (the line is empty)");
            return;
        }
        int position = 1;
        for (Visitor visitor : waitingLine) {
            System.out.println("   " + position + ". " + visitor.getName() + " (id " + visitor.getId()
                    + ", age " + visitor.getAge() + ")");
            position++;
        }
    }

    /** Restores a waiting visitor during a load; no message, because nothing new happened. */
    public final void restoreWaitingVisitor(Visitor visitor) {
        waitingLine.offerLast(visitor);
    }

    // ---------------------------------------------------------------- Part 4

    /** Records a visitor as served, in service order. */
    public final void recordVisitorInHistory(Visitor visitor) {
        if (visitor == null) {
            throw new IllegalArgumentException("Cannot record a null visitor in the history");
        }
        servedHistory.add(visitor);
        System.out.println("[History] " + visitor.getName() + " (id " + visitor.getId()
                + ") was recorded in the visit history of " + describe()
                + "; " + servedHistory.size() + " record(s) now.");
    }

    /** Appends a served visitor during a load, without a message. */
    public final void restoreServedVisitor(Visitor visitor) {
        servedHistory.add(visitor);
    }

    /** True when this visitor already appears in the history. */
    public final boolean hasServed(Visitor visitor) {
        return servedHistory.contains(visitor);
    }

    /** How many visitors this attraction has served today, repeat visits included. */
    public final int getServedCount() {
        return servedHistory.size();
    }

    /** Defensive copy of the history, in service order. */
    public final List<Visitor> getServedHistory() {
        return new ArrayList<Visitor>(servedHistory);
    }

    /** Displays the history in the order the visitors happened to be served. */
    public final void displayServedHistory() {
        System.out.println("[History] " + describe() + " - " + servedHistory.size()
                + " visitor(s) served, in service order:");
        printVisitors(servedHistory);
    }

    /**
     * Displays the history ordered by age, reusing the natural ordering of Visitor.
     * The sort is applied to a copy, so the real service order is never disturbed.
     */
    public final void displayServedHistoryByAge() {
        List<Visitor> ordered = new ArrayList<Visitor>(servedHistory);
        Collections.sort(ordered);
        System.out.println("[History] " + describe() + " - " + ordered.size()
                + " visitor(s) ordered by age, then name, then id:");
        printVisitors(ordered);
    }

    /**
     * Displays the history ordered by name alone, which is independent of age.
     * A second comparator is needed here because natural ordering is already
     * spent on age; VisitorNameComparator is a separate class that supplies
     * that extra ordering without touching Visitor.
     */
    public final void displayServedHistoryByName() {
        List<Visitor> ordered = new ArrayList<Visitor>(servedHistory);
        Collections.sort(ordered, new VisitorNameComparator());
        System.out.println("[History] " + describe() + " - " + ordered.size()
                + " visitor(s) ordered by name, then id:");
        printVisitors(ordered);
    }

    private void printVisitors(List<Visitor> visitors) {
        if (visitors.isEmpty()) {
            System.out.println("   (the history is empty)");
            return;
        }
        int position = 1;
        for (Visitor visitor : visitors) {
            System.out.println("   " + position + ". " + visitor.getName() + " (id " + visitor.getId()
                    + ", age " + visitor.getAge() + ", " + visitor.getTicketType() + ")");
            position++;
        }
    }

    // ---------------------------------------------------------------- Part 5

    /**
     * Runs one cycle.
     *
     * <p>This is the template method of the class: the shared sequence - check
     * the operator, ask the subclass whether its rule allows a cycle, take up to
     * visitorsPerCycle visitors from the front of the line, record them, count
     * the cycle, update the park - is written once here. Ride and Show only
     * answer the "may I run now?" question, which is where their behaviour
     * genuinely differs.</p>
     *
     * <p>The method is synchronized on the attraction: even if two threads are
     * told to run cycles for the same attraction at once, the queue and the
     * history are only ever touched by one thread at a time.</p>
     *
     * @return the number of visitors served by this cycle
     */
    public final synchronized int runCycle() {
        if (operator == null) {
            System.out.println("[Cycle] " + describe() + " refused to run: there is no staff member operating it.");
            return 0;
        }
        if (!isReadyForCycle()) {
            System.out.println("[Cycle] " + describe() + " refused to run: " + getRefusalReason() + ".");
            return 0;
        }
        int served = 0;
        while (served < visitorsPerCycle && !waitingLine.isEmpty()) {
            Visitor visitor = waitingLine.pollFirst();
            servedHistory.add(visitor);
            served++;
            System.out.println("   served " + served + "/" + visitorsPerCycle + ": " + visitor.getName()
                    + " (id " + visitor.getId() + ")");
        }
        cyclesRun++;
        if (served > 0 && park != null) {
            park.recordVisitorsServed(served);
        }
        System.out.println("[Cycle] " + describe() + " completed cycle #" + cyclesRun
                + " and served " + served + " visitor(s); " + waitingLine.size()
                + " still waiting, " + servedHistory.size() + " served today.");
        return served;
    }

    /** Restores operator and cycle count from a backup; used by the storage layer only. */
    public final void restoreRuntimeState(Staff operator, int cyclesRun) {
        if (cyclesRun < 0) {
            throw new IllegalArgumentException("A cycle count cannot be negative");
        }
        this.operator = operator;
        this.cyclesRun = cyclesRun;
    }

    @Override
    /** Full state of the attraction, used whenever it is printed inside a collection. */
    public String toString() {
        return describe();
    }
}
