package calendar;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;

import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

//Tests for CalendarWebApp
public class CalendarWebAppTest {
    private HttpServer server;
    private String address;

    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    private static final String EMPTY_RESPONSE = "{\"status\":\"SUCCESS\",\"message\":\"\",\"entries\":[]}";

    private static final String ENTRY1_JSON = "{\"title\":\"entry1\",\"date\":\"2026-12-09\",\"startTime\":\"05:00\",\"endTime\":\"12:00\",\"type\":\"Event\",\"notes\":\"notes\"}";

    private static final String ENTRY2_JSON = "{\"title\":\"entry2\",\"date\":\"2026-12-10\",\"startTime\":\"05:00\",\"endTime\":\"12:00\",\"type\":\"Lab\",\"notes\":\"\"}";

    @BeforeEach
    public void setUp() throws Exception {
        CalendarWebApp app = new CalendarWebApp();

        //0 means use an available port
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", app::handle);
        server.start();

        address = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    @AfterEach
    public void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    //Fields to use in the tests
    private Map<String, String> entry1Fields() {
        Map<String, String> fields = new HashMap<>();

        fields.put("title", "entry1");
        fields.put("date", "2026-12-09");
        fields.put("startTime", "05:00");
        fields.put("endTime", "12:00");
        fields.put("type", "Event");
        fields.put("notes", "notes");

        return fields;
    }

    private Map<String, String> entry2Fields() {
        Map<String, String> fields = entry1Fields();

        fields.put("title", "entry2");
        fields.put("date", "2026-12-10");
        fields.put("type", "Lab");
        fields.put("notes", "");

        return fields;
    }

    //Send a GET request
    private HttpResponse<String> get(String path) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(address + path)).GET().build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    //Send a POST request
    private HttpResponse<String> post(String path, Map<String, String> fields) throws Exception {
        List<String> encodedFields = new ArrayList<>();

        for (Map.Entry<String, String> field : fields.entrySet()) {
            String name = URLEncoder.encode(field.getKey(), StandardCharsets.UTF_8);
            String value = URLEncoder.encode(field.getValue(), StandardCharsets.UTF_8);

            encodedFields.add(name + "=" + value);
        }

        HttpRequest request = HttpRequest.newBuilder(URI.create(address + path))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(String.join("&", encodedFields)))
            .build();

        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    public void testEmptyCalendar() throws Exception {
        HttpResponse<String> response = get("/entry/filter?filter=");

        assertEquals(200, response.statusCode());
        assertEquals(EMPTY_RESPONSE, response.body());

        response = get("/entry/type?type=Event");

        assertEquals(200, response.statusCode());
        assertEquals(EMPTY_RESPONSE, response.body());

        response = get("/entry/between?startDate=2026-12-09&endDate=2026-12-09");

        assertEquals(200, response.statusCode());
        assertEquals(EMPTY_RESPONSE, response.body());
    }

    @Test
    public void testAddAndDuplicate() throws Exception {
        HttpResponse<String> response = post("/entry/add", entry1Fields());

        assertEquals(200, response.statusCode());

        String expected = "{\"status\":\"SUCCESS\",\"message\":\"Entry added.\",\"entry\":" + ENTRY1_JSON + "}";
        assertEquals(expected, response.body());

        //Duplicate entry
        response = post("/entry/add", entry1Fields());
        assertEquals(400, response.statusCode());

        //Still contains only entry1
        response = get("/entry/filter?filter=");

        expected = "{\"status\":\"SUCCESS\",\"message\":\"\",\"entries\":[" + ENTRY1_JSON + "]}";
        assertEquals(200, response.statusCode());
        assertEquals(expected, response.body());
    }

    @Test
    public void testGetEntriesByTypeAndFilter() throws Exception {
        assertEquals(200, post("/entry/add", entry1Fields()).statusCode());
        assertEquals(200, post("/entry/add", entry2Fields()).statusCode());

        //Get entries by type
        HttpResponse<String> response = get("/entry/type?type=Lab");

        String expected = "{\"status\":\"SUCCESS\",\"message\":\"\",\"entries\":[" + ENTRY2_JSON + "]}";
        assertEquals(200, response.statusCode());
        assertEquals(expected, response.body());

        //Filter by title, ignoring case
        response = get("/entry/filter?filter=ENTRY1");

        expected = "{\"status\":\"SUCCESS\",\"message\":\"\",\"entries\":[" + ENTRY1_JSON + "]}";
        assertEquals(200, response.statusCode());
        assertEquals(expected, response.body());

        //Filter by notes, ignoring case
        response = get("/entry/filter?filter=NOTES");

        assertEquals(200, response.statusCode());
        assertEquals(expected, response.body());

        //No matches
        response = get("/entry/filter?filter=missing");

        assertEquals(200, response.statusCode());
        assertEquals(EMPTY_RESPONSE, response.body());
    }

    @Test
    public void testGetEntriesBetween() throws Exception {
        assertEquals(200, post("/entry/add", entry1Fields()).statusCode());
        assertEquals(200, post("/entry/add", entry2Fields()).statusCode());

        //Both endpoints are included
        HttpResponse<String> response = get("/entry/between?startDate=2026-12-09&endDate=2026-12-10");

        String expected = "{\"status\":\"SUCCESS\",\"message\":\"\",\"entries\":[" + ENTRY1_JSON + "," + ENTRY2_JSON + "]}";
        assertEquals(200, response.statusCode());
        assertEquals(expected, response.body());

        //Only entry1 is on this date
        response = get("/entry/between?startDate=2026-12-09&endDate=2026-12-09");

        expected = "{\"status\":\"SUCCESS\",\"message\":\"\",\"entries\":[" + ENTRY1_JSON + "]}";
        assertEquals(200, response.statusCode());
        assertEquals(expected, response.body());

        //No entries in the range
        response = get("/entry/between?startDate=2026-12-11&endDate=2026-12-12");

        assertEquals(200, response.statusCode());
        assertEquals(EMPTY_RESPONSE, response.body());

        //Start date after end date
        response = get("/entry/between?startDate=2026-12-10&endDate=2026-12-09");
        assertEquals(400, response.statusCode());
    }

    @Test
    public void testEdit() throws Exception {
        assertEquals(200, post("/entry/add", entry1Fields()).statusCode());

        Map<String, String> fields = new HashMap<>();

        //old entry fields
        for (Map.Entry<String, String> field : entry1Fields().entrySet()) {
            fields.put("old." + field.getKey(), field.getValue());
        }

        //new entry fields
        for (Map.Entry<String, String> field : entry2Fields().entrySet()) {
            fields.put("new." + field.getKey(), field.getValue());
        }

        HttpResponse<String> response = post("/entry/edit", fields);

        String expected = "{\"status\":\"SUCCESS\",\"message\":\"Entry edited.\",\"entry\":" + ENTRY2_JSON + "}";
        assertEquals(200, response.statusCode());
        assertEquals(expected, response.body());

        //Only entry2 remains
        response = get("/entry/filter?filter=");

        expected = "{\"status\":\"SUCCESS\",\"message\":\"\",\"entries\":[" + ENTRY2_JSON + "]}";
        assertEquals(200, response.statusCode());
        assertEquals(expected, response.body());

        //entry1 no longer exists
        response = post("/entry/edit", fields);
        assertEquals(404, response.statusCode());

        //Failed edit does not change entry2
        assertEquals(expected, get("/entry/filter?filter=").body());
    }

    @Test
    public void testEditToExistingEntry() throws Exception {
        assertEquals(200, post("/entry/add", entry1Fields()).statusCode());
        assertEquals(200, post("/entry/add", entry2Fields()).statusCode());

        Map<String, String> fields = new HashMap<>();

        for (Map.Entry<String, String> field : entry1Fields().entrySet()) {
            fields.put("old." + field.getKey(), field.getValue());
        }

        for (Map.Entry<String, String> field : entry2Fields().entrySet()) {
            fields.put("new." + field.getKey(), field.getValue());
        }

        //entry2 already exists
        HttpResponse<String> response = post("/entry/edit", fields);
        assertEquals(400, response.statusCode());

        //Both entries remain
        response = get("/entry/filter?filter=");

        String expected = "{\"status\":\"SUCCESS\",\"message\":\"\",\"entries\":[" + ENTRY1_JSON + "," + ENTRY2_JSON + "]}";
        assertEquals(200, response.statusCode());
        assertEquals(expected, response.body());
    }

    @Test
    public void testRemove() throws Exception {
        assertEquals(200, post("/entry/add", entry1Fields()).statusCode());

        HttpResponse<String> response = post("/entry/remove", entry1Fields());

        assertEquals(200, response.statusCode());
        assertEquals("", response.body());

        response = get("/entry/filter?filter=");

        assertEquals(200, response.statusCode());
        assertEquals(EMPTY_RESPONSE, response.body());

        //Entry no longer exists
        response = post("/entry/remove", entry1Fields());
        assertEquals(404, response.statusCode());
    }

    @Test
    public void testInvalidFields() throws Exception {
        Map<String, String> fields = entry1Fields();

        //Invalid date
        fields.put("date", "2026-02-30");
        assertEquals(400, post("/entry/add", fields).statusCode());

        //Invalid time
        fields = entry1Fields();
        fields.put("startTime", "25:00");
        assertEquals(400, post("/entry/add", fields).statusCode());

        //Start time after end time
        fields = entry1Fields();
        fields.put("startTime", "13:00");
        assertEquals(400, post("/entry/add", fields).statusCode());

        //Invalid type
        fields = entry1Fields();
        fields.put("type", "Unknown");
        assertEquals(400, post("/entry/add", fields).statusCode());

        //Blank title
        fields = entry1Fields();
        fields.put("title", " ");
        assertEquals(400, post("/entry/add", fields).statusCode());

        //No entries were added
        assertEquals(EMPTY_RESPONSE, get("/entry/filter?filter=").body());
    }

    @Test
    public void testOptionalNotes() throws Exception {
        Map<String, String> fields = entry1Fields();
        fields.remove("notes");

        HttpResponse<String> response = post("/entry/add", fields);

        assertEquals(200, response.statusCode());

        String entryJson = ENTRY1_JSON.replace("\"notes\":\"notes\"", "\"notes\":\"\"");
        String expected = "{\"status\":\"SUCCESS\",\"message\":\"Entry added.\",\"entry\":" + entryJson + "}";

        assertEquals(expected, response.body());
    }

    @Test
    public void testTextFields() throws Exception {
        Map<String, String> fields = entry1Fields();
        fields.put("title", "entry \"1\"");
        fields.put("notes", "A & B\nC + D");

        HttpResponse<String> response = post("/entry/add", fields);

        assertEquals(200, response.statusCode());

        String entryJson = "{\"title\":\"entry \\\"1\\\"\",\"date\":\"2026-12-09\",\"startTime\":\"05:00\",\"endTime\":\"12:00\",\"type\":\"Event\",\"notes\":\"A & B\\nC + D\"}";
        String expected = "{\"status\":\"SUCCESS\",\"message\":\"Entry added.\",\"entry\":" + entryJson + "}";

        assertEquals(expected, response.body());
    }

    @Test
    public void testPathsAndMethods() throws Exception {
        HttpResponse<String> response = get("/");

        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("UW Research Calendar"));

        assertEquals(200, get("/index.html").statusCode());
        assertEquals(200, get("/index.js").statusCode());

        assertEquals(404, get("/missing").statusCode());

        //Wrong request methods
        assertEquals(405, get("/entry/add").statusCode());
        assertEquals(405, post("/entry/filter", Map.of()).statusCode());
    }
}