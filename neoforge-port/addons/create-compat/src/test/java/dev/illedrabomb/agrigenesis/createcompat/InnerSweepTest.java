package dev.illedrabomb.agrigenesis.createcompat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InnerSweepTest {
    @Test void catchesMovingPathNearCellCenterInBothDirections() {
        assertTrue(InnerSweep.touches(0.7, 0.4, 1.1, 0.4, 1.5, 0.5));
        assertTrue(InnerSweep.touches(1.1, 0.4, 0.7, 0.4, 1.5, 0.5));
    }
    @Test void missesDistantCellsAndStationaryMowers() {
        assertFalse(InnerSweep.touches(0, 0, 0.1, 0, 1.5, 0.5));
        assertFalse(InnerSweep.touches(1, 1, 1, 1, 1, 1));
    }
}
