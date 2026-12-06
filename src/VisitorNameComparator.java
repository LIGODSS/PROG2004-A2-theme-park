import java.util.Comparator;

/**
 * A second ordering for visitors, by name and then by id.
 *
 * <p>Visitor already implements Comparable, and that single natural ordering is
 * spent on age. A Comparator is a standalone object that supplies an extra
 * ordering without changing the Visitor class itself, so the park can show the
 * same history ordered two different ways.</p>
 */
public class VisitorNameComparator implements Comparator<Visitor> {

    /**
     * Compares two visitors by name (ignoring case) and falls back to the
     * identifier when the names are the same.
     *
     * @param first  the first visitor
     * @param second the second visitor
     * @return a negative number, zero, or a positive number
     */
    @Override
    public int compare(Visitor first, Visitor second) {
        int result = first.getName().compareToIgnoreCase(second.getName());
        if (result != 0) {
            return result;
        }
        return first.getId().compareTo(second.getId());
    }
}
