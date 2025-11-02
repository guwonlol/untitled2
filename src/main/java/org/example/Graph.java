// src/main/java/org/example/Graph.java
package org.example;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a directed graph with weighted edges.
 */
public class Graph {
    private final int n;
    private final List<Edge>[] adj;

    public static class Edge {
        public int to;
        public int weight;

        public Edge(int to, int weight) {
            this.to = to;
            this.weight = weight;
        }
    }

    @SuppressWarnings("unchecked")
    public Graph(int n) {
        this.n = n;
        this.adj = new ArrayList[n];
        for (int i = 0; i < n; i++) {
            adj[i] = new ArrayList<>();
        }
    }

    public void addEdge(int from, int to, int weight) {
        adj[from].add(new Edge(to, weight));
    }

    public int getN() {
        return n;
    }

    public List<Edge> getAdj(int u) {
        return adj[u];
    }

    /**
     * Returns the transpose graph.
     */
    public Graph transpose() {
        Graph trans = new Graph(n);
        for (int u = 0; u < n; u++) {
            for (Edge e : adj[u]) {
                trans.addEdge(e.to, u, e.weight); // weight remains, though not used in SCC
            }
        }
        return trans;
    }
}