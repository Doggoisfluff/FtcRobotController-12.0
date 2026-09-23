package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class hardwareHandler {
    public DcMotor frw, flw, brw, blw;
    private DcMotor intake;

    private Telemetry telemetry;

    public hardwareHandler(HardwareMap hardwareMap, Telemetry telemetry){
        flw = hardwareMap.get(DcMotor.class, "flw");
        frw = hardwareMap.get(DcMotor.class, "frw");
        blw = hardwareMap.get(DcMotor.class, "blw");
        brw = hardwareMap.get(DcMotor.class, "brw");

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

    public void drive(double forward, double strafe, double rotation){
        double flp = forward + strafe + rotation;
        double frp = forward - strafe + rotation;
        double brp = forward - strafe - rotation;
        double blp = forward + strafe - rotation;
        double maxPower = 1.0;

        maxPower = Math.max(maxPower, Math.abs(flp));
        maxPower = Math.max(maxPower, Math.abs(frp));
        maxPower = Math.max(maxPower, Math.abs(brp));
        maxPower = Math.max(maxPower, Math.abs(blp));

        if (forward == 0 && strafe == 0 && rotation ==0 && maxPower == 0){
            flw.setPower(0);
            frw.setPower(0);
            blw.setPower(0);
            brw.setPower(0);

        } else{
            flw.setPower(flp / maxPower);
            frw.setPower(frp / maxPower);
            brw.setPower(brp / maxPower);
            blw.setPower(blp / maxPower);
        }


    }
    public void intakesys(double in){
        intake.setPower(in);
    }
}
