package com.plantnode;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MetricHistoryTest {
    @Test
    void retainsOnlyConfiguredNumberOfStates() {
        MetricHistory history = new MetricHistory(2);

        history.add(new PlantState(1.0, 0.0, 22.0, 101.3, 0.25, 0.0));
        history.add(new PlantState(2.0, 10.0, 23.0, 102.0, 0.30, 0.0));
        history.add(new PlantState(3.0, 20.0, 24.0, 103.0, 0.35, 0.0));

        assertEquals(2, history.snapshot().size());
        assertEquals(2.0, history.snapshot().get(0).timeSeconds());
    }

    @Test
    void clearRemovesAllStates() {
        MetricHistory history = new MetricHistory(10);
        history.add(new PlantState(1.0, 0.0, 22.0, 101.3, 0.25, 0.0));
        history.clear();

        assertEquals(0, history.snapshot().size());
    }
}
