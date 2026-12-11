package inventory;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import inventory.Inventory.NotEnoughQuantityException;
import inventory.InventoryItems.Snack;

// Specification-based tests for Inventory.
//
// This file *is* graded.
//
// Tests here must only rely on behavior described by the spec, so
// they should pass against any correct implementation.
//
// In particular, the spec states preconditions on several parameters (items
// must be non-null, quantities must be strictly positive, etc.). Tests in this
// file must not pass inputs that violate these preconditions, because the
// behavior is unspecified in that case. You may test such inputs in
// InventoryImplTest instead if you desire.
//
// See the handout for more details about spec vs implementation-based testing.
public class InventorySpecTest {

  @Test
  public void testEmptyInventory() {
    Inventory<Snack> inv = new InventoryImpl<>();

    assertEquals(Set.of(), inv.getItems());
    assertEquals(Map.of(), inv.getAllQuantities());
    assertEquals(List.of(), inv.getFullHistory());
    assertEquals(0, inv.getFullHistorySize());
  }

  // TODO: copy in your spec tests from the previous homework, being careful to keep
  // the `package inventory;` line above, then add tests for the new methods and
  // update old tests as needed.
  //
  // Remember that Inventory is generic: your tests should exercise it with at
  // least two different item types from InventoryItems.java, so that they check
  // your implementation really is generic. The example above uses an
  // Inventory<Snack>; an Inventory<Tool> should work just as well.

  // TODO: add tests covering the rest of the spec.
  @Test
  public void testEveryExceptionsAndStatesAfter() {
    Inventory<String> inv = new InventoryImpl<>();
    //test for empty history
    //check addPurchase
    assertThrows(NoSuchElementException.class, () -> inv.addPurchase("b", 5));
    //check getItemQuantity
    assertThrows(NoSuchElementException.class, () -> inv.getItemQuantity("b"));
    //check getItemHistory
    assertThrows(NoSuchElementException.class, () -> inv.getItemHistory("b"));
    //check getItemSummary
    assertThrows(NoSuchElementException.class, () -> inv.getItemSummary("b"));

    //for the new methods
    //check renameItem
    assertThrows(NoSuchElementException.class, () -> inv.renameItem("b", "c"));
    //check correctTransactionQuantity
    assertThrows(IndexOutOfBoundsException.class, () -> inv.correctTransactionQuantity(4, 5));
    //check getTotalReceived
    assertThrows(NoSuchElementException.class, () -> inv.getTotalReceived("b"));
    //check getTotalSold
    assertThrows(NoSuchElementException.class, () -> inv.getTotalSold("b"));

    inv.addShipment("a", 3);

    //test for non-empty history
    //check addPurchase and if the inventory is unchanged
    assertThrows(NoSuchElementException.class, () -> inv.addPurchase("b", 5));
    assertEquals(List.of(new Inventory.Transaction<>("a",3)), inv.getFullHistory());
    assertEquals(Map.of("a", 3), inv.getAllQuantities());
    assertThrows(Inventory.NotEnoughQuantityException.class, () -> inv.addPurchase("a", 5));
    assertEquals(3, inv.getTotalReceived("a"));
    assertEquals(0, inv.getTotalSold("a"));
    assertEquals(3, inv.getItemQuantity("a"));
    assertEquals(1, inv.getFullHistorySize());
    assertEquals(List.of(new Inventory.Transaction<>("a",3)), inv.getFullHistory());
    assertEquals(Map.of("a", 3), inv.getAllQuantities());
    //check getItemQuantity
    assertThrows(NoSuchElementException.class, () -> inv.getItemQuantity("b"));
    //check getItemHistory
    assertThrows(NoSuchElementException.class, () -> inv.getItemHistory("b"));
    //check getItemSummary
    assertThrows(NoSuchElementException.class, () -> inv.getItemSummary("b"));

    inv.addPurchase("a", 2);
    //for the new methods
    //check renameItem
    assertThrows(NoSuchElementException.class, () -> inv.renameItem("b", "c"));
    //check correctTransactionQuantity
    assertThrows(IndexOutOfBoundsException.class, () -> inv.correctTransactionQuantity(4, 5));
    assertThrows(NotEnoughQuantityException.class, () -> inv.correctTransactionQuantity(1, 5));
    //check unchanged
    assertEquals(List.of(new Inventory.Transaction<>("a", 3), new Inventory.Transaction<>("a", -2)), inv.getFullHistory());
    assertEquals(3, inv.getTotalReceived("a"));
    assertEquals(2, inv.getTotalSold("a"));
    assertEquals(1, inv.getItemQuantity("a"));
    assertEquals(2, inv.getFullHistorySize());
    //check getTotalReceived
    assertThrows(NoSuchElementException.class, () -> inv.getTotalReceived("b"));
    //check getTotalSold
    assertThrows(NoSuchElementException.class, () -> inv.getTotalSold("b"));
  }

  @Test
  public void testOneShipment() {
    Inventory<String> inv = new InventoryImpl<>();

    inv.addShipment("c", 8);

    //check every method
    assertEquals(8, inv.getItemQuantity("c"));
    assertEquals(List.of(new Inventory.Transaction<>("c", 8)), inv.getFullHistory());
    assertEquals(List.of(new Inventory.Transaction<>("c", 8)), inv.getItemHistory("c"));
    assertEquals(Set.of("c"), inv.getItems());
    assertEquals(Map.of("c", 8), inv.getAllQuantities());
    assertEquals(new Inventory.ItemSummary<>("c", 8, List.of(new Inventory.Transaction<>("c", 8))), inv.getItemSummary("c"));

    //check new methods
    assertEquals(8, inv.getTotalReceived("c"));
    assertEquals(0, inv.getTotalSold("c"));
    assertEquals(1, inv.getFullHistorySize());
    assertEquals(new Inventory.Transaction<>("c", 8), inv.getTransactionByIndex(0));
  }

  @Test
  public void testMultipleShipmentsAndPurchasesAndZeroQuantity() {
    Inventory<String> inv = new InventoryImpl<>();

    // a: 5-3+5 = 7, b: 10-10 = 0
    inv.addShipment("a", 5);
    inv.addShipment("b", 10);
    inv.addPurchase("a", 3);
    inv.addPurchase("b", 10);
    inv.addShipment("a", 5);

    Inventory.Transaction<String> firstShipmentA = new Inventory.Transaction<>("a", 5);
    Inventory.Transaction<String> shipmentB = new Inventory.Transaction<>("b", 10);
    Inventory.Transaction<String> purchaseA = new Inventory.Transaction<>("a", -3);
    Inventory.Transaction<String> purchaseB = new Inventory.Transaction<>("b", -10);
    Inventory.Transaction<String> secondShipmentA = new Inventory.Transaction<>("a", 5);

    //check every method
    assertEquals(7, inv.getItemQuantity("a"));
    assertEquals(0, inv.getItemQuantity("b"));
    assertEquals(List.of(firstShipmentA, shipmentB, purchaseA, purchaseB, secondShipmentA), inv.getFullHistory());

    List<Inventory.Transaction<String>> hisA = List.of(firstShipmentA, purchaseA, secondShipmentA);
    List<Inventory.Transaction<String>> hisB = List.of(shipmentB, purchaseB);

    assertEquals(hisA, inv.getItemHistory("a"));
    assertEquals(hisB, inv.getItemHistory("b"));

    assertEquals(Set.of("a","b"), inv.getItems());
    assertEquals(Map.of("a", 7, "b", 0), inv.getAllQuantities());

    assertEquals(new Inventory.ItemSummary<>("a", 7, hisA), inv.getItemSummary("a"));
    assertEquals(new Inventory.ItemSummary<>("b", 0, hisB), inv.getItemSummary("b"));

    //check new methods
    assertEquals(10, inv.getTotalReceived("a"));
    assertEquals(3, inv.getTotalSold("a"));
    assertEquals(10, inv.getTotalReceived("b"));
    assertEquals(10, inv.getTotalSold("b"));
    assertEquals(5, inv.getFullHistorySize());
    assertEquals(new Inventory.Transaction<>("b", -10), inv.getTransactionByIndex(3));
    assertEquals(new Inventory.Transaction<>("a", 5), inv.getTransactionByIndex(4));

    //after b has 0 quantity, try purchasing again
    List<Inventory.Transaction<String>> temp = inv.getFullHistory();

    assertThrows(Inventory.NotEnoughQuantityException.class, () -> inv.addPurchase("b", 1));
    //check if not changed
    assertEquals(temp, inv.getFullHistory());
    assertEquals(5, inv.getFullHistorySize());
    assertEquals(0, inv.getItemQuantity("b"));
    assertEquals(10, inv.getTotalReceived("b"));
    assertEquals(10, inv.getTotalSold("b"));

    //try adding b again
    inv.addShipment("b", 1);
    assertEquals(1, inv.getItemQuantity("b"));
    //check after
    assertEquals(11, inv.getTotalReceived("b"));
    assertEquals(10, inv.getTotalSold("b"));
    assertEquals(1, inv.getItemQuantity("b"));
    assertEquals(6, inv.getFullHistorySize());

    //try purchase for b again
    inv.addPurchase("b", 1);
    //check after
    assertEquals(11, inv.getTotalReceived("b"));
    assertEquals(11, inv.getTotalSold("b"));
    assertEquals(0, inv.getItemQuantity("b"));
    assertEquals(7, inv.getFullHistorySize());
    assertEquals(new Inventory.Transaction<>("b", -1), inv.getTransactionByIndex(6));
  }

  @Test
  public void testChangeInReferenceVariables() {
    Inventory<String> inv = new InventoryImpl<>();

    inv.addShipment("a", 7);

    List<Inventory.Transaction<String>> originalHistory = List.of(new Inventory.Transaction<>("a", 7));

    List<Inventory.Transaction<String>> getFullHistoryTest = inv.getFullHistory();
    try {
      getFullHistoryTest.add(new Inventory.Transaction<>("b", 3));
    } catch (UnsupportedOperationException e) {
      //If not mutatable
    }
    assertEquals(originalHistory, inv.getFullHistory());

    List<Inventory.Transaction<String>> getItemHistoryTest = inv.getItemHistory("a");
    try {
      getItemHistoryTest.add(new Inventory.Transaction<>("a", 7));
    } catch (UnsupportedOperationException e) {
      //If not mutatable
    }
    assertEquals(originalHistory, inv.getItemHistory("a"));

    Set<String> originalSet = Set.of("a");
    Set<String> getItemsTest = inv.getItems();
    try {
      getItemsTest.add("b");
    } catch (UnsupportedOperationException e) {
      //If not mutatable
    }
    assertEquals(originalSet, inv.getItems());

    Map<String, Integer> originalMap = Map.of("a", 7);
    Map<String, Integer> getAllQuantitiesTest = inv.getAllQuantities();
    try {
      getAllQuantitiesTest.put("b", 3);
    } catch (UnsupportedOperationException e) {
      //If not mutatable
    }
    assertEquals(originalMap, inv.getAllQuantities());

    List<Inventory.Transaction<String>> summaryHistory = inv.getItemSummary("a").history();
    try {
      summaryHistory.add(new Inventory.Transaction<>("a", 10));
    } catch (UnsupportedOperationException e) {
      //If not mutatable
    }
    assertEquals(originalHistory, inv.getItemSummary("a").history());
  }

  @Test
  public void testDoesNotChangeInventory() {
    Inventory<String> inv = new InventoryImpl<>();
    inv.addShipment("c", 15);

    List<Inventory.Transaction<String>> fullHistory = inv.getFullHistory();
    List<Inventory.Transaction<String>> itemHistory = inv.getItemHistory("c");
    Set<String> items = inv.getItems();
    Map<String, Integer> allQuantities = inv.getAllQuantities();
    Inventory.ItemSummary<String> itemSummary = inv.getItemSummary("c");

    inv.addShipment("a", 5);
    inv.addShipment("b", 10);
    inv.addShipment("c", 10);
    inv.addPurchase("c", 1);

    List<Inventory.Transaction<String>> history = List.of(new Inventory.Transaction<>("c", 15));
    assertEquals(history, fullHistory);
    assertEquals(history, itemHistory);
    assertEquals(Set.of("c"), items);
    assertEquals(Map.of("c", 15), allQuantities);
    assertEquals(new Inventory.ItemSummary<>("c", 15, history), itemSummary);
  }

  @Test
  public void testEqualItemsAreSame() {
    Inventory<String> inv = new InventoryImpl<>();

    inv.addShipment(new String("a"), 10);
    inv.addShipment(new String("a"), 5);
    inv.addPurchase(new String("a"), 6);

    assertEquals(Set.of("a"), inv.getItems());
    assertEquals(9, inv.getItemQuantity(new String("a")));
    assertEquals(15, inv.getTotalReceived(new String("a")));
    assertEquals(6, inv.getTotalSold(new String("a")));
    assertEquals(List.of(
          new Inventory.Transaction<>("a", 10),
          new Inventory.Transaction<>("a", 5),
          new Inventory.Transaction<>("a", -6)), inv.getItemHistory(new String("a")));
  }

  @Test
  public void testRenameItemAndCorrectTransactionQuantity() {
    Inventory<InventoryItems.Material> materialInv = new InventoryImpl<>();
    Inventory<InventoryItems.Snack> snackInv = new InventoryImpl<>();

    InventoryItems.Material m1 = new InventoryItems.Material("oak wood", InventoryItems.MaterialType.WOOD);
    InventoryItems.Material m2 = new InventoryItems.Material("low-carbon steel", InventoryItems.MaterialType.STEEL);
    InventoryItems.Snack s1 = new InventoryItems.Snack("chocolate cookie", InventoryItems.SnackType.COOKIE);
    InventoryItems.Snack s2 = new InventoryItems.Snack("Peppermint candy", InventoryItems.SnackType.CANDY_CANE);

    //for empty inv
    //check Exceptions
    assertThrows(NoSuchElementException.class, () -> materialInv.renameItem(m1, m2));
    assertThrows(NoSuchElementException.class, () -> snackInv.renameItem(s1, s2));
    assertThrows(IndexOutOfBoundsException.class, () -> materialInv.correctTransactionQuantity(2, 4));
    assertThrows(IndexOutOfBoundsException.class, () -> snackInv.correctTransactionQuantity(2, 4));
    
    //for non-empty inv

    //1 shipment
    materialInv.addShipment(m1, 5);
    snackInv.addShipment(s1, 7);
    //check Exceptions
    assertThrows(NoSuchElementException.class, () -> materialInv.renameItem(m2, m1));
    assertThrows(NoSuchElementException.class, () -> snackInv.renameItem(s2, s1));
    assertThrows(IndexOutOfBoundsException.class, () -> materialInv.correctTransactionQuantity(2, 4));
    assertThrows(IndexOutOfBoundsException.class, () -> snackInv.correctTransactionQuantity(2, 4));
    
    //check others for matieral
    materialInv.renameItem(m1, m2);
    assertEquals(List.of(new Inventory.Transaction<>(m2, 5)), materialInv.getFullHistory());
    assertEquals(Set.of(m2), materialInv.getItems());
    assertEquals(5, materialInv.getItemQuantity(m2));
    assertEquals(5, materialInv.getTotalReceived(m2));
    assertEquals(0, materialInv.getTotalSold(m2));
    assertEquals(1, materialInv.getFullHistorySize());
    //exceptions after rename
    assertThrows(NoSuchElementException.class, () -> materialInv.getItemQuantity(m1));
    assertThrows(NoSuchElementException.class, () -> materialInv.getItemHistory(m1));
    assertThrows(NoSuchElementException.class, () -> materialInv.getTotalReceived(m1));
    assertThrows(NoSuchElementException.class, () -> materialInv.getTotalSold(m1));

    //for snack
    snackInv.renameItem(s1, s2);
    assertEquals(List.of(new Inventory.Transaction<>(s2, 7)), snackInv.getFullHistory());
    assertEquals(Set.of(s2), snackInv.getItems());
    assertEquals(7, snackInv.getItemQuantity(s2));
    assertEquals(7, snackInv.getTotalReceived(s2));
    assertEquals(0, snackInv.getTotalSold(s2));
    assertEquals(1, snackInv.getFullHistorySize());
    //exceptions after rename
    assertThrows(NoSuchElementException.class, () -> snackInv.getItemQuantity(s1));
    assertThrows(NoSuchElementException.class, () -> snackInv.getItemHistory(s1));
    assertThrows(NoSuchElementException.class, () -> snackInv.getTotalReceived(s1));
    assertThrows(NoSuchElementException.class, () -> snackInv.getTotalSold(s1));
    //back
    snackInv.renameItem(s2, s1);

    //1 purchase
    materialInv.addPurchase(m2, 2);
    snackInv.addPurchase(s1, 4);
    //check Exceptions
    assertThrows(NotEnoughQuantityException.class, () -> materialInv.correctTransactionQuantity(1, 10));
    assertThrows(NotEnoughQuantityException.class, () -> snackInv.correctTransactionQuantity(1, 10));

    //Check unchanged history & maps
    assertEquals(List.of(new Inventory.Transaction<>(m2, 5), new Inventory.Transaction<>(m2, -2)), materialInv.getFullHistory());
    assertEquals(5, materialInv.getTotalReceived(m2));
    assertEquals(2, materialInv.getTotalSold(m2));
    assertEquals(3, materialInv.getItemQuantity(m2));
    assertEquals(2, materialInv.getFullHistorySize());

    assertEquals(List.of(new Inventory.Transaction<>(s1, 7), new Inventory.Transaction<>(s1, -4)), snackInv.getFullHistory());
    assertEquals(7, snackInv.getTotalReceived(s1));
    assertEquals(4, snackInv.getTotalSold(s1));
    assertEquals(3, snackInv.getItemQuantity(s1));
    assertEquals(2, snackInv.getFullHistorySize());

    //Shipment Increase
    snackInv.correctTransactionQuantity(0, 10);
    assertEquals(10, snackInv.getTotalReceived(s1));
    assertEquals(4, snackInv.getTotalSold(s1));
    assertEquals(6, snackInv.getItemQuantity(s1));
    assertEquals(new Inventory.Transaction<>(s1, 10), snackInv.getTransactionByIndex(0));

    //Shipment Decrease
    snackInv.correctTransactionQuantity(0, 4);
    assertEquals(4, snackInv.getTotalReceived(s1));
    assertEquals(0, snackInv.getItemQuantity(s1));

    //Purchase Decrease
    snackInv.correctTransactionQuantity(1, 2);
    assertEquals(4, snackInv.getTotalReceived(s1));
    assertEquals(2, snackInv.getTotalSold(s1));
    assertEquals(2, snackInv.getItemQuantity(s1));
    assertEquals(new Inventory.Transaction<>(s1, -2), snackInv.getTransactionByIndex(1));
    //check success
    List<Inventory.Transaction<InventoryItems.Snack>> correctedHistory = List.of(
      new Inventory.Transaction<>(s1, 4),
      new Inventory.Transaction<>(s1, -2));
    assertEquals(correctedHistory, snackInv.getItemHistory(s1));
    assertEquals(Map.of(s1, 2), snackInv.getAllQuantities());
    assertEquals( new Inventory.ItemSummary<>(s1, 2, correctedHistory), snackInv.getItemSummary(s1));

    //Purchase -> leaves 0 in stock
    snackInv.correctTransactionQuantity(1, 4);
    assertEquals(4, snackInv.getTotalSold(s1));
    assertEquals(0, snackInv.getItemQuantity(s1));

    //Same quantity correction - unchanged
    snackInv.correctTransactionQuantity(1, 4);
    assertEquals(List.of(new Inventory.Transaction<>(s1, 4), new Inventory.Transaction<>(s1, -4)), snackInv.getFullHistory());
    assertEquals(4, snackInv.getTotalReceived(s1));
    assertEquals(4, snackInv.getTotalSold(s1));
    assertEquals(0, snackInv.getItemQuantity(s1));
    assertEquals(2, snackInv.getFullHistorySize());

    //2+ shipments/purchases
    //m1 then merge it to m2 with material
    materialInv.addShipment(m1, 10);
    materialInv.addPurchase(m1, 3);
    materialInv.renameItem(m1, m2);

    //make expected history list to compare
    List<Inventory.Transaction<InventoryItems.Material>> mergedExpectedHistory =List.of(
      new Inventory.Transaction<>(m2, 5),
      new Inventory.Transaction<>(m2, -2),
      new Inventory.Transaction<>(m2, 10),
      new Inventory.Transaction<>(m2, -3));

    //just check all methods
    assertEquals(mergedExpectedHistory, materialInv.getFullHistory());
    assertEquals(mergedExpectedHistory, materialInv.getItemHistory(m2));
    assertEquals(Set.of(m2), materialInv.getItems());
    assertEquals(Map.of(m2, 10), materialInv.getAllQuantities());
    assertEquals(15, materialInv.getTotalReceived(m2));
    assertEquals(5, materialInv.getTotalSold(m2));
    assertEquals(10, materialInv.getItemQuantity(m2));
    assertEquals(4, materialInv.getFullHistorySize());
    //also check Exception for m1
    assertThrows(NoSuchElementException.class, () -> materialInv.getItemQuantity(m1));

    //rename to new object, with equal fields
    InventoryItems.Material m2Equal = new InventoryItems.Material("low-carbon steel", InventoryItems.MaterialType.STEEL);

    //should be the same because they are supposed to be equal with equals()
    materialInv.renameItem(m2, m2Equal);
    assertEquals(mergedExpectedHistory, materialInv.getFullHistory());
    assertEquals(Set.of(m2), materialInv.getItems());
    assertEquals(15, materialInv.getTotalReceived(m2));
    assertEquals(5, materialInv.getTotalSold(m2));
    assertEquals(10, materialInv.getItemQuantity(m2));

    //rename for zero quantity
    snackInv.renameItem(s1, s2);
    assertEquals(List.of(
      new Inventory.Transaction<>(s2, 4),
      new Inventory.Transaction<>(s2, -4)), snackInv.getFullHistory());
    assertEquals(Set.of(s2), snackInv.getItems());
    assertEquals(4, snackInv.getTotalReceived(s2));
    assertEquals(4, snackInv.getTotalSold(s2));
    assertEquals(0, snackInv.getItemQuantity(s2));
    assertThrows(NoSuchElementException.class, () -> snackInv.getItemQuantity(s1));

    //Check for NotEnoughQuantityException - negative quantity at some point in history
    //Using snackInv from index 2
    snackInv.addShipment(s1, 5);
    snackInv.addShipment(s2, 5);
    snackInv.addPurchase(s2, 5);
    snackInv.addShipment(s2, 2);

    List<Inventory.Transaction<InventoryItems.Snack>> expectedSnackHistory = List.of(
      new Inventory.Transaction<>(s2, 4),
      new Inventory.Transaction<>(s2, -4),
      new Inventory.Transaction<>(s1, 5),
      new Inventory.Transaction<>(s2, 5),
      new Inventory.Transaction<>(s2, -5),
      new Inventory.Transaction<>(s2, 2));
    
    //Negative quantity in the middle even if final quantity is positive - 
    assertThrows(NotEnoughQuantityException.class, () -> snackInv.correctTransactionQuantity(3, 4));
    //check unchanged
    assertEquals(expectedSnackHistory, snackInv.getFullHistory());
    assertEquals(11, snackInv.getTotalReceived(s2));
    assertEquals(9, snackInv.getTotalSold(s2));
    assertEquals(2, snackInv.getItemQuantity(s2));

    //Increase the purchase this time
    assertThrows(NotEnoughQuantityException.class, () -> snackInv.correctTransactionQuantity(4, 6));
    //check unchanged
    assertEquals(expectedSnackHistory, snackInv.getFullHistory());
    assertEquals(11, snackInv.getTotalReceived(s2));
    assertEquals(9, snackInv.getTotalSold(s2));
    assertEquals(2, snackInv.getItemQuantity(s2));
    //for s1 too
    assertEquals(5, snackInv.getTotalReceived(s1));
    assertEquals(0, snackInv.getTotalSold(s1));
    assertEquals(5, snackInv.getItemQuantity(s1));
    assertEquals(6, snackInv.getFullHistorySize());
    
    //check last time
    assertEquals(expectedSnackHistory, snackInv.getFullHistory());

    //check Exceptions - index at ends
    assertThrows(IndexOutOfBoundsException.class, () -> materialInv.correctTransactionQuantity(-1, 1));
    assertThrows(IndexOutOfBoundsException.class, () -> materialInv.correctTransactionQuantity(4, 1));
    assertThrows(IndexOutOfBoundsException.class, () -> snackInv.correctTransactionQuantity(-1, 1));
    assertThrows(IndexOutOfBoundsException.class, () -> snackInv.correctTransactionQuantity(6, 1));

    //Renaming for different ordering
    snackInv.addShipment(s1, 5);
    snackInv.addPurchase(s1, 5);
    snackInv.renameItem(s1, s2);
    expectedSnackHistory = List.of(
      new Inventory.Transaction<>(s2, 4),
      new Inventory.Transaction<>(s2, -4),
      new Inventory.Transaction<>(s2, 5),
      new Inventory.Transaction<>(s2, 5),
      new Inventory.Transaction<>(s2, -5),
      new Inventory.Transaction<>(s2, 2),
      new Inventory.Transaction<>(s2, 5),
      new Inventory.Transaction<>(s2, -5));
    assertEquals(expectedSnackHistory, snackInv.getFullHistory());
    assertEquals(21, snackInv.getTotalReceived(s2));
    assertEquals(14, snackInv.getTotalSold(s2));
    assertEquals(7, snackInv.getItemQuantity(s2));
  }

  @Test
  public void testGenerics() {
    Inventory<InventoryItems.Material> materialInv = new InventoryImpl<>();
    Inventory<InventoryItems.Snack> snackInv = new InventoryImpl<>();

    InventoryItems.Material m1 = new InventoryItems.Material("oak wood", InventoryItems.MaterialType.WOOD);
    InventoryItems.Material m2 = new InventoryItems.Material("low-carbon steel", InventoryItems.MaterialType.STEEL);
    InventoryItems.Snack s1 = new InventoryItems.Snack("chocolate cookie", InventoryItems.SnackType.COOKIE);
    InventoryItems.Snack s2 = new InventoryItems.Snack("Peppermint candy", InventoryItems.SnackType.CANDY_CANE);

    //for empty inv
    //check Exceptions
    assertThrows(NoSuchElementException.class, () -> materialInv.renameItem(m1, m2));
    assertThrows(NoSuchElementException.class, () -> snackInv.renameItem(s1, s2));
    assertThrows(IndexOutOfBoundsException.class, () -> materialInv.correctTransactionQuantity(2, 4));
    assertThrows(IndexOutOfBoundsException.class, () -> snackInv.correctTransactionQuantity(2, 4));
    
    //shipments & purchases
    materialInv.addShipment(m1, 5);
    materialInv.addPurchase(m1, 2);
    snackInv.addShipment(s1, 7);
    snackInv.addPurchase(s1, 4);

    //rename & correct
    materialInv.renameItem(m1, m2);
    materialInv.correctTransactionQuantity(1, 1);
    snackInv.renameItem(s1, s2);
    snackInv.correctTransactionQuantity(1, 2);

    //expected histories
    List<Inventory.Transaction<InventoryItems.Material>> materialHistory = List.of(
      new Inventory.Transaction<>(m2, 5),
      new Inventory.Transaction<>(m2, -1));

    List<Inventory.Transaction<InventoryItems.Snack>> snackHistory = List.of(
      new Inventory.Transaction<>(s2, 7),
      new Inventory.Transaction<>(s2, -2));

    //check item quantity
    assertEquals(4, materialInv.getItemQuantity(m2));
    assertEquals(5, snackInv.getItemQuantity(s2));

    //check received and sold totals
    assertEquals(5, materialInv.getTotalReceived(m2));
    assertEquals(1, materialInv.getTotalSold(m2));
    assertEquals(7, snackInv.getTotalReceived(s2));
    assertEquals(2, snackInv.getTotalSold(s2));

    //check full history
    assertEquals(materialHistory, materialInv.getFullHistory());
    assertEquals(snackHistory, snackInv.getFullHistory());

    //check sizes
    assertEquals(2, materialInv.getFullHistorySize());
    assertEquals(2, snackInv.getFullHistorySize());

    //check getTransactionByIndex
    assertEquals(new Inventory.Transaction<>(m2, 5), materialInv.getTransactionByIndex(0));
    assertEquals(new Inventory.Transaction<>(s2, -2), snackInv.getTransactionByIndex(1));

    //check item history
    assertEquals(materialHistory, materialInv.getItemHistory(m2));
    assertEquals(snackHistory, snackInv.getItemHistory(s2));

    //check getItems with set
    assertEquals(Set.of(m2), materialInv.getItems());
    assertEquals(Set.of(s2), snackInv.getItems());

    //check all quantities
    assertEquals(Map.of(m2, 4), materialInv.getAllQuantities());
    assertEquals(Map.of(s2, 5), snackInv.getAllQuantities());

    //check ItemSummary
    assertEquals(new Inventory.ItemSummary<>(m2, 4, materialHistory), materialInv.getItemSummary(m2));
    assertEquals(new Inventory.ItemSummary<>(s2, 5, snackHistory), snackInv.getItemSummary(s2));
  }
}
