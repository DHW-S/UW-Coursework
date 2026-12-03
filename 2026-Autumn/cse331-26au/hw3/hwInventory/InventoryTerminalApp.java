import java.util.*;

//import Inventory.NotEnoughQuantityException;

public class InventoryTerminalApp {
  final static String title = """
  ============================
  | Shop Inventory Dashboard |
  ============================
  """;
  final static String helpMessage = """
  Commands:
    ship <item> <qty>       Record a shipment arriving (increases item's quantity)
    buy <item> <qty>        Record a customer purchase (decreases item's quantity)
    quantity <item>         Show the current quantity of an ingredient
    history <item>          Show item's transaction history
    item <item>             Show item's quantity and history
    items                   List all known ingredients
    all                     Show current quantity of every ingredient
    log                     Show every transaction ever, in order
    help                    Show this message
    exit                    Quit the app
  """;

  public static void main(String[] args) {
    int count = 0;
    Scanner in = new Scanner(System.in);
    System.out.println(title);
    System.out.println(helpMessage);

    Inventory inv = new InventoryImpl();
    while (true) {
      System.out.print("> ");
      if (!in.hasNextLine()) {
        return;
      }
      String cmd = in.nextLine().trim();
      String[] cmdList = cmd.split("\\s+");
      switch (cmdList[0]) {
        case "ship":
          if (cmdList.length != 3) {
            System.out.println("Usage: ship <item> <qty>");
          } else {
            //parseInt
            int qty;
            try {
              qty = Integer.parseInt(cmdList[2]);
            } catch (NumberFormatException e) {
              System.out.println("Invalid Integer Format: "+cmdList[2]);
              break;
            }
            //addShipment
            try {
              inv.addShipment(cmdList[1], qty);
              System.out.println("Shipment Recorded: +"+qty+" (Now"+inv.getItemQuantity(cmdList[1])+")");
            } catch (IllegalArgumentException e) {
              System.out.println(e.getMessage());
              break;
            }
          }
          break;
        case "buy":
          if (cmdList.length != 3) {
            System.out.println("Usage: buy <item> <qty>");
          } else {
            //parseInt
            int qty;
            try {
              qty = Integer.parseInt(cmdList[2]);
            } catch (NumberFormatException e) {
              System.out.println("Invalid Integer Format: "+cmdList[2]);
              break;
            }
            //addPurchase
            try {
              inv.addPurchase(cmdList[1], qty);
              System.out.println("Purchase Recorded: -"+qty+" (Now"+inv.getItemQuantity(cmdList[1])+")");
            } catch (IllegalArgumentException e) {
              System.out.println(e.getMessage());
              break;
            } catch (Inventory.NotEnoughQuantityException e) {
              System.out.println(e.getMessage()+" Item: "+cmdList[1]);
              break;
            } catch (NoSuchElementException e) {
              System.out.println(e.getMessage()+" Item: "+cmdList[1]);
            }
          }
          break;
        case "quantity":
          if (cmdList.length != 2) {
            System.out.println("Usage: quantity <item>");
          } else {
            try {
              int tmp = inv.getItemQuantity(cmdList[1]);
              System.out.println(cmdList[1]+": "+tmp);
            } catch (IllegalArgumentException e) {
              System.out.println(e.getMessage());
              break;
            } catch (NoSuchElementException e) {
              System.out.println(e.getMessage()+" Item: "+cmdList[1]);
            }
          }
          break;
        case "history":
          if (cmdList.length != 2) {
            System.out.println("Usage: history <item>");
          } else {
            try {
              printTransactionHistory(inv.getItemHistory(cmdList[1]));
            } catch (IllegalArgumentException e) {
              System.out.println(e.getMessage());
              break;
            } catch (NoSuchElementException e) {
              System.out.println(e.getMessage()+" Item: "+cmdList[1]);
            }
          }
          break;
        case "item":
          if (cmdList.length != 2) {
            System.out.println("Usage: item <item>");
          } else {
            try {
              Inventory.ItemSummary itemSummary = inv.getItemSummary(cmdList[1]);
              System.out.println(itemSummary.item()+": "+itemSummary.quantity());
              printTransactionHistory(itemSummary.history());
            } catch (IllegalArgumentException e) {
              System.out.println(e.getMessage());
              break;
            } catch (NoSuchElementException e) {
              System.out.println(e.getMessage()+" Item: "+cmdList[1]);
            }
          }
          break;
        case "items":
          if (cmdList.length != 1) {
            System.out.println("Usage: items");
          } else {
            Set<String> items = inv.getItems();
            if (items.isEmpty()) {
              System.out.println("No items yet.");
              break;
            }
            String str = "Items: ";
            for (String s : items) {
              str = str+s+", ";
            }
            System.out.println(str.substring(0, str.length()-2));
          }
          break;
        case "all":
          if (cmdList.length != 1) {
            System.out.println("Usage: all");
          } else {
            Map<String, Integer> itemsMap = inv.getAllQuantities();
            if (itemsMap.isEmpty()) {
              System.out.println("No items yet.");
              break;
            }
            for (Map.Entry<String, Integer> entry: itemsMap.entrySet()) {
              System.out.println(entry.getKey()+": "+entry.getValue());
            }
          }
          break;
        case "log":
          if (cmdList.length != 1) {
            System.out.println("Usage: log");
          } else {
            printTransactionHistory(inv.getFullHistory());
          }
          break;
        case "help":
          if (cmdList.length != 1) {
            System.out.println("Usage: help");
          } else {
            System.out.println(helpMessage);
          }
          break;
        case "exit":
          if (cmdList.length != 1) {
            System.out.println("Usage: exit");
          } else {
            System.out.println("Shutting Down...");
            return;
          }
          break;
        default: System.out.println("unknown command: " + cmd);
      }
    }
  }

  public static void printTransactionHistory(List<Inventory.Transaction> itemHistory) {
    int size = itemHistory.size();
    for (int i = 0; i < size; i++) {
      //Shipment or Purchase
      String str = "";
      int curChange = itemHistory.get(i).change();
      if (curChange < 0) {
        str = "Purchase of ";
      } else {
        str = "Shipment of ";
      }
      System.out.println((i+1)+". "+itemHistory.get(i).item()+": "+str+curChange);
    }
  }
}
