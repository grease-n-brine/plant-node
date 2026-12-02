package com.plantnode;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public final class MetricHistory {
    private final int capacity;
    private final ArrayDeque<PlantState> states;

    public MetricHistory(int capacity) {
        this.capacity = capacity;
        states = new ArrayDeque<>(capacity);
    }

    public synchronized void add(PlantState state) {
        states.addLast(state);
        while (states.size() > capacity) {
            states.removeFirst();
        }
    }

    public synchronized void clear() {
        states.clear();
    }

    public synchronized List<PlantState> snapshot() {
        return new ArrayList<>(states);
    }
}
