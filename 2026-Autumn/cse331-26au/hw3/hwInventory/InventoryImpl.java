import java.util.*;
// RI: for each of history's Transaction t: t.item must be a non-null String
//     and t.change must be a nonzero integer. For all 0 <= i < history.size(),
//     the total of all the change for each element of history[0 .. i+1] (exclusive at i+1) 
//     for Transactions that have the same name must be nonnegative. Any Transaction
//     in history cannot be null, history itself cannot be null.
// AF: AF(this) = the inventory, where the inventory's items are each unique String
//     from each transaction. For each item, its quantity is the sum of all the 
//     change of the transactions corresponding to its name. The history of each
//     transaction is kept in chronological order.
public class InventoryImpl implements Inventory {
  // TODO: implement the Inventory interface here.

  // Your implementation must also contain a public zero
  // argument constructor that initializes the fields you
  // define for your inventory

  private List<Transaction> history;

  /**
   * Creates an empty inventory
   */
  public InventoryImpl() {
    // Initialize fields
    history = new ArrayList<>();
    checkRep();
  }

  public void addShipment(String item, int quantity) {
    checkRep();
    // Defensive programming
    if (item == null) throw new IllegalArgumentException("item must be non-null!");
    if (quantity <= 0) throw new IllegalArgumentException("quantity must be strictly positive!");
    //add new Transaction object (shipment) with item, quantity
    history.add(new Transaction(item, quantity));
    checkRep();
  }

  public void addPurchase(String item, int quantity) {
    checkRep();
    // Defensive programming
    if (item == null) throw new IllegalArgumentException("item must be non-null!");
    if (quantity <= 0) throw new IllegalArgumentException("quantity must be strictly positive!");
    
    //getItemQuantity throws NoSuchElementException
    if ((getItemQuantity(item) - quantity) < 0) throw new NotEnoughQuantityException("Not enough quantity of items available!");
    //add new Transaction object (purchase) with item, quantity
    history.add(new Transaction(item, -quantity));
    checkRep();
  }

  public int getItemQuantity(String item) {
    checkRep();
    // Defensive Programming
    if (item == null) throw new IllegalArgumentException("item must be non-null!");

    //check if item is not in history and get the total
    boolean doesItemExist = false;
    int total = 0;
    for (Transaction t : history) {
        if (t.item().equals(item)) {
          doesItemExist = true;
          total += t.change();
        }
    }
    if (!doesItemExist) throw new NoSuchElementException("Item does not exist in the inventory!");
    return total;
  }

  public List<Transaction> getFullHistory() {
    checkRep();
    //Copy history so we don't get representation exposure
    return new ArrayList<>(history);
  }

  public List<Transaction> getItemHistory(String item) {
    checkRep();
    // Defensive Programming
    if (item == null) throw new IllegalArgumentException("item must be non-null!");

    List<Transaction> itemHistory = new ArrayList<>();
    //loop through history for the item history, also check if item is not in the inventory
    boolean doesItemExist = false;
    for (Transaction t : history) {
      if (t.item().equals(item)) {
        doesItemExist = true;
        itemHistory.add(t);
      }
    }
    if (!doesItemExist) throw new NoSuchElementException("Item does not exist in the inventory!");
    return itemHistory;
  }

  public Set<String> getItems() {
    checkRep();
    //new HashSet to return
    Set<String> items = new HashSet<>();
    //add each item to the set
    for (Transaction t : history) {
      //it's a set, so duplicates are automatically not added
      items.add(t.item());
    }
    return items;
  }

  public Map<String, Integer> getAllQuantities() {
    checkRep();
    //Make new HashMap to return
    Map<String, Integer> itemsMap = new HashMap<>();
    //loop through to add all the quantities
    for (Transaction t : history) {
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

  public ItemSummary getItemSummary(String item) {
    checkRep();
    // Defensive Programming
    if (item == null) throw new IllegalArgumentException("item must be non-null!");

    //Use getItemQuantity and getItemHistory, either throws NoSuchElementException
    return new ItemSummary(item, getItemQuantity(item), getItemHistory(item));
  }

  //Check RI!!
  private void checkRep() {
    if (history == null) throw new AssertionError("RI violated: history list cannot be null");
    //Make new HashMap to check quantities
    Map<String, Integer> itemsMap = new HashMap<>();
    for (Transaction t : history) {
      if (t == null) throw new AssertionError("RI violated: Transactions cannot be null");
      if (t.item() == null)  throw new AssertionError("RI violated: the item String cannot be null");
      if (t.change() == 0) throw new AssertionError("RI violated: change cannot be zero");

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
    }
  }
}
