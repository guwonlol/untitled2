// src/main/java/org/example/DagPaths.java
package org.example;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Computes shortest and longest paths in a DAG.
 */
public class DagPaths {
     static final int INF = Integer.MAX_VALUE / 2;

    /**
     * Single-source shortest paths in DAG.
     * @param g DAG
     * @param source source node
     * @param topo topo order
     * @param metrics metrics
     * @return dist array, prev array for reconstruction
     */
    public PathsResult shortestPaths(Graph g, int source, List<Integer> topo, Metrics metrics) {
        metrics.startTime();

        int[] dist = new int[g.getN()];
        int[] prev = new int[g.getN()];
        Arrays.fill(dist, INF);
        Arrays.fill(prev, -1);
        dist[source] = 0;

        for (int u : topo) {
            if (dist[u] != INF) {
                for (Graph.Edge e : g.getAdj(u)) {
                    metrics.incRelaxations();
                    if (dist[e.to] > dist[u] + e.weight) {
                        dist[e.to] = dist[u] + e.weight;
                        prev[e.to] = u;
                    }
                }
            }
        }

        metrics.endTime();
        return new PathsResult(dist, prev);
    }

    /**
     * Longest paths in DAG from source.
     * @param g DAG
     * @param source source
     * @param topo topo
     * @param metrics metrics
     * @return dist (max), prev
     */
    public PathsResult longestPaths(Graph g, int source, List<Integer> topo, Metrics metrics) {
        metrics.startTime();

        int[] dist = new int[g.getN()];
        int[] prev = new int[g.getN()];
        Arrays.fill(dist, -INF);
        Arrays.fill(prev, -1);
        dist[source] = 0;

        for (int u : topo) {
            if (dist[u] != -INF) {
                for (Graph.Edge e : g.getAdj(u)) {
                    metrics.incRelaxations();
                    if (dist[e.to] < dist[u] + e.weight) {
                        dist[e.to] = dist[u] + e.weight;
                        prev[e.to] = u;
                    }
                }
            }
        }

        metrics.endTime();
        return new PathsResult(dist, prev);
    }

    /**
     * Reconstructs path from source to target using prev.
     * @param prev prev array
     * @param source source node
     * @param target target node
     * @return path list, from source to target
     */
    public List<Integer> reconstructPath(int[] prev, int source, int target) {
        List<Integer> path = new ArrayList<>();
        for (int at = target; at != -1; at = prev[at]) {
            path.add(0, at);
        }
        if (!path.isEmpty() && path.get(0) == source) {
            return path;
        }
        return null; // no path
    }

    /**
     * Finds the critical path (longest path) from source, to the node with max dist.
     * @param source source node
     * @param result longest paths result
     * @return path, length
     */
    public CriticalPath findCriticalPath(int source, PathsResult result) {
        int maxDist = -INF;
        int farthest = -1;
        for (int i = 0; i < result.dist.length; i++) {
            if (result.dist[i] > maxDist) {
                maxDist = result.dist[i];
                farthest = i;
            }
        }
        if (farthest == -1) {
            return null;
        }
        List<Integer> path = reconstructPath(result.prev, source, farthest);
        if (path == null) {
            return null;
        }
        return new CriticalPath(path, maxDist);
    }

    public static class PathsResult {
        public int[] dist;
        public int[] prev;

        public PathsResult(int[] dist, int[] prev) {
            this.dist = dist;
            this.prev = prev;
        }
    }

    public static class CriticalPath {
        public List<Integer> path;
        public int length;

        public CriticalPath(List<Integer> path, int length) {
            this.path = path;
            this.length = length;
        }
    }
}