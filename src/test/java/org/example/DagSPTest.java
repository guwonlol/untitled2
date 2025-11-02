// src/test/java/org/example/DagSPTest.java
package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

public class DagSPTest {
    @Test
    public void testShortest() {
        Graph g = new Graph(3);
        g.addEdge(0, 1, 2);
        g.addEdge(0, 2, 5);
        g.addEdge(1, 2, 1);

        List<Integer> topo = Arrays.asList(0, 1, 2);

        DagPaths paths = new DagPaths();
        Metrics metrics = new BasicMetrics();
        DagPaths.PathsResult res = paths.shortestPaths(g, 0, topo, metrics);

        assertArrayEquals(new int[]{0, 2, 3}, res.dist);
    }

    @Test
    public void testLongest() {
        Graph g = new Graph(3);
        g.addEdge(0, 1, 2);
        g.addEdge(0, 2, 5);
        g.addEdge(1, 2, 1);

        List<Integer> topo = Arrays.asList(0, 1, 2);

        DagPaths paths = new DagPaths();
        Metrics metrics = new BasicMetrics();
        DagPaths.PathsResult res = paths.longestPaths(g, 0, topo, metrics);

        assertArrayEquals(new int[]{0, 2, 5}, res.dist);
    }

    // More tests...
}