package org.firstinspires.ftc.teamcode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Hardware;
import org.firstinspires.ftc.teamcode.Localizer;
import org.firstinspires.ftc.teamcode.MatchConstants;
import org.firstinspires.ftc.teamcode.PoseStorage;
import org.firstinspires.ftc.teamcode.TelemetryData;
import org.firstinspires.ftc.teamcode.Turret;
import org.firstinspires.ftc.teamcode.TurretConstants;

public abstract class MainTeleOp extends LinearOpMode {

    protected abstract boolean isRed();

    private final Hardware robot = Hardware.getInstance();
    private final TelemetryData telemetryData = new TelemetryData();
    private final ElapsedTime matchTimer = new ElapsedTime();
    private final ElapsedTime sampleTimer = new ElapsedTime();
    private final ElapsedTime readyTimer = new ElapsedTime();
    private static final int MS_TRANSMISSION_INTERVAL = 50;

    @Override
    public void runOpMode() {
        robot.init(hardwareMap);
        PoseStorage.isRed = isRed();
        Localizer localizer = new Localizer(robot, hardwareMap);
        Turret turret = new Turret(robot.rotator);
        telemetry.setMsTransmissionInterval(MS_TRANSMISSION_INTERVAL);

        boolean hasRealPose = PoseStorage.hasPose;
        if (hasRealPose) {
            localizer.setPose(PoseStorage.x, PoseStorage.y, PoseStorage.headingDeg);
        }

        while (opModeInInit()) {
            if (gamepad1.right_stick_button) turret.zero(); // turret facing forward
            telemetry.addData("Alliance", PoseStorage.isRed ? "RED" : "BLUE");
            telemetry.addData("Pose source", hasRealPose ? "saved" : "NONE - run auto first, aim will be wrong");
            telemetry.addData("Turret angle", "%.1f deg", turret.getAngleDeg());
            telemetry.update();
        }

        matchTimer.reset();
        sampleTimer.reset();
        int cell = PoseStorage.cell;
        boolean lastA = false;
        double targetTps = TurretConstants.SHOOTER_RPM * TurretConstants.SHOOTER_TICKS_PER_REV / 60.0;

        while (opModeIsActive()) {
            localizer.update();

            if (gamepad1.right_stick_button) turret.zero();
            // Press A after your hive tips to aim at the other cell
            if (gamepad1.a && !lastA) cell = 1 - cell;
            lastA = gamepad1.a;
            PoseStorage.cell = cell;

            double[][] cells = PoseStorage.isRed ? TurretConstants.RED_CELLS : TurretConstants.BLUE_CELLS;
            turret.aimAt(cells[cell], localizer);

            drive(gamepad1.left_stick_x * 1.1, -gamepad1.left_stick_y, gamepad1.right_stick_x);

            // flywheel runs the whole match
            robot.shooter.setVelocity(targetTps);
            double velocity = robot.shooter.getVelocity();
            if (velocity < targetTps * MatchConstants.READY_THRESHOLD) readyTimer.reset();
            boolean ready = readyTimer.milliseconds() > MatchConstants.READY_TIME_MS;
            boolean onTarget = turret.onTarget();
            handleFeed(ready && onTarget);

            double rpm = velocity * 60.0 / TurretConstants.SHOOTER_TICKS_PER_REV;
            double redDistance = hiveDistance(TurretConstants.RED_CELLS, localizer);
            double blueDistance = hiveDistance(TurretConstants.BLUE_CELLS, localizer);

            if (sampleTimer.milliseconds() >= MS_TRANSMISSION_INTERVAL) {
                telemetryData.addSample(
                        matchTimer.seconds(),
                        robot.rf.getPower(), robot.lf.getPower(), robot.rb.getPower(), robot.lb.getPower(),
                        rpm, robot.stopper.getVelocity(), robot.it.getPower(), robot.getBatteryVoltage(),
                        localizer.x, localizer.y, Math.toDegrees(localizer.heading),
                        turret.distance, redDistance, blueDistance,
                        turret.getAngleDeg(), turret.targetDeg);
                sampleTimer.reset();
            }

            telemetry.addData("Distance to target CELL", "%.1f in", turret.distance);
            telemetry.addData("Distance to RED hive", "%.1f in", redDistance);
            telemetry.addData("Distance to BLUE hive", "%.1f in", blueDistance);
            telemetry.addData("Turret angle", "%.1f deg", turret.getAngleDeg());
            telemetry.addData("Turret target", "%.1f deg", turret.targetDeg);
            telemetry.addData("Aimed", onTarget);
            telemetry.addData("Shooter RPM", "%.0f (ready: %b)", rpm, ready);
            telemetry.addData("Pose", "x %.1f, y %.1f, h %.0f",
                    localizer.x, localizer.y, Math.toDegrees(localizer.heading));
            telemetry.addData("Alliance / cell", "%s / %d", PoseStorage.isRed ? "RED" : "BLUE", cell);
            telemetry.addData("Battery", "%.2fV", robot.getBatteryVoltage());
            telemetry.update();

            if (hasRealPose) {
                PoseStorage.x = localizer.x;
                PoseStorage.y = localizer.y;
                PoseStorage.headingDeg = Math.toDegrees(localizer.heading);
                PoseStorage.hasPose = true;
            }
        }
        telemetryData.exportToCsv();
    }

    private double hiveDistance(double[][] cells, Localizer p) {
        return Math.hypot((cells[0][0] + cells[1][0]) / 2 - p.x, (cells[0][1] + cells[1][1]) / 2 - p.y);
    }

    private void drive(double x, double y, double turn) {
        double d = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(turn), 1);
        robot.setPower((y + x + turn) / d, (y - x - turn) / d, (y - x + turn) / d, (y + x - turn) / d);
    }

    // bumpers/dpad are manual. hold Y to shoot, feeds only when at speed and aimed.
    private void handleFeed(boolean canShoot) {
        if (gamepad1.left_bumper) {
            robot.it.setPower(-1);
            robot.stopper.setPower(1);
        } else if (gamepad1.right_bumper) {
            robot.it.setPower(0.8);
            robot.stopper.setPower(0);
        } else if (gamepad1.dpad_down) {
            robot.it.setPower(0);
            robot.stopper.setPower(1);
        } else if (gamepad1.dpad_up) {
            robot.it.setPower(0);
            robot.stopper.setPower(-1);
        } else if (gamepad1.y && canShoot) {
            robot.it.setPower(MatchConstants.INTAKE_FEED_PWR);
            robot.stopper.setVelocity(-MatchConstants.STOPPER_VELOCITY);
        } else {
            robot.it.setPower(0);
            robot.stopper.setPower(0);
        }
    }
}