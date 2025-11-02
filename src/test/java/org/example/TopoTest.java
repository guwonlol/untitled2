// src/test/java/org/example/TopoTest.java
package org.example;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public class TopoTest {
    @Test
    public void testSimpleDAG() {
        Graph g = new Graph(3);
        g.addEdge(0, 1, 1);
        g.addEdge(0, 2, 1);

        TopoSorter sorter = new TopoSorter();
        Metrics metrics = new BasicMetrics();
        List<Integer> order = sorter.topoSort(g, metrics);

        assertEquals(0, order.get(0).intValue());
        assertTrue(order.contains(1));
        assertTrue(order.contains(2));
    }

    @Test
    public void testCycle() {
        Graph g = new Graph(2);
        g.addEdge(0, 1, 1);
        g.addEdge(1, 0, 1);

        TopoSorter sorter = new TopoSorter();
        Metrics metrics = new BasicMetrics();
        assertThrows(IllegalArgumentException.class, () -> sorter.topoSort(g, metrics));
    }

    // More tests...
}