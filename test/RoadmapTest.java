import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class RoadmapTest {

    private Roadmap map;
    private int wien;
    private int linz;
    private int graz;

    // Initial state: three stations, no connections
    @BeforeEach
    void setUp() {
        map = new Roadmap(10);
        wien = map.insertVertex(new Station("Wien"));
        linz = map.insertVertex(new Station("Linz"));
        graz = map.insertVertex(new Station("Graz"));
    }

    @Test
    void firstLineNamesTheStartStation() {
        String[] lines = printedDistances(wien).split("\\R");

        assertEquals("from Wien", lines[0]);
    }

    @Test
    void startStationHasDistanceZero() {
        assertTrue(printedDistances(wien).contains("  to Wien: 0km"));
    }

    @Test
    void directConnectionIsPrinted() {
        map.insertEdge(wien, linz, 200);

        assertTrue(printedDistances(wien).contains("  to Linz: 200km"));
    }

    @Test
    void indirectStationIsReachedViaAnotherStation() {
        map.insertEdge(wien, linz, 200);
        map.insertEdge(linz, graz, 220);

        assertTrue(printedDistances(wien).contains("  to Graz: 420km"));
    }

    @Test
    void shorterDetourBeatsLongDirectConnection() {
        map.insertEdge(wien, graz, 500);
        map.insertEdge(wien, linz, 100);
        map.insertEdge(linz, graz, 100);

        String output = printedDistances(wien);

        assertTrue(output.contains("  to Graz: 200km"));
        assertFalse(output.contains("500km"));
    }

    @Test
    void unreachableStationIsNotPrinted() {
        map.insertEdge(wien, linz, 200);

        assertFalse(printedDistances(wien).contains("Graz"));
    }

    @Test
    void connectionsWorkInBothDirections() {
        map.insertEdge(wien, linz, 200);

        assertTrue(printedDistances(linz).contains("  to Wien: 200km"));
    }

    @Test
    void invalidStartIndexThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> map.printShortestDistances(-1));
        assertThrows(IllegalArgumentException.class, () -> map.printShortestDistances(3));
    }

    @Test
    void connectionWithDistanceZero() {
        map.insertEdge(wien, linz, 0);
        map.insertEdge(linz,graz, 0);
        assertTrue(printedDistances(linz).contains("  to Wien: 0km"));
        assertTrue(printedDistances(linz).contains("  to Graz: 0km"));
    }

    @Test
    void startStationWithoutConnectionsPrintsOnlyItself() {
        assertTrue(printedDistances(linz).contains("from Linz"));
        assertEquals(2, printedDistances(linz).lines().count());
        assertFalse(printedDistances(linz).contains("Graz"));
        assertTrue(printedDistances(graz).contains("from Graz"));
        assertEquals(2, printedDistances(graz).lines().count());
    }

    @Test
    void startInTheMiddleOfALine() {
        map.insertEdge(graz, wien, 300);
        map.insertEdge(linz, wien, 200);
        assertTrue(printedDistances(wien).contains("  to Graz: 300km"));
        assertTrue(printedDistances(wien).contains("  to Linz: 200km"));
    }

    @Test
    void newShortcutChangesTheResult() {
        map.insertEdge(graz, wien, 300);
        assertTrue(printedDistances(wien).contains("  to Graz: 300km"));

        map.insertEdge(linz, wien, 100);
        map.insertEdge(linz, graz, 50);
        assertTrue(printedDistances(wien).contains("  to Graz: 150km"));
    }

    // Runs printShortestDistances() and returns everything it wrote to the console
    private String printedDistances(int from) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            map.printShortestDistances(from);
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }
}
