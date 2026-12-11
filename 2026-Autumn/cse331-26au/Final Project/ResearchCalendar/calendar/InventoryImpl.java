package inventory;

/*
public class InventoryImpl<T> implements Inventory<T> {
  // TODO: copy in your implementation from the previous homework, then implement the
  // changes described in the handout.

  // Be careful not to overwrite the `package inventory;` line above when you
  // copy your old code in.

  // Your implementation must also contain a public zero
  // argument constructor that initializes the fields you
  // define for your inventory

   **
   * Creates an empty inventory
   *
  public InventoryImpl() {
    // TODO: Initialize your fields
  }
}
*/

import java.util.*;
// RI:
//  - history, totalShipped, totalPurchased are non-null
//  - Every Transaction<T> in history is non-null
//  - Every value in totalShipped and totalPurchased is non-null
//  - Each Transaction<T> has a non-null item and nonzero change
//  - For all 0 <= i < history.size and for each item, the sum of all the changes in
//    Transactions of history[0..i] (inclusive) is non-negative
//  - totalShipped and totalPurchased both contain exactly every item appearing in
//    history, including zero quantities
//  - for every item, totalShipped.get(item) is equal to the sum of all the positive
//    changes of that item in history
//  - for every item, totalPurchased.get(item) is equal to the sum of the absolute values
//    of every negative changes of that item in history
// AF: 
//  AF(this) = the inventory, where its full transaction history = this.history,
//             from oldest to newest.
public class InventoryImpl<T> implements Inventory<T> {
  // TODO: implement the Inventory interface here.

  // Your implementation must also contain a public zero
  // argument constructor that initializes the fields you
  // define for your inventory

  //items are compared using equals()
  private List<Transaction<T>> history;
  private Map<T, Integer> totalShipped;
  private Map<T, Integer> totalPurchased;

  private static final boolean SLOW_CHECKREP = false;

  /**
   * Creates an empty inventory
   */
  public InventoryImpl() {
    // Initialize fields
    history = new ArrayList<>();
    totalShipped = new HashMap<>();
    totalPurchased = new HashMap<>();
    checkRep();
  }

  //Generic with T item
  public void addShipment(T item, int quantity) {
    checkRep();
    // Defensive programming
    if (item == null) throw new IllegalArgumentException("item must be non-null!");
    if (quantity <= 0) throw new IllegalArgumentException("quantity must be strictly positive!");
    //add new Transaction object (shipment) with item, quantity
    history.add(new Transaction<T>(item, quantity));
    //add quantity to value if exists
    totalShipped.computeIfPresent(item, (key, val) -> val + quantity);
    //if not, add the item (new) to the map
    totalShipped.putIfAbsent(item, quantity);
    totalPurchased.putIfAbsent(item, 0);
    checkRep();
  }

  public void addPurchase(T item, int quantity) {
    checkRep();
    // Defensive programming
    if (item == null) throw new IllegalArgumentException("item must be non-null!");
    if (quantity <= 0) throw new IllegalArgumentException("quantity must be strictly positive!");
    
    //getItemQuantity throws NoSuchElementException
    if ((getItemQuantity(item) - quantity) < 0) throw new NotEnoughQuantityException("Not enough quantity of items available!");
    //add new Transaction object (purchase) with item, quantity
    history.add(new Transaction<T>(item, -quantity));
    //add quantity to value if exists
    totalPurchased.computeIfPresent(item, (key, val) -> val + quantity);
    //if not, add the item (new) to the map
    totalPurchased.putIfAbsent(item, quantity);
    totalShipped.putIfAbsent(item, 0);
    checkRep();
  }

  public int getItemQuantity(T item) {
    checkRep();
    // Defensive Programming
    if (item == null) throw new IllegalArgumentException("item must be non-null!");

    //throws if item not in history
    if (!totalShipped.containsKey(item)) throw new NoSuchElementException("Item does not exist in the inventory!");
    //return the total
    return totalShipped.get(item) - totalPurchased.get(item);
  }

  public List<Transaction<T>> getFullHistory() {
    checkRep();
    //Copy history so we don't get representation exposure
    return new ArrayList<>(history);
  }

  public List<Transaction<T>> getItemHistory(T item) {
    checkRep();
    // Defensive Programming
    if (item == null) throw new IllegalArgumentException("item must be non-null!");

    List<Transaction<T>> itemHistory = new ArrayList<>();
    //loop through history for the item history, also check if item is not in the inventory
    boolean doesItemExist = false;
    for (Transaction<T> t : history) {
      if (t.item().equals(item)) {
        doesItemExist = true;
        itemHistory.add(t);
      }
    }
    if (!doesItemExist) throw new NoSuchElementException("Item does not exist in the inventory!");
    return itemHistory;
  }

  public Set<T> getItems() {
    checkRep();
    //new HashSet to return
    Set<T> items = new HashSet<>();
    //add each item to the set
    for (Transaction<T> t : history) {
      //it's a set, so duplicates are automatically not added
      items.add(t.item());
    }
    return items;
  }

  public Map<T, Integer> getAllQuantities() {
    checkRep();
    //Make new HashMap to return
    Map<T, Integer> itemsMap = new HashMap<>();
    //loop through to add all the quantities
    for (Transaction<T> t : history) {
      if (itemsMap.containsKey(t.item())) {
        //get the current value of item in map and add the change
        Integer cur = itemsMap.get(t.item());
        itemsMap.put(t.item(), (cur + t.change()));
      } else {
        //add the key with the value of t.change() if the map does not have the item yet
        itemsMap.put(t.item(), t.change());
      }
    }
    return itemsMap;
  }

  public ItemSummary<T> getItemSummary(T item) {
    checkRep();
    // Defensive Programming
    if (item == null) throw new IllegalArgumentException("item must be non-null!");
    
    //Use getItemQuantity and getItemHistory, either throws NoSuchElementException
    return new ItemSummary<T>(item, getItemQuantity(item), getItemHistory(item));
  }

  //The new methods
  public void renameItem(T oldItem, T newItem) {
    checkRep();
    //Defensive Programming
    if (oldItem == null) throw new IllegalArgumentException("oldItem must be non-null!");
    if (newItem == null) throw new IllegalArgumentException("newItem must be non-null!");
    
    //throw if oldItem doesn't exist
    if (!totalPurchased.containsKey(oldItem)) throw new NoSuchElementException("Old Item doesn't exist in inventory!");

    //unchanged if both are equal
    if (!oldItem.equals(newItem)) {
      //replace all the history 
      for (int i=0;i<history.size();i++) {
        Transaction<T> t = history.get(i);
        if (t.item().equals(oldItem)) {
          history.set(i, new Transaction<T>(newItem, t.change()));
        }
      }
      //change the maps - check if newItem exists
      if (!totalShipped.containsKey(newItem)) {
        totalShipped.put(newItem, 0);
        totalPurchased.put(newItem, 0);
      }
      //move all the quantities to the newItem
      totalShipped.compute(newItem, (key, val) -> val + totalShipped.get(oldItem));
      totalPurchased.compute(newItem, (key, val) -> val + totalPurchased.get(oldItem));
      //remove oldItem from maps
      totalShipped.remove(oldItem);
      totalPurchased.remove(oldItem);
    }
    checkRep();
  }

  public void correctTransactionQuantity(int index, int quantity) {
    checkRep();
    //Defensive Programming
    if (quantity <= 0) throw new IllegalArgumentException("quantity should be strictly positive!");
    //index out of bounds
    if (index < 0 || index >= history.size()) throw new IndexOutOfBoundsException("Index must be valid! (Out of Bounds)");
    //if the transaction is a shipment, than item can't go negative / or if the purchase's quantity goes lower
    int oldChange = history.get(index).change();
    T item = history.get(index).item();

    //loop through the history for NotEnoughQuantityException
    int total = 0;
    for (int i = 0; i < index; i++) {
      if (history.get(i).item().equals(item)) {
        total += history.get(i).change();
      }
    }
    if (oldChange > 0) {
      total += quantity;
    } else {
      total -= quantity;
    }
    if (total < 0) throw new NotEnoughQuantityException("The item's quantity is negative at index: "+index);
    for (int i = index+1; i < history.size(); i++) {
      if (history.get(i).item().equals(item)) {
        total += history.get(i).change();
      }
      if (total < 0) throw new NotEnoughQuantityException("The item's quantity is negative at index: "+i);
    }
    //if all passes, actually change the quantity & the maps
    if (oldChange > 0) {
      history.set(index, new Transaction<T>(item, quantity));
      totalShipped.compute(item, (key, val) -> val - oldChange + quantity);
    } else {
      history.set(index, new Transaction<T>(item, -quantity));
      totalPurchased.compute(item, (key, val) -> val + oldChange + quantity);
    }
    checkRep();
  }

  public int getTotalReceived(T item) {
    checkRep();
    //Defensive Programming
    if (item == null) throw new IllegalArgumentException("item must be non-null!");
    //throw if item does not exist
    if (!totalShipped.containsKey(item)) throw new NoSuchElementException("Item is not in the Inventory");

    return totalShipped.get(item);
  }

  public int getTotalSold(T item) {
    checkRep();
    //Defensive Programming
    if (item == null) throw new IllegalArgumentException("item must be non-null!");
    //throw if item does not exist
    if (!totalPurchased.containsKey(item)) throw new NoSuchElementException("Item is not in the Inventory");

    return totalPurchased.get(item);
  }

  public int getFullHistorySize() {
    return history.size();
  }

  public Transaction<T> getTransactionByIndex(int index) {
    //Defensive Programming
    if (index < 0 || index >= getFullHistorySize()) throw new IllegalArgumentException("index must be satisfy 0 <= index < getFullHistorySize()!");

    return history.get(index);
  }

  //Check RI!!
  private void checkRep() {
    // history, totalShipped, totalPurchased are non-null
    if (history == null) throw new AssertionError("RI violated: history list cannot be null");
    if (totalShipped == null) throw new AssertionError("RI violated: totalShipped list cannot be null");
    if (totalPurchased == null) throw new AssertionError("RI violated: totalPurchased list cannot be null");
    if (!SLOW_CHECKREP) return;
    //Make new HashMap to check quantities
    Map<T, Integer> itemsMap = new HashMap<>();
    Map<T, Integer> expectedShipped = new HashMap<>();
    Map<T, Integer> expectedPurchased = new HashMap<>();
    // Every value in totalShipped and totalPurchased is non-null
    if (totalShipped.containsValue(null)) throw new AssertionError("RI violated: totalShipped cannot contain null values");
    if (totalPurchased.containsValue(null)) throw new AssertionError("RI violated: totalPurchased cannot contain null values");
    for (Transaction<T> t : history) {
      // Every Transaction<T> in history is non-null
      if (t == null) throw new AssertionError("RI violated: Transactions cannot be null");
      // Each Transaction<T> has a non-null item and nonzero change
      if (t.item() == null)  throw new AssertionError("RI violated: the item cannot be null");
      if (t.change() == 0) throw new AssertionError("RI violated: change cannot be zero");

      // For all 0 <= i < history.size, the sum of all the changes in Transactions of 
      // history[0..i] (inclusive) is non-negative
      //change the values for each item!
      if (itemsMap.containsKey(t.item())) {
        //get the current value of item in map and add the change
        Integer cur = itemsMap.get(t.item());
        itemsMap.put(t.item(), (cur + t.change()));

        //check if the quantity is negative
        if ((cur + t.change()) < 0) throw new AssertionError("RI violated: the sum of an item cannot be negative ("+t.item()+")");
      } else {
        //add the key with the value of t.change() if the map does not have the item yet
        itemsMap.put(t.item(), t.change());

        //check if it is negative
        if (t.change() < 0) throw new AssertionError("RI violated: the first occurence of an item's change cannot be negative ("+t.item()+")");
      }

      // totalShipped and totalPurchased both contain exactly every item appearing in
      // history, including zero quantities
      expectedShipped.putIfAbsent(t.item(), 0);
      expectedPurchased.putIfAbsent(t.item(), 0);
      if (t.change() > 0) {
        // for every item, totalShipped.get(item) is equal to the sum of all the positive
        // changes of that item in history
        expectedShipped.compute(t.item(), (key, val) -> val + t.change());
      } else {
        // for every item, totalPurchased.get(item) is equal to the sum of the absolute values
        // of every negative changes of that item in history
        expectedPurchased.compute(t.item(), (key, val) -> val - t.change());
      }
    }
    // compare maps after the loop
    if (!expectedShipped.equals(totalShipped)) throw new AssertionError("RI violated: incorrect totalShipped");
    if (!expectedPurchased.equals(totalPurchased)) throw new AssertionError("RI violated: incorrect totalPurchased");
  }
}
