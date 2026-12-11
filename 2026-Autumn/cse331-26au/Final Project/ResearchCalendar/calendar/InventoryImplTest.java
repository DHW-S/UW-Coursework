package inventory;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Implementation-based tests for InventoryImpl.
//
// This file is *not* graded.
//
// It is optional and for your own use only. If you would like to test behavior
// of your implementation that is not required by the specification, then you
// should test that behavior in this file.
//
// See the handout for more details about spec vs implementation-based testing.
public class InventoryImplTest {

    // (Optional) put implementation-specific tests here for your own use.
    @Test
    public void testIllegalArgumentExceptions() {
    Inventory inv = new InventoryImpl();
    inv.addShipment("a", 3);
    //check addShipment
    assertThrows(IllegalArgumentException.class, () -> inv.addShipment(null, 5));
    assertThrows(IllegalArgumentException.class, () -> inv.addShipment("a", -5));

    //check addPurchase
    assertThrows(IllegalArgumentException.class, () -> inv.addPurchase(null, 5));
    assertThrows(IllegalArgumentException.class, () -> inv.addPurchase("a", -5));

    assertThrows(IllegalArgumentException.class, () -> inv.getItemQuantity(null));
    assertThrows(IllegalArgumentException.class, () -> inv.getItemHistory(null));
    assertThrows(IllegalArgumentException.class, () -> inv.getItemSummary(null));
    }
}
