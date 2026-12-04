import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.Test;

public class GeneralManager1Tests {
    // Write your tests here.
    @Test
    void emptyScoutingReportTest() {
        // When the Scouting Report is empty
        List<GeneralManager1.Player> roster = List.of();
        assertEquals(roster, GeneralManager1.buildRoster(new GeneralManager1.Player[] {}, 0, 0));
    }

    @Test
    void noIterationTest() {
        // Skips while loop
        List<GeneralManager1.Player> roster = List.of();
        assertEquals(roster, GeneralManager1.buildRoster(new GeneralManager1.Player[] {GeneralManager1.Player.ARI}, 0, 15));
    }

    @Test
    void oneIterationTest() {
        // One while loop iteration, also test the boundaries
        List<GeneralManager1.Player> roster = List.of(GeneralManager1.Player.ARI);
        assertEquals(roster, GeneralManager1.buildRoster(new GeneralManager1.Player[] {GeneralManager1.Player.ARI}, 12, 24));
    }

    @Test
    void multipleIterationsTest() {
        // 3+ while loop iterations
        List<GeneralManager1.Player> roster = List.of(
            GeneralManager1.Player.ARI, 
            GeneralManager1.Player.EMILY, 
            GeneralManager1.Player.PRATIKA, 
            GeneralManager1.Player.KYLE, 
            GeneralManager1.Player.NAREN);
        assertEquals(roster, GeneralManager1.buildRoster(new GeneralManager1.Player[] {
            GeneralManager1.Player.ARI, 
            GeneralManager1.Player.EMILY, 
            GeneralManager1.Player.PRATIKA, 
            GeneralManager1.Player.KYLE, 
            GeneralManager1.Player.NAREN, 
            GeneralManager1.Player.OWEN, 
            GeneralManager1.Player.YIHONG}, 77, 110));
    }
}