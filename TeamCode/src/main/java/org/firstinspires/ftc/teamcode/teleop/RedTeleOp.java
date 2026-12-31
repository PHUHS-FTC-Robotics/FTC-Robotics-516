package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "Red TeleOp")
public class RedTeleOp extends MainTeleOp {
    @Override
    protected boolean isRed() {
        return true;
    }
}