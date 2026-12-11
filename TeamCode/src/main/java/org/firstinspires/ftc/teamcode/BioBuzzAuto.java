package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

import static org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.DEGREES;
import static org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.RADIANS;
import static org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit.INCH;

@Autonomous(name = "BioBuzzAuto", group = "GassyMasters")
public class BioBuzzAuto extends LinearOpMode {
    private static final double LEG_SECONDS = 5;
    private static final double AUTO_SECONDS = 29;
    // Allow one approach and two return legs, plus the fire and load pulses.
    private static final double LAST_APPROACH_SECONDS = AUTO_SECONDS - 3 * LEG_SECONDS
            - (hardwareHandler.FIRE_PULSE_MS + hardwareHandler.LOAD_PULSE_MS) / 1000.0;
    private static final double SETTLE_MS = 150;
    private static final double MAX_POWER = 0.40;

    private final BioBuzzRoute route;
    private final boolean requestShot;
    private final ElapsedTime autoTimer = new ElapsedTime();
    private hardwareHandler robot;
    private GoBildaPinpointDriver odo;

    // Preserve the existing BioBuzzAuto and goToShootRED Driver Station entries.
    public BioBuzzAuto() {
        this(BioBuzzRoute.RED, true);
    }

    BioBuzzAuto(BioBuzzRoute route, boolean requestShot) {
        this.route = route;
        this.requestShot = requestShot;
    }

    @Override
    public void runOpMode() {
        robot = new hardwareHandler(hardwareMap, telemetry);
        try {
            robot.stopAll();
            for (DcMotor wheel : new DcMotor[]{robot.flw, robot.frw, robot.blw, robot.brw}) {
                wheel.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            }
            if (!initPinpoint()) return;

            int attempts = requestShot && route.shot != null
                    ? BioBuzzRoute.attempts(BioBuzzRoute.STAGED_POLLEN, BioBuzzRoute.POLLEN_ATTEMPTS)
                    : 0;
            telemetry.addData("Start", "%s, rear against wall, 4 POLLEN", route.startTile);
            telemetry.addData("Park", route.parkTile);
            if (attempts > 0) {
                telemetry.addData("Verify POLLEN only, no NECTAR", "%d attempts", attempts);
                telemetry.addData("Shooting pose", route.shot);
            } else {
                telemetry.addLine(requestShot ? "Check shot settings. PARK ONLY" : "PARK ONLY");
            }
            telemetry.update();
            waitForStart();
            autoTimer.reset();

            // Clear the wall before turning. No collection with four preloads (G407).
            if (!active() || !verifyStart() || !goTo(route.leave)) return;
            if (attempts > 0) {
                for (int attempt = 1; attempt <= attempts; attempt++) {
                    if (autoTimer.seconds() >= LAST_APPROACH_SECONDS) break;
                    // Check the pose again after each reload. A missed waypoint ends AUTO.
                    if (!goTo(route.shot) || !scorePreload(attempt < attempts)) return;
                }
                // Square up at the departure point before the final strafe.
                if (!goTo(route.leave)) return;
            }
            goTo(route.park);
        } finally {
            robot.stopAll();
        }
    }

    private boolean initPinpoint() {
        odo = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        odo.setOffsets(BioBuzzRoute.FORWARD_POD_LEFT_IN, BioBuzzRoute.STRAFE_POD_FORWARD_IN, INCH);
        odo.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        odo.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                                 GoBildaPinpointDriver.EncoderDirection.FORWARD);
        telemetry.addLine("Keep still while Pinpoint calibrates");
        telemetry.update();
        odo.resetPosAndIMU();
        sleep(500);
        ElapsedTime calibration = new ElapsedTime();
        while (!isStopRequested() && calibration.seconds() < 2) {
            odo.update();
            if (odo.getDeviceStatus() == GoBildaPinpointDriver.DeviceStatus.READY) {
                odo.setPosition(route.start);
                return true;
            }
            sleep(20);
        }
        return abort("Pinpoint init: " + odo.getDeviceStatus());
    }

    private boolean active() {
        return opModeIsActive() && autoTimer.seconds() < AUTO_SECONDS;
    }

    // Refuse to drive if the Pinpoint reset or failed to accept our field origin.
    private boolean verifyStart() {
        odo.update();
        if (odo.getDeviceStatus() != GoBildaPinpointDriver.DeviceStatus.READY) {
            return abort("Pinpoint: " + odo.getDeviceStatus());
        }
        Pose2D pose = odo.getPosition();
        double error = Math.hypot(route.start.getX(INCH) - pose.getX(INCH),
                route.start.getY(INCH) - pose.getY(INCH));
        double yaw = DEGREES.normalize(route.start.getHeading(DEGREES) - pose.getHeading(DEGREES));
        if (error < 1 && Math.abs(yaw) < 3) return true;
        return abort("Check starting pose and re-initialize: " + pose);
    }

    private boolean scorePreload(boolean reload) {
        if (!active()) return false;
        robot.firesys(1.0);
        sleep(hardwareHandler.FIRE_PULSE_MS);
        robot.firesys(0);
        if (reload && active()) {
            robot.intake2sys(1.0);
            sleep(hardwareHandler.LOAD_PULSE_MS);
            robot.intake2sys(0);
        }
        return active();
    }

    private boolean goTo(Pose2D target) {
        ElapsedTime timer = new ElapsedTime();
        double settledSince = -1;
        while (active() && timer.seconds() < LEG_SECONDS) {
            odo.update();
            if (!active()) break;
            if (odo.getDeviceStatus() != GoBildaPinpointDriver.DeviceStatus.READY) {
                return abort("Pinpoint: " + odo.getDeviceStatus());
            }
            Pose2D pose = odo.getPosition();
            double dx = target.getX(INCH) - pose.getX(INCH);
            double dy = target.getY(INCH) - pose.getY(INCH);
            double h = pose.getHeading(RADIANS);
            double turn = RADIANS.normalize(target.getHeading(RADIANS) - h);
            double distance = Math.hypot(dx, dy);
            if (!Double.isFinite(distance) || !Double.isFinite(turn)) return abort("Invalid pose");

            boolean atPosition = distance < 1;
            boolean atHeading = Math.abs(turn) < Math.toRadians(3);
            if (atPosition && atHeading) {
                robot.drive(0, 0, 0);
                if (settledSince < 0) settledSince = timer.milliseconds();
                if (timer.milliseconds() - settledSince >= SETTLE_MS) return true;
            } else {
                settledSince = -1;
                // Pinpoint is forward/left/CCW. hardwareHandler is forward/right/CW.
                double speed = atPosition ? 0 : Math.max(0.09, Math.min(MAX_POWER, distance * 0.05));
                double scale = atPosition ? 0 : speed / distance;
                double forward = (dx * Math.cos(h) + dy * Math.sin(h)) * scale;
                double right = (dx * Math.sin(h) - dy * Math.cos(h)) * scale;
                double rotation = atHeading ? 0 : -Math.copySign(
                        Math.max(0.09, Math.min(MAX_POWER, Math.abs(turn) * 0.8)), turn);
                // Bound combined mecanum wheel power, including diagonal moves with a turn.
                double sum = Math.abs(forward) + Math.abs(right) + Math.abs(rotation);
                double divisor = Math.max(1, sum / MAX_POWER);
                robot.drive(forward / divisor, right / divisor, rotation / divisor);
            }
            telemetry.addData("Target", target);
            telemetry.addData("Pose", "(%.1f, %.1f, %.1f deg)",
                    pose.getX(INCH), pose.getY(INCH), pose.getHeading(DEGREES));
            telemetry.update();
        }
        return abort("Stopped or timed out heading to " + target);
    }

    private boolean abort(String reason) {
        robot.stopAll();
        telemetry.addData("Auto stopped", reason);
        telemetry.update();
        return false;
    }
}
