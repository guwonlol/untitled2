// src/main/java/org/example/TopoSorter.java
package org.example;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * Performs topological sort using Kahn's algorithm.
 */
public class TopoSorter {
    /**
     * Computes topological order.
     * @param g the DAG
     * @param metrics metrics
     * @return list of nodes in topo order
     * @throws IllegalArgumentException if cycle
     */
    public List<Integer> topoSort(Graph g, Metrics metrics) {
        metrics.startTime();

        int[] inDegree = new int[g.getN()];
        for (int u = 0; u < g.getN(); u++) {
            for (Graph.Edge e : g.getAdj(u)) {
                inDegree[e.to]++;
            }
        }

        Queue<Integer> queue = new ArrayDeque<>();
        for (int i = 0; i < g.getN(); i++) {
            if (inDegree[i] == 0) {
                queue.add(i);
                metrics.incQueuePushes();
            }
        }

        List<Integer> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            int u = queue.poll();
            metrics.incQueuePops();
            order.add(u);

            for (Graph.Edge e : g.getAdj(u)) {
                inDegree[e.to]--;
                if (inDegree[e.to] == 0) {
                    queue.add(e.to);
                    metrics.incQueuePushes();
                }
            }
        }

        if (order.size() != g.getN()) {
            throw new IllegalArgumentException("Graph has cycle");
        }

        metrics.endTime();
        return order;
    }

    /**
     * Derives order of original tasks from SCC topo.
     * @param topoSccs topo order of SCC ids
     * @param sccs list of SCCs
     * @return flattened list of original nodes
     */
    public List<Integer> deriveTaskOrder(List<Integer> topoSccs, List<List<Integer>> sccs) {
        List<Integer> taskOrder = new ArrayList<>();
        for (int sccId : topoSccs) {
            taskOrder.addAll(sccs.get(sccId));
        }
        return taskOrder;
    }
}