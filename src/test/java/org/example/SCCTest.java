// src/test/java/org/example/SCCTest.java
package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public class SCCTest {
    @Test
    public void testSimpleSCC() {
        Graph g = new Graph(3);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 2, 1);
        g.addEdge(2, 0, 1);

        SCCFinder finder = new SCCFinder();
        Metrics metrics = new BasicMetrics();
        List<List<Integer>> sccs = finder.findSCCs(g, metrics);

        assertEquals(1, sccs.size());
        assertEquals(3, sccs.get(0).size());
    }

    @Test
    public void testNoCycle() {
        Graph g = new Graph(3);
        g.addEdge(0, 1, 1);
        g.addEdge(0, 2, 1);

        SCCFinder finder = new SCCFinder();
        Metrics metrics = new BasicMetrics();
        List<List<Integer>> sccs = finder.findSCCs(g, metrics);

        assertEquals(3, sccs.size());
    }

    // More tests...
}