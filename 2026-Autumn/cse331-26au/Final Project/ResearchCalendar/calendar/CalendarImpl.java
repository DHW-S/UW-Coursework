package calendar;

import java.time.LocalDate;
import java.util.*;
// RI:
//  - entries is non-null
//  - entries don't have null elements
// AF: 
//  AF(this) = the calendar, where its entries have the exact same Entry values as entries
public class CalendarImpl implements Calendar {

  //items are compared using equals()
  private Set<Entry> entries;

  private static final boolean SLOW_CHECKREP = false;

  /**
   * Creates an empty calendar
   * 
   * @effects initilize this calendar, containing no entries.
   */
  public CalendarImpl() {
    // Initialize entries
    entries = new HashSet<>();
    checkRep();
  }

  public void add(Entry entry) {
    checkRep();
    //Defensive Programming
    if (entry == null) throw new NullPointerException("Entry must be non-null.");

    if (entries.contains(entry)) throw new IllegalArgumentException("Entry already exists!");

    entries.add(entry);
    checkRep();
  }

  //Use add and remove for edit
  public void edit(Entry oldEntry, Entry newEntry) {
    checkRep();
    //Defensive Programming
    if (oldEntry == null) throw new NullPointerException("oldEntry must be non-null.");
    if (newEntry == null) throw new NullPointerException("newEntry must be non-null.");

    if (!entries.contains(oldEntry)) throw new IllegalArgumentException("Original Entry does not exist!");
    if (entries.contains(newEntry)) throw new IllegalArgumentException("New Entry already exists!");
    
    entries.remove(oldEntry);
    entries.add(newEntry);
    checkRep();
  }

  public void remove(Entry entry) {
    checkRep();
    //Defensive Programming
    if (entry == null) throw new NullPointerException("Entry must be non-null.");

    if (!entries.contains(entry)) throw new IllegalArgumentException("Entry does not exist!");

    entries.remove(entry);
    checkRep();
  }

  public Set<Entry> getEntriesByType(EntryType type) {
    checkRep();
    //Defensive Programming
    if (type == null) throw new NullPointerException("type must be non-null.");

    Set<Entry> entriesByType = new HashSet<>();

    for (Entry entry : entries) {
      if (entry.getType().equals(type)) {
        entriesByType.add(entry);
      }
    }

    return entriesByType;
  }

  public Set<Entry> getEntriesByFilter(String filter) {
    checkRep();
    //Defensive Programming
    if (filter == null) throw new NullPointerException("filter must be non-null.");

    filter = filter.toLowerCase(Locale.ROOT);

    Set<Entry> entriesByFilter = new HashSet<>();

    for (Entry entry : entries) {
      if (entry.getTitle().toLowerCase(Locale.ROOT).contains(filter) || entry.getNotes().toLowerCase(Locale.ROOT).contains(filter)) {
        entriesByFilter.add(entry);
      }
    }

    return entriesByFilter;
  }

  public Set<Entry> getEntriesBetween(LocalDate startDate, LocalDate endDate) {
    checkRep();
    //Defensive Programming
    if (startDate == null) throw new NullPointerException("startDate must be non-null.");
    if (endDate == null) throw new NullPointerException("endDate must be non-null.");

    if (startDate.isAfter(endDate)) throw new IllegalArgumentException("Start Date cannot be after End Date!");

    Set<Entry> entriesBetween = new HashSet<>();

    for (Entry entry : entries) {
      LocalDate date = entry.getDate();
      //isBefore and isAfter are exclusive
      if (!date.isBefore(startDate) && !date.isAfter(endDate)) {
        entriesBetween.add(entry);
      }
    }

    return entriesBetween;
  }

  //Check RI!!
  private void checkRep() {
    if (entries == null) throw new IllegalStateException("RI Violated: entries is null.");
    if (entries.contains(null)) throw new IllegalStateException("RI Violated: entries contains null elements.");
  }
}
