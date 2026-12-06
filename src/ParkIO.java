import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Reads and writes the whole park as a plain text file, one record per line.
 *
 * <p>Keeping storage in its own class means Park stays about the park, and the
 * file handling can be replaced (for example by a database) without touching
 * the domain classes.</p>
 *
 * <p>File format - records are separated by '|', and the first field always
 * says what kind of record follows:</p>
 *
 * <pre>
 * STAFF|id|name|age|role
 * ATTRACTION|id|kind|name|visitorsPerCycle|cyclesRun|operatorIdOrNONE|closedForInspection
 * WAITING|attractionId|visitorId|visitorName|age|ticketType
 * SERVED|attractionId|visitorId|visitorName|age|ticketType
 * </pre>
 *
 * <p>Every line is independent, so one unreadable record can be reported and
 * skipped without losing the rest of the park.</p>
 */
public final class ParkIO {

    /** Record type written for a staff member. */
    public static final String STAFF_RECORD = "STAFF";
    /** Record type written for an attraction. */
    public static final String ATTRACTION_RECORD = "ATTRACTION";
    /** Record type written for a visitor who is still in a queue. */
    public static final String WAITING_RECORD = "WAITING";
    /** Record type written for a visitor who has already been served. */
    public static final String SERVED_RECORD = "SERVED";

    /** Kind text that tells the loader to rebuild a Ride. */
    public static final String RIDE_KIND = "Ride";
    /** Kind text that tells the loader to rebuild a Show. */
    public static final String SHOW_KIND = "Show";

    private static final String DELIMITER = "|";
    private static final String SPLIT_PATTERN = "\\|";
    private static final String NO_OPERATOR = "NONE";

    private static final int STAFF_FIELDS = 5;
    private static final int ATTRACTION_FIELDS = 8;
    private static final int VISITOR_FIELDS = 6;

    private ParkIO() {
        // Utility class: it holds no state, so it is never instantiated.
    }

    /**
     * Writes every attraction, its operator, its waiting line and its visit
     * history to a text file.
     *
     * @return true when the file was written completely
     */
    public static boolean save(Park park, File file) {
        if (park == null || file == null) {
            throw new IllegalArgumentException("Both a park and a file are required");
        }
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            System.out.println("[Storage] Could not create the folder " + parent.getAbsolutePath());
            return false;
        }
        System.out.println("[Storage] Saving the park to " + file.getAbsolutePath() + " ...");

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("# PROG2004 A2 theme park backup - one record per line");
            writer.newLine();

            Map<String, Staff> staffById = new HashMap<String, Staff>();
            for (Attraction attraction : park.getAttractions()) {
                if (attraction.getOperator() != null) {
                    staffById.put(attraction.getOperator().getId(), attraction.getOperator());
                }
            }
            for (Staff staff : staffById.values()) {
                writer.write(STAFF_RECORD + DELIMITER + staff.getId() + DELIMITER + staff.getName()
                        + DELIMITER + staff.getAge() + DELIMITER + staff.getRole());
                writer.newLine();
            }

            int visitorRecords = 0;
            for (Attraction attraction : park.getAttractions()) {
                Staff operator = attraction.getOperator();
                writer.write(ATTRACTION_RECORD + DELIMITER + attraction.getId() + DELIMITER
                        + attraction.getKind() + DELIMITER + attraction.getName() + DELIMITER
                        + attraction.getVisitorsPerCycle() + DELIMITER + attraction.getCyclesRun()
                        + DELIMITER + (operator == null ? NO_OPERATOR : operator.getId())
                        + DELIMITER + attraction.isClosedForInspection());
                writer.newLine();

                for (Visitor visitor : attraction.getWaitingVisitors()) {
                    writer.write(WAITING_RECORD + DELIMITER + attraction.getId() + DELIMITER
                            + visitor.getId() + DELIMITER + visitor.getName() + DELIMITER
                            + visitor.getAge() + DELIMITER + visitor.getTicketType());
                    writer.newLine();
                    visitorRecords++;
                }
                for (Visitor visitor : attraction.getServedHistory()) {
                    writer.write(SERVED_RECORD + DELIMITER + attraction.getId() + DELIMITER
                            + visitor.getId() + DELIMITER + visitor.getName() + DELIMITER
                            + visitor.getAge() + DELIMITER + visitor.getTicketType());
                    writer.newLine();
                    visitorRecords++;
                }
            }
            System.out.println("[Storage] Saved " + park.getAttractionCount() + " attraction(s), "
                    + staffById.size() + " staff record(s) and " + visitorRecords
                    + " visitor record(s).");
            return true;
        } catch (IOException writeFailure) {
            System.out.println("[Storage] The park could not be saved: " + writeFailure.getMessage());
            return false;
        }
    }

    /**
     * Reads a backup and rebuilds a working park.
     *
     * <p>Reading happens in three passes - staff, then attractions, then visitors -
     * so that an operator or an attraction can be referred to before the line
     * that defines it appears in the file.</p>
     *
     * @return the restored park, or null when the file is missing or unreadable
     */
    public static Park load(File file) {
        if (file == null) {
            throw new IllegalArgumentException("A backup file is required");
        }
        if (!file.isFile()) {
            System.out.println("[Storage] No backup file at " + file.getAbsolutePath()
                    + "; the park starts empty instead of crashing.");
            return null;
        }
        List<String> lines = new ArrayList<String>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException readFailure) {
            System.out.println("[Storage] The backup at " + file.getAbsolutePath()
                    + " could not be read: " + readFailure.getMessage());
            return null;
        }
        System.out.println("[Storage] Reading " + lines.size() + " line(s) from " + file.getAbsolutePath() + " ...");

        Park park = new Park();
        Map<String, Staff> staffById = new HashMap<String, Staff>();
        int skipped = 0;
        int attractionsRestored = 0;
        int waitingRestored = 0;
        int servedRestored = 0;

        // Pass 1: every staff member, so operators can be resolved later.
        for (int index = 0; index < lines.size(); index++) {
            String raw = lines.get(index);
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split(SPLIT_PATTERN, -1);
            if (!STAFF_RECORD.equals(parts[0])) {
                continue;
            }
            try {
                requireFields(parts, STAFF_FIELDS);
                Staff staff = new Staff(parts[1], parts[2], Integer.parseInt(parts[3]), parts[4]);
                staffById.put(staff.getId(), staff);
            } catch (RuntimeException badRecord) {
                skipped++;
                report(index, line, badRecord);
            }
        }

        // Pass 2: the attractions themselves, with their operator and cycle count.
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split(SPLIT_PATTERN, -1);
            if (!ATTRACTION_RECORD.equals(parts[0])) {
                continue;
            }
            try {
                requireFields(parts, ATTRACTION_FIELDS);
                int visitorsPerCycle = Integer.parseInt(parts[4]);
                int cyclesRun = Integer.parseInt(parts[5]);
                Attraction attraction;
                if (RIDE_KIND.equals(parts[2])) {
                    attraction = new Ride(parts[1], parts[3], visitorsPerCycle);
                } else if (SHOW_KIND.equals(parts[2])) {
                    attraction = new Show(parts[1], parts[3], visitorsPerCycle);
                } else {
                    throw new IllegalArgumentException("unknown attraction kind '" + parts[2] + "'");
                }
                Staff operator = null;
                if (!NO_OPERATOR.equals(parts[6])) {
                    operator = staffById.get(parts[6]);
                    if (operator == null) {
                        System.out.println("[Storage] Line " + (index + 1) + ": operator " + parts[6]
                                + " is not in the backup, so " + parts[1] + " starts without one.");
                    }
                }
                attraction.restoreRuntimeState(operator, cyclesRun);
                if (Boolean.parseBoolean(parts[7])) {
                    if (attraction instanceof Inspectable) {
                        ((Inspectable) attraction).beginInspection();
                    } else {
                        throw new IllegalArgumentException("a " + parts[2]
                                + " cannot be closed for inspection");
                    }
                }
                int countBefore = park.getAttractionCount();
                park.registerAttraction(attraction);
                if (park.getAttractionCount() > countBefore) {
                    attractionsRestored++;
                }
            } catch (RuntimeException badRecord) {
                skipped++;
                report(index, line, badRecord);
            }
        }

        // Pass 3: the visitors of each attraction, waiting and already served.
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index).trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            String[] parts = line.split(SPLIT_PATTERN, -1);
            if (!WAITING_RECORD.equals(parts[0]) && !SERVED_RECORD.equals(parts[0])) {
                continue;
            }
            try {
                requireFields(parts, VISITOR_FIELDS);
                Attraction attraction = park.getAttraction(parts[1]);
                if (attraction == null) {
                    throw new IllegalArgumentException("attraction '" + parts[1] + "' is not in the backup");
                }
                Visitor visitor = new Visitor(parts[2], parts[3], Integer.parseInt(parts[4]), parts[5]);
                if (WAITING_RECORD.equals(parts[0])) {
                    attraction.restoreWaitingVisitor(visitor);
                    waitingRestored++;
                } else {
                    attraction.restoreServedVisitor(visitor);
                    servedRestored++;
                }
            } catch (RuntimeException badRecord) {
                skipped++;
                report(index, line, badRecord);
            }
        }

        System.out.println("[Storage] Restored " + attractionsRestored + " attraction(s), "
                + waitingRestored + " waiting visitor record(s) and " + servedRestored
                + " served visitor record(s); " + skipped + " line(s) were skipped as malformed.");
        return park;
    }

    private static void requireFields(String[] parts, int expected) {
        if (parts.length != expected) {
            throw new IllegalArgumentException("expected " + expected + " fields but found " + parts.length);
        }
    }

    private static void report(int index, String line, RuntimeException problem) {
        String text = line.length() <= 60 ? line : line.substring(0, 57) + "...";
        System.out.println("[Storage] Line " + (index + 1) + " skipped: " + problem.getMessage()
                + " -> \"" + text + "\"");
    }
}
