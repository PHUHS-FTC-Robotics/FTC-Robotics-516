package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;

@Configurable

public class TurretConstants {
    public static double[][] RED_CELLS  = { {58, 66}, {58, 80} };
    public static double[][] BLUE_CELLS = { {84, 66}, {84, 80} };

    public static double SHOOTER_RPM = 3000;
    public static double SHOOTER_TICKS_PER_REV = 28;

    // turret: motor ticks/rev * gear reduction / 360. should be correct but ensure through testing
    public static double TURRET_TICKS_PER_DEG = 751.8 * 2.75 / 360.0;  // about 5.74
    public static double TURRET_MIN_DEG = -150, TURRET_MAX_DEG = 150; // protects wires
    public static double TURRET_KP = 0.02, TURRET_KF = 0.05, TURRET_MAX_POWER = 0.5;
    public static double TURRET_TOLERANCE_DEG = 1.5;
    // turret pivot relative to robot center
    public static double PIVOT_FORWARD = 0, PIVOT_LEFT = 0;
    public static double X_POD_OFFSET_MM = 0, Y_POD_OFFSET_MM = 0;
}