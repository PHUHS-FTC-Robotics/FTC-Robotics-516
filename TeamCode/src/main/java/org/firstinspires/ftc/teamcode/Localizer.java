package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

// position and heading from the pinpoint and its two odometry pods
public class Localizer {
    private final GoBildaPinpointDriver pinpoint;
    public double x, y, heading; // inches, radians

    public Localizer(Hardware robot, HardwareMap hwMap) {
        pinpoint = hwMap.get(GoBildaPinpointDriver.class, "pinpoint");
        pinpoint.setOffsets(TurretConstants.X_POD_OFFSET_MM, TurretConstants.Y_POD_OFFSET_MM,
                DistanceUnit.MM);
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD);
    }

    public void setPose(double newX, double newY, double headingDeg) {
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, newX, newY, AngleUnit.DEGREES, headingDeg));
        x = newX;
        y = newY;
        heading = Math.toRadians(headingDeg);
    }

    public void update() {
        pinpoint.update();
        Pose2D pose = pinpoint.getPosition();
        x = pose.getX(DistanceUnit.INCH);
        y = pose.getY(DistanceUnit.INCH);
        heading = pose.getHeading(AngleUnit.RADIANS);
    }
}