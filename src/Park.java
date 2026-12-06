import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The whole park: the collection of attractions plus the park-wide reporting
 * that management asked for.
 *
 * <p>Attractions are held in a HashMap keyed by their identifier so that a
 * lookup by id is a single step rather than a search through a list. Distinct
 * visitors are counted with a HashSet, which uses Visitor.equals/hashCode to
 * decide that two objects carrying the same id are the same person.</p>
 */
public class Park {

    private final Map<String, Attraction> attractions = new HashMap<String, Attraction>();

    /**
     * Part 8: one park-wide counter. It is a plain int guarded by the
     * synchronized methods below, because every worker thread updates it.
     */
    private int totalVisitorsServed;

    /**
     * Adds an attraction to the registry and links it back to the park, so that
     * a cycle can update the park-wide total.
     *
     * <p>A duplicate identifier is refused with a message instead of overwriting
     * the existing attraction, because silently losing one would hide a bug.</p>
     *
     * @param attraction the attraction to register; must not be null
     * @throws IllegalArgumentException if the attraction is null
     */
    public void registerAttraction(Attraction attraction) {
        if (attraction == null) {
            throw new IllegalArgumentException("Cannot register a null attraction");
        }
        if (attractions.containsKey(attraction.getId())) {
            System.out.println("[Park] Registration refused: an attraction with id "
                    + attraction.getId() + " is already registered.");
            return;
        }
        attractions.put(attraction.getId(), attraction);
        attraction.attachToPark(this);
        System.out.println("[Park] Registered " + attraction.describe() + "; the park now holds "
                + attractions.size() + " attraction(s).");
    }

    /** Looks an attraction up by identifier and reports the result. */
    public Attraction findAttraction(String id) {
        Attraction attraction = attractions.get(id);
        if (attraction == null) {
            System.out.println("[Park] No attraction is registered with id " + id + ".");
        } else {
            System.out.println("[Park] Lookup for id " + id + " found " + attraction.describe());
        }
        return attraction;
    }

    /** Silent lookup, used while a backup is being read. */
    public Attraction getAttraction(String id) {
        return attractions.get(id);
    }

    /** How many attractions are registered right now. */
    public int getAttractionCount() {
        return attractions.size();
    }

    /** Defensive copy, so callers cannot register or remove attractions behind the park's back. */
    public List<Attraction> getAttractions() {
        return new ArrayList<Attraction>(attractions.values());
    }

    // ---------------------------------------------------------------- Part 6

    /** Reports how many visitor seats one attraction has filled so far. */
    public int reportSeatCount(String id) {
        Attraction attraction = attractions.get(id);
        if (attraction == null) {
            System.out.println("[Park] Cannot report seats: no attraction with id " + id + ".");
            return 0;
        }
        System.out.println("[Park] " + attraction.describe() + " has filled "
                + attraction.getServedCount() + " seat(s) so far.");
        return attraction.getServedCount();
    }

    /** Total seats filled across every attraction; a repeat visit counts again. */
    public int getParkSeatTotal() {
        int total = 0;
        for (Attraction attraction : attractions.values()) {
            total += attraction.getServedCount();
        }
        return total;
    }

    /**
     * Distinct visitors across the whole park, counted once each.
     * A HashSet is the right collection because it enforces uniqueness by
     * equals/hashCode, and Visitor identifies a person by id.
     */
    public Set<Visitor> getDistinctVisitors() {
        Set<Visitor> distinct = new HashSet<Visitor>();
        for (Attraction attraction : attractions.values()) {
            distinct.addAll(attraction.getServedHistory());
        }
        return distinct;
    }

    /** How many different people the park has admitted today. */
    public int getDistinctVisitorCount() {
        return getDistinctVisitors().size();
    }

    /** Prints the distinct visitors once each, in their natural (age) order. */
    public void displayDistinctVisitors() {
        Set<Visitor> distinct = getDistinctVisitors();
        System.out.println("[Park] Distinct visitors admitted today: " + distinct.size());
        // A HashSet has no order of its own. Copying it into an ArrayList and
        // calling Collections.sort uses Visitor's Comparable natural ordering
        // (age, then name, then id), so the same people come out in a readable order.
        List<Visitor> sorted = new ArrayList<Visitor>(distinct);
        Collections.sort(sorted);
        for (Visitor visitor : sorted) {
            System.out.println("   " + visitor.getName() + " (id " + visitor.getId()
                    + ", age " + visitor.getAge() + ")");
        }
    }

    // ---------------------------------------------------------------- Part 8

    /**
     * Called by an attraction after a cycle.
     *
     * <p>synchronized puts the read-modify-write under the park object's
     * monitor, so two workers cannot both read the old value and overwrite
     * each other's increment.</p>
     */
    public synchronized void recordVisitorsServed(int visitors) {
        if (visitors > 0) {
            totalVisitorsServed = totalVisitorsServed + visitors;
        }
    }

    /**
     * Read side of the park-wide counter.
     *
     * <p>synchronized for the same reason as the writer: a read must not land
     * halfway through another thread's read-modify-write.</p>
     *
     * @return visitors served by every attraction since the park opened
     */
    public synchronized int getTotalVisitorsServed() {
        return totalVisitorsServed;
    }

    /**
     * Runs one cycle of every attraction at the same time and waits for all of
     * them to finish.
     *
     * <p>A fixed thread pool supplies the worker threads. Each task is a plain
     * Runnable handed over with execute(), so the main thread never creates a
     * Thread object itself. shutdown() lets the queued tasks finish while
     * refusing new ones, and the main thread waits by polling isTerminated(),
     * sleeping briefly between checks. No cycle has to wait for the previous
     * attraction, and the number served is read back from the synchronized
     * park-wide counter.</p>
     *
     * @return the number of visitors served in this round
     */
    public int runAllAttractionsConcurrently() {
        final List<Attraction> list = getAttractions();
        if (list.isEmpty()) {
            System.out.println("[Concurrent] There is no attraction to run.");
            return 0;
        }
        int before = getTotalVisitorsServed();
        int poolSize = Math.min(4, list.size());
        System.out.println("[Concurrent] Running " + list.size() + " attraction(s) on a fixed pool of "
                + poolSize + " worker thread(s); the main thread will wait for all of them.");

        ExecutorService pool = Executors.newFixedThreadPool(poolSize);
        for (final Attraction attraction : list) {
            pool.execute(new Runnable() {
                @Override
                /** Runs one attraction's cycle on a worker thread taken from the pool. */
                public void run() {
                    String threadName = Thread.currentThread().getName();
                    System.out.println("   [thread " + threadName + "] is starting a cycle for "
                            + attraction.describe());
                    try {
                        // Stands in for the time a real cycle takes, so that the
                        // overlap between the two attractions is visible in the output.
                        Thread.sleep(120);
                    } catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                    }
                    int served = attraction.runCycle();
                    System.out.println("   [thread " + threadName + "] finished the cycle for "
                            + attraction.describe() + " and served " + served + " visitor(s)");
                }
            });
        }

        // shutdown() lets the tasks already in the pool run to the end; it does
        // not stop them. isTerminated() turns true only when all of them are done.
        pool.shutdown();
        System.out.println("[Concurrent] Every task has been handed to the pool; shutdown() lets them finish.");
        while (!pool.isTerminated()) {
            try {
                Thread.sleep(40);
            } catch (InterruptedException interrupted) {
                System.out.println("[Concurrent] The main thread was interrupted while waiting for the park to finish.");
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("[Concurrent] The pool reports isTerminated(): " + pool.isTerminated()
                + ", so every worker has finished.");

        int after = getTotalVisitorsServed();
        int servedThisRound = after - before;
        System.out.println("[Concurrent] Visitors served in this round, read from the park-wide counter: " + servedThisRound);
        System.out.println("[Concurrent] Park-wide synchronized counter: before " + before + ", after " + after
                + ", difference " + (after - before) + " (the two figures must agree)");
        return servedThisRound;
    }

    /** A short management summary of the whole park. */
    public void displayAtAGlance() {
        System.out.println("[Park] " + attractions.size() + " attraction(s) registered:");
        for (Attraction attraction : attractions.values()) {
            System.out.println("   " + attraction.describe()
                    + " operator=" + (attraction.getOperator() == null ? "none" : attraction.getOperator().getName())
                    + ", waiting=" + attraction.getWaitingCount()
                    + ", served=" + attraction.getServedCount()
                    + ", cycles=" + attraction.getCyclesRun()
                    + (attraction.isClosedForInspection() ? ", CLOSED for inspection" : ""));
        }
        System.out.println("[Park] Seats filled: " + getParkSeatTotal()
                + ", distinct visitors: " + getDistinctVisitorCount());
    }
}
