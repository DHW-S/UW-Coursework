package inventory;

/**
 * Inventory item types that can be stored in an Inventory.
 */
public final class InventoryItems {

  private InventoryItems() {}

  /**
   * A tool used in Santa's Workshop.
   *
   * @param name the name of the tool
   * @param type the type of tool
   */
  public record Tool(String name, ToolType type) implements InventoryItem {}

  /**
   * Categories of tools available in the workshop.
   */
  public enum ToolType {
    HAND_TOOL,
    POWER_TOOL,
    GARDEN_TOOL
  }

  /**
   * A raw material used to build presents in Santa's Workshop.
   *
   * @param name the name of the material
   * @param type the kind of material
   */
  public record Material(String name, MaterialType type) implements InventoryItem {}

  /**
   * Kinds of material available in the workshop.
   */
  public enum MaterialType {
    WOOD,
    STEEL,
    PAPER
  }

  /**
   * A snack available in Santa's Workshop (for the elves and Santa)
   *
   * @param name the name of the snack
   * @param type the kind of snack
   */
  public record Snack(String name, SnackType type) implements InventoryItem {}

  /**
   * Kinds of snack available in the workshop.
   */
  public enum SnackType {
    COOKIE,
    CANDY_CANE,
    MARSHMALLOW
  }
}
