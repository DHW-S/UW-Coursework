package inventory;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import inventory.Inventory.NotEnoughQuantityException;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

// A demo web app.
//
// The app keeps one integer counter, plus every value that counter has ever had
// and how many times it has had each, and lets the user increment and decrement
// it. It has three pages: the counter, a settings page where the user chooses how
// much each press changes the counter, and a page about one value the counter has
// had.
//
// The browser loads static/index.html once. JavaScript moves between the pages,
// sends requests to the server, and updates the page with the JSON responses.
// The shape to notice, because your inventory app will repeat it for every
// operation:
//
//   GET  /               sends the page from static/index.html
//   GET  /index.js       sends the JavaScript from static/index.js
//   GET  /style.css      sends the styles from static/style.css
//   GET  /api/state      returns the counter and the step as JSON
//   GET  /api/item       returns all the details of an item
//   GET  /api/transaction      query parameter n; returns what is known about one value
//   POST /api/shipment       adds the step to the counter and returns the state
//   POST /api/purchase        subtracts the step from the counter and returns the state
//   POST /api/rename   field step; saves the step
//   POST /api/correct       field value; sets the counter to a value it has had
//
// Every /api response has a "status" of SUCCESS or ERROR and a "message" to show
// the user. An ERROR comes with an HTTP error status, and leaves the state
// unchanged.
//
// Read this file together with static/index.html and static/index.js. Once you
// understand how they fit together, replace them with your real app.
public class InventoryWebApp {
  //inventory implementation
  private final Inventory<String> inventory = new InventoryImpl<>();

  public static void main(String[] args) throws IOException {
    InventoryWebApp app = new InventoryWebApp();
    HttpServer server = HttpServer.create(new InetSocketAddress(7070), 0);
    server.createContext("/", app::handle);
    server.start();
    System.out.println("InventoryWebApp running at http://localhost:7070/");
  }

  // The JDK server calls this once for each request.
  private void handle(HttpExchange exchange) throws IOException {
    String method = exchange.getRequestMethod();
    String path = exchange.getRequestURI().getPath();

    if (method.equals("GET") && (path.equals("/") || path.equals("/index.html"))) {
      send(exchange, 200, "text/html",
          Files.readAllBytes(Path.of("static/index.html")));
    } else if (method.equals("GET") && path.equals("/index.js")) {
      send(exchange, 200, "text/javascript",
          Files.readAllBytes(Path.of("static/index.js")));
    } else if (method.equals("GET") && path.equals("/style.css")) {
      send(exchange, 200, "text/css",
          Files.readAllBytes(Path.of("static/style.css")));
    } else if (path.equals("/api/state") || path.equals("/api/item") || path.equals("/api/transaction")) {
      if (method.equals("GET")) {
        handleView(exchange, path);
      } else {
        sendJson(exchange, 405, errorJson("Method Not Allowed"));
      }
    } else if (path.equals("/api/shipment") || path.equals("/api/purchase")
        || path.equals("/api/rename") || path.equals("/api/correct")) {
      if (method.equals("POST")) {
        handleUpdate(exchange, path);
      } else {
        sendJson(exchange, 405, errorJson("Method Not Allowed"));
      }
    } else if (path.equals("/") || path.equals("/index.html")
        || path.equals("/index.js") || path.equals("/style.css")) {
      sendJson(exchange, 405, errorJson("Method Not Allowed"));
    } else {
      sendJson(exchange, 404, errorJson("Not Found"));
    }
  }

  // Answers one of the three GET requests, which only read the state. The value
  // page's request says which value it wants in the URL, as a query parameter,
  // such as /api/value?n=4, because a GET has no body.
  private void handleView(HttpExchange exchange, String path) throws IOException {
    try {
      Map<String, String> query = parseParams(exchange.getRequestURI().getRawQuery());
      if (path.equals("/api/state")) {
        sendJson(exchange, 200, stateJson(""));
      } else if (path.equals("/api/item")) {
        String item = query.getOrDefault("name", "");
        if (item.isBlank()) {
          throw new IllegalArgumentException("Item name required!");
        }
        sendJson(exchange, 200, itemJson(item));
      } else {
        int index = requireInt(query, "index");
        if (index < 0 || index >= inventory.getFullHistorySize()) {
          throw new IndexOutOfBoundsException("Transaction indeex out of bounds");
        }
        sendJson(exchange, 200, transactionJson(index));
      }
    } catch (IllegalArgumentException e) {
      sendJson(exchange, 400, errorJson(e.getMessage()));
    } catch (IndexOutOfBoundsException e) {
      sendJson(exchange, 404, errorJson(e.getMessage()));
    } catch (NoSuchElementException e) {
      sendJson(exchange, 404, errorJson(e.getMessage()));
    }
  }

  // Runs one of the four requests that change the state. A POST sends its
  // fields in the body, such as "step=5". If a field is no good, the
  // user gets the reason as an ERROR, and nothing changes.
  private void handleUpdate(HttpExchange exchange, String path) throws IOException {
    String message;
    try {
      Map<String, String> form = parseParams(
          new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
      if (path.equals("/api/shipment")) {
        String item = form.getOrDefault("item", "");
        if (item.isBlank()) {
          throw new IllegalArgumentException("Item name required!");
        }
        int quantity = requireInt(form, "quantity");
        if (quantity <= 0) {
          throw new IllegalArgumentException("Quantity must be strictly positive.");
        }

        inventory.addShipment(item, quantity);
        message = "Shipment of "+item+": "+quantity;
      } else if (path.equals("/api/purchase")) {
        String item = form.getOrDefault("item", "");
        if (item.isBlank()) {
          throw new IllegalArgumentException("Item name required!");
        }
        int quantity = requireInt(form, "quantity");
        if (quantity <= 0) {
          throw new IllegalArgumentException("Quantity must be strictly positive.");
        }

        inventory.addPurchase(item, quantity);
        message = "Purchase of "+item+": "+quantity;
      } else if (path.equals("/api/rename")) {
        String oldItem = form.getOrDefault("oldItem", "");
        String newItem = form.getOrDefault("newItem", "");
        if (oldItem.isBlank()) {
          throw new IllegalArgumentException("Old Item name required!");
        }
        if (newItem.isBlank()) {
          throw new IllegalArgumentException("New Item name required!");
        }

        inventory.renameItem(oldItem, newItem);
        message = "Old Item: "+oldItem+" -> "+"New Item: "+newItem;
      } else {
        // for /api/correct
        int index = requireInt(form, "index");
        int quantity = requireInt(form, "quantity");
        if (quantity <= 0) {
          throw new IllegalArgumentException("Quantity must be strictly positive.");
        }

        inventory.correctTransactionQuantity(index, quantity);
        message = "Corrected item's quantity at index "+index+" to "+quantity;
      }
    } catch (IllegalArgumentException e) {
      sendJson(exchange, 400, errorJson(e.getMessage()));
      return;
    } catch (NoSuchElementException e) {
      sendJson(exchange, 404, errorJson(e.getMessage()));
      return;
    } catch (NotEnoughQuantityException e) {
      sendJson(exchange, 400, errorJson(e.getMessage()));
      return;
    } catch (IndexOutOfBoundsException e) {
      sendJson(exchange, 404, errorJson(e.getMessage()));
      return;
    }
    sendJson(exchange, 200, stateJson(message));
  }

  // Splits URL-encoded parameters, such as "a=1&b=2", which is how both a form
  // POST body and a URL's query string are written.
  private static Map<String, String> parseParams(String encoded) {
    Map<String, String> params = new HashMap<>();
    if (encoded == null) {
      return params;
    }
    for (String pair : encoded.split("&")) {
      int equals = pair.indexOf('=');
      if (equals >= 0) {
        params.put(URLDecoder.decode(pair.substring(0, equals), StandardCharsets.UTF_8),
            URLDecoder.decode(pair.substring(equals + 1), StandardCharsets.UTF_8));
      }
    }
    return params;
  }

  private static int requireInt(Map<String, String> params, String name) {
    String value = params.getOrDefault(name, "").trim();
    try {
      return Integer.parseInt(value);
    } catch (NumberFormatException e) {
      throw new IllegalArgumentException(name + " must be a whole number.");
    }
  }

  // The counter page: the count, the step, and every value seen.
  private String stateJson(String message) {
    Map<String, Integer> allQuantities = inventory.getAllQuantities();
    List<Inventory.Transaction<String>> fullHistory = inventory.getFullHistory();

    //Make allQuantities into String list
    List<String> items = new ArrayList<>();
    for (Map.Entry<String, Integer> entry : allQuantities.entrySet()) {
      String itemEntryJson = "{\"item\":" + jsonString(entry.getKey()) 
        + ",\"quantity\":" + entry.getValue() + "}";
      items.add(itemEntryJson);
    }

    //Make fullHistory into String list
    List<String> history = new ArrayList<>();
    for (int i=0; i < fullHistory.size(); i++) {
      Inventory.Transaction<String> t = fullHistory.get(i);
      String transactionHistoryJson = "{\"index\":" + i
        + ",\"item\":" + jsonString(t.item())
        + ",\"change\":" + t.change() + "}";
      history.add(transactionHistoryJson);
    }

    return "{\"status\":\"SUCCESS\",\"message\":" + jsonString(message)
        + ",\"items\":"+"[" + String.join(",", items) + "]"
        + ",\"history\":"+"[" + String.join(",", history) + "]}";
  }

  // The value page: one value, and how many times the counter has had it.
  private String itemJson(String item) {
    int quantity = inventory.getItemQuantity(item);
    int totalReceived = inventory.getTotalReceived(item);
    int totalSold = inventory.getTotalSold(item);
    //need the full history for indices
    List<Inventory.Transaction<String>> fullHistory = inventory.getFullHistory();

    List<String> history = new ArrayList<>();
    //newest first
    for (int i=fullHistory.size()-1; i >= 0; i--) {
      Inventory.Transaction<String> t = fullHistory.get(i);
      if (t.item().equals(item)) {
        String transactionHistoryJson = "{\"index\":" + i
          + ",\"item\":" + jsonString(t.item())
          + ",\"change\":" + t.change() + "}";
        history.add(transactionHistoryJson);
      }
    }
    
    return "{\"status\":\"SUCCESS\",\"message\":" + jsonString("")
        + ",\"item\":" + jsonString(item)
        + ",\"quantity\":" + quantity
        + ",\"received\":" + totalReceived
        + ",\"sold\":" + totalSold
        + ",\"history\":"+"[" + String.join(",", history) + "]}";
  }

  private String transactionJson(int index) {
    Inventory.Transaction<String> t = inventory.getTransactionByIndex(index);

    int quantity = inventory.getItemQuantity(t.item());

    return "{\"status\":\"SUCCESS\",\"message\":" + jsonString("")
        + ",\"index\":" + index
        + ",\"item\":" + jsonString(t.item())
        + ",\"change\":" + t.change()
        + ",\"quantity\":" + quantity + "}";
  }

  private static String errorJson(String message) {
    return "{\"status\":\"ERROR\",\"message\":" + jsonString(message) + "}";
  }

  // Build JSON using strings, as in the demo.
  private static String jsonString(String value) {
    String str = "\"" + value.replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n");
    
    //escape all the other 'control' characters, not just escape the above
    for (int i = 0; i < 32; i++) {
      str = str.replace(String.valueOf((char) i), String.format("\\u%04x", i));
    }

    return str + "\"";
  }

  private static void sendJson(HttpExchange exchange, int status,
                               String json) throws IOException {
    sendText(exchange, status, "application/json", json);
  }

  private static void sendText(HttpExchange exchange, int status,
                               String contentType, String text) throws IOException {
    send(exchange, status, contentType, text.getBytes(StandardCharsets.UTF_8));
  }

  // A response has a status, Content-Type header, and a body of bytes.
  private static void send(HttpExchange exchange, int status,
                           String contentType, byte[] body) throws IOException {
    exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");
    exchange.sendResponseHeaders(status, body.length);
    exchange.getResponseBody().write(body);
    exchange.close();
  }
}
