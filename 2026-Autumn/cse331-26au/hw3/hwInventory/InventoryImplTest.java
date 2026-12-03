import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.NoSuchElementException;

// Implementation-based tests for InventoryImpl.
//
// This file is optional. If you submit it, the autograder runs its tests on
// your InventoryImpl, and like your spec tests, they must all pass.
//
// If you would like to test behavior of your implementation that is not
// required by the specification, then you should test that behavior in this
// file.
//
// See the handout for more details about spec vs implementation-based testing.
public class InventoryImplTest {

    // (Optional) put implementation-specific tests here.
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
