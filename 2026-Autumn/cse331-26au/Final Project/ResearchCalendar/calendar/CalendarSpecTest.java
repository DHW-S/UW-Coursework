package calendar;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import java.time.*;

// Specification-based tests for Calendar.
// Only tests behavior described by the specification.
// Does not pass null for parameters that must be non-null.
public class CalendarSpecTest {
    //To be used in the tests (convenient)
    private static final LocalDate DATE = LocalDate.of(2026, 12, 9);
    private static final LocalTime START_TIME = LocalTime.of(5, 0);
    private static final LocalTime END_TIME = LocalTime.of(12, 0);

    @Test
    public void testEmptyCalendar() {
        Calendar calendar = new CalendarImpl();

        //no entries in a new calendar
        assertEquals(Set.of(), calendar.getEntriesByType(EntryType.EVENT));
        assertEquals(Set.of(), calendar.getEntriesByType(EntryType.DEADLINE));
        assertEquals(Set.of(), calendar.getEntriesByFilter(""));
        assertEquals(Set.of(), calendar.getEntriesByFilter("something"));
        assertEquals(Set.of(), calendar.getEntriesBetween(DATE, DATE));
    }

    @Test
    public void testOneEntry() {
        Calendar calendar = new CalendarImpl();
        Entry entry = new Entry("something", DATE, START_TIME, END_TIME, EntryType.EVENT, "notes");

        calendar.add(entry);

        //Check every method that returns entries
        assertEquals(Set.of(entry), calendar.getEntriesByType(EntryType.EVENT));
        assertEquals(Set.of(), calendar.getEntriesByType(EntryType.LAB));
        assertEquals(Set.of(), calendar.getEntriesByType(EntryType.DEADLINE));
        assertEquals(Set.of(), calendar.getEntriesByType(EntryType.PERSONAL));

        assertEquals(Set.of(entry), calendar.getEntriesByFilter(""));
        assertEquals(Set.of(entry), calendar.getEntriesByFilter("something"));
        assertEquals(Set.of(entry), calendar.getEntriesByFilter("notes"));
        assertEquals(Set.of(entry), calendar.getEntriesByFilter("n"));
        assertEquals(Set.of(entry), calendar.getEntriesByFilter("ome"));
        assertEquals(Set.of(), calendar.getEntriesByFilter("nothing"));

        assertEquals(Set.of(entry), calendar.getEntriesBetween(DATE, DATE));
        assertEquals(Set.of(), calendar.getEntriesBetween(DATE.plusDays(5), DATE.plusDays(7)));
    }

    @Test
    public void testIllegalArgumentExceptionsAndStatesAfter() {
        Calendar calendar = new CalendarImpl();

        Entry entry1 = new Entry("first", DATE, START_TIME, END_TIME, EntryType.EVENT, "");
        Entry entry2 = new Entry("second", DATE, START_TIME, END_TIME, EntryType.LAB, "");
        Entry not = new Entry("Not in calendar", DATE, START_TIME, END_TIME, EntryType.PERSONAL, "");

        //remove from an empty calendar
        assertThrows(IllegalArgumentException.class, () -> calendar.remove(entry1));
        assertEquals(Set.of(), calendar.getEntriesByFilter(""));

        //edit entry that does not exist
        assertThrows(IllegalArgumentException.class, () -> calendar.edit(entry1, entry2));
        assertEquals(Set.of(), calendar.getEntriesByFilter(""));

        //wrong date range
        assertThrows(IllegalArgumentException.class, () -> calendar.getEntriesBetween(DATE.plusDays(5), DATE));
        assertEquals(Set.of(), calendar.getEntriesByFilter(""));

        calendar.add(entry1);
        calendar.add(entry2);

        Set<Entry> expected = Set.of(entry1, entry2);

        //Adding the same object again
        assertThrows(IllegalArgumentException.class, () -> calendar.add(entry1));
        assertEquals(expected, calendar.getEntriesByFilter(""));

        //Adding a different object with equal fields
        Entry equal1 = new Entry("first", DATE, START_TIME, END_TIME, EntryType.EVENT, "");
        assertThrows(IllegalArgumentException.class, () -> calendar.add(equal1));
        assertEquals(expected, calendar.getEntriesByFilter(""));

        //Removing DNE entry, but with entries inside
        assertThrows(IllegalArgumentException.class, () -> calendar.remove(not));
        assertEquals(expected, calendar.getEntriesByFilter(""));

        //oldEntry, newEntry both not in calendar
        assertThrows(IllegalArgumentException.class, () -> calendar.edit(not, new Entry("not2", DATE, START_TIME, END_TIME, EntryType.EVENT, "nothing")));
        assertEquals(expected, calendar.getEntriesByFilter(""));
        //oldEntry DNE, newEntry already exists
        assertThrows(IllegalArgumentException.class, () -> calendar.edit(not, entry1));
        assertEquals(expected, calendar.getEntriesByFilter(""));
        //newEntry already exists by itself
        assertThrows(IllegalArgumentException.class, () -> calendar.edit(entry1, entry2));
        assertEquals(expected, calendar.getEntriesByFilter(""));
        //Same as above, but with two oldEntry
        assertThrows(IllegalArgumentException.class, () -> calendar.edit(entry1, entry1));
        assertEquals(expected, calendar.getEntriesByFilter(""));
        //Same but different objects with equal fields
        assertThrows(IllegalArgumentException.class, () -> calendar.edit(equal1, entry1));
        assertThrows(IllegalArgumentException.class, () -> calendar.edit(entry1, equal1));
        assertEquals(expected, calendar.getEntriesByFilter(""));

        //date range - non empty calendar
        assertThrows(IllegalArgumentException.class, () -> calendar.getEntriesBetween(DATE.plusDays(5), DATE));
        assertEquals(expected, calendar.getEntriesByFilter(""));
    }

        @Test
    public void testEdit() {
        Calendar calendar = new CalendarImpl();

        Entry entry1 = new Entry("entry1", DATE, START_TIME, END_TIME, EntryType.EVENT, "old");
        Entry entry2 = new Entry("entry2", DATE, START_TIME, END_TIME, EntryType.LAB, "");
        Entry entry3 = new Entry("entry3", DATE.plusDays(1), END_TIME, END_TIME, EntryType.DEADLINE, "new");

        calendar.add(entry1);
        calendar.add(entry2);

        //Replace entry1 with entry3, entry2 unchanged
        calendar.edit(entry1, entry3);

        assertEquals(Set.of(), calendar.getEntriesByType(EntryType.EVENT));
        assertEquals(Set.of(entry3), calendar.getEntriesByType(EntryType.DEADLINE));
        assertEquals(Set.of(entry2), calendar.getEntriesByType(EntryType.LAB));

        assertEquals(Set.of(entry3, entry2), calendar.getEntriesByFilter(""));
        assertEquals(Set.of(), calendar.getEntriesByFilter("old"));
        assertEquals(Set.of(entry3), calendar.getEntriesByFilter("new"));

        assertEquals(Set.of(entry2), calendar.getEntriesBetween(DATE, DATE));
        assertEquals(Set.of(entry3), calendar.getEntriesBetween(DATE.plusDays(1), DATE.plusDays(1)));

        //old entry through equals (different object!)
        calendar.edit(new Entry("entry3", DATE.plusDays(1), END_TIME, END_TIME, EntryType.DEADLINE, "new"), entry1);

        assertEquals(Set.of(entry1, entry2), calendar.getEntriesByFilter(""));
        assertEquals(Set.of(entry1), calendar.getEntriesByType(EntryType.EVENT));
        assertEquals(Set.of(), calendar.getEntriesByType(EntryType.DEADLINE));
    }

    @Test
    public void testRemove() {
        Calendar calendar = new CalendarImpl();

        Entry entry1 = new Entry("entry1", DATE, START_TIME, END_TIME, EntryType.EVENT, "");
        Entry entry2 = new Entry("entry2", DATE, START_TIME, END_TIME, EntryType.LAB, "");

        calendar.add(entry1);
        calendar.add(entry2);

        //remove with different objects with equal fields
        calendar.remove(new Entry("entry1", DATE, START_TIME, END_TIME, EntryType.EVENT, ""));

        assertEquals(Set.of(entry2), calendar.getEntriesByFilter(""));
        assertEquals(Set.of(), calendar.getEntriesByType(EntryType.EVENT));
        assertEquals(Set.of(entry2), calendar.getEntriesByType(EntryType.LAB));
        assertEquals(Set.of(entry2), calendar.getEntriesBetween(DATE, DATE));

        //Remove the last entry
        calendar.remove(entry2);

        assertEquals(Set.of(), calendar.getEntriesByFilter(""));
        assertEquals(Set.of(), calendar.getEntriesByType(EntryType.LAB));
        assertEquals(Set.of(), calendar.getEntriesBetween(DATE, DATE));

        //A removed entry can be added again
        calendar.add(entry1);
        assertEquals(Set.of(entry1), calendar.getEntriesByFilter(""));
    }

    @Test
    public void testGetEntriesByType() {
        Calendar calendar = new CalendarImpl();

        //all entries are also overlapping in time
        Entry event1 = new Entry("event1", DATE, START_TIME, END_TIME, EntryType.EVENT, "");
        Entry event2 = new Entry("event2", DATE, START_TIME, END_TIME, EntryType.EVENT, "");
        Entry deadline = new Entry("deadline", DATE, START_TIME, END_TIME, EntryType.DEADLINE, "");
        Entry lab = new Entry("lab", DATE, START_TIME, END_TIME, EntryType.LAB, "");
        Entry personal = new Entry("personal", DATE, START_TIME, END_TIME, EntryType.PERSONAL, "");

        calendar.add(event1);
        calendar.add(event2);
        calendar.add(deadline);
        calendar.add(lab);
        calendar.add(personal);

        //different matchings
        assertEquals(Set.of(event1, event2), calendar.getEntriesByType(EntryType.EVENT));
        assertEquals(Set.of(deadline), calendar.getEntriesByType(EntryType.DEADLINE));
        assertEquals(Set.of(lab), calendar.getEntriesByType(EntryType.LAB));
        assertEquals(Set.of(personal), calendar.getEntriesByType(EntryType.PERSONAL));

        //all overlapping entries were successfully added
        assertEquals(Set.of(event1, event2, deadline, lab, personal), calendar.getEntriesBetween(DATE, DATE));

        //Remove just the only match of the type
        calendar.remove(deadline);
        assertEquals(Set.of(), calendar.getEntriesByType(EntryType.DEADLINE));
    }

    @Test
    public void testGetEntriesByFilter() {
        Calendar calendar = new CalendarImpl();

        Entry entry1 = new Entry("entry1", DATE, START_TIME, END_TIME, EntryType.EVENT, "");
        Entry entry2 = new Entry("entry2", DATE, START_TIME, END_TIME, EntryType.LAB, "Discuss entry1 research");
        Entry entry3 = new Entry("entry3", DATE, START_TIME, END_TIME, EntryType.DEADLINE, "entry1 entry3 research apps");
        Entry entry4 = new Entry("entry4", DATE, START_TIME, END_TIME, EntryType.PERSONAL, "");

        calendar.add(entry1);
        calendar.add(entry2);
        calendar.add(entry3);
        calendar.add(entry4);

        //check matching title and notes
        assertEquals(Set.of(entry1, entry2, entry3), calendar.getEntriesByFilter("entry1"));
        //check case insensitive
        assertEquals(Set.of(entry1, entry2, entry3), calendar.getEntriesByFilter("eNtRY1"));
        //substring
        assertEquals(Set.of(entry1, entry2, entry3), calendar.getEntriesByFilter("try1"));
        //entry appears once (title & notes matching)
        assertEquals(Set.of(entry3), calendar.getEntriesByFilter("entry3"));
        //check only notes match
        assertEquals(Set.of(entry2), calendar.getEntriesByFilter("DISCUSS"));
        //check only title
        assertEquals(Set.of(entry4), calendar.getEntriesByFilter("ENTRY4"));
        //check nothing
        assertEquals(Set.of(), calendar.getEntriesByFilter("nothingness"));
        //empty filter - everything
        assertEquals(Set.of(entry1, entry2, entry3, entry4), calendar.getEntriesByFilter(""));
    }

    @Test
    public void testGetEntriesBetween() {
        Calendar calendar = new CalendarImpl();

        //Try using many entries...
        Entry entry1 = new Entry("entry1", DATE.minusDays(1), START_TIME, END_TIME, EntryType.EVENT, "");
        Entry entry2 = new Entry("entry2", DATE, START_TIME, END_TIME, EntryType.EVENT, "");
        Entry entry3 = new Entry("entry3", DATE.plusDays(1), START_TIME, END_TIME, EntryType.LAB, "");
        Entry entry4 = new Entry("entry4", DATE.plusDays(2), START_TIME, END_TIME, EntryType.DEADLINE, "");
        Entry entry5 = new Entry("entry5", DATE.plusDays(3), START_TIME, END_TIME, EntryType.PERSONAL, "");

        calendar.add(entry1);
        calendar.add(entry2);
        calendar.add(entry3);
        calendar.add(entry4);
        calendar.add(entry5);

        //check endpoints
        assertEquals(Set.of(entry2, entry3, entry4), calendar.getEntriesBetween(DATE, DATE.plusDays(2)));
        //Same dates
        assertEquals(Set.of(entry2), calendar.getEntriesBetween(DATE, DATE));
        //Check no entries in the range
        assertEquals(Set.of(), calendar.getEntriesBetween(DATE.plusDays(4), DATE.plusDays(5)));
        //Check every entry is in range
        assertEquals(Set.of(entry1, entry2, entry3, entry4, entry5), calendar.getEntriesBetween(DATE.minusDays(1), DATE.plusDays(3)));
    }

    @Test
    public void testChangeInReferenceVariables() {
        Calendar calendar = new CalendarImpl();

        Entry entry1 = new Entry("entry1", DATE, START_TIME, END_TIME, EntryType.EVENT, "");
        Entry entry2 = new Entry("entry2", DATE, START_TIME, END_TIME, EntryType.EVENT, "");
        calendar.add(entry1);

        Set<Entry> entriesByType = calendar.getEntriesByType(EntryType.EVENT);
        Set<Entry> entriesByFilter = calendar.getEntriesByFilter("");
        Set<Entry> entriesBetween = calendar.getEntriesBetween(DATE, DATE);

        //Returned sets are mutable copies?
        entriesByType.clear();
        entriesByType.add(entry2);

        assertEquals(Set.of(entry2), entriesByType);
        assertEquals(Set.of(entry1), entriesByFilter);
        assertEquals(Set.of(entry1), entriesBetween);
        assertEquals(Set.of(entry1), calendar.getEntriesByFilter(""));

        //changing either leaves calendar unchanged
        entriesByFilter.clear();
        entriesBetween.clear();

        assertEquals(Set.of(entry1), calendar.getEntriesByType(EntryType.EVENT));
        assertEquals(Set.of(entry1), calendar.getEntriesByFilter(""));
        assertEquals(Set.of(entry1), calendar.getEntriesBetween(DATE, DATE));

        //Get new copies before changing the calendar
        entriesByType = calendar.getEntriesByType(EntryType.EVENT);
        entriesByFilter = calendar.getEntriesByFilter("");
        entriesBetween = calendar.getEntriesBetween(DATE, DATE);
        
        Entry entry3 = new Entry("entry3", DATE.plusDays(1), START_TIME, END_TIME, EntryType.PERSONAL, "");

        //adding entry does not change anything to previously returned sets
        calendar.add(entry3);

        assertEquals(Set.of(entry1), entriesByType);
        assertEquals(Set.of(entry1), entriesByFilter);
        assertEquals(Set.of(entry1), entriesBetween);

        //editing, too
        calendar.edit(entry1, entry2);

        assertEquals(Set.of(entry1), entriesByType);
        assertEquals(Set.of(entry1), entriesByFilter);
        assertEquals(Set.of(entry1), entriesBetween);

        //removing, too
        calendar.remove(entry2);

        assertEquals(Set.of(entry1), entriesByType);
        assertEquals(Set.of(entry1), entriesByFilter);
        assertEquals(Set.of(entry1), entriesBetween);

        //The calendar reflects the changes
        assertEquals(Set.of(entry3), calendar.getEntriesByFilter(""));
    }
}