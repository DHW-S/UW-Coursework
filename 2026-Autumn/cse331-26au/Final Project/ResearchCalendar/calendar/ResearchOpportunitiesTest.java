package calendar;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.time.*;
import java.util.*;

//Tests for the public UW feed reader
public class ResearchOpportunitiesTest {
    private static final String LINK = "https://www.washington.edu/undergradresearch/events/?eventid=1";

    private String event(String id, String title, String start, String end) {
        return "BEGIN:VEVENT\r\nUID:" + id + "\r\nSUMMARY:" + title + "\r\nDTSTART;TZID=America/Los_Angeles:" + start + "\r\nDTEND;TZID=America/Los_Angeles:" + end + "\r\nX-TRUMBA-LINK:" + LINK + "\r\nDESCRIPTION:Research <b>session</b><br>Room 171\r\nEND:VEVENT\r\n";
    }

    private String feed(String events) {
        return "BEGIN:VCALENDAR\r\nVERSION:2.0\r\n" + events + "END:VCALENDAR\r\n";
    }

    @Test
    public void testEmptyAndTimedEvent() throws Exception {
        assertEquals(List.of(), ResearchOpportunities.parse(feed("")));

        List<ResearchOpportunities.Opportunity> items = ResearchOpportunities.parse(feed(event("id1", "Research session", "20270107T153000", "20270107T163000")));
        assertEquals(1, items.size());
        ResearchOpportunities.Opportunity item = items.get(0);

        assertEquals("id1", item.id());
        assertEquals(LINK, item.url());
        assertFalse(item.allDay());
        assertEquals("Research session", item.entry().getTitle());
        assertEquals(LocalDate.of(2027, 1, 7), item.entry().getDate());
        assertEquals(LocalTime.of(15, 30), item.entry().getStartTime());
        assertEquals(LocalTime.of(16, 30), item.entry().getEndTime());
        assertEquals(EntryType.EVENT, item.entry().getType());
        assertTrue(item.entry().getNotes().contains("Research session\nRoom 171"));
        assertTrue(item.entry().getNotes().endsWith("Source: " + LINK));
        assertFalse(item.entry().getNotes().contains("<b>"));
    }

    @Test
    public void testFoldedTextAndAllDayDeadline() throws Exception {
        String item = event("id1", "Research Caf&#233\\; and a folded\r\n  title", "20270107T153000", "20270107T163000");
        Entry entry = ResearchOpportunities.parse(feed(item)).get(0).entry();
        assertEquals("Research Café and a folded title", entry.getTitle());

        item = event("id2", "Application deadline", "20270108", "20270109");
        item = item.replace("DTSTART;TZID=America/Los_Angeles:", "DTSTART;VALUE=DATE:").replace("DTEND;TZID=America/Los_Angeles:", "DTEND;VALUE=DATE:");
        ResearchOpportunities.Opportunity opportunity = ResearchOpportunities.parse(feed(item)).get(0);

        assertTrue(opportunity.allDay());
        assertEquals(EntryType.DEADLINE, opportunity.entry().getType());
        assertEquals(LocalTime.MIDNIGHT, opportunity.entry().getStartTime());
        assertEquals(LocalTime.of(23, 59), opportunity.entry().getEndTime());
        assertTrue(opportunity.entry().getNotes().contains("All-day event"));
    }

    @Test
    public void testUtcAndAnotherTimeZone() throws Exception {
        String item = event("id1", "UTC event", "20270108T013000Z", "20270108T023000Z");
        Entry entry = ResearchOpportunities.parse(feed(item)).get(0).entry();

        assertEquals(LocalDate.of(2027, 1, 7), entry.getDate());
        assertEquals(LocalTime.of(17, 30), entry.getStartTime());
        assertEquals(LocalTime.of(18, 30), entry.getEndTime());

        item = event("id2", "Eastern event", "20270108T120000", "20270108T130000").replace("America/Los_Angeles", "America/New_York");
        entry = ResearchOpportunities.parse(feed(item)).get(0).entry();
        assertEquals(LocalTime.of(9, 0), entry.getStartTime());
        assertEquals(LocalTime.of(10, 0), entry.getEndTime());
    }

    @Test
    public void testMultipleItemsAndDuplicateIds() throws Exception {
        String item1 = event("id1", "Later event", "20270109T153000", "20270109T163000");
        String item2 = event("id2", "Earlier event", "20270107T153000", "20270107T163000");

        List<ResearchOpportunities.Opportunity> items = ResearchOpportunities.parse(feed(item1 + item2 + item1));
        assertEquals(2, items.size());
        assertEquals("id2", items.get(0).id());
        assertEquals("id1", items.get(1).id());
    }

    @Test
    public void testUnsupportedItemsAreNotInvented() throws Exception {
        String item = event("id1", "Event", "20270107T153000", "20270107T163000");

        //Cancelled or recurring items are not imported
        assertEquals(List.of(), ResearchOpportunities.parse(feed(item.replace("END:VEVENT", "STATUS:CANCELLED\r\nEND:VEVENT"))));
        assertEquals(List.of(), ResearchOpportunities.parse(feed(item.replace("END:VEVENT", "RRULE:FREQ=WEEKLY\r\nEND:VEVENT"))));
        assertEquals(List.of(), ResearchOpportunities.parse(feed(item.replace("END:VEVENT", "RECURRENCE-ID:20270107T153000\r\nEND:VEVENT"))));

        //Missing times, invalid dates, and multi-day items are omitted
        assertEquals(List.of(), ResearchOpportunities.parse(feed(item.replace("DTEND;TZID=America/Los_Angeles:20270107T163000\r\n", ""))));
        assertEquals(List.of(), ResearchOpportunities.parse(feed(item.replace("20270107T153000", "20270230T153000"))));
        assertEquals(List.of(), ResearchOpportunities.parse(feed(item.replace("20270107T163000", "20270108T163000"))));
        assertEquals(List.of(), ResearchOpportunities.parse(feed(item.replace("20270107T163000", "20270107T143000"))));
        assertEquals(List.of(), ResearchOpportunities.parse(feed(item.replace("20270107T153000", "20270107T153015"))));

        //Source links must point to the public UW site
        assertEquals(List.of(), ResearchOpportunities.parse(feed(item.replace(LINK, "javascript:alert(1)"))));
        assertThrows(IOException.class, () -> ResearchOpportunities.parse("<html>Service unavailable</html>"));
    }
}
