package calendar;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import java.net.*;
import java.net.http.*;
import java.util.*;

//Tests for selecting and importing source items without an internet connection
public class OpportunityImportTest {
    private HttpServer server;
    private CalendarWebApp app;
    private String address;
    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final String URL = "https://www.washington.edu/undergradresearch/events/?eventid=1";

    @BeforeEach
    public void setUp() throws Exception {
        app = new CalendarWebApp();
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", app::handle);
        server.start();
        address = "http://127.0.0.1:" + server.getAddress().getPort();

        String feed = "BEGIN:VCALENDAR\nBEGIN:VEVENT\nUID:id1\nSUMMARY:Research session\nDTSTART;TZID=America/Los_Angeles:20270107T153000\nDTEND;TZID=America/Los_Angeles:20270107T163000\nX-TRUMBA-LINK:" + URL + "\nEND:VEVENT\nEND:VCALENDAR";
        app.saveOpportunityPreview(ResearchOpportunities.parse(feed));
    }

    @AfterEach
    public void tearDown() {
        if (server != null) {
            server.stop(0);
        }
    }

    private HttpResponse<String> get(String path) throws Exception {
        return CLIENT.send(HttpRequest.newBuilder(URI.create(address + path)).GET().build(), HttpResponse.BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String path, String body) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(address + path)).header("Content-Type", "application/x-www-form-urlencoded").POST(HttpRequest.BodyPublishers.ofString(body)).build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }

    @Test
    public void testPreviewDoesNotAddAnything() throws Exception {
        assertEquals("{\"status\":\"SUCCESS\",\"message\":\"\",\"entries\":[]}", get("/entry/filter?filter=").body());
    }

    @Test
    public void testOnlyAChosenPreviewItemCanBeImported() throws Exception {
        assertEquals(400, post("/opportunities/import", "id=unknown").statusCode());
        assertEquals(400, post("/opportunities/import", "").statusCode());
        assertEquals("{\"status\":\"SUCCESS\",\"message\":\"\",\"entries\":[]}", get("/entry/filter?filter=").body());

        //Client fields cannot change the entry saved from the source
        HttpResponse<String> response = post("/opportunities/import", "id=id1&title=Forged&date=20300101");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"added\":true"));
        assertTrue(response.body().contains("\"title\":\"Research session\""));
        assertTrue(response.body().contains("Source: " + URL));
        assertFalse(get("/entry/filter?filter=").body().contains("Forged"));
    }

    @Test
    public void testRepeatedImportDoesNotDuplicate() throws Exception {
        assertTrue(post("/opportunities/import", "id=id1").body().contains("\"added\":true"));
        HttpResponse<String> response = post("/opportunities/import", "id=id1");
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"added\":false"));

        String body = get("/entry/filter?filter=").body();
        assertEquals(1, body.split("\\\"title\\\":", -1).length - 1);
    }

    @Test
    public void testUpdatedSourceDoesNotDuplicate() throws Exception {
        post("/opportunities/import", "id=id1");
        ResearchOpportunities.Opportunity item = ResearchOpportunities.parse("BEGIN:VCALENDAR\nBEGIN:VEVENT\nUID:id1\nSUMMARY:Updated source title\nDTSTART;TZID=America/Los_Angeles:20270107T153000\nDTEND;TZID=America/Los_Angeles:20270107T163000\nX-TRUMBA-LINK:" + URL + "\nEND:VEVENT\nEND:VCALENDAR").get(0);
        app.saveOpportunityPreview(List.of(item));
        assertTrue(post("/opportunities/import", "id=id1").body().contains("\"added\":false"));
        assertFalse(get("/entry/filter?filter=").body().contains("Updated source title"));
    }

    @Test
    public void testEditedEntryDoesNotDuplicate() throws Exception {
        post("/opportunities/import", "id=id1");
        String feed = "BEGIN:VCALENDAR\nBEGIN:VEVENT\nUID:id1\nSUMMARY:Research session\nDTSTART;TZID=America/Los_Angeles:20270107T153000\nDTEND;TZID=America/Los_Angeles:20270107T163000\nX-TRUMBA-LINK:" + URL + "\nEND:VEVENT\nEND:VCALENDAR";
        Entry entry = ResearchOpportunities.parse(feed).get(0).entry();
        Map<String, String> fields = Map.of("title", entry.getTitle(), "date", "2027-01-07", "startTime", "15:30", "endTime", "16:30", "type", "Event", "notes", entry.getNotes());
        List<String> body = new ArrayList<>();

        for (Map.Entry<String, String> field : fields.entrySet()) {
            body.add("old." + field.getKey() + "=" + URLEncoder.encode(field.getValue(), java.nio.charset.StandardCharsets.UTF_8));
            String value = field.getKey().equals("title") ? "Edited research session" : field.getValue();
            body.add("new." + field.getKey() + "=" + URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8));
        }

        assertEquals(200, post("/entry/edit", String.join("&", body)).statusCode());
        assertTrue(post("/opportunities/import", "id=id1").body().contains("\"added\":false"));
        assertTrue(get("/entry/filter?filter=").body().contains("Edited research session"));
    }

    @Test
    public void testMethodsAndMissingPreview() throws Exception {
        assertEquals(405, get("/opportunities/import").statusCode());
        assertEquals(405, post("/opportunities/preview", "").statusCode());
        app.saveOpportunityPreview(List.of());
        assertEquals(400, post("/opportunities/import", "id=id1").statusCode());
    }
}
