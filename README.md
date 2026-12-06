# A2 - Theme Park Attraction and Visitor Management System

PROG2004 Object Oriented Programming - Assessment 2
Student: Xinze Li (25258952)

The project folder is named `A2-xinze`; rename it to `A2-<your MySCU username>` before
zipping it for submission.

A console-based backbone for a theme park: staff, visitors, rides, shows, a toilet, waiting
lines, visit histories, a park-wide registry, a text backup format and a concurrent running
mode. There is no UI and no third-party library - the console log is the only window into the
system, so every method that changes something prints a message saying what happened.

## How to build and run

```
cd A2-xinze
javac -d out src/*.java
java -cp out AssignmentTwo
```

Or in an IDE: create a Java project, mark `src` as the source root, and run the `main` method
of `AssignmentTwo`. No third-party libraries and no build tool are required.

The program writes its backups to `data/park-backup.txt` and `data/park-corrupted.txt`
relative to the working directory; the folder is created automatically. Neither the folder
nor the compiled classes belong in the repository, which is what `.gitignore` is for.

## Source files (`src`, default package)

| File | Responsibility |
| --- | --- |
| `AssignmentTwo.java` | Entry point. `main` is split into the eight parts of the brief. |
| `Person.java` | Abstract base class for every person: id, name, age, validation. |
| `Visitor.java` | Visitor; `Comparable` by age; `equals`/`hashCode` by id. |
| `VisitorNameComparator.java` | Second ordering (name, then id) as a standalone `Comparator`; the natural order stays on age. |
| `Staff.java` | Staff member; can inspect any `Inspectable` and keeps an inspection log. |
| `Inspectable.java` | The inspection contract: five state operations plus a status text. |
| `InspectionLog.java` | The inspection lifecycle, reused through composition. |
| `Attraction.java` | Abstract attraction: queue, history, operator, batch size, cycles, `runCycle`. |
| `Ride.java` | Ride: serves a queue, is inspectable, refuses to run while inspected. |
| `Show.java` | Show: performs to an empty house, deliberately not inspectable. |
| `Toilet.java` | Facility: inspectable, but not an attraction. |
| `Park.java` | Registry (`HashMap`), distinct visitors (`HashSet`), synchronized park total, concurrent run. |
| `ParkIO.java` | Text backup and restore, with per-line error handling. |

## Design decisions

### Abstract class for attractions, interface for inspection

`Attraction` is abstract for two reasons: nobody may create a generic attraction, and the
machinery that rides and shows share - identifier, name, queue, history, operator, batch size
and cycle count - is written once. Each subclass supplies only the two answers that genuinely
differ: may this run now (`isReadyForCycle`), and if not, why (`getRefusalReason`).

Inspection is an interface instead, because a ride and a toilet have no common superclass and
never will (a car park or a first-aid station is next). One
`Staff.performInspection(Inspectable)` therefore serves all of them, and adding a new
inspectable type changes no existing code.

### Composition for the inspection lifecycle

"Closed while inspected, outcome recorded, reopened, status reported" is identical for a ride
and a toilet, so it lives in `InspectionLog`; both hold one and delegate to it. This is the
case where composition beats inheritance: there is no shared ancestor to inherit from, only
shared state to carry.

### Template method for a cycle

`Attraction.runCycle()` is `final` and holds the fixed sequence: check the operator, ask the
subclass whether its rule allows a cycle, take up to `visitorsPerCycle` visitors from the front
of the queue, record them, count the cycle, update the park total. A subclass cannot forget to
record history or to count a cycle. A ride refuses an empty queue; a show performs to an empty
house and still counts the cycle.

### Collections, and why each one

| Requirement | Collection | Reason |
| --- | --- | --- |
| Serve in arrival order, no fixed capacity | `ArrayDeque` | O(1) at both ends, no per-element node, iteration order is arrival order |
| Keep the full visit history | `ArrayList` | ordered, repeatable, O(1) append; a `Set` would lose repeat visits |
| Look an attraction up by id | `HashMap` | average O(1) instead of scanning every attraction |
| Count distinct visitors across the park | `HashSet` | uniqueness by `equals`/`hashCode` |
| Print those visitors in age order | `ArrayList` + `Collections.sort` | the `HashSet` has no order, so it is copied into a list and sorted with Visitor's natural ordering |

Sorting the history by age or by name is always done on a copy
(`new ArrayList<>(servedHistory)`), because `Collections.sort` sorts in place and the original
service order must survive.

### Identity: equals and hashCode by id

Two visitor objects are the same person when their ids match. That is what makes
`history.contains(v)` recognise a rebuilt object, `HashSet` count a repeat visitor once, and a
restored backup line up with the original. The price is that ids must be unique; `Person`
validates the format, and issuing unique ids is the caller's responsibility.

### Storage: one file, one record per line, three passes

```
# PROG2004 A2 theme park backup - one record per line
STAFF|2302|Zoe Adams|33|Show Operator
ATTRACTION|S001|Show|Night Parade|8|1|2302|false
WAITING|S001|3007|Gus Lee|44|Day Pass
SERVED|S001|3004|Dia Rossi|61|Annual Pass
ATTRACTION|R001|Ride|Thunder Coaster|3|1|2301|true
```

One file means one complete snapshot: there is no half-written state where the attraction file
exists but the visitor file does not. `|` is the delimiter rather than a comma because names
may contain commas ("Li, Xinze"); `Person` rejects `|` in names, so the format cannot be broken
from the data side. The eighth `ATTRACTION` field records whether the attraction was closed for
an inspection, so even that state survives a restart.

Loading reads the file into a list first and then makes three passes: staff, attractions,
visitors. A record may therefore refer to a staff member or an attraction defined further down
the file, and a corrupt line is reported with its line number and skipped without losing the
rest of the park. Every reader and writer is opened with try-with-resources, so it is closed on
every path, success or failure.

### Concurrency: thread pool, synchronized total

`Park.runAllAttractionsConcurrently` hands one `Runnable` per attraction to a fixed thread pool
with `execute(...)`, so the main thread never creates a `Thread` object itself. `shutdown()` lets
the queued tasks run to the end while refusing new ones, and the main thread waits by polling
`isTerminated()`, sleeping briefly between checks with `Thread.sleep`. The park-wide total is a
plain `int` guarded by `synchronized` methods on `Park`: one thread at a time performs the
read-modify-write, so no increment is lost, and the delta of that counter is the number the run
reports - there is no second source of truth to disagree with it.

`runCycle` itself is also `synchronized`: one cycle per attraction per round would not need it,
but two cycles of the same attraction triggered at once would otherwise interleave `pollFirst`
calls on an `ArrayDeque` that is not thread-safe and lose visitors. The lock is on the attraction,
not on the park, so different attractions still run in parallel.

### Scope: only what Modules 3-6 taught

| What the code uses | Comes from | Where |
| --- | --- | --- |
| Encapsulation, inheritance, polymorphism, abstract classes, interfaces, composition | Module 3 | `Person`, `Attraction`, `Inspectable`, `InspectionLog` |
| `Comparable`, `Comparator` (a separate class, `VisitorNameComparator`), `equals`/`hashCode` | Modules 3-4 | `Visitor`, the two history orders |
| `ArrayList`, `ArrayDeque`/`Deque`, `HashMap`, `HashSet`, `Collections.sort` | Module 4 | history, waiting line, registry, distinct count, display order |
| Exceptions, `try`/`catch`/`finally`, try-with-resources, `BufferedReader`/`BufferedWriter` | Module 5 | `ParkIO`, `Person` validation |
| `Runnable`, `ExecutorService`, `Executors.newFixedThreadPool`, `execute`/`shutdown`/`isTerminated`, `Thread.sleep`, `synchronized` | Module 6 | `runCycle`, `runAllAttractionsConcurrently` |

Deliberately absent: lambda expressions and the Stream API, `AtomicInteger` and the
`java.util.concurrent.atomic` package, `Callable`/`Future`/`invokeAll`, `TreeSet`/`TreeMap`
(the module notes say the sorted collections are beyond the scope of this unit), `Optional`,
records, any third-party library, a database,
and any GUI. Where a tidier option sat outside the taught material, the code falls back to the
taught one and says why in a comment.

### Failure handling

Missing file: reported, `null` returned, the program continues with an empty park. Unreadable
file: `IOException` caught and explained. Malformed line: `IllegalArgumentException` or
`NumberFormatException` caught per line, with the line number and reason printed, and the rest
restored. Failed write: caught, `false` returned, and `main` says the backup failed rather than
pretending it worked.

## How the eight parts map onto the code

| Part | Brief | Code |
| --- | --- | --- |
| 1 | Staff and visitors, ordered by age | `Person`, `Staff`, `Visitor`, `part1...` |
| 2 | Attraction family and inspectable facilities | `Attraction`, `Ride`, `Show`, `Toilet`, `Inspectable`, `InspectionLog` |
| 3 | First-in-first-served waiting line | `addVisitorToLine`, `pollNextVisitor`, `displayWaitingLine` |
| 4 | Visit history in two orders | `recordVisitorInHistory`, `displayServedHistoryByAge`, `...ByName` |
| 5 | One cycle, two rules, four refusals | `runCycle`, `Ride`/`Show` overrides |
| 6 | Registry, seats, distinct visitors | `registerAttraction`, `findAttraction`, `getDistinctVisitors` |
| 7 | Backup, restore, bad file | `ParkIO.save`, `ParkIO.load` |
| 8 | Concurrent running, park-wide total | `runAllAttractionsConcurrently` |

## Verification

Compiled with `javac` (Java 11) and run end to end without exceptions; the run prints about
300 lines, so every part is visible in the console. Pointers to check:

- Part 1 shows invalid ids, names and ages rejected at both the constructor and the setters, and
  every accepted change logged.
- Part 5 shows a ride serving a queue, a show completing a cycle to an empty house, and refusals
  for an empty queue, a closed inspection and a missing operator.
- Part 7 prints `identical state: true`, then loads a missing file without crashing and loads a
  file with two malformed lines while restoring everything else.
- Part 8 prints the same total twice: the value returned by the concurrent run and the
  synchronized counter's delta, which must agree.
- Every public and protected member carries a Javadoc block (`@param` / `@return` / `@throws`
  where they apply), so a `javadoc` run documents the whole API rather than half of it.

## Known limits and next steps

- `history.contains` is O(n); at a much larger scale a `HashSet` index alongside the
  `ArrayList` would keep both membership and ordering cheap.
- One day is modelled: no date field, no cross-day history.
- Storage is text by design. Replacing `ParkIO` with a database would not touch the domain
  classes, which is exactly why it is a separate class.
- Visitor ids are assumed unique when they are issued; `Park` does not police them.

## Submission checklist

- Rename the project folder and the zip to `A2-<MySCU username>`.
- Public GitHub repository at `https://github.com/LIGODSS/PROG2004-A2-theme-park`; the tutor
  only needs the link, and the commit history shows the work built up part by part.
- WakaTime report as `A2-<username>-WakaTime.png` (or `.jpg`, `.pdf`).
- Video of at most five minutes on OneDrive, link in the submission comments.
- GenAI declaration in the submission comments, matching the brief's Level 2 conditions.
