package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp(name = "ThomasTeleOp", group = "playerControlled")
public class teleOp extends OpMode {

    public boolean prevGamepadB = false;
    public boolean prevGamepadA = false;
    public boolean prevGamePadX = false;
    public boolean prevGamepadY = false;

    public boolean intakeToggle = false;
    public boolean intake2Toggle = false;
    private final ElapsedTime pulseTimer = new ElapsedTime();
    private enum ShotPhase { IDLE, FIRING, LOADING }
    private ShotPhase shotPhase = ShotPhase.IDLE;
    public boolean reverseAll = false;

    private static final double MAX_TRANSLATION = 0.8;
    private static final double RAMP_PER_SECOND = 0.75;
    private final ElapsedTime translationTimer = new ElapsedTime();
    private boolean translating;

    private hardwareHandler HardwareHandler;

    @Override
    public void init() {
        HardwareHandler = new hardwareHandler(hardwareMap, telemetry);
    }

    @Override
    public void start() {
        prevGamepadA = gamepad1.a;
        prevGamepadB = gamepad1.b;
        prevGamePadX = gamepad1.x;
        prevGamepadY = gamepad1.y;
        intakeToggle = intake2Toggle = reverseAll = translating = false;
        shotPhase = ShotPhase.IDLE;
    }

    @Override
    public void loop() {
        if (gamepad1.b && !prevGamepadB) {
            intake2Toggle = !intake2Toggle;
        }

        if (gamepad1.a && !prevGamepadA) {
            intakeToggle = !intakeToggle;
        }
        if (gamepad1.y && !prevGamepadY) {
            reverseAll = !reverseAll;
        }
        boolean firePressed = gamepad1.x;
        if (reverseAll) {
            shotPhase = ShotPhase.IDLE;
        } else if (shotPhase == ShotPhase.FIRING && pulseTimer.milliseconds() >= hardwareHandler.FIRE_PULSE_MS) {
            shotPhase = ShotPhase.LOADING;
            pulseTimer.reset();
        } else if (shotPhase == ShotPhase.LOADING && pulseTimer.milliseconds() >= hardwareHandler.LOAD_PULSE_MS) {
            shotPhase = ShotPhase.IDLE;
        }
        if (firePressed && !prevGamePadX && !reverseAll && shotPhase == ShotPhase.IDLE) {
            shotPhase = ShotPhase.FIRING;
            pulseTimer.reset();
        }

        prevGamepadA = gamepad1.a;
        prevGamepadB = gamepad1.b;
        prevGamePadX = firePressed;
        prevGamepadY = gamepad1.y;

        HardwareHandler.intakesys(reverseAll ? -1.0 : (intakeToggle ? 1.0 : 0.0));
        HardwareHandler.firesys(shotPhase == ShotPhase.FIRING ? 1.0 : 0.0);
        boolean feed = shotPhase == ShotPhase.LOADING || (shotPhase == ShotPhase.IDLE && intake2Toggle);
        HardwareHandler.intake2sys(reverseAll ? -1.0 : (feed ? 1.0 : 0.0));

        boolean moving = gamepad1.left_stick_x != 0 || gamepad1.left_stick_y != 0;
        if (moving && !translating) translationTimer.reset();
        translating = moving;
        double scale = Math.min(MAX_TRANSLATION, translationTimer.seconds() * RAMP_PER_SECOND);
        double f = -gamepad1.left_stick_y * scale;
        double s = gamepad1.left_stick_x * scale;
        double r = gamepad1.right_stick_x * (0.5 / 0.65);

        HardwareHandler.drive(f, s, r);
    }

    @Override
    public void stop() {
        HardwareHandler.stopAll();
    }
}
