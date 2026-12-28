import java.util.ArrayList;
import java.util.List;

public class Graph {
    private final ArrayList<Edge> edges;
    private final MyVertex[] nodes;
    private int numberVertices;

    private boolean[] visited;
    private List<List<Integer>> components;
    private boolean isCyclic = false;

    // Creates a new graph for a maximum of maxVertices nodes.
    public Graph(int maxVertices) {
        if(maxVertices <= 0)
            throw new IllegalArgumentException();
        edges = new ArrayList<>();
        nodes = new MyVertex[maxVertices];
        numberVertices = 0;
    }
    // Returns the number of inserted nodes.
    public int getNumberOfVertices() {
        return numberVertices;
    }
    // Returns an array of length getNumVertices() with all inserted nodes.
    public MyVertex[] getVertices() {
        MyVertex[] arr = new MyVertex[getNumberOfVertices()];
        System.arraycopy(nodes, 0, arr, 0, getNumberOfVertices());
        return arr;
    }
    // Inserts new node v into the graph and returns its index in the node array.
    // Null elements are not allowed (IllegalArgumentException) and an IndexOutOfBoundsException
    // is thrown if the maximum number of nodes allowed is exceeded.
    public int insertVertex(MyVertex v)
            throws IllegalArgumentException, IndexOutOfBoundsException {
        if(v == null)
            throw new IllegalArgumentException();
        if(getNumberOfVertices() == nodes.length)
            throw new IndexOutOfBoundsException();
        nodes[numberVertices] = v;
        return numberVertices++;
    }
    // Returns the weight of the edge between indices v1 and v2 if it exists,
    // otherwise -1. In case of unknown node indices an IllegalArgumentException is thrown.
    public int getEdgeWeight(int v1, int v2) throws IllegalArgumentException {
        checkIndices(v1,v2);

        for (Edge edge : edges) {
            if (edge.source == v1 && edge.destination == v2
                    || edge.destination == v1 && edge.source == v2) {
                return edge.weight;
            }
        }
        return -1;
    }
    // Inserts an undirected edge with weight weight between the nodes with indices v1
    // and v2. The method returns false if the edge already exists, otherwise true.
    // In case of unknown node indices an IllegalArgumentException is thrown.
    public boolean insertEdge (int v1, int v2, int weight)
            throws IllegalArgumentException {
        checkIndices(v1,v2);

        if(weight <0)
            throw new IllegalArgumentException();

        if(getEdgeWeight(v1,v2) != -1){
            return false;
        }
        Edge newEdge = new Edge(v1,v2,weight);
        edges.add(newEdge);
        return true;
    }
    // Returns an NxN adjacency matrix for this graph, where N = getNumVertices().
    // The matrix contains the weights of the edges (>=0).
    public int[][] getAdjacencyMatrix() {
        int nVertices = getNumberOfVertices();
        int[][] arr = new int[nVertices][nVertices];

        for(int i = 0; i<nVertices; i++){
            for(int j = 0; j<nVertices; j++){
                arr[i][j] = -1;
            }
        }
        for(Edge e: edges){
            arr[e.source][e.destination] = e.weight;
            arr[e.destination][e.source] = e.weight;
        }
        return arr;
    }
    // Returns an array of nodes which are adjacent to the node with index v.
    // If the node index v is unknown, an IllegalArgumentException is thrown.
    public MyVertex[] getAdjacentVertices(int v)
            throws IllegalArgumentException {
        if(v < 0 || v >= nodes.length || nodes[v] == null)
            throw new IllegalArgumentException();
        List<MyVertex> adjacentNodes = new ArrayList<>();
        for(Edge e: edges){
            if(e.source == v && !adjacentNodes.contains(nodes[e.destination]))
                adjacentNodes.add(nodes[e.destination]);
            if(e.destination == v && !adjacentNodes.contains(nodes[e.source]))
                adjacentNodes.add(nodes[e.source]);
        }
        return adjacentNodes.toArray(new MyVertex[0]);
    }

    private void checkIndices(int v1, int v2){
        if(v1 < 0 || v1 >= getNumberOfVertices() || v2 < 0 || v2 >= getNumberOfVertices())
            throw new IllegalArgumentException();
    }

    // Task 2:

    // Returns true if the graph is connected, otherwise false.
    public boolean isConnected() {
        depthFirstSearch();
        return components.size() == 1;
    }
    // Returns the number of components of the graph.
    public int getNumberOfComponents() {
        depthFirstSearch();
        return components.size();
    }
    // Outputs the nodes of all components (one line per component).
    public void printComponents() {
        depthFirstSearch();
        StringBuilder sb = new StringBuilder();
        for (List<Integer> comp : components){
            for (Integer integer : comp) {
                sb.append(nodes[integer].toString());
                sb.append(", ");
            }
            sb.append("\n");
        }
        System.out.println(sb.toString());
    }
    // Returns true if the graph contains cycles, otherwise false.
    public boolean isCyclic() {
        depthFirstSearch();
        return isCyclic;
    }

    private void depthFirstSearch(){
        visited = new boolean[getNumberOfVertices()];
        components = new ArrayList<>();
        List<Integer> comp;

        for (int i = 0; i<visited.length; i++) {
            if (!visited[i]) {
                comp = new ArrayList<>();
                // Pass -1 because there is no parent to the first node
                visit(i, -1, comp);
                components.add(comp);
            }
        }
    }

    private void visit(int v, int parent, List<Integer> comp){
        visited[v] = true;

        comp.add(v);
        for(Edge e: edges){
            if(e.source == v){
                if(!visited[e.destination])
                    visit(e.destination, v, comp);
                // Use parent to distinguish between cycle and connection
                else if(visited[e.destination]  && e.destination != parent)
                    isCyclic = true;
            }

            if(e.destination == v){
                if(!visited[e.source])
                    visit(e.source, v,comp);
                else if(visited[e.source] && e.source != parent)
                    isCyclic = true;
            }

        }
    }
}