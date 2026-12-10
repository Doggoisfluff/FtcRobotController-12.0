package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "ThomasTeleOp", group = "playerControlled")
public class teleOp extends OpMode {

    public boolean prevGamepadB = false;
    public boolean prevGamepadA = false;
    public boolean prevGamePadX = false;
    public boolean prevGamepadY = false;

    public boolean intakeToggle = false;
    public boolean intake2Toggle = false;
    public boolean fire1Toggle = false;
    public boolean reverseAll = false;
    public boolean slowStart = true;

    public double Force = 0.2;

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
        if (gamepad1.x && !prevGamePadX) {
            fire1Toggle = !fire1Toggle;
        }
        if (gamepad1.y && !prevGamepadY) {
            reverseAll = !reverseAll;
        }

        prevGamepadA = gamepad1.a;
        prevGamepadB = gamepad1.b;
        prevGamePadX = gamepad1.x;
        prevGamepadY = gamepad1.y;

        if (reverseAll) {
            HardwareHandler.intakesys(-1.0);
            HardwareHandler.intake2sys(-1.0);
        } else {
            HardwareHandler.intakesys(0);
            HardwareHandler.intake2sys(0);
        }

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

        if (fire1Toggle) {
            HardwareHandler.firesys(1.0);
        } else {
            HardwareHandler.firesys(0);
        }

        double f = -gamepad1.left_stick_y * Force;
        double s = gamepad1.left_stick_x * Force;
        double r = gamepad1.right_stick_x * (0.5 / 0.65);

        if (slowStart)
        {
            Force += 0.015;
            if (Force == 0.8)
            {
                slowStart = false;
            }
        }
        if (gamepad1.left_stick_x == 0 && gamepad1.left_stick_y ==0)
        {
            slowStart = true;
            Force = 0;
        }

        HardwareHandler.drive(f, s, r);
    }
}