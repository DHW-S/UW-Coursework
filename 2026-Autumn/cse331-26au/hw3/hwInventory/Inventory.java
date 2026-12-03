import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * A *mutable* inventory with history tracking.
 *
 * For example, a potion ingredient shop that stocks eye of newt and toe of frog
 * might have the following inventory:
 *     [(👁️, +10), (🐸, +20), (👁️, -10), (👁️, +25)]
 * In this example, there are two items, 👁️ and 🐸. The history is a list of
 * transactions, which either increases or decreases the quantity of a
 * particular item. In the above history, the potion ingredient shop received a
 * shipment of 10 eye of newt, then received 20 toe of frog, then sold 10 eye of
 * newt to a customer, then received another shipment of 25 eye of newt.
 *
 * We refer to transactions that increase the quantity as "shipments received"
 * or "shipments" for short, and we refer to transactions that decrease the
 * quantity as "customer purchases" or "purchases" for short.
 *
 * Each item is a non-null String. In the example above, we used the Strings
 * "👁️" and "🐸" (emojis are representable as Strings in Java), but any non-null
 * String is allowed to be an item.
 *
 * The *quantity* associated with an item is the sum of its transactions. It is
 * an invariant of the inventory that at no point in the history was any item
 * quantity negative. In other words, you cannot sell what you don't have.
 *
 * You may assume no quantity ever grows large enough to overflow an int.
 *
 * An item with quantity 0 is different from an item that is not in the
 * inventory. An item with quantity 0 is one whose transactions sum to zero. But
 * an item that is not in the inventory at all is one that has never been
 * mentioned by any transaction. For example, if we append (🐸, -20) to the
 * example above, then 🐸 has quantity 0 but is still in the inventory because
 * it has transactions, whereas wing of bat 🦇 is not in the inventory at all.
 *
 * Changing a collection or map that a method returns, including the history
 * in an ItemSummary, does not change the inventory, and later changes to the
 * inventory do not change it.
 */
public interface Inventory {
  /**
   * Records a shipment of an item arriving.
   *
   * @param item     the item that arrived, must be non-null
   * @param quantity how many units arrived, must be strictly positive
   * @modifies this
   * @effects appends (item, quantity) to the inventory history
   */
  public void addShipment(String item, int quantity);

  /**
   * Records a customer purchase of an item.
   *
   * @param item     the item that was purchased, must be non-null
   * @param quantity how many units were purchased, must be strictly positive
   * @modifies this
   * @effects appends (item, -quantity) to the inventory history
   *
   * @throws NoSuchElementException if item is not in the inventory, and
   *     leaves the inventory unchanged
   * @throws NotEnoughQuantityException if quantity exceeds
   *     getItemQuantity(item), and leaves the inventory unchanged
   */
  public void addPurchase(String item, int quantity);

  /**
   * Returns the current quantity for an item. Guaranteed to be non-negative.
   *
   * @param item the item to look up, must be non-null
   * @return the item's current quantity, i.e., the sum of all its transactions
   *
   * @throws NoSuchElementException if item is not in the inventory
   */
  public int getItemQuantity(String item);

  /**
   * A single recorded change to an item's quantity. A positive change is a
   * shipment (inventory arriving), and a negative change is a purchase
   * (inventory leaving). The change cannot be 0.
   *
   * @param item the item this transaction affected; non-null
   * @param change the signed change in quantity; nonzero
   */
  public static record Transaction(String item, int change) {}

  /**
   * Returns the full history of every transaction recorded, across all
   * items, oldest first.
   *
   * @return the history of every transaction ever recorded by this inventory
   */
  public List<Transaction> getFullHistory();

  /**
   * Returns the history of transactions for a single item, oldest first.
   *
   * @param item the item to look up, must be non-null
   * @return the history of every transaction recorded for the item
   *
   * @throws NoSuchElementException if item is not in the inventory
   */
  public List<Transaction> getItemHistory(String item);

  /**
   * Returns all items that have at least one transaction in the inventory's
   * history. Note that some of the items may have quantity zero.
   *
   * @return the set of items in this inventory
   */
  public Set<String> getItems();

  /**
   * Returns the quantity of every item. Note the items with quantity zero are
   * included if they have transactions in the history. All quantities are
   * non-negative.
   *
   * @return a map from each item to its current quantity
   */
  public Map<String, Integer> getAllQuantities();

  /**
   * A record representing one item's quantity and history.
   *
   * @param item     the item
   * @param quantity the item's current quantity
   * @param history  the item's transactions, oldest first
   */
  public static record ItemSummary(String item, int quantity, List<Transaction> history) {}

  /**
   * Returns the history and quantity for a single item.
   *
   * @param item the item to look up, must be non-null
   * @return an ItemSummary record for the given item
   *
   * @throws NoSuchElementException if item is not in the inventory
   */
  public ItemSummary getItemSummary(String item);

  /**
   * Exception to throw when a purchase tries to sell more than the inventory contains.
   */
  public class NotEnoughQuantityException extends RuntimeException {
      public NotEnoughQuantityException(String message) {
          super(message);
      }
  }
}
