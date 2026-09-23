package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.Telemetry;

@com.qualcomm.robotcore.eventloop.opmode.TeleOp(name="ThomasTeleOp", group = "GassyMasters")
public class teleOp extends OpMode {

    public boolean intake;
    public boolean intake_prev;
    private hardwareHandler HardwareHandler;

    public boolean GamepadA = gamepad1.a;
    @Override
    public void init(){
    HardwareHandler = new hardwareHandler(hardwareMap, telemetry);
    }
    @Override
    public void loop() {
    double f = -gamepad1.left_stick_y;
    double r = -gamepad1.right_stick_x * 0.5 / 0.65;
    double s = gamepad1.left_stick_x;
    HardwareHandler.drive(f, r, s);

    if(intake && !intake_prev){
        HardwareHandler.intakesys(1.0);

        }



    }
}
