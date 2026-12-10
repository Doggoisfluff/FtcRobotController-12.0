package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class hardwareHandler {
    static final int FIRE_PULSE_MS = 200;
    static final int LOAD_PULSE_MS = 200;

    public DcMotor frw, flw, brw, blw; // Forward right, Forward left, Back right, Back left
    private DcMotor intake;
    private DcMotor intake2;
    private DcMotor fire1;

    private Telemetry telemetry;

    public hardwareHandler(HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;

        flw = hardwareMap.get(DcMotor.class, "flw");
        frw = hardwareMap.get(DcMotor.class, "frw");
        blw = hardwareMap.get(DcMotor.class, "blw");
        brw = hardwareMap.get(DcMotor.class, "brw");

        intake = hardwareMap.get(DcMotor.class, "intake");
        intake2 = hardwareMap.get(DcMotor.class, "intake2");

        fire1 = hardwareMap.get(DcMotor.class, "fire1");

        flw.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        frw.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        blw.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        brw.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        flw.setDirection(DcMotor.Direction.REVERSE);
        blw.setDirection(DcMotor.Direction.REVERSE);

        flw.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        frw.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        blw.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        brw.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    /**
     * @param forward  Positive = drive forward
     * @param strafe   Positive = strafe right
     * @param rotation Positive = turn clockwise (right)
     */
    public void drive(double forward, double strafe, double rotation) {
        double flp = forward + strafe + rotation;
        double frp = forward - strafe - rotation;
        double blp = forward - strafe + rotation;
        double brp = forward + strafe - rotation;

        double maxPower = 1.0;
        maxPower = Math.max(maxPower, Math.abs(flp));
        maxPower = Math.max(maxPower, Math.abs(frp));
        maxPower = Math.max(maxPower, Math.abs(brp));
        maxPower = Math.max(maxPower, Math.abs(blp));

        if (forward == 0 && strafe == 0 && rotation == 0) {
            flw.setPower(0);
            frw.setPower(0);
            blw.setPower(0);
            brw.setPower(0);
        } else {
            flw.setPower(flp / maxPower);
            frw.setPower(frp / maxPower);
            brw.setPower(brp / maxPower);
            blw.setPower(blp / maxPower);
        }
    }

    public void firesys(double fireForce){fire1.setPower(fireForce);}

    public void intakesys(double in) {
        intake.setPower(-in);
    }

    public void intake2sys(double in2) {
        intake2.setPower(-in2);
    }

    public void stopAll() {
        drive(0, 0, 0);
        intakesys(0);
        intake2sys(0);
        firesys(0);
    }
}
