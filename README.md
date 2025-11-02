1. Data Summary
  
All datasets are generated programmatically using DatasetGenerator.java and stored in /data/.
   Weight model chosen: Edge weights ("weight_model": "edge"), as specified in the input format and example.

![img_6.png](img_6.png)

2. Results
   
Results obtained by running Main.java on each dataset.
   All times in nanoseconds (ns), measured via System.nanoTime().
   Metrics collected using BasicMetrics.

![img_1.png](img_1.png)

![img_2.png](img_2.png)

![img_3.png](img_3.png)

3. Analysis
   3.1 SCC (Kosaraju)

Bottleneck: Edge examination during two DFS passes → O(n + m).

Density Effect: High density (e.g., large2_cyclic_dense: m=300) → 600 edge examinations → ~112k ns.

SCC Size Effect: Large SCCs (e.g., n=35, 2 SCCs) reduce #components but increase DFS depth. Time dominated by total edges, not SCC count.

DAGs: Each node is its own SCC → max visits (2n), but low edge count → fast.

3.2 Topological Sort (Kahn)

Bottleneck: Queue operations and in-degree computation → O(#SCCs + cond_edges).

Structure Effect:

Fewer SCCs (after compression) → faster topo (e.g., large2: 2 SCCs → 4.2k ns).
DAGs with many SCCs → more queue ops (e.g., large1: 25 SCCs → 31.6k ns).


Benefit of SCC: Cyclic graphs collapse into few nodes → topo becomes trivial.

3.3 DAG-SP (Shortest / Longest Paths)

Bottleneck: Relaxations over condensation edges → O(#SCCs + cond_edges).

Density & Structure:

Dense original graphs → more inter-SCC edges → more relaxations.
Large SCCs → fewer relaxations (e.g., large2: only 1 edge → ~3.7k ns).
Sparse DAGs → many nodes, few edges → moderate relaxations.


Critical Path: Identifies scheduling bottlenecks. Length depends on inter-SCC path weights.

4. Conclusions & Practical Recommendations

![img_7.png](img_7.png)

Practical Recommendations

1) Always run SCC first on real-world task graphs — cycles are common in maintenance loops.
2) Compress cycles into super-nodes → enables efficient scheduling and optimization.
3) Use edge weights for transition times (e.g., travel between sites); switch to node weights if tasks have fixed durations.
4) Monitor condensation graph size:

If #SCCs ≈ n → graph is nearly acyclic → skip heavy compression.
If #SCCs << n → high compression → huge speedup in topo & SP.


5) Performance Tips:

Use sparse representations (adjacency lists) — already implemented.

For >10k nodes, consider parallel DFS or Tarjan’s SCC (single pass).


6) Smart City Use Case:

Group interdependent tasks (e.g., camera + sensor sync) into one SCC.

Schedule SCCs in topo order.

Use critical path to prioritize resources on bottleneck tasks.




Final Verdict:
The pipeline SCC → Condensation → Topo → DAG-SP is robust, efficient, and practical for real-world smart city scheduling with mixed cyclic/acyclic dependencies.