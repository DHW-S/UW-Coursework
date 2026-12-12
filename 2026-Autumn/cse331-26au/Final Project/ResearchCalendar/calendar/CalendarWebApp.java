package calendar;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * A web app for viewing and changing calendar entries.
 *
 * GET /entry/type: gets entries of a type
 * GET /entry/filter: gets entries matching a keyword
 * GET /entry/between: gets entries between two dates
 * POST /entry/add: adds an entry
 * POST /entry/edit: replaces an entry
 * POST /entry/remove: removes an entry
 *
 * Entry fields: title, date, startTime, endTime, type, notes.
 * Notes are optional.
 * Edit uses old. and new. before each field name.
 *
 * Dates use YYYY-MM-DD and times use HH:MM.
 * Entries are lost when the server stops.
 */
public class CalendarWebApp {
    private final Calendar calendar;
    private final Map<String, ResearchOpportunities.Opportunity> opportunityPreview = new LinkedHashMap<>();

    /**
     * Creates a web app with an empty calendar.
     *
     * @effects initializes this app with no entries
     */
    public CalendarWebApp() {
        calendar = new CalendarImpl();
    }

    /**
     * Starts the app at http://localhost:7070/.
     *
     * @param args command-line arguments, unused and may be null
     * @effects starts the server and prints its address
     * @throws IOException if the server cannot be started
     */
    public static void main(String[] args) throws IOException {
        CalendarWebApp app = new CalendarWebApp();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 7070), 0);

        server.createContext("/", app::handle);
        server.start();

        System.out.println("CalendarWebApp running at http://localhost:7070/");
    }

    //Handle all the requests
    void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        //for the research preview and selected imports
        if (path.equals("/opportunities/preview")) {
            if (method.equals("GET")) {
                handleOpportunityPreview(exchange);
            } else {
                exchange.getResponseHeaders().set("Allow", "GET");
                sendJson(exchange, 405, errorJson("Method Is Not Allowed!"));
            }
            return;
        }
        if (path.equals("/opportunities/import")) {
            if (method.equals("POST")) {
                handleOpportunityImport(exchange);
            } else {
                exchange.getResponseHeaders().set("Allow", "POST");
                sendJson(exchange, 405, errorJson("Method Is Not Allowed!"));
            }
            return;
        }

        if (method.equals("GET") && (path.equals("/") || path.equals("/index.html"))) {
            send(exchange, 200, "text/html", Files.readAllBytes(Path.of("static/index.html")));
        } else if (method.equals("GET") && path.equals("/index.js")) {
            send(exchange, 200, "text/javascript", Files.readAllBytes(Path.of("static/index.js")));
        } else if (method.equals("GET") && path.equals("/style.css")) {
            send(exchange, 200, "text/css", Files.readAllBytes(Path.of("static/style.css")));
        } else if (path.equals("/entry/type") || path.equals("/entry/filter") || path.equals("/entry/between")) {
            if (method.equals("GET")) {
                handleView(exchange, path);
            } else {
                exchange.getResponseHeaders().set("Allow", "GET");
                sendJson(exchange, 405, errorJson("Method Is Not Allowed!"));
            }
        } else if (path.equals("/entry/add") || path.equals("/entry/edit") || path.equals("/entry/remove")) {
            if (method.equals("POST")) {
                handleUpdate(exchange, path);
            } else {
                exchange.getResponseHeaders().set("Allow", "POST");
                sendJson(exchange, 405, errorJson("Method Is Not Allowed!"));
            }
        } else if (path.equals("/") || path.equals("/index.html") || path.equals("/index.js") || path.equals("/style.css")) {
            exchange.getResponseHeaders().set("Allow", "GET");
            sendJson(exchange, 405, errorJson("Method Is Not Allowed!"));
        } else {
            sendJson(exchange, 404, errorJson("Not Found"));
        }
    }

    //for GET requests
    private void handleView(HttpExchange exchange, String path) throws IOException {
        try {
            Map<String, String> query = parseParams(exchange.getRequestURI().getRawQuery());
            Set<Entry> entries;

            if (path.equals("/entry/type")) {
                EntryType type = requireType(query, "type");
                entries = calendar.getEntriesByType(type);
            } else if (path.equals("/entry/filter")) {
                //filter can be empty
                if (!query.containsKey("filter")) {
                    throw new IllegalArgumentException("filter is required.");
                }

                entries = calendar.getEntriesByFilter(query.get("filter"));
            } else {
                LocalDate startDate = requireDate(query, "startDate");
                LocalDate endDate = requireDate(query, "endDate");

                entries = calendar.getEntriesBetween(startDate, endDate);
            }

            sendJson(exchange, 200, entriesJson(entries));
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        }
    }

    //for POST requests
    private void handleUpdate(HttpExchange exchange, String path) throws IOException {
        Entry entry;
        String message;

        try {
            Map<String, String> form = parseParams(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));

            if (path.equals("/entry/add")) {
                entry = readEntry(form, "");

                calendar.add(entry);
                message = "Entry added.";
            } else if (path.equals("/entry/edit")) {
                Entry oldEntry = readEntry(form, "old.");
                entry = readEntry(form, "new.");

                //Check if oldEntry exists
                if (!calendar.getEntriesByFilter("").contains(oldEntry)) {
                    sendJson(exchange, 404, errorJson("Original entry does not exist."));
                    return;
                }

                calendar.edit(oldEntry, entry);
                message = "Entry edited.";
            } else {
                entry = readEntry(form, "");

                //Check if entry exists
                if (!calendar.getEntriesByFilter("").contains(entry)) {
                    sendJson(exchange, 404, errorJson("Entry does not exist."));
                    return;
                }

                calendar.remove(entry);

                //remove returns an empty body
                send(exchange, 200, "text/plain", new byte[0]);
                return;
            }
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
            return;
        }

        String json = "{\"status\":\"SUCCESS\",\"message\":" + jsonString(message) + ",\"entry\":" + entryJson(entry) + "}";
        sendJson(exchange, 200, json);
    }

    //Get the entry fields
    //prefix is "", "old.", or "new."
    private static Entry readEntry(Map<String, String> form, String prefix) {
        String title = form.getOrDefault(prefix + "title", "");
        LocalDate date = requireDate(form, prefix + "date");
        LocalTime startTime = requireTime(form, prefix + "startTime");
        LocalTime endTime = requireTime(form, prefix + "endTime");
        EntryType type = requireType(form, prefix + "type");
        String notes = form.getOrDefault(prefix + "notes", "");

        return new Entry(title, date, startTime, endTime, type, notes);
    }

    //Make the parameters into a map
    private static Map<String, String> parseParams(String encoded) {
        Map<String, String> params = new HashMap<>();

        if (encoded == null) {
            return params;
        }

        for (String pair : encoded.split("&")) {
            int equals = pair.indexOf('=');

            if (equals >= 0) {
                String name = URLDecoder.decode(pair.substring(0, equals), StandardCharsets.UTF_8);
                String value = URLDecoder.decode(pair.substring(equals + 1), StandardCharsets.UTF_8);

                params.put(name, value);
            }
        }

        return params;
    }

    //Get and check the date
    private static LocalDate requireDate(Map<String, String> params, String name) {
        String value = params.getOrDefault(name, "");

        if (!value.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
            throw new IllegalArgumentException(name + " must use YYYY-MM-DD.");
        }

        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(name + " must be a valid date.");
        }
    }

    //Get and check the time
    private static LocalTime requireTime(Map<String, String> params, String name) {
        String value = params.getOrDefault(name, "");

        if (!value.matches("[0-9]{2}:[0-9]{2}")) {
            throw new IllegalArgumentException(name + " must use HH:MM.");
        }

        try {
            return LocalTime.parse(value);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(name + " must be a valid time.");
        }
    }

    //Get and check the type
    private static EntryType requireType(Map<String, String> params, String name) {
        String value = params.getOrDefault(name, "");

        try {
            return EntryType.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(name + " must be Event, Deadline, Lab, or Personal.");
        }
    }

    //Make an entry into JSON
    private static String entryJson(Entry entry) {
        String type = entry.getType().name();
        type = type.substring(0, 1) + type.substring(1).toLowerCase(Locale.ROOT);

        return "{\"title\":" + jsonString(entry.getTitle())
            + ",\"date\":" + jsonString(entry.getDate().toString())
            + ",\"startTime\":" + jsonString(entry.getStartTime().toString())
            + ",\"endTime\":" + jsonString(entry.getEndTime().toString())
            + ",\"type\":" + jsonString(type)
            + ",\"notes\":" + jsonString(entry.getNotes())
            + "}";
    }

    //Make the entries into JSON
    private static String entriesJson(Set<Entry> entries) {
        List<Entry> sortedEntries = new ArrayList<>(entries);

        //Sort by date, start time, then title
        sortedEntries.sort(Comparator.comparing(Entry::getDate).thenComparing(Entry::getStartTime).thenComparing(Entry::getTitle));

        List<String> result = new ArrayList<>();

        for (Entry entry : sortedEntries) {
            result.add(entryJson(entry));
        }

        return "{\"status\":\"SUCCESS\",\"message\":\"\",\"entries\":[" + String.join(",", result) + "]}";
    }


    //Get the public UW research preview
    private void handleOpportunityPreview(HttpExchange exchange) throws IOException {
        try {
            List<ResearchOpportunities.Opportunity> items = ResearchOpportunities.load();
            saveOpportunityPreview(items);
            sendJson(exchange, 200, opportunityPreviewJson(items));
        } catch (IOException e) {
            sendJson(exchange, 502, errorJson("Could not load UW research events. Please try again later."));
        }
    }

    //Keep the source entries on the server until the user chooses what to import
    void saveOpportunityPreview(List<ResearchOpportunities.Opportunity> items) {
        opportunityPreview.clear();
        for (ResearchOpportunities.Opportunity item : items) {
            opportunityPreview.put(item.id(), item);
        }
    }

    //Import one selected source item using the existing Calendar ADT
    private void handleOpportunityImport(HttpExchange exchange) throws IOException {
        try {
            Map<String, String> form = parseParams(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            ResearchOpportunities.Opportunity item = opportunityPreview.get(form.getOrDefault("id", ""));

            if (item == null) {
                sendJson(exchange, 400, errorJson("Load the preview and choose an item before importing."));
                return;
            }

            boolean added = !opportunityAlreadyAdded(item);
            if (added) {
                calendar.add(item.entry());
            }

            String message = added ? "Research event imported." : "This research event is already in your calendar.";
            String json = "{\"status\":\"SUCCESS\",\"message\":" + jsonString(message) + ",\"added\":" + added + ",\"entry\":" + entryJson(item.entry()) + "}";
            sendJson(exchange, 200, json);
        } catch (IllegalArgumentException e) {
            sendJson(exchange, 400, errorJson(e.getMessage()));
        }
    }

    //The source link still identifies an imported entry after its title or time is edited
    private boolean opportunityAlreadyAdded(ResearchOpportunities.Opportunity item) {
        String sourceLine = "\nSource: " + item.url() + "\n";
        for (Entry entry : calendar.getEntriesByFilter("")) {
            if (entry.equals(item.entry()) || ("\n" + entry.getNotes() + "\n").contains(sourceLine)) {
                return true;
            }
        }
        return false;
    }

    private String opportunityPreviewJson(List<ResearchOpportunities.Opportunity> items) {
        List<String> result = new ArrayList<>();
        for (ResearchOpportunities.Opportunity item : items) {
            result.add("{\"id\":" + jsonString(item.id()) + ",\"url\":" + jsonString(item.url()) + ",\"allDay\":" + item.allDay() + ",\"alreadyAdded\":" + opportunityAlreadyAdded(item) + ",\"entry\":" + entryJson(item.entry()) + "}");
        }
        return "{\"status\":\"SUCCESS\",\"message\":\"\",\"source\":" + jsonString(ResearchOpportunities.SOURCE) + ",\"items\":[" + String.join(",", result) + "]}";
    }

    private static String errorJson(String message) {
        return "{\"status\":\"ERROR\",\"message\":" + jsonString(message) + "}";
    }

    //Escape characters for JSON
    private static String jsonString(String value) {
        String str = "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");

        //Escape the other control characters
        for (int i = 0; i < 32; i++) {
            str = str.replace(String.valueOf((char) i), String.format(Locale.ROOT, "\\u%04x", i));
        }

        return str + "\"";
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        sendText(exchange, status, "application/json", json);
    }

    private static void sendText(HttpExchange exchange, int status, String contentType, String text) throws IOException {
        send(exchange, status, contentType, text.getBytes(StandardCharsets.UTF_8));
    }

    //Send the response
    private static void send(HttpExchange exchange, int status, String contentType, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");

        try {
            if (body.length == 0) {
                exchange.sendResponseHeaders(status, -1);
            } else {
                exchange.sendResponseHeaders(status, body.length);
                exchange.getResponseBody().write(body);
            }
        } finally {
            exchange.close();
        }
    }
}