package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

@Autonomous(name = "goToParkRED", group = "Auto")
public class goToParkRED extends LinearOpMode {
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
            if (!goTo(-24, -36, -90) || !opModeIsActive()) return;
            robot.intakesys(1.0);
            if (!goTo(-24, -48, -90) || !opModeIsActive()) return;
            sleep(500);
            robot.intakesys(0);
            goTo(-36, -12, 45);
        } finally {
            robot.stopAll();
        }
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

            if (!Double.isFinite(dx) || !Double.isFinite(dy) || !Double.isFinite(turn)) break;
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
        return false;
    }

    private double limit(double power) {
        return Math.max(-0.4, Math.min(0.4, power));
    }
}
