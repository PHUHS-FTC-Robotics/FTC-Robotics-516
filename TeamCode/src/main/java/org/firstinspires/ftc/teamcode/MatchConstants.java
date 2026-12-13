package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;

@Configurable

public class MatchConstants {
    // must be public static (not private nor final) for FTC Dashboard to detect them
    // teleop and auto constants
    public static double TARGET_VELOCITY = 1300; // must re-adjust after new shooter
    public static double STOPPER_VELOCITY = 500;
    public static double READY_THRESHOLD = 0.9;
    public static long READY_TIME_MS = 300;
    // auto only constants
    public static double READY_TIME_SEC   = 3;
    public static double FEED_TIME_SEC    = 10.0;   // how long to feed balls once ready in auto
    public static double INTAKE_FEED_PWR  = 0.7;
}
