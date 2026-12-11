package org.firstinspires.ftc.teamcode;

import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

import static org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.DEGREES;
import static org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit.INCH;

/** Field center is (0, 0). +X points toward blue, +Y away from the audience. */
final class BioBuzzRoute {
    // Measure on the robot. Defaults assume a centered Pinpoint tracking point.
    static final double LENGTH_IN = 18;
    static final double WIDTH_IN = 18;
    static final double REAR_TO_TRACKING_IN = LENGTH_IN / 2;
    static final double FORWARD_POD_LEFT_IN = 0;
    static final double STRAFE_POD_FORWARD_IN = 0;

    // Nominal dimensions from FIRST manual 9.2–9.4 and Event Field Setup Guide 8.3.
    static final double HALF_FIELD_IN = 72;
    static final double TILE_IN = 24;
    static final double PARK_GAP_IN = 6; // Into the 11-inch zone, still clear of the wall.

    // Only count POLLEN already in the feed path, excluding any preloads touching the floor.
    // Our mechanism cannot fire NECTAR. No piece sensor is configured.
    static final int STAGED_POLLEN = 4;
    static final int POLLEN_ATTEMPTS = 3; // Coordinate with our partner (Setup Guide 11.1, 12).

    // Team calibration: replace all three NaNs for each alliance (X in, Y in, heading deg).
    // Heading is counterclockwise from +X. Leave unset to run only LEAVE + PARK.
    static final BioBuzzRoute RED = new BioBuzzRoute("A4", "A5", -1,
            Double.NaN, Double.NaN, Double.NaN);
    static final BioBuzzRoute BLUE = new BioBuzzRoute("F3", "F2", 1,
            Double.NaN, Double.NaN, Double.NaN);

    final String startTile;
    final String parkTile;
    final Pose2D start;
    final Pose2D leave;
    final Pose2D park;
    final Pose2D shot;

    BioBuzzRoute(String startTile, String parkTile, int side,
                 double shotX, double shotY, double shotHeading) {
        this.startTile = startTile;
        this.parkTile = parkTile;
        double wallStartX = side * (HALF_FIELD_IN - REAR_TO_TRACKING_IN);
        double clearX = wallStartX - side * PARK_GAP_IN;
        double startY = -side * TILE_IN / 2;
        double heading = side < 0 ? 0 : 180;

        start = new Pose2D(INCH, wallStartX, startY, DEGREES, heading);
        leave = new Pose2D(INCH, clearX, startY, DEGREES, heading);
        park = new Pose2D(INCH, clearX, 3 * startY, DEGREES, heading);
        shot = validShot(side, shotX, shotY, shotHeading)
                ? new Pose2D(INCH, shotX, shotY, DEGREES, shotHeading) : null;
    }

    static int attempts(int stagedPollen, int requested) {
        if (stagedPollen < 1 || stagedPollen > 4 || requested < 1) return 0;
        return Math.min(stagedPollen, requested);
    }

    private static boolean validShot(int side, double x, double y, double heading) {
        // Allow turns in the lane between our wall and the 49.46-inch HIVE frame (9.6.1).
        // The team must still check the path, FLOWERS and partner clearance on the field.
        double radius = Math.hypot(Math.max(REAR_TO_TRACKING_IN, LENGTH_IN - REAR_TO_TRACKING_IN),
                WIDTH_IN / 2);
        return Double.isFinite(heading) && side * x > 49.46 / 2 + radius
                && side * x < HALF_FIELD_IN - radius && Math.abs(y) < HALF_FIELD_IN - radius;
    }
}
