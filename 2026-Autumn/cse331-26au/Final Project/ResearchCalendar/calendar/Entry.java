package calendar;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

/**
 * An immutable calendar entry.
 *
 * Abstract State: title, date, start time, end time, category (entry type), notes
 * The title is not blank/empty, start time is not after end time.
 * All fields in the abstract state are non-null.
 *
 * Two entries are equal exactly when all six fields are equal.
 * 
 * RI:
 *  - All fields are non-null
 *  - Title is not blank
 *  - startTime is strictly not after endTime
 * AF:
 *  AF(this) = (title = title, date = date, start time = startTime, end time = endTime, entry type = type, notes = notes)
 */
public final class Entry {
    //immutable private fields
    private final String title;
    private final LocalDate date;
    private final LocalTime startTime;
    private final LocalTime endTime;
    private final EntryType type;
    private final String notes;
    /**
     * Creates a calendar entry with the given fields.
     *
     * @param title the title; must be non-null
     * @param date the date; must be non-null
     * @param startTime the start time; must be non-null
     * @param endTime the end time; must be non-null
     * @param type the category; must be non-null
     * @param notes the notes; may be null, which means empty notes
     * @throws IllegalArgumentException if title is blank or startTime is after endTime
     */
    public Entry(String title, LocalDate date, LocalTime startTime, LocalTime endTime, EntryType type, String notes) {
        //Defensive Programming
        if (title == null) throw new NullPointerException("title must be non-null.");
        if (date == null) throw new NullPointerException("date must be non-null.");
        if (startTime == null) throw new NullPointerException("startTime must be non-null.");
        if (endTime == null) throw new NullPointerException("endTime must be non-null.");
        if (type == null) throw new NullPointerException("type must be non-null.");

        //for @throws clause
        //already checked for null
        if (title.isBlank()) throw new IllegalArgumentException("Title must not be blank.");
        if (startTime.isAfter(endTime)) throw new IllegalArgumentException("Start Time must come before End Time.");

        //for notes is null
        if (notes == null) notes = "";

        //assign values
        this.title = title;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.type = type;
        this.notes = notes;

        checkRep();
    }
    
    private void checkRep() {
        if (title == null || date == null || startTime == null || endTime == null || type == null || notes == null) {
            throw new IllegalStateException("RI Violated: All Entry fields must be non-null.");
        }
        if (title.isBlank()) throw new IllegalStateException("RI Violated: title must be not blank.");
        if (startTime.isAfter(endTime)) throw new IllegalStateException("RI Violated: startTime is after endTime.");
    }

    /**
     * @return this entry's title, never null or blank
     */
    public String getTitle() {
        checkRep();
        return title;
    }

    /**
     * @return this entry's date, never null
     */
    public LocalDate getDate() {
        checkRep();
        return date;
    }

    /**
     * @return this entry's start time, never null
     */
    public LocalTime getStartTime() {
        checkRep();
        return startTime;
    }

    /**
     * @return this entry's end time, never null
     */
    public LocalTime getEndTime() {
        checkRep();
        return endTime;
    }

    /**
     * @return this entry's category, never null
     */
    public EntryType getType() {
        checkRep();
        return type;
    }

    /**
     * @return this entry's notes, never null (can be blank)
     */
    public String getNotes() {
        checkRep();
        return notes;
    }

    /**
     * Compares this entry with another Entry of instance of Entry
     * 
     * @param obj the object to compare with
     * @return the only when obj is an Entry's instance with all six fields equal
     *         to this entry's fields
     */
    @Override
    public boolean equals(Object obj) {
        checkRep();

        if (!(obj instanceof Entry)) return false;

        Entry other = (Entry) obj;
        return (title.equals(other.title) && date.equals(other.date) && startTime.equals(other.startTime)
            && endTime.equals(other.endTime) && type == other.type && notes.equals(other.notes));
    }
    /**
     * @return a hash code consistent with equals
     */
    @Override
    public int hashCode() {
        checkRep();
        return Objects.hash(title, date, startTime, endTime, type, notes);
    }
}