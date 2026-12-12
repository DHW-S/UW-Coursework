package calendar;

import java.time.LocalDate;
import java.util.*;

/**
 * A *mutable* calendar with multiple functions, with abstract state being a set of 
 * non-null Entry values with initially being empty.
 *
 * Duplicate entries are not allowed (using Entry.equals())
 * Entries may overlap in time.
 * Each set returned is a mutable copy of the set in Calendar
 * Ordering is not specified
 *
 * Unless otherwise specified, an operation that throws a documented
 * exception leaves the calendar unchanged.
 */
public interface Calendar {
  /**
   * Adds an entry to the calendar
   *
   * @param entry the entry to add, must be non-null
   * @modifies this
   * @effects adds entry to the calendar (this)
   * @throws IllegalArgumentException if an equal entry already exists
   */
  public void add(Entry entry);

  /**
   * Edits (replaces) an existing entry.
   *
   * @param oldEntry the entry to be replaced, must be non-null
   * @param newEntry the entry to be replacing oldEntry, must be non-null
   * @modifies this
   * @effects removes oldEntry and adds newEntry
   * @throws IllegalArgumentException if oldEntry does not exist in calendar or 
   *       newEntry already exists, including when newEntry equals oldEntry
   */
  public void edit(Entry oldEntry, Entry newEntry);

  /**
   * Removes an existing entry.
   *
   * @param entry the entry to remove, must be non-null
   * @modifies this
   * @effects removes entry from this calendar
   * @throws IllegalArgumentException if entry does not exist in caldenar
   */
  public void remove(Entry entry);

  /**
   * Finds all entries that are of a certain category
   *
   * @param type the category to find, must be non-null
   * @return a non-null set that contains exactly the entries of type
   */
  public Set<Entry> getEntriesByType(EntryType type);

  /**
   * Finds all entries whose title or notes contain a substring
   * Case-insensitive, empty substring means it finds all entries
   * 
   * @param filter the substring to find, must be non-null
   * @return a non-null set that contains exactly the matching entries
   */
  public Set<Entry> getEntriesByFilter(String filter);

  /**
   * Finds entries that are in the interval of two dates, inclusive
   *
   * @param startDate the starting date, must be non-null
   * @param endDate the ending date, must be non-null
   * @return a non-null set that contains exactly the entries whose date
   *        come between startDate and endDate.
   * @throws IllegalArgumentException if startDate is after endDate
   */
  public Set<Entry> getEntriesBetween(LocalDate startDate, LocalDate endDate);
}
