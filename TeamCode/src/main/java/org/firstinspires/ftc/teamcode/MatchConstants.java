package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;

@Configurable

public class MatchConstants {
    // Must be public static (not private nor final) for FTC Dashboard to detect them
    // teleop and auto constants
    public static double TARGET_VELOCITY = 1350;
    public static double STOPPER_VELOCITY = 350;
    public static double READY_THRESHOLD = 0.99;
    public static long READY_TIME_MS = 225;
    // auto only constants
    public static double READY_TIME_SEC   = 0.5;
    public static double FEED_TIME_SEC    = 10.0;   // how long to feed balls once ready
    public static double INTAKE_FEED_PWR  = 0.5;
}
