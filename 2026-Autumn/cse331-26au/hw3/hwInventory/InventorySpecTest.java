import org.junit.jupiter.api.Test;

//import Inventory.NotEnoughQuantityException;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

// Specification-based tests for Inventory.
//
// This file *is* graded.
//
// Tests here must only rely on behavior described by the spec, so
// they should pass against any correct implementation.
//
// See the handout for more details about spec vs implementation-based testing.
public class InventorySpecTest {
  @Test
  public void testEmptyInventory() {
    Inventory inv = new InventoryImpl();

    assertEquals(Set.of(), inv.getItems());
    assertEquals(Map.of(), inv.getAllQuantities());
    assertEquals(List.of(), inv.getFullHistory());

  }

  // TODO: add tests covering the rest of the spec.
  @Test
  public void testEveryExceptionsAndStatesAfter() {
    Inventory inv = new InventoryImpl();
    //test for empty history
    //check addPurchase
    assertThrows(NoSuchElementException.class, () -> inv.addPurchase("b", 5));
    //check getItemQuantity
    assertThrows(NoSuchElementException.class, () -> inv.getItemQuantity("b"));
    //check getItemHistory
    assertThrows(NoSuchElementException.class, () -> inv.getItemHistory("b"));
    //check getItemSummary
    assertThrows(NoSuchElementException.class, () -> inv.getItemSummary("b"));

    inv.addShipment("a", 3);

    //test for non-empty history
    //check addPurchase and if the inventory is unchanged
    assertThrows(NoSuchElementException.class, () -> inv.addPurchase("b", 5));
    assertEquals(List.of(new Inventory.Transaction("a",3)), inv.getFullHistory());
    assertEquals(Map.of("a", 3), inv.getAllQuantities());
    assertThrows(Inventory.NotEnoughQuantityException.class, () -> inv.addPurchase("a", 5));
    assertEquals(List.of(new Inventory.Transaction("a",3)), inv.getFullHistory());
    assertEquals(Map.of("a", 3), inv.getAllQuantities());
    //check getItemQuantity
    assertThrows(NoSuchElementException.class, () -> inv.getItemQuantity("b"));
    //check getItemHistory
    assertThrows(NoSuchElementException.class, () -> inv.getItemHistory("b"));
    //check getItemSummary
    assertThrows(NoSuchElementException.class, () -> inv.getItemSummary("b"));
  }

  @Test
  public void testOneShipment() {
    Inventory inv = new InventoryImpl();

    inv.addShipment("c", 8);

    //check every method
    assertEquals(8, inv.getItemQuantity("c"));
    assertEquals(List.of(new Inventory.Transaction("c", 8)), inv.getFullHistory());
    assertEquals(List.of(new Inventory.Transaction("c", 8)), inv.getItemHistory("c"));
    assertEquals(Set.of("c"), inv.getItems());
    assertEquals(Map.of("c", 8), inv.getAllQuantities());
    assertEquals(new Inventory.ItemSummary("c", 8, List.of(new Inventory.Transaction("c", 8))), inv.getItemSummary("c"));
  }

  @Test
  public void testMultipleShipmentsAndPurchasesAndZeroQuantity() {
    Inventory inv = new InventoryImpl();

    // a: 5-3+5 = 7, b: 10-10 = 0
    inv.addShipment("a", 5);
    inv.addShipment("b", 10);
    inv.addPurchase("a", 3);
    inv.addPurchase("b", 10);
    inv.addShipment("a", 5);

    Inventory.Transaction firstShipmentA = new Inventory.Transaction("a", 5);
    Inventory.Transaction shipmentB = new Inventory.Transaction("b", 10);
    Inventory.Transaction purchaseA = new Inventory.Transaction("a", -3);
    Inventory.Transaction purchaseB = new Inventory.Transaction("b", -10);
    Inventory.Transaction secondShipmentA = new Inventory.Transaction("a", 5);

    //check every method
    assertEquals(7, inv.getItemQuantity("a"));
    assertEquals(0, inv.getItemQuantity("b"));
    assertEquals(List.of(firstShipmentA, shipmentB, purchaseA, purchaseB, secondShipmentA), inv.getFullHistory());

    List<Inventory.Transaction> hisA = List.of(firstShipmentA, purchaseA, secondShipmentA);
    List<Inventory.Transaction> hisB = List.of(shipmentB, purchaseB);

    assertEquals(hisA, inv.getItemHistory("a"));
    assertEquals(hisB, inv.getItemHistory("b"));

    assertEquals(Set.of("a","b"), inv.getItems());
    assertEquals(Map.of("a", 7, "b", 0), inv.getAllQuantities());

    assertEquals(new Inventory.ItemSummary("a", 7, hisA), inv.getItemSummary("a"));
    assertEquals(new Inventory.ItemSummary("b", 0, hisB), inv.getItemSummary("b"));

    //try adding b again
    inv.addShipment("b", 1);
    assertEquals(1, inv.getItemQuantity("b"));
  }

  @Test
  public void testChangeInReferenceVariables() {
    Inventory inv = new InventoryImpl();

    inv.addShipment("a", 7);

    List<Inventory.Transaction> originalHistory = List.of(new Inventory.Transaction("a", 7));

    List<Inventory.Transaction> getFullHistoryTest = inv.getFullHistory();
    getFullHistoryTest.add(new Inventory.Transaction("b", 3));
    assertEquals(originalHistory, inv.getFullHistory());

    List<Inventory.Transaction> getItemHistoryTest = inv.getItemHistory("a");
    getItemHistoryTest.add(new Inventory.Transaction("a", 7));
    assertEquals(originalHistory, inv.getItemHistory("a"));

    Set<String> originalSet = Set.of("a");
    Set<String> getItemsTest = inv.getItems();
    getItemsTest.add("b");
    assertEquals(originalSet, inv.getItems());

    Map<String, Integer> originalMap = Map.of("a", 7);
    Map<String, Integer> getAllQuantitiesTest = inv.getAllQuantities();
    getAllQuantitiesTest.put("b", 3);
    assertEquals(originalMap, inv.getAllQuantities());

    List<Inventory.Transaction> summaryHistory = inv.getItemSummary("a").history();
    summaryHistory.add(new Inventory.Transaction("a", 10));
    assertEquals(originalHistory, inv.getItemSummary("a").history());
  }

  @Test
  public void testDoesNotChangeInventory() {
    Inventory inv = new InventoryImpl();
    inv.addShipment("c", 15);

    List<Inventory.Transaction> fullHistory = inv.getFullHistory();
    List<Inventory.Transaction> itemHistory = inv.getItemHistory("c");
    Set<String> items = inv.getItems();
    Map<String, Integer> allQuantities = inv.getAllQuantities();
    Inventory.ItemSummary itemSummary = inv.getItemSummary("c");

    inv.addShipment("a", 5);
    inv.addShipment("b", 10);
    inv.addShipment("c", 10);
    inv.addPurchase("c", 1);

    List<Inventory.Transaction> history = List.of(new Inventory.Transaction("c", 15));
    assertEquals(history, fullHistory);
    assertEquals(history, itemHistory);
    assertEquals(Set.of("c"), items);
    assertEquals(Map.of("c", 15), allQuantities);
    assertEquals(new Inventory.ItemSummary("c", 15, history), itemSummary);
  }
}
