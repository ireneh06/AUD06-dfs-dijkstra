import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

class GraphDfsTest {

    private record Node(String name) implements MyVertex {
        @Override
        public String toString() {
            return name;
        }
    }

    private Graph graph;

    // Initial state: four vertices A to D (index 0 to 3), no edges
    @BeforeEach
    void setUp() {
        graph = new Graph(10);
        for (String name : new String[]{"A", "B", "C", "D"}) {
            graph.insertVertex(new Node(name));
        }
    }

    // ---------- components and connectivity ----------

    @Test
    void emptyGraphHasNoComponentsAndNoCycle() {
        Graph empty = new Graph(3);

        assertEquals(0, empty.getNumberOfComponents());
        assertFalse(empty.isConnected());
        assertFalse(empty.isCyclic());
    }

    @Test
    void singleVertexIsConnected() {
        Graph single = new Graph(1);
        single.insertVertex(new Node("A"));

        assertEquals(1, single.getNumberOfComponents());
        assertTrue(single.isConnected());
    }

    @Test
    void verticesWithoutEdgesAreSeparateComponents() {
        assertEquals(4, graph.getNumberOfComponents());
        assertFalse(graph.isConnected());
    }

    @Test
    void oneEdgeJoinsTwoComponents() {
        graph.insertEdge(0, 1, 1);

        assertEquals(3, graph.getNumberOfComponents());
    }

    @Test
    void pathThroughAllVerticesIsConnected() {
        graph.insertEdge(2, 3, 1);
        graph.insertEdge(1, 2, 1);
        graph.insertEdge(0, 1, 1);

        assertEquals(1, graph.getNumberOfComponents());
        assertTrue(graph.isConnected());
    }

    @Test
    void resultIsUpdatedAfterInsertingAnEdge() {
        graph.insertEdge(0, 1, 1);
        graph.insertEdge(2, 3, 1);
        assertFalse(graph.isConnected());

        graph.insertEdge(1, 2, 1);

        assertTrue(graph.isConnected());
    }

    // ---------- cycles ----------

    @Test
    void singleEdgeIsNoCycle() {
        graph.insertEdge(0, 1, 1);

        assertFalse(graph.isCyclic());
    }

    @Test
    void treeIsNotCyclic() {
        graph.insertEdge(0, 1, 1);
        graph.insertEdge(0, 2, 1);
        graph.insertEdge(0, 3, 1);

        assertFalse(graph.isCyclic());
    }

    @Test
    void triangleIsCyclic() {
        graph.insertEdge(0, 1, 1);
        graph.insertEdge(1, 2, 1);
        graph.insertEdge(2, 0, 1);

        assertTrue(graph.isCyclic());
    }

    @Test
    void selfLoopOnFirstVertexIsCyclic() {
        graph.insertEdge(0, 0, 1);

        assertTrue(graph.isCyclic());
    }

    @Test
    void cycleInSecondComponentIsFound() {
        Graph twoParts = new Graph(5);
        for (int i = 0; i < 5; i++) {
            twoParts.insertVertex(new Node("V" + i));
        }
        twoParts.insertEdge(0, 1, 1);
        twoParts.insertEdge(2, 3, 1);
        twoParts.insertEdge(3, 4, 1);
        twoParts.insertEdge(4, 2, 1);

        assertEquals(2, twoParts.getNumberOfComponents());
        assertTrue(twoParts.isCyclic());
    }

    @Test
    void repeatedCallsReturnTheSameResult() {
        graph.insertEdge(0, 1, 1);

        assertEquals(3, graph.getNumberOfComponents());
        assertEquals(3, graph.getNumberOfComponents());
        assertFalse(graph.isCyclic());
        assertFalse(graph.isCyclic());
    }

    // ---------- printComponents ----------

    @Test
    void printComponentsPrintsOneLinePerComponent() {
        graph.insertEdge(0, 2, 1);

        String[] lines = printedComponents().strip().split("\\R");

        assertEquals(3, lines.length);
        assertTrue(lines[0].contains("A") && lines[0].contains("C"));
        assertTrue(lines[1].contains("B"));
        assertTrue(lines[2].contains("D"));
    }

    @Test
    void squareIsCyclic() {
        // connect the four vertices to a ring
        graph.insertEdge(0,1, 1);
        graph.insertEdge(1,2,2);
        graph.insertEdge(2,3, 3);
        graph.insertEdge(0,3,4);
        assertTrue(graph.isCyclic());
    }

    @Test
    void selfLoopOnOtherVertexIsCyclic() {
        // a self-loop on a vertex which is not the start of the search
        graph.insertEdge(1,1,2);
        graph.insertEdge(0,1,2);
        assertTrue(graph.isCyclic());
    }

    // Runs printComponents() and returns everything it wrote to the console
    private String printedComponents() {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            graph.printComponents();
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }
}
