import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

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

    public int getDistinctVisitorCount() {
        return getDistinctVisitors().size();
    }

    public void displayDistinctVisitors() {
        Set<Visitor> distinct = getDistinctVisitors();
        System.out.println("[Park] Distinct visitors admitted today: " + distinct.size());
        // The HashSet itself has no order; a TreeSet is built only to print the same
        // visitors in a readable order, using their natural (age) ordering.
        for (Visitor visitor : new TreeSet<Visitor>(distinct)) {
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

    public synchronized int getTotalVisitorsServed() {
        return totalVisitorsServed;
    }

    /**
     * Runs one cycle of every attraction at the same time and waits for all of
     * them to finish.
     *
     * <p>A fixed thread pool supplies the worker threads, invokeAll submits all
     * the tasks and returns only once every one of them has completed, and each
     * Future carries the number of visitors that task served. No manual thread
     * handling is needed, and no cycle has to wait for the previous attraction.</p>
     *
     * @return the number of visitors served in this round
     */
    public int runAllAttractionsConcurrently() {
        List<Attraction> list = getAttractions();
        if (list.isEmpty()) {
            System.out.println("[Concurrent] There is no attraction to run.");
            return 0;
        }
        int before = getTotalVisitorsServed();
        int poolSize = Math.min(4, list.size());
        System.out.println("[Concurrent] Running " + list.size() + " attraction(s) on a fixed pool of "
                + poolSize + " worker thread(s); the main thread will wait for all of them.");

        ExecutorService pool = Executors.newFixedThreadPool(poolSize);
        List<Callable<Integer>> tasks = new ArrayList<Callable<Integer>>();
        for (final Attraction attraction : list) {
            tasks.add(new Callable<Integer>() {
                @Override
                public Integer call() {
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
                    return Integer.valueOf(served);
                }
            });
        }

        int servedByFutures = 0;
        try {
            List<Future<Integer>> results = pool.invokeAll(tasks);
            for (Future<Integer> result : results) {
                servedByFutures += result.get().intValue();
            }
        } catch (InterruptedException interrupted) {
            System.out.println("[Concurrent] The main thread was interrupted while waiting for the park to finish.");
            Thread.currentThread().interrupt();
        } catch (ExecutionException failed) {
            System.out.println("[Concurrent] A cycle failed: " + failed.getCause());
        } finally {
            pool.shutdown();
            System.out.println("[Concurrent] Every worker has finished and the pool has been shut down.");
        }

        int after = getTotalVisitorsServed();
        System.out.println("[Concurrent] Visitors served in this round, summed from the Futures: " + servedByFutures);
        System.out.println("[Concurrent] Park-wide synchronized counter: before " + before + ", after " + after
                + ", difference " + (after - before) + " (the two figures must agree)");
        return servedByFutures;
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
