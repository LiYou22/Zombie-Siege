package core;

import java.util.*;

public class Graph {

    private LinkedList<Edge>[] adjLists;
    private int vertexCount;

    /* Initializes a graph with NUMVERTICES vertices and no Edges. */
    public Graph(int numVertices) {
        adjLists = (LinkedList<Edge>[]) new LinkedList[numVertices];
        for (int k = 0; k < numVertices; k++) {
            adjLists[k] = new LinkedList<Edge>();
        }
        vertexCount = numVertices;
    }

    /* Adds a directed Edge (V1, V2) to the graph. That is, adds an edge
       in ONE directions, from v1 to v2. */
    public void addEdge(int v1, int v2) {
        addEdge(v1, v2, 0);
    }

    /* Adds an undirected Edge (V1, V2) to the graph. That is, adds an edge
       in BOTH directions, from v1 to v2 and from v2 to v1. */
    public void addUndirectedEdge(int v1, int v2) {
        addUndirectedEdge(v1, v2, 0);
    }

    /* Adds a directed Edge (V1, V2) to the graph with weight WEIGHT. If the
       Edge already exists, replaces the current Edge with a new Edge with
       weight WEIGHT. */
    public void addEdge(int v1, int v2, int weight) {
        if (isAdjacent(v1, v2)) {
            for (Edge e : adjLists[v1]) {
                if (e.to == v2) {
                    e.weight = weight;
                    return;
                }
            }
        } else {
            adjLists[v1].add(new Edge(v1, v2, weight));
        }
    }

    /* Adds an undirected Edge (V1, V2) to the graph with weight WEIGHT. If the
       Edge already exists, replaces the current Edge with a new Edge with
       weight WEIGHT. */
    public void addUndirectedEdge(int v1, int v2, int weight) {
        if (isAdjacent(v1, v2)) {
            for (Edge e : adjLists[v1]) {
                if (e.to == v2) {
                    e.weight = weight;
                    break;
                }
            }
            for (Edge e : adjLists[v2]) {
                if (e.to == v1) {
                    e.weight = weight;
                    break;
                }
            }
        } else {
            adjLists[v1].add(new Edge(v1, v2, weight));
            adjLists[v2].add(new Edge(v2, v1, weight));
        }
    }

    /* Returns true if there exists an Edge from vertex FROM to vertex TO.
       Returns false otherwise. */
    public boolean isAdjacent(int from, int to) {
        for (Edge e : adjLists[from]) {
            if (e.to == to) {
                return true;
            }
        }
        return false;
    }

    /* Returns a list of all the vertices u such that the Edge (V, u)
       exists in the graph. */
    public List<Integer> neighbors(int v) {
        List<Integer> l = new LinkedList<>();
        for (Edge e : adjLists[v]) {
            l.add(e.to);
        }
        return l;
    }

    /* Returns the number of incoming Edges for vertex V. */
    public int inDegree(int v) {
        int count = 0;
        for (int i = 0; i < vertexCount; ++i) {
            if (isAdjacent(i, v)) {
                ++count;
            }
        }
        return count;
    }

    private class EdgeComparator implements Comparator<Edge> {
        @Override
        public int compare(Edge o1, Edge o2) {
            return o1.weight - o2.weight;
        }
    }

    /* Returns a list of the vertices that lie on the shortest path from start to stop. 
    If no such path exists, you should return an empty list. If START == STOP, returns a List with START. */
    public List<Integer> shortestPath(int start, int stop) {
        if (start == stop) {
            List<Integer> result = new LinkedList<>();
            result.add(start);
            return result;
        }
        int[] dist = new int[vertexCount];
        for (int i = 0; i < vertexCount; ++i) {
            dist[i] = Integer.MAX_VALUE;
        }
        dist[start] = 0;
        PriorityQueue<Edge> pq = new PriorityQueue<>(new EdgeComparator());
        HashSet<Integer> visited = new HashSet<>();
        HashMap<Integer, Integer> predecessor = new HashMap<>();
        pq.add(new Edge(start, start, 0));
        while (true) {
            Edge e = pq.poll();
            if (e == null) {
                break;
            }
            if (visited.contains(e.to)) {
                continue;
            }
            visited.add(e.to);
            predecessor.put(e.to, e.from);
            if (e.to == stop) {
                List<Integer> result = new LinkedList<>();
                result.add(0, stop);
                int traverse = predecessor.get(stop);
                while (traverse != start) {
                    result.add(0, traverse);
                    traverse = predecessor.get(traverse);
                }
                result.add(0, start);
                return result;
            }
            for (Edge edge : adjLists[e.to]) {
                int newWeight = edge.weight + dist[e.to];
                if (dist[edge.to] > newWeight) {
                    dist[edge.to] = newWeight;
                    pq.add(new Edge(edge.from, edge.to, newWeight));
                }
            }
        }
        return new LinkedList<>();
    }

    private class Edge {

        private int from;
        private int to;
        private int weight;

        Edge(int from, int to, int weight) {
            this.from = from;
            this.to = to;
            this.weight = weight;
        }

        public String toString() {
            return "(" + from + ", " + to + ", weight = " + weight + ")";
        }

        public int to() {
            return this.to;
        }

    }

}
