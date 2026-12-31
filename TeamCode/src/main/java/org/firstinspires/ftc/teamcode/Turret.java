package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.Range;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

// turret angle is relative to the robot: 0 = forward, positive = counterclockwise.
public class Turret {
    private final DcMotorEx motor;
    public double targetDeg, distance;

    public Turret(DcMotorEx motor) {
        this.motor = motor;
        // no encoder reset here, so the zero set in auto carries over
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public void zero() {
        motor.setPower(0);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public boolean onTarget() {
        return Math.abs(targetDeg - getAngleDeg()) < 3;
    }

    public void stop() {
        motor.setPower(0);
    }

    public double getAngleDeg() {
        return motor.getCurrentPosition() / TurretConstants.TURRET_TICKS_PER_DEG;
    }

    public void aimAt(double[] goal, Localizer pose) {
        aimAt(goal, pose.x, pose.y, pose.heading);
    }

    /** x and y in inches, heading in radians. */
    public void aimAt(double[] goal, double x, double y, double heading) {
        double cos = Math.cos(heading), sin = Math.sin(heading);
        double px = x + TurretConstants.PIVOT_FORWARD * cos - TurretConstants.PIVOT_LEFT * sin;
        double py = y + TurretConstants.PIVOT_FORWARD * sin + TurretConstants.PIVOT_LEFT * cos;
        double dx = goal[0] - px, dy = goal[1] - py;
        distance = Math.hypot(dx, dy);
        targetDeg = Math.toDegrees(AngleUnit.normalizeRadians(Math.atan2(dy, dx) - heading));

        double current = getAngleDeg();
        double reachable = targetDeg;
        // goal is in the blind zone, wait at the limit on the side we are already on
        if (targetDeg > TurretConstants.TURRET_MAX_DEG || targetDeg < TurretConstants.TURRET_MIN_DEG) {
            reachable = current >= 0 ? TurretConstants.TURRET_MAX_DEG : TurretConstants.TURRET_MIN_DEG;
        }

        //  not wrapped, so the turret never spins through the wires
        double error = reachable - current;
        double power = 0;
        if (Math.abs(error) > TurretConstants.TURRET_TOLERANCE_DEG) {
            power = TurretConstants.TURRET_KP * error + Math.signum(error) * TurretConstants.TURRET_KF;
        }
        motor.setPower(Range.clip(power, -TurretConstants.TURRET_MAX_POWER, TurretConstants.TURRET_MAX_POWER));
    }
}