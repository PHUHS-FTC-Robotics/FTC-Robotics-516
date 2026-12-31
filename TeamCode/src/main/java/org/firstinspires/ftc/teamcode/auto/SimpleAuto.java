package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.Hardware;
import org.firstinspires.ftc.teamcode.MatchConstants;
import org.firstinspires.ftc.teamcode.PoseStorage;
import org.firstinspires.ftc.teamcode.Turret;
import org.firstinspires.ftc.teamcode.TurretConstants;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "Simple Auto (Any Color)")
public class SimpleAuto extends OpMode {

    private final Hardware robot = Hardware.getInstance();

    private final PoseFactory p = PoseFactory.degrees();
    private final Pose startPose = p.of(55.7, 8, 90);
    private final Pose shootPose = p.of(55.7, 20, 90); // straight forward, slightly off the wall
    private final Pose parkPose = p.of(10, 130, 90);   // top of the field, leftmost side

    // two waypoints that swing the robot out left, around the center structures, before parking
    private final Pose waypoint1 = p.of(25, 45, 90);
    private final Pose waypoint2 = p.of(15, 95, 90);

    private static final double SPINUP_TIMEOUT_SEC = 4.0;

    private Follower follower;
    private Turret turret;
    private final ElapsedTime stateTimer = new ElapsedTime();

    private Pose[] route;
    private int routeIndex = 0;

    private boolean pathStarted = false;
    private boolean feeding = false;
    private double readyStart = -1;

    public enum AutoState {
        DRIVE_STRAIGHT,
        SHOOT,
        ROUTE_TO_PARK,
        IDLE
    }

    private AutoState state;
    private Pose[] buildRoute() {
        return new Pose[]{waypoint1, waypoint2, parkPose};
    }

    private Path lineBetween(Pose a, Pose b) {
        return line(a, b).linear(a, b);
    }

    private double targetTps() {
        return TurretConstants.SHOOTER_RPM * TurretConstants.SHOOTER_TICKS_PER_REV / 60.0;
    }

    private void trackAndSpin() {
        robot.shooter.setVelocity(targetTps());
        double[][] cells = PoseStorage.isRed ? TurretConstants.RED_CELLS : TurretConstants.BLUE_CELLS;
        turret.aimAt(cells[PoseStorage.cell],
                follower.pose().x(), follower.pose().y(), follower.pose().heading());
    }

    private void stopFeed() {
        robot.it.setPower(0);
        robot.stopper.setVelocity(0);
    }

    // returns true when the shot sequence is finished
    private boolean shoot() {
        if (!feeding) {
            boolean atSpeed = Math.abs(robot.shooter.getVelocity())
                    > targetTps() * MatchConstants.READY_THRESHOLD;

            if (atSpeed && turret.onTarget()) {
                if (readyStart < 0) readyStart = stateTimer.seconds();
                feeding = stateTimer.seconds() - readyStart > MatchConstants.READY_TIME_SEC;
            } else {
                readyStart = -1;
            }

            if (!feeding && stateTimer.seconds() > SPINUP_TIMEOUT_SEC) {
                // aimed but slightly under speed, shoot anyway. Not aimed? skip and go park.
                if (!turret.onTarget()) return true;
                feeding = true;
            }

            if (feeding) stateTimer.reset();
            return false;
        }

        robot.it.setPower(MatchConstants.INTAKE_FEED_PWR);
        robot.stopper.setVelocity(-MatchConstants.STOPPER_VELOCITY);

        if (stateTimer.seconds() > MatchConstants.FEED_TIME_SEC) {
            stopFeed();
            return true;
        }
        return false;
    }

    private void setState(AutoState newState) {
        state = newState;
        stateTimer.reset();
        pathStarted = false;
    }

    private void stateUpdate() {
        switch (state) {
            case DRIVE_STRAIGHT:
                if (!pathStarted) {
                    follower.follow(lineBetween(startPose, shootPose));
                    pathStarted = true;
                } else if (!follower.isBusy()) {
                    feeding = false;
                    readyStart = -1;
                    setState(AutoState.SHOOT);
                }
                break;

            case SHOOT:
                if (shoot()) {
                    routeIndex = 0;
                    setState(AutoState.ROUTE_TO_PARK);
                }
                break;

            case ROUTE_TO_PARK:
                if (!pathStarted) {
                    Pose from = (routeIndex == 0) ? shootPose : route[routeIndex - 1];
                    follower.follow(lineBetween(from, route[routeIndex]));
                    pathStarted = true;
                } else if (!follower.isBusy()) {
                    routeIndex++;
                    if (routeIndex >= route.length) {
                        setState(AutoState.IDLE);
                    } else {
                        pathStarted = false; // go on to the next waypoint
                    }
                }
                break;

            case IDLE:
                stopFeed();
                break;
        }
    }

    private void savePose() {
        PoseStorage.x = follower.pose().x();
        PoseStorage.y = follower.pose().y();
        PoseStorage.headingDeg = Math.toDegrees(follower.pose().heading());
        PoseStorage.hasPose = true;
    }

    @Override
    public void init() {
        robot.init(hardwareMap);
        turret = new Turret(robot.rotator);
        turret.zero(); // turret MUST be facing forward when you press INIT
        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        follower.update();
        route = buildRoute();
        state = AutoState.DRIVE_STRAIGHT;
        PoseStorage.cell = 0;
        savePose();
    }

    @Override
    public void init_loop() {
        if (gamepad1.dpad_left) PoseStorage.isRed = false;
        if (gamepad1.dpad_right) PoseStorage.isRed = true;
        if (gamepad1.left_bumper) PoseStorage.cell = 0;
        if (gamepad1.right_bumper) PoseStorage.cell = 1;
        telemetry.addData("Alliance (dpad left=blue, right=red)", PoseStorage.isRed ? "RED" : "BLUE");
        telemetry.addData("CELL (left/right bumper)", PoseStorage.cell);
        telemetry.update();
    }

    @Override
    public void start() {
        stateTimer.reset();
    }

    @Override
    public void loop() {
        follower.update();
        trackAndSpin();
        stateUpdate();
        savePose();

        telemetry.addData("State", state);
        telemetry.addData("Route leg", (routeIndex + 1) + "/" + route.length);
        telemetry.addData("Follower mode", follower.mode());
        telemetry.addData("X", "%.1f", follower.pose().x());
        telemetry.addData("Y", "%.1f", follower.pose().y());
        telemetry.addData("Heading", "%.1f", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Distance to CELL", "%.1f in", turret.distance);
        telemetry.addData("Turret angle / target", "%.1f / %.1f", turret.getAngleDeg(), turret.targetDeg);
        telemetry.addData("Shooter RPM", "%.0f",
                robot.shooter.getVelocity() * 60.0 / TurretConstants.SHOOTER_TICKS_PER_REV);
        telemetry.update();
    }

    @Override
    public void stop() {
        stopFeed();
        robot.shooter.setVelocity(0);
        turret.stop();
    }
}