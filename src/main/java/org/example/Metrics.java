// src/main/java/org/example/Metrics.java
package org.example;

/**
 * Interface for collecting metrics on algorithm performance.
 */
public interface Metrics {
    void startTime();

    void endTime();

    long getTimeNs();

    void incDfsVisits();

    long getDfsVisits();

    void incEdgesExamined();

    long getEdgesExamined();

    void incQueuePushes();

    long getQueuePushes();

    void incQueuePops();

    long getQueuePops();

    void incRelaxations();

    long getRelaxations();
}