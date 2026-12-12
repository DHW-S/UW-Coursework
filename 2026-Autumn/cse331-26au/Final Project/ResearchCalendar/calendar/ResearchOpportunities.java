package calendar;

import java.io.*;
import java.net.*;
import java.net.http.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.*;
import javax.swing.text.MutableAttributeSet;
import javax.swing.text.html.*;
import javax.swing.text.html.parser.ParserDelegator;

/**
 * Reads the public calendar published by UW's Office of Undergraduate Research.
 * Only individual, single-day events with explicit dates are supported.
 * Dates and times are converted to Pacific Time.
 */
final class ResearchOpportunities {
    static final String SOURCE = "https://www.washington.edu/undergradresearch/events/";
    static final String FEED = "https://www.trumba.com/calendars/sea_uaa-our.ics";
    private static final ZoneId PACIFIC = ZoneId.of("America/Los_Angeles");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("uuuuMMdd").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("uuuuMMdd'T'HHmmss").withResolverStyle(ResolverStyle.STRICT);
    private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    //Entry contains the calendar fields; id and url identify the source item
    record Opportunity(String id, Entry entry, String url, boolean allDay) {}

    /**
     * @return the dated items in the public UW feed, never null
     * @throws IOException if the feed cannot be downloaded or read
     */
    static List<Opportunity> load() throws IOException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(FEED)).timeout(Duration.ofSeconds(12)).header("User-Agent", "UW-ResearchCalendar/1.0").GET().build();

        try {
            HttpResponse<String> response = CLIENT.send(request, HttpResponse.BodyHandlers.ofString(java.nio.charset.StandardCharsets.UTF_8));
            if (response.statusCode() != 200) {
                throw new IOException("UW's research calendar is unavailable. Please try again later.");
            }
            return parse(response.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("The research preview was interrupted.", e);
        }
    }

    /**
     * @param feed the iCalendar text, must be non-null
     * @return non-null items ordered by date, start time, then title; cancelled,
     *     recurring templates, multi-day, and incomplete items are omitted
     * @throws IOException if feed is not a complete iCalendar document
     */
    static List<Opportunity> parse(String feed) throws IOException {
        if (!feed.stripLeading().startsWith("BEGIN:VCALENDAR") || !feed.stripTrailing().endsWith("END:VCALENDAR")) {
            throw new IOException("The research feed could not be read.");
        }

        //Join folded iCalendar lines
        String unfolded = feed.replace("\r\n", "\n").replace('\r', '\n').replaceAll("\n[ \t]", "");
        Map<String, Opportunity> items = new LinkedHashMap<>();
        Map<String, String> fields = null;

        for (String line : unfolded.split("\n")) {
            if (line.equals("BEGIN:VEVENT")) {
                fields = new HashMap<>();
            } else if (line.equals("END:VEVENT") && fields != null) {
                Opportunity item = readItem(fields);
                if (item != null) {
                    items.putIfAbsent(item.id(), item);
                }
                fields = null;
            } else if (fields != null && line.contains(":")) {
                int colon = line.indexOf(':');
                String name = line.substring(0, colon);
                String key = name.split(";", 2)[0];
                fields.put(key, line.substring(colon + 1));
                if (key.equals("DTSTART") || key.equals("DTEND")) {
                    fields.put(key + "-FORMAT", name);
                }
            }
        }

        List<Opportunity> result = new ArrayList<>(items.values());
        result.sort(Comparator.comparing((Opportunity item) -> item.entry().getDate()).thenComparing(item -> item.entry().getStartTime()).thenComparing(item -> item.entry().getTitle()));
        return result;
    }

    //Read the fields supported by our single-day Entry ADT
    private static Opportunity readItem(Map<String, String> fields) throws IOException {
        if (fields.getOrDefault("STATUS", "").equals("CANCELLED") || fields.containsKey("RRULE") || fields.containsKey("RECURRENCE-ID")) {
            return null;
        }
        if (!fields.keySet().containsAll(Set.of("UID", "SUMMARY", "DTSTART", "DTEND", "X-TRUMBA-LINK"))) {
            return null;
        }

        try {
            String id = fields.get("UID");
            String url = text(fields.get("X-TRUMBA-LINK"));
            URI link = URI.create(url);
            if (id.isBlank() || !"https".equals(link.getScheme()) || !"www.washington.edu".equals(link.getHost())) {
                return null;
            }

            boolean allDay = fields.get("DTSTART-FORMAT").contains("VALUE=DATE;") || fields.get("DTSTART-FORMAT").endsWith("VALUE=DATE");
            LocalDate date;
            LocalTime startTime;
            LocalTime endTime;

            if (allDay) {
                date = LocalDate.parse(fields.get("DTSTART"), DATE);
                if (!LocalDate.parse(fields.get("DTEND"), DATE).equals(date.plusDays(1))) {
                    return null;
                }
                startTime = LocalTime.MIDNIGHT;
                endTime = LocalTime.of(23, 59);
            } else {
                LocalDateTime start = dateTime(fields.get("DTSTART"), fields.get("DTSTART-FORMAT"));
                LocalDateTime end = dateTime(fields.get("DTEND"), fields.get("DTEND-FORMAT"));
                if (!start.toLocalDate().equals(end.toLocalDate()) || end.isBefore(start) || start.getSecond() != 0 || end.getSecond() != 0) {
                    return null;
                }
                date = start.toLocalDate();
                startTime = start.toLocalTime().withSecond(0);
                endTime = end.toLocalTime().withSecond(0);
            }

            String title = plainText(text(fields.get("SUMMARY")));
            String description = plainText(text(fields.getOrDefault("DESCRIPTION", "")));
            String notes = "Imported from UW Office of Undergraduate Research. Times use Pacific Time.";
            if (allDay) {
                notes += "\nAll-day event; displayed as 00:00-23:59.";
            }
            if (!description.isBlank()) {
                notes += "\n\n" + description;
            }
            notes += "\n\nSource: " + url;

            EntryType type = title.toLowerCase(Locale.ROOT).contains("deadline") ? EntryType.DEADLINE : EntryType.EVENT;
            Entry entry = new Entry(title, date, startTime, endTime, type, notes);
            return new Opportunity(id, entry, url, allDay);
        } catch (DateTimeException | IllegalArgumentException e) {
            return null;
        }
    }

    private static LocalDateTime dateTime(String value, String format) {
        ZoneId zone = PACIFIC;
        if (value.endsWith("Z")) {
            return LocalDateTime.parse(value.substring(0, value.length() - 1), TIME).atZone(ZoneOffset.UTC).withZoneSameInstant(PACIFIC).toLocalDateTime();
        }
        for (String part : format.split(";")) {
            if (part.startsWith("TZID=")) {
                zone = ZoneId.of(part.substring(5).replace("\"", ""));
            }
        }
        return LocalDateTime.parse(value, TIME).atZone(zone).withZoneSameInstant(PACIFIC).toLocalDateTime();
    }

    //Decode iCalendar text escapes
    private static String text(String value) {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' && i + 1 < value.length()) {
                c = value.charAt(++i);
                result.append(c == 'n' || c == 'N' ? '\n' : c);
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    //Keep source descriptions as text, not HTML
    private static String plainText(String value) throws IOException {
        StringBuilder result = new StringBuilder();
        new ParserDelegator().parse(new StringReader(value), new HTMLEditorKit.ParserCallback() {
            @Override
            public void handleText(char[] data, int position) {
                result.append(data).append(' ');
            }

            @Override
            public void handleSimpleTag(HTML.Tag tag, MutableAttributeSet attributes, int position) {
                if (tag == HTML.Tag.BR) {
                    result.append('\n');
                }
            }
        }, true);
        return result.toString().replace('\u00a0', ' ').replaceAll("[ \t]+", " ").replaceAll(" *\n *", "\n").strip();
    }
}
