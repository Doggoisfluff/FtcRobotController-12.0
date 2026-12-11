# BIOBUZZ autonomous setup

Use `goToParkRED` or `goToParkBLUE` to leave the wall and park. Use `goToShootRED` or
`goToShootBLUE` for preloaded POLLEN followed by parking. The original `BioBuzzAuto`
entry still selects the red scoring route. **All scoring entries run park-only until
you configure a valid shot for that alliance.** Check the route displayed at INIT.

## Place the robot

Face the field from the audience. The origin is field center, +X goes toward blue,
+Y goes away from the audience and headings increase counterclockwise from +X.
Coordinates are the Pinpoint tracking point in inches and headings in degrees.

| Alliance | Rear touching wall, centered along tile | After leaving wall | PARK target |
| --- | --- | --- | --- |
| Red | A4 · (−63, +12, 0°) | (−57, +12, 0°) | A5 · (−57, +36, 0°) |
| Blue | F3 · (+63, −12, 180°) | (+57, −12, 180°) | F2 · (+57, −36, 180°) |

These are team targets using nominal dimensions. FIRST allows multiple starts.
Keep the entire robot on its side, outside the LOADING ZONE, clear of FLOWERS,
in starting configuration and in contact with exactly four preload POLLEN.
Keep still during INIT. Enable the Driver Station 30-second timer.

With the default 9-inch rear offset, the start is 72 − 9 = 63 inches from center.
Drive forward 6 inches, then strafe left one nominal tile to park. That leaves
6 inches of wall clearance and about 5 inches of overlap with the 11-inch-deep
zone. At the end of AUTO the robot must be off the wall for LEAVE (3 points)
and at least partly in the LOADING ZONE for PARK (5 points). Agree on space
with your partner before using this centered parking target.

## Calibrate before running

1. Edit [BioBuzzRoute.java](src/main/java/org/firstinspires/ftc/teamcode/BioBuzzRoute.java).
   Measure the footprint, rear-to-tracking distance and pod offsets. Defaults assume
   an 18 × 18 inch robot with centered tracking and zero pod offsets. Check field
   dimensions against your practice tiles. The forward pod offset is positive left,
   the strafe pod offset positive forward. Verify the 4-bar pod type and both
   encoder directions in [BioBuzzAuto.java](src/main/java/org/firstinspires/ftc/teamcode/BioBuzzAuto.java).
   With heading zero, forward should increase X and left should increase Y.
2. Test park-only for each alliance. Confirm the rear clears the wall and overlaps
   the tape at rest. The start check only verifies the Pinpoint reading, so physical
   alignment is still required.
3. For each scoring route, replace its three `Double.NaN` entries with measured
   X, Y and heading. The direct path stays in the lane between the alliance wall
   and the HIVE frame. With the default footprint the shot check requires
   37.46 < |X| < 59.27, |Y| < 59.27 and the correct sign of X (red negative).
   These approximate bounds use the turning radius of the footprint. Check the
   outbound and return paths for FLOWERS, mechanisms and your partner.
4. **Stage POLLEN only. Never feed NECTAR.** Set `STAGED_POLLEN` to the number in the
   feed path, excluding floor preloads. Zero disables scoring. Set `POLLEN_ATTEMPTS`
   with your partner. AUTO never runs the pickup intake. It checks the pose before
   each 200 ms fire pulse and runs `intake2` for 200 ms only between attempts.
   Confirm one piece per pulse and reliable indexing on the robot. There is no
   piece identification, shot counter sensor or HIVE tip feedback.

The red audience-side CELL and blue far-side CELL start up, each with three NECTAR
already on the field. The calibration test adds three POLLEN for a tip. This is
why the default is three attempts. Aim only at the upward-facing CELL and coordinate
who attempts the first tip. If the partner may tip it first, select park-only.
The scoring route returns through the departure waypoint before parking.
A failed waypoint or Pinpoint fault stops the route. The software stops starting
new scoring approaches early enough to budget two return legs and stops AUTO
at 29 seconds.

## Verification and references

Run `bash gradlew :TeamCode:testDebugUnitTest :TeamCode:assembleDebug` from the repository root.

- [FIRST field layout, §§9.2–9.6 and Figure 9-5](https://ftc-resources.firstinspires.org/ftc/game/manual-09)
- [FIRST timing and scoring, §§10.3–10.5](https://ftc-resources.firstinspires.org/ftc/game/manual-10)
- [FIRST game rules G304, G305, G401–G403, G407 and G417](https://ftc-resources.firstinspires.org/ftc/game/manual-11)
- [Event Field Setup Guide, §§8.3, 11.1 and 12](https://ftc-resources.firstinspires.org/ftc/archive/2027/field/eventfieldguide)
- [Field Acceptance Checklist, items 2.3–2.4](https://ftc-resources.firstinspires.org/ftc/archive/2027/field/field-check)
- [FTC SDK Pinpoint sample](../FtcRobotController/src/main/java/org/firstinspires/ftc/robotcontroller/external/samples/SensorGoBildaPinpoint.java)
