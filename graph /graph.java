
import java.util.*;

// It contains all the graph algorithms
// ref: https://takeuforward.org/strivers-a2z-dsa-course/strivers-a2z-dsa-course-sheet-2
public class graph {

    class traversal {
        // dfs algorithm
        List<Integer> dfs(int start, List<List<Integer>> adj, boolean[] visited, List<Integer> result) {
            visited[start] = true;
            for (int neighbor : adj.get(start)) {
                if (!visited[neighbor]) {
                    dfs(neighbor, adj, visited, result);
                }
            }

            result.add(start);
            return result;
        }

        // bfs algorithm
        List<Integer> bfs(int start, List<List<Integer>> adj, List<Integer> ans) {
            Queue<Integer> queue = new LinkedList<>();
            queue.add(start);

            while (!queue.isEmpty()) {
                int node = queue.poll();
                ans.add(node);
                for (int i : adj.get(node)) {
                    queue.add(i);
                }
            }

            return ans;
        }

    }

    class topoSort {
        // bfsTopoSort also know as khan's algorithm
        // topological sort is only applicable for DAG(Directed Acyclic Graph)
        // it is a linear ordering of the vertices of the graph such that for every
        // directed edge uv, vertex u comes before v in the ordering.
        List<Integer> topoSortBFS(int start, List<List<Integer>> adj, List<Integer> ans) {
            int[] inDegree = new int[adj.size()];
            for (int i = 0; i < adj.size(); i++) {
                for (int j : adj.get(i)) {
                    inDegree[j]++;
                }
            }
            Queue<Integer> queue = new LinkedList<>();
            for (int i = 0; i < adj.size(); i++) {
                if (inDegree[i] == 0) {
                    queue.add(i);
                }
            }
            while (!queue.isEmpty()) {
                int node = queue.poll();
                ans.add(node);
                for (int i : adj.get(node)) {
                    inDegree[i]--;
                    if (inDegree[i] == 0) {
                        queue.add(i);
                    }
                }
            }
            return ans;
        }

        Stack<Integer> topoSortDFS(int start, List<List<Integer>> adj, boolean[] visited, boolean[] inPath,
                Stack<Integer> st) {
            visited[start] = true;
            inPath[start] = true;
            for (int node : adj.get(start)) {
                if (!visited[node] && !inPath[node]) {
                    topoSortDFS(node, adj, visited, inPath, st);
                }
            }
            inPath[start] = false;
            st.push(start);
            return st;
        }

    }

    class shortestDistance {
        // dijkstra algorithm use to find the shortest path or distance from a source
        int[] dijkstraWithPQ(int sourceNode, List<List<int[]>> adj) {
            int[] distance = new int[adj.size()];
            Arrays.fill(distance, Integer.MAX_VALUE);

            distance[sourceNode] = 0;

            PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> {
                return Integer.compare(a[1], b[1]);
            });

            pq.add(new int[] { sourceNode, 0 });

            while (!pq.isEmpty()) {
                int[] current = pq.poll();
                int node = current[0];
                int dist = current[1];

                for (int[] neighbor : adj.get(node)) {
                    int neighborNode = neighbor[0];
                    int neighborWeight = neighbor[1];

                    if (distance[neighborNode] > dist + neighborWeight) {
                        distance[neighborNode] = dist + neighborWeight;
                        pq.add(new int[] { neighborNode, distance[neighborNode] });
                    }
                }

            }

            return distance;

        }

        class node implements Comparable<node> {
            int vertex;
            int distance;

            node(int vertex, int distance) {
                this.vertex = vertex;
                this.distance = distance;
            }

            @Override
            public int compareTo(node other) {

                if (this.distance != other.distance) {
                    return Integer.compare(this.distance, other.distance);
                }
                return Integer.compare(this.vertex, other.vertex);

            }

        }

        int[] dijkstraWithSet(int sourceNode, List<List<int[]>> graph) {
            TreeSet<node> set = new TreeSet<>();

            int[] dist = new int[graph.size()];

            Arrays.fill(dist, Integer.MAX_VALUE);
            dist[sourceNode] = 0;
            set.add(new node(sourceNode, 0));

            while (!set.isEmpty()) {
                int parentNode = set.first().vertex;
                int distance = set.first().distance;
                set.pollFirst();
                for (int[] edge : graph.get(parentNode)) {
                    int newDistance = distance + edge[1];
                    if (newDistance < dist[edge[0]]) {
                        set.remove(new node(edge[1], dist[edge[0]]));
                        dist[edge[0]] = newDistance;
                        set.add(new node(edge[0], newDistance));
                    }
                }
            }

            return dist;

        }

        // bellmanFordAlgorithms use to find the shortest distance from sources.
        // It also applicable for the negative edge weight, helps to detect the negative
        // cycle in graph.
        // we have use relaxing concept to find the distance ref:
        // https://takeuforward.org/data-structure/bellman-ford-algorithm-g-41/
        // ith relation provide ith node shorted distance from source.
        int[] bellmanFordAlgorithms(int sourceNode, List<List<Integer>> graph, int vertices) {
            int[] distance = new int[vertices];

            Arrays.fill(distance, Integer.MAX_VALUE);
            distance[sourceNode] = 0;

            // relax all edges vertices - 1 times
            for (int i = 0; i < vertices - 1; i++) {
                for (List<Integer> edge : graph) {
                    int u = edge.get(0);
                    int v = edge.get(1);
                    int wt = edge.get(2);
                    if (distance[u] != Integer.MAX_VALUE && distance[u] + wt < distance[v]) {
                        distance[v] = distance[u] + wt;
                    }
                }
            }

            // check for negative cycle
            for (List<Integer> edge : graph) {
                int u = edge.get(0);
                int v = edge.get(1);
                int wt = edge.get(2);
                if (distance[u] != Integer.MAX_VALUE && distance[u] + wt < distance[v]) {
                    return new int[] { -1 };
                }
            }

            return distance;

        }

        // floyd warshal algorithm helps to find the shortest distance from all the node
        // Concept of algorithm:
        // let consider k is intermediate point between u and v
        // distance[u-v] = distance from u to k + distance k to v
        int[][] floydWarshalAlgorithm(int source, List<List<Integer>> graph, int vertices) {
            int[][] distanceMetrics = new int[vertices][vertices];

            // Initialize distance matrix
            for (int i = 0; i < vertices; i++) {
                Arrays.fill(distanceMetrics[i], Integer.MAX_VALUE);
                distanceMetrics[i][i] = 0; // Distance from vertex to itself is 0
            }

            // Fill in direct edges from the graph
            for (List<Integer> edge : graph) {
                int u = edge.get(0);
                int v = edge.get(1);
                int weight = edge.get(2);
                distanceMetrics[u][v] = weight;
            }

            // Floyd-Warshall algorithm: consider all vertices as intermediate points
            for (int k = 0; k < vertices; k++) {
                for (int i = 0; i < vertices; i++) {
                    for (int j = 0; j < vertices; j++) {
                        // Check if path through vertex k is shorter
                        if (distanceMetrics[i][k] != Integer.MAX_VALUE &&
                                distanceMetrics[k][j] != Integer.MAX_VALUE &&
                                distanceMetrics[i][k] + distanceMetrics[k][j] < distanceMetrics[i][j]) {
                            distanceMetrics[i][j] = distanceMetrics[i][k] + distanceMetrics[k][j];
                        }
                    }
                }
            }

            return distanceMetrics;
        }

    }

    // MST Minimum spanning tries
    // If graph has nth node then graph contains n-1th edges
    // ref:
    // https://takeuforward.org/data-structure/prims-algorithm-minimum-spanning-tree-c-and-java-g-45/
    class MST {

        // prims algorithms help to find the MST for graph
        private int prim(List<List<Integer>>[] graph, int source) {

            int pathSum = 0; // hold the sum of all edges
            boolean[] visited = new boolean[graph.length];

            visited[source] = true;
            PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> {
                return a[0] - b[0];
            });

            pq.add(new int[] { 0, 0 });
            while (!pq.isEmpty()) {
                int[] node = pq.poll();

                for (List<Integer> edge : graph[node[1]]) {
                    // if node not visited then consider it and add into PQ.
                    if (!visited[edge.get(0)]) {
                        pathSum += edge.get(1);
                        pq.add(new int[] { node[0] + edge.get(1), edge.get(0) });
                    }
                }
            }
            return pathSum;

        }

        // Disjoint data structure
        class disjointSet {
            int[] parent;
            int[] size;
            int[] rank;

            disjointSet(int nodeCount) {

                parent = new int[nodeCount];
                size = new int[nodeCount];
                rank = new int[nodeCount];

                for (int i = 0; i < nodeCount; i++) {
                    parent[i] = i;
                    rank[i] = 0;
                    size[i] = 1;
                }

            }

            int findByParent(int node) {
                if (parent[node] == node) {
                    return node;
                }

                parent[node] = findByParent(parent[node]);
                return parent[node];

            }

            void rank(int u, int v) {
                int pu = findByParent(u);
                int pv = findByParent(v);

                if (pu == pv)
                    return;

                if (rank[pu] > rank[pv]) {
                    parent[pv] = parent[pu];
                } else if (rank[pv] < rank[pu]) {
                    parent[pu] = parent[pv];
                } else {
                    parent[pu] = parent[pv];
                    rank[pu] += 1;
                }

            }

            void size(int u, int v) {
                int pu = findByParent(u);
                int pv = findByParent(v);

                if (size[pu] > size[pv]) {
                    parent[pv] = parent[pu];
                    size[pv] += size[pu];
                } else {
                    parent[pu] = parent[pv];
                    size[pu] += size[pv];
                }

            }
        }

        private int kruskal(List<List<Integer>> edges, int vertices) {
            int pathSum = 0;
            disjointSet dSet = new disjointSet(vertices);

            // Sort edges by weight in ascending order
            Collections.sort(edges, (a, b) -> Integer.compare(a.get(2), b.get(2)));

            for (List<Integer> edge : edges) {
                int uParent = dSet.findByParent(edge.get(0));
                int vParent = dSet.findByParent(edge.get(1));

                if (uParent != vParent) {
                    dSet.rank(edge.get(0), edge.get(1));
                    pathSum += edge.get(2);
                }
            }
            return pathSum;
        }

    }

    class bridge {

        // Tarjan's algorithm to find bridges in an undirected graph
        // A bridge is an edge whose removal increases the number of connected
        // components
        List<List<Integer>> findBridges(List<List<Integer>> adj, int vertices) {
            List<List<Integer>> bridges = new ArrayList<>();
            int[] discovery = new int[vertices];
            int[] low = new int[vertices];
            boolean[] visited = new boolean[vertices];
            int[] time = { 0 };

            // Initialize arrays
            Arrays.fill(discovery, -1);
            Arrays.fill(low, -1);

            // DFS for each unvisited vertex
            for (int i = 0; i < vertices; i++) {
                if (!visited[i]) {
                    dfsBridges(i, -1, adj, discovery, low, visited, bridges, time);
                }
            }

            return bridges;
        }

        private void dfsBridges(int node, int parent, List<List<Integer>> adj,
                int[] discovery, int[] low, boolean[] visited,
                List<List<Integer>> bridges, int[] time) {
            visited[node] = true;
            discovery[node] = low[node] = time[0]++;

            for (int neighbor : adj.get(node)) {
                if (neighbor == parent)
                    continue; // Skip parent

                if (!visited[neighbor]) {
                    // Forward edge
                    dfsBridges(neighbor, node, adj, discovery, low, visited, bridges, time);
                    low[node] = Math.min(low[node], low[neighbor]);

                    // Check if this edge is a bridge
                    if (low[neighbor] > discovery[node]) {
                        bridges.add(Arrays.asList(node, neighbor));
                    }
                } else {
                    // Back edge
                    low[node] = Math.min(low[node], discovery[neighbor]);
                }
            }
        }

        // Find articulation points (cut vertices) in an undirected graph
        // An articulation point is a vertex whose removal increases the number of
        // connected components
        List<Integer> findArticulationPoints(List<List<Integer>> adj, int vertices) {
            List<Integer> articulationPoints = new ArrayList<>();
            int[] discovery = new int[vertices];
            int[] low = new int[vertices];
            boolean[] visited = new boolean[vertices];
            int[] time = { 0 };

            // Initialize arrays
            Arrays.fill(discovery, -1);
            Arrays.fill(low, -1);

            // DFS for each unvisited vertex
            for (int i = 0; i < vertices; i++) {
                if (!visited[i]) {
                    dfsArticulationPoints(i, -1, adj, discovery, low, visited, articulationPoints, time);
                }
            }

            return articulationPoints;
        }

        private void dfsArticulationPoints(int node, int parent, List<List<Integer>> adj,
                int[] discovery, int[] low, boolean[] visited,
                List<Integer> articulationPoints, int[] time) {
            visited[node] = true;
            discovery[node] = low[node] = time[0]++;
            int children = 0;

            for (int neighbor : adj.get(node)) {
                if (neighbor == parent)
                    continue; // Skip parent

                if (!visited[neighbor]) {
                    children++;
                    dfsArticulationPoints(neighbor, node, adj, discovery, low, visited, articulationPoints, time);
                    low[node] = Math.min(low[node], low[neighbor]);

                    // Check if this node is an articulation point
                    if (parent != -1 && low[neighbor] >= discovery[node]) {
                        if (!articulationPoints.contains(node)) {
                            articulationPoints.add(node);
                        }
                    }
                } else {
                    // Back edge
                    low[node] = Math.min(low[node], discovery[neighbor]);
                }
            }

            // Root node with more than one child is an articulation point
            if (parent == -1 && children > 1) {
                if (!articulationPoints.contains(node)) {
                    articulationPoints.add(node);
                }
            }
        }

        // Check if a graph is 2-edge connected (no bridges)
        boolean is2EdgeConnected(List<List<Integer>> adj, int vertices) {
            List<List<Integer>> bridges = findBridges(adj, vertices);
            return bridges.isEmpty();
        }

        // Check if a graph is 2-vertex connected (no articulation points)
        boolean is2VertexConnected(List<List<Integer>> adj, int vertices) {
            List<Integer> articulationPoints = findArticulationPoints(adj, vertices);
            return articulationPoints.isEmpty();
        }

        // Find strongly connected components using Tarjan's algorithm
        List<List<Integer>> findStronglyConnectedComponents(List<List<Integer>> adj, int vertices) {
            List<List<Integer>> sccs = new ArrayList<>();
            int[] discovery = new int[vertices];
            int[] low = new int[vertices];
            boolean[] visited = new boolean[vertices];
            boolean[] inStack = new boolean[vertices];
            Stack<Integer> stack = new Stack<>();
            int[] time = { 0 };

            // Initialize arrays
            Arrays.fill(discovery, -1);
            Arrays.fill(low, -1);

            // DFS for each unvisited vertex
            for (int i = 0; i < vertices; i++) {
                if (!visited[i]) {
                    dfsSCC(i, adj, discovery, low, visited, inStack, stack, sccs, time);
                }
            }

            return sccs;
        }

        private void dfsSCC(int node, List<List<Integer>> adj,
                int[] discovery, int[] low, boolean[] visited,
                boolean[] inStack, Stack<Integer> stack,
                List<List<Integer>> sccs, int[] time) {
            visited[node] = true;
            inStack[node] = true;
            discovery[node] = low[node] = time[0]++;
            stack.push(node);

            for (int neighbor : adj.get(node)) {
                if (!visited[neighbor]) {
                    dfsSCC(neighbor, adj, discovery, low, visited, inStack, stack, sccs, time);
                    low[node] = Math.min(low[node], low[neighbor]);
                } else if (inStack[neighbor]) {
                    // Back edge to a node in the current stack
                    low[node] = Math.min(low[node], discovery[neighbor]);
                }
            }

            // If this is the root of an SCC
            if (low[node] == discovery[node]) {
                List<Integer> scc = new ArrayList<>();
                int popped;
                do {
                    popped = stack.pop();
                    inStack[popped] = false;
                    scc.add(popped);
                } while (popped != node);
                sccs.add(scc);
            }
        }
    }

}
