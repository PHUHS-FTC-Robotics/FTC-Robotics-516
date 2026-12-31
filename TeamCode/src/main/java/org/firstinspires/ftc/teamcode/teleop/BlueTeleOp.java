package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "Blue TeleOp")
public class BlueTeleOp extends MainTeleOp {
    @Override
    protected boolean isRed() {
        return false;
    }
}