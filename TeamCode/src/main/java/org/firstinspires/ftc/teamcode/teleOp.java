package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "ThomasTeleOp", group = "GassyMasters")
public class teleOp extends OpMode {

    public boolean prevGamepadA = false;
    public boolean intakeToggle = false;
    public boolean intake2Toggle = false;
    public boolean prevGamepadB = false;

    private hardwareHandler HardwareHandler;

    @Override
    public void init() {
        HardwareHandler = new hardwareHandler(hardwareMap, telemetry);
    }

    @Override
    public void loop() {
        if (gamepad1.b && !prevGamepadB) {
            intake2Toggle = !intake2Toggle;
        }

        if (gamepad1.a && !prevGamepadA) {
            intakeToggle = !intakeToggle;
        }

        prevGamepadA = gamepad1.a;
        prevGamepadB = gamepad1.b;

        if (intakeToggle) {
            HardwareHandler.intakesys(1.0);
        } else {
            HardwareHandler.intakesys(0);
        }

        if (intake2Toggle) {
            HardwareHandler.intake2sys(1.0);
        } else {
            HardwareHandler.intake2sys(0);
        }

        double f = -gamepad1.left_stick_y;
        double s = gamepad1.left_stick_x;
        double r = gamepad1.right_stick_x * (0.5 / 0.65);
        HardwareHandler.drive(f, s, r);
    }
}