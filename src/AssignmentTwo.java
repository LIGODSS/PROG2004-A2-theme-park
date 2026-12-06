import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The entry point of Assessment 2, and the only place where a scenario is
 * played out end to end.
 *
 * <p>There is no user interface and no screen: the console output is the only
 * window into the running system, so every method that changes something prints
 * a message saying what happened. The main method is divided into the eight
 * parts of the brief, each in its own method and separated by a banner.</p>
 */
public class AssignmentTwo {

    private static final String RULE = "============================================================";

    /**
     * Entry point: runs every part of the assignment in order, one banner each,
     * so the console log reads as a narrated walkthrough of the whole system.
     *
     * @param args not used
     */
    public static void main(String[] args) {
        System.out.println(RULE);
        System.out.println("PROG2004 Object Oriented Programming - Assessment 2");
        System.out.println("Theme park attraction and visitor management system");
        System.out.println("Student: Xinze Li (25258952)");
        System.out.println(RULE);

        part1ModellingTheParksPeople();
        part2ModellingTheParksAttractions();
        part3TheWaitingLine();
        part4TheVisitHistory();
        part5OperatingAnAttraction();
        part6ManagingThePark();
        part7BackingUpAndRestoringThePark();
        part8RunningTheParkConcurrently();

        System.out.println();
        System.out.println(RULE);
        System.out.println("End of the simulation.");
        System.out.println(RULE);
    }

    // ---------------------------------------------------------------- Part 1

    /**
     * Part 1: creates staff and visitors, prints every detail, and shows that
     * visitors can be ordered by age.
     */
    private static void part1ModellingTheParksPeople() {
        banner("PART 1 - Modelling the park's people (encapsulation, inheritance, ordering)");

        Staff mia = new Staff("1001", "Mia Chen", 28, "Ride Operator");
        Staff liam = new Staff("1002", "Liam Park", 41);
        Staff zoe = new Staff("1003", "Zoe Adams", 33, "Show Operator");
        Staff raj = new Staff("1004", "Raj Patel", 52, "Safety Inspector");

        Visitor ana = new Visitor("3001", "Ana Silva", 12);
        Visitor ben = new Visitor("3002", "Ben Okafor", 34, "Annual Pass");
        Visitor cal = new Visitor("3003", "Cal Nguyen", 8);
        Visitor dia = new Visitor("3004", "Dia Rossi", 61, "Annual Pass");
        Visitor eli = new Visitor("3005", "Eli Zhang", 25);

        System.out.println("Staff objects - each prints its own complete detail:");
        System.out.println("   " + mia);
        System.out.println("   " + liam);
        System.out.println("   " + zoe);
        System.out.println("   " + raj);

        System.out.println("Visitor objects - each prints its own complete detail:");
        System.out.println("   " + ana);
        System.out.println("   " + ben);
        System.out.println("   " + cal);
        System.out.println("   " + dia);
        System.out.println("   " + eli);

        List<Visitor> visitors = new ArrayList<Visitor>();
        visitors.add(ana);
        visitors.add(ben);
        visitors.add(cal);
        visitors.add(dia);
        visitors.add(eli);

        System.out.println("Visitors ordered by age (Visitor implements Comparable, so Collections.sort works directly):");
        List<Visitor> ordered = new ArrayList<Visitor>(visitors);
        Collections.sort(ordered);
        for (Visitor visitor : ordered) {
            System.out.println("   " + visitor.getAge() + " years - " + visitor);
        }

        System.out.println("Two visitor objects that carry the same id are the same person:");
        Visitor secondAnaEntry = new Visitor("3001", "Ana Silva", 12);
        System.out.println("   ana.equals(secondAnaEntry) = " + ana.equals(secondAnaEntry)
                + ", equal hash codes = " + (ana.hashCode() == secondAnaEntry.hashCode()));

        System.out.println("Values that would put a person into an invalid state are rejected by the constructor:");
        try {
            Visitor broken = new Visitor("30A1", "Broken Id", 30);
            System.out.println("   accepted (which should not happen): " + broken);
        } catch (IllegalArgumentException rejected) {
            System.out.println("   rejected: " + rejected.getMessage());
        }

        System.out.println("The same validation guards the setters, so a change cannot break a person either:");
        ana.setName("Ana Maria Silva");
        eli.setTicketType("Annual Pass");
        try {
            cal.setAge(121);
            System.out.println("   accepted (which should not happen): " + cal);
        } catch (IllegalArgumentException rejected) {
            System.out.println("   rejected: " + rejected.getMessage());
        }
    }

    // ---------------------------------------------------------------- Part 2

    /**
     * Part 2: creates a ride, a show and a toilet, assigns and removes an
     * operator, and inspects a ride and a toilet through the shared contract.
     */
    private static void part2ModellingTheParksAttractions() {
        banner("PART 2 - Modelling the park's attractions and inspectable facilities");

        Ride thunder = new Ride("R001", "Thunder Roller", 4);
        Show parade = new Show("S001", "Starlight Parade", 12);
        Toilet mainGateToilet = new Toilet("T001", "Toilet beside the main gate");

        System.out.println("Objects created:");
        System.out.println("   " + thunder);
        System.out.println("   " + parade);
        System.out.println("   " + mainGateToilet);

        Staff operator = new Staff("2001", "Mia Chen", 28);
        Staff inspector = new Staff("2002", "Raj Patel", 52, "Safety Inspector");
        thunder.setOperator(operator);
        parade.setOperator(operator);

        System.out.println("One inspection method serves two unrelated types, because both implement Inspectable:");
        inspector.performInspection(thunder, true);
        inspector.performInspection(mainGateToilet, false);
        inspector.displayInspectionLog();

        System.out.println("A Show is deliberately not Inspectable, so the compiler refuses to pass one to performInspection().");

        System.out.println("Removing the operator:");
        parade.removeOperator();
    }

    // ---------------------------------------------------------------- Part 3

    /**
     * Part 3: adds several visitors to a line, displays it, removes the next
     * visitor to be served, and displays it again.
     */
    private static void part3TheWaitingLine() {
        banner("PART 3 - The waiting line (first in, first served, no fixed capacity)");

        Ride thunder = new Ride("R001", "Thunder Roller", 4);
        thunder.setOperator(new Staff("2101", "Mia Chen", 28, "Ride Operator"));

        thunder.addVisitorToLine(new Visitor("3004", "Dia Rossi", 61, "Annual Pass"));
        thunder.addVisitorToLine(new Visitor("3001", "Ana Silva", 12));
        thunder.addVisitorToLine(new Visitor("3002", "Ben Okafor", 34, "Annual Pass"));
        thunder.addVisitorToLine(new Visitor("3003", "Cal Nguyen", 8));

        thunder.displayWaitingLine();

        System.out.println("The next visitor to be served is taken from the front of the line:");
        thunder.pollNextVisitor();

        thunder.displayWaitingLine();
    }

    // ---------------------------------------------------------------- Part 4

    /**
     * Part 4: records served visitors, checks membership, reports the count and
     * displays the history in two different orders.
     */
    private static void part4TheVisitHistory() {
        banner("PART 4 - The visit history (ordered record, membership test, two sort orders)");

        Ride thunder = new Ride("R001", "Thunder Roller", 4);
        thunder.setOperator(new Staff("2101", "Mia Chen", 28, "Ride Operator"));

        thunder.recordVisitorInHistory(new Visitor("3004", "Dia Rossi", 61, "Annual Pass"));
        thunder.recordVisitorInHistory(new Visitor("3001", "Ana Silva", 12));
        thunder.recordVisitorInHistory(new Visitor("3002", "Ben Okafor", 34, "Annual Pass"));
        thunder.recordVisitorInHistory(new Visitor("3005", "Eli Zhang", 25));

        Visitor anotherAna = new Visitor("3001", "Ana Silva", 12);
        Visitor stranger = new Visitor("3099", "Nina Visitor", 17);
        System.out.println("Membership is decided by identity, not by object references:");
        System.out.println("   history contains a new object with Ana's id (3001): " + thunder.hasServed(anotherAna));
        System.out.println("   history contains visitor 3099: " + thunder.hasServed(stranger));
        System.out.println("   visitors recorded: " + thunder.getServedCount());

        thunder.displayServedHistory();
        thunder.displayServedHistoryByAge();
        thunder.displayServedHistoryByName();
    }

    // ---------------------------------------------------------------- Part 5

    /**
     * Part 5: runs cycles for a ride and a show, counts the cycles, and shows
     * every case in which a ride correctly refuses to run.
     */
    private static void part5OperatingAnAttraction() {
        banner("PART 5 - Operating an attraction (one shared cycle, two different rules)");

        Ride skyDrop = new Ride("R101", "Sky Drop", 3);
        Staff mia = new Staff("2101", "Mia Chen", 28, "Ride Operator");
        skyDrop.setOperator(mia);
        skyDrop.addVisitorToLine(new Visitor("3001", "Ana Silva", 12));
        skyDrop.addVisitorToLine(new Visitor("3002", "Ben Okafor", 34));
        skyDrop.addVisitorToLine(new Visitor("3003", "Cal Nguyen", 8));
        skyDrop.addVisitorToLine(new Visitor("3004", "Dia Rossi", 61));
        skyDrop.addVisitorToLine(new Visitor("3005", "Eli Zhang", 25));

        Show dolphinShow = new Show("S101", "Dolphin Show", 8);
        dolphinShow.setOperator(new Staff("2102", "Zoe Adams", 33, "Show Operator"));

        System.out.println("Before any cycle: Sky Drop waiting=" + skyDrop.getWaitingCount()
                + ", cycles=" + skyDrop.getCyclesRun() + "; Dolphin Show waiting="
                + dolphinShow.getWaitingCount() + ", cycles=" + dolphinShow.getCyclesRun());

        System.out.println("A ride runs because a queue is waiting - it takes three per cycle:");
        skyDrop.runCycle();
        System.out.println("   Sky Drop now: waiting=" + skyDrop.getWaitingCount() + ", served="
                + skyDrop.getServedCount() + ", cycles=" + skyDrop.getCyclesRun());

        System.out.println("A show runs with an empty house; an empty performance is still a cycle:");
        dolphinShow.runCycle();
        dolphinShow.runCycle();
        System.out.println("   Dolphin Show now: waiting=" + dolphinShow.getWaitingCount()
                + ", served=" + dolphinShow.getServedCount() + ", cycles=" + dolphinShow.getCyclesRun());

        System.out.println("The ride serves the rest of its queue, then refuses because the queue is empty:");
        skyDrop.runCycle();
        skyDrop.runCycle();

        System.out.println("A ride closed for an inspection refuses even with people waiting:");
        skyDrop.addVisitorToLine(new Visitor("3006", "Fay Brown", 19));
        skyDrop.addVisitorToLine(new Visitor("3007", "Gus Lee", 44));
        Staff inspector = new Staff("2103", "Raj Patel", 52, "Safety Inspector");
        skyDrop.beginInspection();
        System.out.println("   Sky Drop state: " + skyDrop);
        skyDrop.runCycle();
        skyDrop.completeInspection(true, inspector);
        System.out.println("   Sky Drop state: " + skyDrop);
        System.out.println("After the inspection the same cycle is allowed again:");
        skyDrop.runCycle();

        System.out.println("A ride with nobody operating it refuses as well:");
        Ride ghostTrain = new Ride("R102", "Ghost Train", 2);
        ghostTrain.addVisitorToLine(new Visitor("3008", "Hana Ito", 31));
        ghostTrain.runCycle();

        System.out.println("Cycle totals for the day: Sky Drop=" + skyDrop.getCyclesRun()
                + ", Dolphin Show=" + dolphinShow.getCyclesRun() + ", Ghost Train=" + ghostTrain.getCyclesRun());
    }

    // ---------------------------------------------------------------- Part 6

    /**
     * Part 6: registers several attractions, looks one up by id, reports each
     * attraction's seat count and the number of distinct visitors in the park.
     */
    private static void part6ManagingThePark() {
        banner("PART 6 - Managing the park (a collection of attractions, seats and distinct visitors)");

        Park park = new Park();
        Ride thunder = new Ride("R001", "Thunder Roller", 4);
        Ride rapids = new Ride("R002", "Wild Rapids", 2);
        Show parade = new Show("S001", "Starlight Parade", 10);
        thunder.setOperator(new Staff("2201", "Mia Chen", 28, "Ride Operator"));
        rapids.setOperator(new Staff("2202", "Liam Park", 41));
        parade.setOperator(new Staff("2203", "Zoe Adams", 33, "Show Operator"));

        park.registerAttraction(thunder);
        park.registerAttraction(rapids);
        park.registerAttraction(parade);

        Visitor ana = new Visitor("3001", "Ana Silva", 12);
        Visitor ben = new Visitor("3002", "Ben Okafor", 34, "Annual Pass");
        Visitor cal = new Visitor("3003", "Cal Nguyen", 8);
        thunder.addVisitorToLine(ana);
        thunder.addVisitorToLine(ben);
        thunder.addVisitorToLine(cal);
        thunder.runCycle();

        System.out.println("The same three people now attend a second attraction; those are repeat visits, not new visitors:");
        parade.addVisitorToLine(ana);
        parade.addVisitorToLine(ben);
        parade.addVisitorToLine(cal);
        parade.runCycle();

        Visitor dia = new Visitor("3004", "Dia Rossi", 61, "Annual Pass");
        rapids.addVisitorToLine(dia);
        rapids.runCycle();

        System.out.println("Direct lookup of one attraction by its identifier:");
        park.findAttraction("R002");
        park.findAttraction("X999");

        park.reportSeatCount("R001");
        park.reportSeatCount("R002");
        park.reportSeatCount("S001");
        System.out.println("Seats filled across the whole park: " + park.getParkSeatTotal());
        park.displayDistinctVisitors();
        park.displayAtAGlance();
    }

    // ---------------------------------------------------------------- Part 7

    /**
     * Part 7: builds a park, saves it, loads it into a fresh park and compares
     * the two, then shows what happens when the file is missing or corrupted.
     */
    private static void part7BackingUpAndRestoringThePark() {
        banner("PART 7 - Backing up and restoring the park (file I/O and failure handling)");

        Park original = new Park();
        Ride coaster = new Ride("R001", "Thunder Coaster", 3);
        Show nightParade = new Show("S001", "Night Parade", 8);
        coaster.setOperator(new Staff("2301", "Mia Chen", 28, "Ride Operator"));
        nightParade.setOperator(new Staff("2302", "Zoe Adams", 33, "Show Operator"));
        original.registerAttraction(coaster);
        original.registerAttraction(nightParade);

        coaster.addVisitorToLine(new Visitor("3001", "Ana Silva", 12));
        coaster.addVisitorToLine(new Visitor("3002", "Ben Okafor", 34, "Annual Pass"));
        coaster.addVisitorToLine(new Visitor("3003", "Cal Nguyen", 8));
        coaster.runCycle();
        coaster.addVisitorToLine(new Visitor("3006", "Fay Brown", 19));

        nightParade.addVisitorToLine(new Visitor("3004", "Dia Rossi", 61, "Annual Pass"));
        nightParade.addVisitorToLine(new Visitor("3005", "Eli Zhang", 25));
        nightParade.runCycle();
        nightParade.addVisitorToLine(new Visitor("3007", "Gus Lee", 44));

        System.out.println("One ride is deliberately left closed for an inspection, to prove that this state survives a backup:");
        coaster.beginInspection();
        System.out.println("   " + coaster + " is closed until the inspection ends");

        original.displayAtAGlance();

        File dataFolder = new File("data");
        File backupFile = new File(dataFolder, "park-backup.txt");
        boolean saved = ParkIO.save(original, backupFile);
        if (saved) {
            Park restored = ParkIO.load(backupFile);
            if (restored != null) {
                compareParks(original, restored);
                restored.displayAtAGlance();
            }
        } else {
            System.out.println("The backup failed, so there is nothing to restore.");
        }

        System.out.println();
        System.out.println("A backup file that does not exist:");
        Park missing = ParkIO.load(new File(dataFolder, "not-a-real-backup.txt"));
        System.out.println("   load returned " + (missing == null ? "null, and the program kept running." : "a park."));

        System.out.println();
        System.out.println("A backup file with two deliberately malformed lines among the good ones:");
        File corruptedFile = new File(dataFolder, "park-corrupted.txt");
        if (ParkIO.save(original, corruptedFile)) {
            try (BufferedWriter extra = new BufferedWriter(new FileWriter(corruptedFile, true))) {
                extra.newLine();
                extra.write("ATTRACTION|R900|Ride|Broken Record");
                extra.newLine();
                extra.write("WAITING|R001|V9001|Ghost Guest|not-a-number|Day Pass");
            } catch (IOException appendFailure) {
                System.out.println("   the extra lines could not be written: " + appendFailure.getMessage());
            }
            Park partial = ParkIO.load(corruptedFile);
            if (partial != null) {
                System.out.println("   the good records survived:");
                partial.displayAtAGlance();
            }
        }
    }

    // ---------------------------------------------------------------- Part 8

    /**
     * Part 8: runs several attractions at the same time, waits for every one of
     * them, and reports the park-wide total.
     */
    private static void part8RunningTheParkConcurrently() {
        banner("PART 8 - Running the park concurrently (worker pool, synchronized total)");

        Park park = new Park();
        Ride rapids = new Ride("R201", "Wild Rapids", 2);
        Show fireworks = new Show("S201", "Firework Finale", 6);
        rapids.setOperator(new Staff("2401", "Mia Chen", 28, "Ride Operator"));
        fireworks.setOperator(new Staff("2402", "Zoe Adams", 33, "Show Operator"));
        park.registerAttraction(rapids);
        park.registerAttraction(fireworks);

        String[] rideGuests = {"Nia", "Omar", "Pia", "Quinn", "Rui", "Sami", "Tara", "Umar"};
        for (int index = 0; index < rideGuests.length; index++) {
            rapids.addVisitorToLine(new Visitor("41" + (index + 1), rideGuests[index] + " Guest", 10 + index));
        }
        String[] showGuests = {"Vera", "Wen", "Xia", "Yara", "Zane", "Abel", "Bella", "Cato"};
        for (int index = 0; index < showGuests.length; index++) {
            fireworks.addVisitorToLine(new Visitor("51" + (index + 1), showGuests[index] + " Guest", 20 + index));
        }

        System.out.println("Two different attractions are run at the same time, not one after the other:");
        int servedThisRound = park.runAllAttractionsConcurrently();
        System.out.println("Visitors served in this round: " + servedThisRound);
        System.out.println("Park-wide total held in the park: " + park.getTotalVisitorsServed());
        park.displayAtAGlance();
    }

    // ---------------------------------------------------------------- helpers

    private static void banner(String title) {
        System.out.println();
        System.out.println(RULE);
        System.out.println(title);
        System.out.println(RULE);
    }

    /** Prints the original park and the restored copy side by side and states whether they match. */
    private static void compareParks(Park expected, Park restored) {
        System.out.println();
        System.out.println("Comparing the original park with the park rebuilt from the file:");
        System.out.println("   attractions: " + expected.getAttractionCount() + " original, "
                + restored.getAttractionCount() + " restored");
        for (Attraction original : expected.getAttractions()) {
            Attraction copy = restored.getAttraction(original.getId());
            if (copy == null) {
                System.out.println("   " + original.getId() + ": MISSING after the restore");
                continue;
            }
            String originalOperator = original.getOperator() == null ? "none" : original.getOperator().getName();
            String copyOperator = copy.getOperator() == null ? "none" : copy.getOperator().getName();
            System.out.println("   " + original.getId() + ": waiting " + original.getWaitingCount()
                    + " vs " + copy.getWaitingCount() + ", served " + original.getServedCount()
                    + " vs " + copy.getServedCount() + ", cycles " + original.getCyclesRun()
                    + " vs " + copy.getCyclesRun() + ", operator " + originalOperator
                    + " vs " + copyOperator + ", inspection "
                    + (original.isClosedForInspection() ? "closed" : "open") + " vs "
                    + (copy.isClosedForInspection() ? "closed" : "open"));
        }
        System.out.println("   identical state: " + parksMatch(expected, restored));
    }

    private static boolean parksMatch(Park expected, Park restored) {
        if (expected.getAttractionCount() != restored.getAttractionCount()) {
            return false;
        }
        for (Attraction original : expected.getAttractions()) {
            Attraction copy = restored.getAttraction(original.getId());
            if (copy == null
                    || original.getWaitingCount() != copy.getWaitingCount()
                    || original.getServedCount() != copy.getServedCount()
                    || original.getCyclesRun() != copy.getCyclesRun()
                    || original.isClosedForInspection() != copy.isClosedForInspection()) {
                return false;
            }
            String originalOperator = original.getOperator() == null ? "" : original.getOperator().getName();
            String copyOperator = copy.getOperator() == null ? "" : copy.getOperator().getName();
            if (!originalOperator.equals(copyOperator)) {
                return false;
            }
        }
        return true;
    }
}
