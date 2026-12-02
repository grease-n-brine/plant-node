package com.plantnode.model;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PlantParametersTest {
    @Test
    void rejectsNegativeNoiseValues() {
        assertThrows(IllegalArgumentException.class, () -> new PlantParameters(
                0.48, 0.16, 0.0045,
                5.0, 2.0, 1.0,
                -0.1, 0.02, 0.001, 0.03,
                0.0
        ));
    }

    @Test
    void rejectsNonPositiveTimeConstants() {
        assertThrows(IllegalArgumentException.class, () -> new PlantParameters(
                0.48, 0.16, 0.0045,
                0.0, 2.0, 1.0,
                0.015, 0.02, 0.001, 0.03,
                0.0
        ));
    }
}
