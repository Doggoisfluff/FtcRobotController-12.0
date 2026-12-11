package org.firstinspires.ftc.teamcode;

import org.junit.Test;

import static org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.DEGREES;
import static org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit.INCH;
import static org.junit.Assert.*;

public class BioBuzzRouteTest {
    private static final double EPS = 1e-6;

    @Test public void redStartsInA4AndParksInA5() {
        checkPlacement(BioBuzzRoute.RED, "A4", "A5", -1);
    }

    @Test public void blueStartsInF3AndParksInF2() {
        checkPlacement(BioBuzzRoute.BLUE, "F3", "F2", 1);
    }

    private void checkPlacement(BioBuzzRoute route, String start, String park, int side) {
        assertEquals(start, route.startTile);
        assertEquals(park, route.parkTile);
        double halfField = BioBuzzRoute.HALF_FIELD_IN;
        double back = BioBuzzRoute.REAR_TO_TRACKING_IN;
        double tile = BioBuzzRoute.TILE_IN;
        assertEquals(halfField, side * route.start.getX(INCH) + back, EPS);
        assertEquals(-side * tile / 2, route.start.getY(INCH), EPS);
        assertTrue(Math.abs(route.start.getY(INCH)) + BioBuzzRoute.WIDTH_IN / 2 < tile);
        assertEquals(-side, Math.cos(Math.toRadians(route.start.getHeading(DEGREES))), EPS);

        assertEquals(route.start.getY(INCH), route.leave.getY(INCH), EPS);
        assertEquals(route.park.getX(INCH), route.leave.getX(INCH), EPS);
        assertEquals(-side * 1.5 * tile, route.park.getY(INCH), EPS);
        assertEquals(route.start.getHeading(DEGREES), route.park.getHeading(DEGREES), EPS);
        double gap = halfField - side * route.park.getX(INCH) - back;
        // Keep both wall clearance and zone overlap with one inch of positioning error.
        assertTrue(gap > 1 && gap < 11 - 1);
    }

    @Test public void neverRequestMoreThanTheStagedPollen() {
        assertEquals(3, BioBuzzRoute.attempts(4, 3));
        assertEquals(1, BioBuzzRoute.attempts(1, 3));
        assertEquals(4, BioBuzzRoute.attempts(4, 5));
        assertEquals(0, BioBuzzRoute.attempts(0, 3));
        assertEquals(0, BioBuzzRoute.attempts(5, 3));
        assertEquals(0, BioBuzzRoute.attempts(4, 0));
    }

    @Test public void partialAndNonfiniteSettingsDisableShooting() {
        assertNull(red(Double.NaN, 10, 0).shot);
        assertNull(red(-48, Double.NaN, 0).shot);
        assertNull(red(-48, 10, Double.NaN).shot);
        assertNull(red(-48, 10, Double.POSITIVE_INFINITY).shot);
    }

    @Test public void rejectWrongAllianceWallAndFrame() {
        assertNull(red(48, 0, 0).shot);
        assertNull(red(-72, 0, 0).shot);
        assertNull(red(-48, 72, 0).shot);
        assertNull(red(-20, 0, 0).shot);
    }

    @Test public void validCoordinatesPreserveIndependentHeadings() {
        BioBuzzRoute red = red(-48, 10, -20);
        BioBuzzRoute blue = new BioBuzzRoute("F3", "F2", 1, 45, -13, 146);
        assertEquals(-20, red.shot.getHeading(DEGREES), EPS);
        assertEquals(146, blue.shot.getHeading(DEGREES), EPS);
        assertEquals(45, blue.shot.getX(INCH), EPS);
        assertEquals(-13, blue.shot.getY(INCH), EPS);
    }

    private BioBuzzRoute red(double x, double y, double degrees) {
        return new BioBuzzRoute("A4", "A5", -1, x, y, degrees);
    }
}
