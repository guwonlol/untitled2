// src/main/java/org/example/BasicMetrics.java
package org.example;

public class BasicMetrics implements Metrics {
    private long startTime;
    private long endTime;
    private long dfsVisits = 0;
    private long edgesExamined = 0;
    private long queuePushes = 0;
    private long queuePops = 0;
    private long relaxations = 0;

    @Override
    public void startTime() {
        startTime = System.nanoTime();
    }

    @Override
    public void endTime() {
        endTime = System.nanoTime();
    }

    @Override
    public long getTimeNs() {
        return endTime - startTime;
    }

    @Override
    public void incDfsVisits() {
        dfsVisits++;
    }

    @Override
    public long getDfsVisits() {
        return dfsVisits;
    }

    @Override
    public void incEdgesExamined() {
        edgesExamined++;
    }

    @Override
    public long getEdgesExamined() {
        return edgesExamined;
    }

    @Override
    public void incQueuePushes() {
        queuePushes++;
    }

    @Override
    public long getQueuePushes() {
        return queuePushes;
    }

    @Override
    public void incQueuePops() {
        queuePops++;
    }

    @Override
    public long getQueuePops() {
        return queuePops;
    }

    @Override
    public void incRelaxations() {
        relaxations++;
    }

    @Override
    public long getRelaxations() {
        return relaxations;
    }
}