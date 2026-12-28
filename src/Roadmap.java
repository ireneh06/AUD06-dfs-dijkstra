import java.util.*;

public class Roadmap extends Graph {

    // Creates a new timetable for the maximum number of maxStations at stations.
    public Roadmap(int maxStations) {
        super(maxStations);

    }
    // Returns (or outputs) the shortest paths from the station "from" to all reachable destinations.
    public void printShortestDistances(int from)
    {
        MyVertex[] stationList = getVertices();
        if(from < 0 || from >= getNumberOfVertices())
            throw new IllegalArgumentException();

        List<Integer> d = dijkstra(this, from);
        System.out.println("from " + stationList[from].toString());
        for(int i = 0; i< getNumberOfVertices(); i++){
            if(d.get(i) < Integer.MAX_VALUE)
                System.out.println("  to " + stationList[i].toString() + ": " + d.get(i) + "km");
        }
    }

    private static List<Integer> dijkstra(Graph g, int current){
        Map<Integer,Integer> q = new HashMap<>();
        List<Integer> d = new ArrayList<>();

        for(int i = 0; i<g.getNumberOfVertices(); i++){
            if(i == current){
                d.add(0);
            }
            else{
                d.add(Integer.MAX_VALUE);
            }
            q.put(i, d.get(i));
        }

        int[][] adjacent = g.getAdjacencyMatrix();

        while (!q.isEmpty()){
            // Get key of minimum distance node
            int u = q.entrySet().stream()
                    .min(Map.Entry.comparingByValue())
                    .orElseThrow()
                    .getKey();
            q.remove(u);

            // Skip not reachable nodes
            if(d.get(u) == Integer.MAX_VALUE)
                continue;
            for(int j = 0; j < adjacent.length; j++){
                int newDistance = d.get(u)+adjacent[u][j];
                // -1 in the matrix means no edge
                if(adjacent[u][j] >= 0 && d.get(j) > newDistance){
                    q.put(j, newDistance);
                    d.set(j, newDistance);
                }
            }
        }
        return d;
    }
}