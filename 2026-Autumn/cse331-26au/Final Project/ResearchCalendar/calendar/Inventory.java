package inventory;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * A *mutable* inventory with history tracking, over items of type T.
 *
 * This is the Inventory ADT from Homework 3, extended. Build your
 * implementation on top of the InventoryImpl you wrote for Homework 3 instead of
 * starting over. Compared to Homework 3, this interface:
 *   - is generic: items have a type parameter T instead of always being Strings,
 *     so your InventoryImpl must be generic too;
 *   - adds the operations renameItem, correctTransactionQuantity,
 *     getTotalReceived, getTotalSold, getFullHistorySize, and
 *     getTransactionByIndex;
 *   - adds running time requirements to getItemQuantity, getTotalReceived, and
 *     getTotalSold.
 *
 * For example, a fruit stand that stocks apples and bananas might have the
 * following inventory:
 *     [(🍎, +10), (🍌, +20), (🍎, -10), (🍎, +25)]
 * In this example, there are two items, 🍎 and 🍌. The history is a list of
 * transactions, which either increases or decreases the quantity of a
 * particular item. In the above history, the fruit stand received a shipment of
 * 10 apples, then received 20 bananas, then sold 10 apples to a customer, then
 * received another shipment of 25 apples.
 *
 * We refer to transactions that increase the quantity as "shipments received"
 * or "shipments" for short, and we refer to transactions that decrease the
 * quantity as "customer purchases" or "purchases" for short.
 *
 * The history is *mostly* append only. However, it can be mutated in some
 * restricted ways, for example to correct errors in quantity and to rename items.
 * But no mutating operation changes the order of transactions in the history.
 *
 * Each item is a non-null value of type T. In the example above, we used the
 * Strings "🍎" and "🍌" (emojis are representable as Strings in Java), so T
 * was String, but any non-null value of any type T is allowed to be an item.
 * Two items are the same item exactly when they are equals(). T must have a
 * hashCode() consistent with equals(), and items must not be mutated while they
 * are in an inventory.
 *
 * The *quantity* associated with an item is the sum of its transactions. It is
 * an invariant of the inventory that at no point in the history was any item
 * quantity negative. In other words, you cannot sell what you don't have. This
 * holds after every operation, so an edit that would leave some item negative
 * partway through the history is rejected instead of recorded.
 *
 * You may assume no quantity ever grows large enough to overflow an int.
 *
 * An item with quantity 0 is different from an item that is not in the
 * inventory. An item with quantity 0 is one whose transactions sum to zero. But
 * an item that is not in the inventory at all is one that is not mentioned by
 * any transaction currently in the history. For example, if we append (🍌, -20)
 * to the example above, then 🍌 has quantity 0 but is still in the inventory
 * because it has transactions, whereas 🍊 is not in the inventory at all.
 *
 * Also note that if an item A is renamed to B, then A is no longer in the
 * inventory at all, since no transaction mentions A anymore.
 */
public interface Inventory<T> {
  /**
   * Records a shipment of an item arriving.
   *
   * @param item     the item that arrived, must be non-null
   * @param quantity how many units arrived, must be strictly positive
   * @modifies this
   * @effects appends (item, quantity) to the inventory history
   */
  public void addShipment(T item, int quantity);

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
  public void addPurchase(T item, int quantity);

  /**
   * Renames an item. This moves the entire history from the old name to the new
   * name. All transactions involving the old name keep their exact position in
   * the global history, but refer to the new name instead. If newItem is
   * already in the inventory, then this has the effect of merging the two
   * histories.
   *
   * @param oldItem the item to rename, must be non-null
   * @param newItem the name to give it, must be non-null
   * @modifies this
   * @effects replaces every transaction (oldItem, c) with (newItem, c),
   *          leaving the order of the history unchanged
   *
   * @throws NoSuchElementException if oldItem is not in the inventory
   */
  public void renameItem(T oldItem, T newItem);

  /**
   * Changes the quantity on a previously recorded transaction. A correction
   * is rejected if it would make some item's quantity negative at some point
   * in the history. A rejected correction leaves the inventory unchanged.
   *
   * Note that quantity is always passed as a positive number, even when the
   * transaction being corrected is a purchase, whose stored change is negative.
   * The direction of the transaction is taken from the transaction itself, not
   * from the sign of quantity. For example, starting from the history
   *     [(🍎, +10), (🍌, +20), (🍎, -10), (🍎, +25)]
   * suppose we discover that the customer purchase at index 2 was really for 6
   * apples, not 10. That transaction is stored as (🍎, -10), but we still pass
   * the positive quantity 6:
   *     correctTransactionQuantity(2, 6);
   * which leaves the history as
   *     [(🍎, +10), (🍌, +20), (🍎, -6), (🍎, +25)]
   * so 🍎 now has quantity 29 instead of 25.
   *
   * Changing the direction of a transaction is not supported: a shipment stays
   * a shipment and a purchase stays a purchase. There is no way to turn the
   * purchase at index 2 above into a shipment of 10 apples. In particular,
   *     correctTransactionQuantity(2, -10);
   * does not do that; it violates the requirement that quantity be strictly
   * positive, so its behavior is unspecified.
   *
   * @param index    the position in getFullHistory() of the transaction to
   *                 correct, must be a valid index
   * @param quantity how many units the transaction should record, must be
   *                 strictly positive
   * @modifies this
   * @effects replaces the transaction at index with one recording quantity
   *          units of the same item, in the same direction, leaving every
   *          other transaction and the order of the history unchanged
   *
   * @throws IndexOutOfBoundsException if index is not a valid index into
   *         getFullHistory()
   * @throws NotEnoughQuantityException if the correction would make some item's
   *         quantity negative at some point in the history
   */
  public void correctTransactionQuantity(int index, int quantity);

  /**
   * Returns the current quantity for an item. Guaranteed to be non-negative.
   * Must run in O(log n) time, where n is the number of items in the inventory.
   *
   * @param item the item to look up, must be non-null
   * @return the item's current quantity, i.e., the sum of all its transactions
   *
   * @throws NoSuchElementException if item is not in the inventory
   */
  public int getItemQuantity(T item);

  /**
   * Returns a count of the units received across all shipments for a given item.
   * Must run in O(log n) time, where n is the number of items in the inventory.
   *
   * @param item the item to look up, must be non-null
   * @return the sum of the changes of every shipment received for the item
   *
   * @throws NoSuchElementException if item is not in the inventory
   */
  public int getTotalReceived(T item);

  /**
   * Returns the total number of units ever sold to customers of a given item.
   * Returns 0 if the item is in the inventory but has never been sold.
   * Must run in O(log n) time, where n is the number of items in the inventory.
   *
   * @param item the item to look up, must be non-null
   * @return the sum of the magnitudes of every customer purchase of the item
   *
   * @throws NoSuchElementException if item is not in the inventory
   */
  public int getTotalSold(T item);

  /**
   * A single recorded change to an item's quantity. A positive change is a
   * shipment (inventory arriving), and a negative change is a purchase
   * (inventory leaving). The change cannot be 0.
   *
   * @param item the item this transaction affected; non-null
   * @param change the signed change in quantity; nonzero
   */
  public static record Transaction<T>(T item, int change) {}

  /**
   * Returns the full history of every transaction recorded, across all
   * items, oldest first.
   *
   * @return every transaction currently in the history, oldest first
   */
  public List<Transaction<T>> getFullHistory();

  /**
   * Gets the number of transactions in the full history.
   *
   * @return the size of the full history
   */
  public int getFullHistorySize();

  /**
   * Gets the transaction at the given index in the full history.
   *
   * @param index the index of the transaction to get,
   *        must satisfy 0 <= index < getFullHistorySize()
   * @return the transaction at the given index in the full history
   */
  public Transaction<T> getTransactionByIndex(int index);

  /**
   * Returns the history of transactions for a single item, oldest first.
   *
   * @param item the item to look up, must be non-null
   * @return the history of every transaction recorded for the item
   *
   * @throws NoSuchElementException if item is not in the inventory
   */
  public List<Transaction<T>> getItemHistory(T item);

  /**
   * Returns all items that have at least one transaction in the inventory's
   * history. Note that some of the items may have quantity zero.
   *
   * @return the set of items in this inventory
   */
  public Set<T> getItems();

  /**
   * Returns the quantity of every item. Note the items with quantity zero are
   * included if they have transactions in the history. All quantities are
   * non-negative.
   *
   * @return a map from each item to its current quantity
   */
  public Map<T, Integer> getAllQuantities();

  /**
   * A record representing one item's quantity and history.
   *
   * @param item     the item
   * @param quantity the item's current quantity
   * @param history  the item's transactions, oldest first
   */
  public static record ItemSummary<T>(T item, int quantity, List<Transaction<T>> history) {}

  /**
   * Returns the history and quantity for a single item.
   *
   * @param item the item to look up, must be non-null
   * @return an ItemSummary record for the given item
   *
   * @throws NoSuchElementException if item is not in the inventory
   */
  public ItemSummary<T> getItemSummary(T item);

  /**
   * Exception to throw when a purchase tries to sell more than the inventory contains.
   */
  public class NotEnoughQuantityException extends RuntimeException {
      public NotEnoughQuantityException(String message) {
          super(message);
      }
  }
}
