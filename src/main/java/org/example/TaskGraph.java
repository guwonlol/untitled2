// src/main/java/org/example/TaskGraph.java
package org.example;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public class TaskGraph {
    @JsonProperty("directed")
    public boolean directed;

    @JsonProperty("n")
    public int n;

    @JsonProperty("edges")
    public List<Edge> edges;

    @JsonProperty("source")
    public int source;

    @JsonProperty("weight_model")
    public String weight_model;

    public static class Edge {
        @JsonProperty("u")
        public int u;

        @JsonProperty("v")
        public int v;

        @JsonProperty("w")
        public int w;
    }
}