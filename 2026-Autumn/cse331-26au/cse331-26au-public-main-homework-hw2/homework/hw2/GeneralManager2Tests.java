import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.Test;

public class GeneralManager2Tests {
    // Write your tests here.
    @Test
    void emptyScoutingReportTest() {
        // When the Scouting Report is empty
        List<GeneralManager2.Player> roster = List.of();
        assertEquals(roster, GeneralManager2.buildRoster(new GeneralManager2.Player[] {}, 0, 0));
    }
    
    @Test
    void noIterationTest() {
        // Skips while loop
        List<GeneralManager2.Player> roster = List.of();
        assertEquals(roster, GeneralManager2.buildRoster(new GeneralManager2.Player[] {GeneralManager2.Player.ARI}, 0, 15));
    }

    @Test
    void oneIterationTest() {
        // One while loop iteration, test the boundaries, too.
        List<GeneralManager2.Player> roster = List.of(GeneralManager2.Player.ARI);
        assertEquals(roster, GeneralManager2.buildRoster(new GeneralManager2.Player[] {GeneralManager2.Player.ARI}, 12, 24));
    }

    @Test
    void multipleIterationsTest() {
        // 3+ while loop iterations
        List<GeneralManager2.Player> roster = List.of(
            GeneralManager2.Player.YIHONG, 
            GeneralManager2.Player.OWEN, 
            GeneralManager2.Player.NAREN, 
            GeneralManager2.Player.KYLE, 
            GeneralManager2.Player.PRATIKA);
        assertEquals(roster, GeneralManager2.buildRoster(new GeneralManager2.Player[] {
            GeneralManager2.Player.ARI, 
            GeneralManager2.Player.EMILY, 
            GeneralManager2.Player.PRATIKA, 
            GeneralManager2.Player.KYLE, 
            GeneralManager2.Player.NAREN, 
            GeneralManager2.Player.OWEN, 
            GeneralManager2.Player.YIHONG}, 77, 110));
    }
}
