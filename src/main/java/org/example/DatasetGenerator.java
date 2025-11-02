// src/main/java/org/example/DatasetGenerator.java
package org.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Generates 9 dataset JSON files.
 */
public class DatasetGenerator {
    private static final Random rand = new Random(42); // seeded for reproducibility
    private static final String DATA_DIR = "data/";
    private static final int MIN_W = 1;
    private static final int MAX_W = 10;

    public static void main(String[] args) throws IOException {
        new File(DATA_DIR).mkdirs();

        // Small: 6-10 nodes
        generateAndSave("small1_dag_sparse", generateDAG(6, 8)); // DAG sparse
        generateAndSave("small2_cyclic_dense", generateCyclic(8, 20)); // cyclic dense
        generateAndSave("small3_multi_scc", generateMultiSCC(10, 3)); // multi SCC

        // Medium: 10-20
        generateAndSave("medium1_dag_dense", generateDAG(12, 50));
        generateAndSave("medium2_cyclic_sparse", generateCyclic(15, 20));
        generateAndSave("medium3_multi_scc", generateMultiSCC(18, 4));

        // Large: 20-50
        generateAndSave("large1_dag_sparse", generateDAG(25, 40));
        generateAndSave("large2_cyclic_dense", generateCyclic(35, 300));
        generateAndSave("large3_multi_scc", generateMultiSCC(45, 5));
    }

    private static void generateAndSave(String name, TaskGraph graph) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        mapper.writeValue(new File(DATA_DIR + name + ".json"), graph);
    }

    private static TaskGraph createGraph(int n, List<TaskGraph.Edge> edges) {
        TaskGraph g = new TaskGraph();
        g.directed = true;
        g.n = n;
        g.edges = edges;
        g.source = rand.nextInt(n);
        g.weight_model = "edge";
        return g;
    }

    // Generate DAG: nodes 0 to n-1, edges only to higher
    private static TaskGraph generateDAG(int n, int numEdges) {
        List<TaskGraph.Edge> edges = new ArrayList<>();
        for (int i = 0; i < numEdges; i++) {
            int u = rand.nextInt(n);
            int v = u + 1 + rand.nextInt(n - u);
            if (v >= n) v = n - 1;
            int w = MIN_W + rand.nextInt(MAX_W - MIN_W + 1);
            TaskGraph.Edge e = new TaskGraph.Edge();
            e.u = u;
            e.v = v;
            e.w = w;
            edges.add(e);
        }
        return createGraph(n, edges);
    }

    // Generate cyclic: DAG + back edges
    private static TaskGraph generateCyclic(int n, int numEdges) {
        TaskGraph dag = generateDAG(n, numEdges / 2);
        for (int i = 0; i < numEdges / 2; i++) {
            int u = rand.nextInt(n);
            int v = rand.nextInt(n);
            if (u == v) continue;
            int w = MIN_W + rand.nextInt(MAX_W - MIN_W + 1);
            TaskGraph.Edge e = new TaskGraph.Edge();
            e.u = u;
            e.v = v;
            e.w = w;
            dag.edges.add(e);
        }
        return dag;
    }

    // Generate multiple SCCs: k SCCs, each strongly connected, connected in DAG
    private static TaskGraph generateMultiSCC(int n, int k) {
        List<TaskGraph.Edge> edges = new ArrayList<>();
        int sccSize = n / k;
        for (int s = 0; s < k; s++) {
            int start = s * sccSize;
            int end = (s == k - 1) ? n : (s + 1) * sccSize;
            // Make SCC strongly connected: cycle + random
            for (int i = start; i < end - 1; i++) {
                addEdge(edges, i, i + 1);
            }
            addEdge(edges, end - 1, start); // cycle
            for (int i = 0; i < (end - start) * 2; i++) { // dense within
                int u = start + rand.nextInt(end - start);
                int v = start + rand.nextInt(end - start);
                if (u != v) addEdge(edges, u, v);
            }
        }
        // Connect SCCs in chain
        for (int s = 0; s < k - 1; s++) {
            int u = s * sccSize + rand.nextInt(sccSize);
            int v = (s + 1) * sccSize + rand.nextInt(sccSize);
            addEdge(edges, u, v);
        }
        return createGraph(n, edges);
    }

    private static void addEdge(List<TaskGraph.Edge> edges, int u, int v) {
        TaskGraph.Edge e = new TaskGraph.Edge();
        e.u = u;
        e.v = v;
        e.w = MIN_W + rand.nextInt(MAX_W - MIN_W + 1);
        edges.add(e);
    }
}