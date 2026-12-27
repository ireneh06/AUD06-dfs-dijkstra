import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class GraphTest {
    
    private record Node(String name) implements MyVertex {
        @Override
        public String toString() {
            return name;
        }
    }

    private final MyVertex a = new Node("A");
    private final MyVertex b = new Node("B");
    private final MyVertex c = new Node("C");
    private Graph graph;

    // Initial state: three vertices (index 0 to 2), no edges, two free slots left
    @BeforeEach
    void setUp() {
        graph = new Graph(5);
        graph.insertVertex(a);
        graph.insertVertex(b);
        graph.insertVertex(c);
    }

    @Test
    void emptyGraphHasNoVertices() {
        Graph empty = new Graph(3);

        assertEquals(0, empty.getNumberOfVertices());
        assertEquals(0, empty.getVertices().length);
        assertEquals(0, empty.getAdjacencyMatrix().length);
    }

    @Test
    void insertVertexReturnsNextIndex() {
        assertEquals(3, graph.insertVertex(new Node("D")));
        assertEquals(4, graph.getNumberOfVertices());
    }

    @Test
    void insertVertexRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> graph.insertVertex(null));
        assertEquals(3, graph.getNumberOfVertices());
    }

    @Test
    void insertVertexRejectsVertexIfGraphIsFull() {
        graph.insertVertex(new Node("D"));
        graph.insertVertex(new Node("E"));

        assertThrows(IndexOutOfBoundsException.class, () -> graph.insertVertex(new Node("F")));
    }

    @Test
    void getVerticesReturnsInsertedVerticesInOrder() {
        assertArrayEquals(new MyVertex[]{a, b, c}, graph.getVertices());
    }

    @Test
    void getEdgeWeightWorksInBothDirections() {
        graph.insertEdge(0, 1, 7);

        assertEquals(7, graph.getEdgeWeight(0, 1));
        assertEquals(7, graph.getEdgeWeight(1, 0));
    }

    @Test
    void getEdgeWeightReturnsMinusOneWithoutEdge() {
        assertEquals(-1, graph.getEdgeWeight(0, 2));
    }

    @Test
    void getEdgeWeightRejectsUnknownIndices() {
        assertThrows(IllegalArgumentException.class, () -> graph.getEdgeWeight(-1, 0));
        // index 3 is within the array, but there is no vertex there
        assertThrows(IllegalArgumentException.class, () -> graph.getEdgeWeight(0, 3));
    }

    @Test
    void insertEdgeReturnsTrueForNewEdge() {
        assertTrue(graph.insertEdge(0, 1, 7));
    }

    @Test
    void insertEdgeReturnsFalseForExistingEdge() {
        graph.insertEdge(0, 1, 7);

        assertFalse(graph.insertEdge(0, 1, 7));
        assertFalse(graph.insertEdge(1, 0, 3));
        assertEquals(7, graph.getEdgeWeight(0, 1));
    }

    @Test
    void insertEdgeAcceptsWeightZero() {
        assertTrue(graph.insertEdge(0, 1, 0));
        assertEquals(0, graph.getEdgeWeight(0, 1));
    }

    @Test
    void insertEdgeRejectsNegativeWeight() {
        assertThrows(IllegalArgumentException.class, () -> graph.insertEdge(0, 1, -1));
        assertEquals(-1, graph.getEdgeWeight(0, 1));
    }

    @Test
    void insertEdgeRejectsUnknownIndices() {
        assertThrows(IllegalArgumentException.class, () -> graph.insertEdge(0, -1, 1));
        assertThrows(IllegalArgumentException.class, () -> graph.insertEdge(3, 0, 1));
        assertThrows(IllegalArgumentException.class, () -> graph.insertEdge(0, 100, 1));
    }

    @Test
    void adjacencyMatrixIsSymmetricWithMinusOneForMissingEdges() {
        graph.insertEdge(0, 1, 7);
        graph.insertEdge(1, 2, 0);

        int[][] expected = {
                {-1, 7, -1},
                {7, -1, 0},
                {-1, 0, -1}
        };
        assertArrayEquals(expected, graph.getAdjacencyMatrix());
    }

    @Test
    void getAdjacentVerticesReturnsAllNeighbours() {
        graph.insertEdge(0, 1, 1);
        graph.insertEdge(2, 1, 1);

        assertArrayEquals(new MyVertex[]{a, c}, graph.getAdjacentVertices(1));
        assertArrayEquals(new MyVertex[]{b}, graph.getAdjacentVertices(0));
    }

    @Test
    void getAdjacentVerticesReturnsEmptyArrayForIsolatedVertex() {
        assertEquals(0, graph.getAdjacentVertices(2).length);
    }

    @Test
    void selfLoopListsVertexOnce() {
        graph.insertEdge(0, 0, 4);

        assertArrayEquals(new MyVertex[]{a}, graph.getAdjacentVertices(0));
    }

    @Test
    void getAdjacentVerticesRejectsUnknownIndex() {
        assertThrows(IllegalArgumentException.class, () -> graph.getAdjacentVertices(-1));
        assertThrows(IllegalArgumentException.class, () -> graph.getAdjacentVertices(3));
        assertThrows(IllegalArgumentException.class, () -> graph.getAdjacentVertices(100));
    }
}
