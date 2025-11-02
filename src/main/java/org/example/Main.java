// src/main/java/org/example/Main.java
package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

/**
 * Main class to run the algorithms on a tasks.json file.
 */
public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.out.println("Usage: java org.example.Main <path_to_tasks.json>");
            return;
        }

        ObjectMapper mapper = new ObjectMapper();
        TaskGraph tg = mapper.readValue(new File(args[0]), TaskGraph.class);

        Graph g = new Graph(tg.n);
        for (TaskGraph.Edge e : tg.edges) {
            g.addEdge(e.u, e.v, e.w);
        }

        Metrics sccMetrics = new BasicMetrics();
        SCCFinder sccFinder = new SCCFinder();
        List<List<Integer>> sccs = sccFinder.findSCCs(g, sccMetrics);

        System.out.println("SCCs:");
        for (List<Integer> scc : sccs) {
            System.out.println(scc + " size: " + scc.size());
        }
        System.out.println("SCC Metrics: time " + sccMetrics.getTimeNs() + " ns, visits " + sccMetrics.getDfsVisits() + ", edges " + sccMetrics.getEdgesExamined());

        SCCFinder.CondensationResult condRes = sccFinder.buildCondensation(g, sccs);
        Graph cond = condRes.condGraph;

        Metrics topoMetrics = new BasicMetrics();
        TopoSorter topoSorter = new TopoSorter();
        List<Integer> topoSccs = topoSorter.topoSort(cond, topoMetrics);

        System.out.println("Topo order of SCCs: " + topoSccs);

        List<Integer> taskOrder = topoSorter.deriveTaskOrder(topoSccs, sccs);
        System.out.println("Derived task order: " + taskOrder);

        System.out.println("Topo Metrics: time " + topoMetrics.getTimeNs() + " ns, pushes " + topoMetrics.getQueuePushes() + ", pops " + topoMetrics.getQueuePops());

        // Map source to its SCC
        int sourceScc = condRes.componentId[tg.source];

        Metrics spMetrics = new BasicMetrics();
        DagPaths dagPaths = new DagPaths();
        DagPaths.PathsResult shortest = dagPaths.shortestPaths(cond, sourceScc, topoSccs, spMetrics);

        System.out.println("Shortest distances from source SCC " + sourceScc + ": " + Arrays.toString(shortest.dist));

        System.out.println("SP Metrics: time " + spMetrics.getTimeNs() + " ns, relaxations " + spMetrics.getRelaxations());

        Metrics lpMetrics = new BasicMetrics();
        DagPaths.PathsResult longest = dagPaths.longestPaths(cond, sourceScc, topoSccs, lpMetrics);

        DagPaths.CriticalPath crit = dagPaths.findCriticalPath(sourceScc, longest);
        if (crit != null) {
            System.out.println("Critical path length: " + crit.length);
            System.out.println("One critical path (SCC ids): " + crit.path);
        }

        System.out.println("LP Metrics: time " + lpMetrics.getTimeNs() + " ns, relaxations " + lpMetrics.getRelaxations());

        // Reconstruct one optimal (say shortest) path to some node, e.g., farthest
        int farthest = -1;
        int maxDist = Integer.MIN_VALUE;
        for (int i = 0; i < shortest.dist.length; i++) {
            if (shortest.dist[i] > maxDist && shortest.dist[i] != DagPaths.INF) {
                maxDist = shortest.dist[i];
                farthest = i;
            }
        }
        if (farthest != -1) {
            List<Integer> optPath = dagPaths.reconstructPath(shortest.prev, sourceScc, farthest);
            System.out.println("One optimal shortest path to " + farthest + ": " + optPath);
        }
    }
}