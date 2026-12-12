package calendar;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.*;
import java.time.*;

// Tests for Entry.java
public class EntryTest {
    //To be used in the tests (convenient)
    private static final LocalDate DATE = LocalDate.of(2026, 12, 9);
    private static final LocalTime START_TIME = LocalTime.of(5, 0);
    private static final LocalTime END_TIME = LocalTime.of(12, 0);

    @Test
    public void testIllegalArgumentExceptions() {
        //Constructor
        //title is blank
        assertThrows(IllegalArgumentException.class, () -> new Entry("", DATE, START_TIME, END_TIME, EntryType.EVENT, "something"));
        //title has only whitespace
        assertThrows(IllegalArgumentException.class, () -> new Entry(" \t\n", DATE, START_TIME, END_TIME, EntryType.EVENT, "something"));
        //startTime after endTime
        assertThrows(IllegalArgumentException.class, () -> new Entry("something", DATE, END_TIME, START_TIME, EntryType.EVENT, "something"));
    }

    @Test
    public void testConstructor() {
        //Initializes all fields
        Entry entry = new Entry("something", DATE, START_TIME, END_TIME, EntryType.EVENT, "something2");
        assertEquals("something", entry.getTitle());
        assertEquals(DATE, entry.getDate());
        assertEquals(START_TIME, entry.getStartTime());
        assertEquals(END_TIME, entry.getEndTime());
        assertEquals(EntryType.EVENT, entry.getType());
        assertEquals("something2", entry.getNotes());

        //takes in notes as null
        entry = new Entry("something", DATE, START_TIME, END_TIME, EntryType.EVENT, null);
        assertEquals("", entry.getNotes());

        //startTime equal to endTime
        LocalDate d2 = LocalDate.of(2028, 1, 1);
        LocalTime time = LocalTime.of(0,0);

        entry = new Entry("somethingElse", d2, time, time, EntryType.DEADLINE, "something2Else");
        assertEquals("somethingElse", entry.getTitle());
        assertEquals(d2, entry.getDate());
        assertEquals(time, entry.getStartTime());
        assertEquals(time, entry.getEndTime());
        assertEquals(EntryType.DEADLINE, entry.getType());
        assertEquals("something2Else", entry.getNotes());
    }

    @Test
    public void testEquals() {
        Entry entry = new Entry("something", DATE, START_TIME, END_TIME, EntryType.LAB, "notes");

        //same object?
        assertTrue(entry.equals(entry));

        //Different objects with equal values
        Entry other = new Entry(new String("something"), DATE, START_TIME, END_TIME, EntryType.LAB, new String("notes"));
        assertNotSame(entry, other);
        assertTrue(entry.equals(other));
        assertTrue(other.equals(entry));

        //Check for one of the parameter?
        assertFalse(entry.equals("something"));
        //null is not equal to an Entry
        assertFalse(entry.equals(null));

        //Different objects with different values
        //title
        Entry other2 = new Entry("somethingElse", DATE, START_TIME, END_TIME, EntryType.LAB, new String("notes"));
        assertNotSame(entry, other2);
        assertFalse(entry.equals(other2));
        assertFalse(other2.equals(entry));
        //date
        LocalDate date = LocalDate.of(2030, 12, 31);
        other2 = new Entry("something", date, START_TIME, END_TIME, EntryType.LAB, new String("notes"));
        assertNotSame(entry, other2);
        assertFalse(entry.equals(other2));
        assertFalse(other2.equals(entry));
        //startTime
        other2 = new Entry("something", DATE, END_TIME, END_TIME, EntryType.LAB, new String("notes"));
        assertNotSame(entry, other2);
        assertFalse(entry.equals(other2));
        assertFalse(other2.equals(entry));
        //endTime
        other2 = new Entry("something", DATE, START_TIME, START_TIME, EntryType.LAB, new String("notes"));
        assertNotSame(entry, other2);
        assertFalse(entry.equals(other2));
        assertFalse(other2.equals(entry));
        //type
        other2 = new Entry("something", DATE, START_TIME, END_TIME, EntryType.PERSONAL, new String("notes"));
        assertNotSame(entry, other2);
        assertFalse(entry.equals(other2));
        assertFalse(other2.equals(entry));
        //Notes
        other2 = new Entry("something", DATE, START_TIME, END_TIME, EntryType.LAB, "notesElse");
        assertNotSame(entry, other2);
        assertFalse(entry.equals(other2));
        assertFalse(other2.equals(entry));

        //Test null for notes - if same as ""
        entry = new Entry("something", DATE, START_TIME, END_TIME, EntryType.LAB, "");
        other = new Entry("something", DATE, START_TIME, END_TIME, EntryType.LAB, null);
        assertNotSame(entry, other);
        assertTrue(entry.equals(other));
        assertTrue(other.equals(entry));
    }

    @Test
    public void testHashCode() {
        Entry entry1 = new Entry("something", DATE, START_TIME, END_TIME, EntryType.EVENT, "notes");
        Entry entry2 = new Entry("something", DATE, START_TIME, END_TIME, EntryType.EVENT, "notes");
        //equal entries = equal hash codes
        assertEquals(entry1.hashCode(), entry2.hashCode());

        //same hashcode for same object / multiple calls
        int original = entry1.hashCode();
        assertEquals(original, entry1.hashCode());
        //different?
        assertEquals(original, entry2.hashCode());

        //equal entries = same element in hashSet
        Set<Entry> entries = new HashSet<>();
        assertTrue(entries.add(entry1));
        assertFalse(entries.add(entry2));
        assertEquals(1, entries.size());
        assertTrue(entries.contains(entry1));
        assertTrue(entries.contains(entry2));
    }
}
