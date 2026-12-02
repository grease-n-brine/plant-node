package com.plantnode;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import org.junit.jupiter.api.Test;

class PlantSimulatorTest {
    @Test
    void controlSignalIsClamped() {
        PlantSimulator simulator = new PlantSimulator(new Random(1));

        simulator.setControlSignal(150.0);
        assertEquals(100.0, simulator.getControlSignal());

        simulator.setControlSignal(-10.0);
        assertEquals(0.0, simulator.getControlSignal());
    }

    @Test
    void plantRespondsTowardControlTarget() {
        PlantSimulator simulator = new PlantSimulator(new Random(1));
        simulator.setControlSignal(50.0);

        PlantState initial = simulator.step(1.0);
        for (int i = 0; i < 60; i++) {
            initial = simulator.step(1.0);
        }

        assertTrue(initial.temperatureC() > 22.0);
        assertTrue(initial.pressureKpa() > 101.3);
        assertTrue(initial.flowRate() > 0.25);
    }

    @Test
    void resetRestoresInitialState() {
        PlantSimulator simulator = new PlantSimulator(new Random(1));
        simulator.setControlSignal(80.0);
        simulator.step(1.0);
        simulator.reset();

        PlantState state = simulator.step(0.1);
        assertEquals(0.1, state.timeSeconds(), 0.0001);
        assertEquals(0.0, state.controlSignal());
    }
}
