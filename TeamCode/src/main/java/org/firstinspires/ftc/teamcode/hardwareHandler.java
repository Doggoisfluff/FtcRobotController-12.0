package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

public class hardwareHandler {
    public DcMotor frw, flw, brw, blw; // Forward right wheel, Forward left wheel, Back right wheel, Back left wheel
    private DcMotor intake;
    private DcMotor intake2;

    private Telemetry telemetry;

    public hardwareHandler(HardwareMap hardwareMap, Telemetry telemetry){
        flw = hardwareMap.get(DcMotor.class, "flw"); //defines the name of the motor in the driver hub
        frw = hardwareMap.get(DcMotor.class, "frw");
        blw = hardwareMap.get(DcMotor.class, "blw");
        brw = hardwareMap.get(DcMotor.class, "brw");

        intake = hardwareMap.get(DcMotor.class, "intake");
        intake = hardwareMap.get(DcMotor.class, "intake2");

        flw.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER); //resets encoder on start
        frw.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        blw.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        brw.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);

        flw.setDirection(DcMotor.Direction.REVERSE);
        blw.setDirection(DcMotor.Direction.REVERSE);

        flw.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER); //then... we tell motors to run without it.
        frw.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        blw.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        brw.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);


    }

    public void drive(double forward, double strafe, double rotation){
        double flp = forward + strafe + rotation; // stands for Forward Left Power, it sets all of them as if they were in a coordinate plane
        double frp = forward - strafe + rotation;
        double brp = forward - strafe - rotation;
        double blp = forward + strafe - rotation;
        double maxPower = 1.0;

        maxPower = Math.max(maxPower, Math.abs(flp)); //maxes the total value of all the 4 wheel powers so they don't rip apart the bot
        maxPower = Math.max(maxPower, Math.abs(frp));
        maxPower = Math.max(maxPower, Math.abs(brp));
        maxPower = Math.max(maxPower, Math.abs(blp));

        if (forward == 0 && strafe == 0 && rotation ==0 && maxPower == 0){
            flw.setPower(0); //states that if the bot is receiving no input, stop moving
            frw.setPower(0);
            blw.setPower(0);
            brw.setPower(0);

        } else{
            flw.setPower(flp / maxPower); //finally sets the power of the wheels and divides it by the maximum power
            frw.setPower(frp / maxPower);
            brw.setPower(brp / maxPower);
            blw.setPower(blp / maxPower);
        }


    }
    public void intakesys(double in){
        intake.setPower(in); //when intake is set in auto/teleop, give the value to the intake
    }
    public void intake2sys(double in2){
        intake2.setPower(in2);
    }
}
