package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

@Autonomous(name = "goToParkRED", group = "Auto")
public class goToParkRED extends BioBuzzAuto {
    public goToParkRED() {
        super(BioBuzzRoute.RED, false);
    }
}
