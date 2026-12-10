package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

@Autonomous(name = "BioBuzzAuto", group = "GassyMasters")
public class BioBuzzAuto extends LinearOpMode {
    // Provisional robot-center coordinates in Pinpoint inches. Tune on the field.
    private static final double FIRST_LANE_X = -24;
    private static final double LANE_STEP_X = -8;
    private static final int LANE_COUNT = 3;
    private static final double NEAR_Y = -36;
    private static final double FAR_Y = -48;
    private static final double SCORE_X = -36;
    private static final double SCORE_Y = -12;
    private static final double SCORE_HEADING_DEG = 45;

    private hardwareHandler robot;
    private GoBildaPinpointDriver odo;

    @Override
    public void runOpMode() {
        robot = new hardwareHandler(hardwareMap, telemetry);
        odo = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        // MEASURE: forward pod's offset left of center, strafe pod's offset ahead of center
        odo.setOffsets(0.0, 0.0, DistanceUnit.INCH);
        odo.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        odo.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                                 GoBildaPinpointDriver.EncoderDirection.FORWARD);

        // STARTING POSITION (x, y, heading). Keep the robot still during init.
        odo.resetPosAndIMU();
        sleep(500);
        odo.setPosition(new Pose2D(DistanceUnit.INCH, -60, -12, AngleUnit.DEGREES, 0));

        waitForStart();

        try {
            if (!opModeIsActive() || !collectGrid()) return;
            robot.intakesys(0);
            if (goTo(SCORE_X, SCORE_Y, SCORE_HEADING_DEG) && opModeIsActive()) {
                robot.firesys(1.0);
                sleep(hardwareHandler.FIRE_PULSE_MS);
                robot.firesys(0);
                if (opModeIsActive()) {
                    robot.intake2sys(1.0);
                    sleep(hardwareHandler.LOAD_PULSE_MS);
                }
            }
        } finally {
            robot.stopAll();
        }
    }

    private boolean collectGrid() {
        for (int lane = 0; lane < LANE_COUNT; lane++) {
            double x = FIRST_LANE_X + lane * LANE_STEP_X;
            boolean towardFar = lane % 2 == 0;
            double heading = towardFar ? -90 : 90;
            if (!goTo(x, towardFar ? NEAR_Y : FAR_Y, heading)) return false;
            robot.intakesys(1.0);
            if (!goTo(x, towardFar ? FAR_Y : NEAR_Y, heading)) return false;
        }
        return true;
    }

    /** Drives to a field position. Gives up after 4 seconds. */
    private boolean goTo(double targetX, double targetY, double targetDeg) {
        ElapsedTime timer = new ElapsedTime();

        while (opModeIsActive() && timer.seconds() < 4) {
            odo.update();
            Pose2D pose = odo.getPosition();
            double dx = targetX - pose.getX(DistanceUnit.INCH);
            double dy = targetY - pose.getY(DistanceUnit.INCH);
            double h = pose.getHeading(AngleUnit.RADIANS);
            double turn = Math.toRadians(targetDeg) - h;
            turn = Math.atan2(Math.sin(turn), Math.cos(turn));   // take the short way around

            if (Double.isNaN(dx) || Double.isInfinite(dx)
                    || Double.isNaN(dy) || Double.isInfinite(dy) || Double.isNaN(turn)) break;
            if (Math.hypot(dx, dy) < 1 && Math.abs(turn) < Math.toRadians(3)) {
                robot.drive(0, 0, 0);
                return true;
            }

            // convert field directions into robot directions
            double forward = dx * Math.cos(h) + dy * Math.sin(h);
            double right = dx * Math.sin(h) - dy * Math.cos(h);

            // farther away = more power, capped for safety
            robot.drive(limit(forward * 0.05), limit(right * 0.05), limit(-turn * 0.8));

            telemetry.addData("x", pose.getX(DistanceUnit.INCH));
            telemetry.addData("y", pose.getY(DistanceUnit.INCH));
            telemetry.addData("heading", Math.toDegrees(h));
            telemetry.update();
        }
        robot.drive(0, 0, 0);
        telemetry.addData("Route stopped before waypoint", "(%.1f, %.1f, %.0f deg)", targetX, targetY, targetDeg);
        telemetry.update();
        return false;
    }

    private double limit(double power) {
        return Math.max(-0.4, Math.min(0.4, power));
    }
}
