// src/main/java/org/example/SCCFinder.java
package org.example;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Stack;

/**
 * Finds Strongly Connected Components using Kosaraju's algorithm.
 */
public class SCCFinder {
    /**
     * Finds SCCs in the graph.
     * @param g the graph
     * @param metrics metrics collector
     * @return list of SCCs, each as list of vertices
     */
    public List<List<Integer>> findSCCs(Graph g, Metrics metrics) {
        metrics.startTime();

        Stack<Integer> stack = new Stack<>();
        boolean[] visited = new boolean[g.getN()];
        for (int i = 0; i < g.getN(); i++) {
            if (!visited[i]) {
                dfs1(g, i, visited, stack, metrics);
            }
        }

        Graph trans = g.transpose();

        Arrays.fill(visited, false);
        List<List<Integer>> sccs = new ArrayList<>();
        while (!stack.isEmpty()) {
            int u = stack.pop();
            if (!visited[u]) {
                List<Integer> component = new ArrayList<>();
                dfs2(trans, u, visited, component, metrics);
                sccs.add(component);
            }
        }

        metrics.endTime();
        return sccs;
    }

    private void dfs1(Graph g, int u, boolean[] visited, Stack<Integer> stack, Metrics metrics) {
        visited[u] = true;
        metrics.incDfsVisits();
        for (Graph.Edge e : g.getAdj(u)) {
            metrics.incEdgesExamined();
            if (!visited[e.to]) {
                dfs1(g, e.to, visited, stack, metrics);
            }
        }
        stack.push(u);
    }

    private void dfs2(Graph g, int u, boolean[] visited, List<Integer> component, Metrics metrics) {
        visited[u] = true;
        metrics.incDfsVisits();
        component.add(u);
        for (Graph.Edge e : g.getAdj(u)) {
            metrics.incEdgesExamined();
            if (!visited[e.to]) {
                dfs2(g, e.to, visited, component, metrics);
            }
        }
    }

    /**
     * Builds the condensation graph (DAG of SCCs).
     * @param g original graph
     * @param sccs list of SCCs
     * @return condensation graph, and componentId array (node -> scc index)
     */
    public CondensationResult buildCondensation(Graph g, List<List<Integer>> sccs) {
        int numSccs = sccs.size();
        Graph cond = new Graph(numSccs);

        int[] componentId = new int[g.getN()];
        for (int i = 0; i < numSccs; i++) {
            for (int node : sccs.get(i)) {
                componentId[node] = i;
            }
        }

        for (int u = 0; u < g.getN(); u++) {
            int sccU = componentId[u];
            for (Graph.Edge e : g.getAdj(u)) {
                int sccV = componentId[e.to];
                if (sccU != sccV) {
                    cond.addEdge(sccU, sccV, e.weight);
                }
            }
        }

        return new CondensationResult(cond, componentId, sccs);
    }

    public static class CondensationResult {
        public Graph condGraph;
        public int[] componentId;
        public List<List<Integer>> sccs;

        public CondensationResult(Graph condGraph, int[] componentId, List<List<Integer>> sccs) {
            this.condGraph = condGraph;
            this.componentId = componentId;
            this.sccs = sccs;
        }
    }
}