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
import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "Simple Auto (Any Color)")
public class SimpleAuto extends OpMode {

    private final Hardware robot = Hardware.getInstance();

    // Poses - the robot stays at 90 degrees the whole auto
    private final PoseFactory p = PoseFactory.degrees();
    private final Pose startPose = p.of(55.7, 8, 90);
    private final Pose shootPose = p.of(55.7, 20, 90); // straight forward, slightly off the wall
    private final Pose parkPose = p.of(10, 130, 90);   // top of the field, leftmost side

    // two waypoints that swing the robot out left, around the center structures, before parking.
    private final Pose waypoint1 = p.of(25, 45, 90);
    private final Pose waypoint2 = p.of(15, 95, 90);

    private static final double SPINUP_TIMEOUT_SEC = 4.0;

    private Follower follower;
    private final ElapsedTime stateTimer = new ElapsedTime();

    private Pose[] route;
    private int routeIndex = 0;

    private boolean pathStarted = false;
    private boolean flywheelReady = false;
    private double readyStart = -1;

    public enum AutoState {
        DRIVE_STRAIGHT,
        SHOOT,
        ROUTE_TO_PARK,
        IDLE
    }

    private AutoState state;

    /** Route after shooting: waypoint 1 -> waypoint 2 -> park. */
    private Pose[] buildRoute() {
        return new Pose[]{waypoint1, waypoint2, parkPose};
    }

    private Path lineBetween(Pose a, Pose b) {
        return line(a, b).linear(a, b);
    }

    private void spinUp() {
        robot.rs.setVelocity(-MatchConstants.TARGET_VELOCITY);
        robot.ls.setVelocity(MatchConstants.TARGET_VELOCITY);
    }

    private void stopShooter() {
        robot.rs.setVelocity(0);
        robot.ls.setVelocity(0);
        robot.it.setPower(0);
        robot.stopper.setVelocity(0);
    }

    /** Returns true when the shot sequence is finished. */
    private boolean shoot() {
        spinUp();

        boolean atSpeed = Math.abs(robot.rs.getVelocity()) > MatchConstants.TARGET_VELOCITY * MatchConstants.READY_THRESHOLD
                && Math.abs(robot.ls.getVelocity()) > MatchConstants.TARGET_VELOCITY * MatchConstants.READY_THRESHOLD;

        if (!flywheelReady) {
            if (atSpeed) {
                if (readyStart < 0) readyStart = stateTimer.seconds();
                if (stateTimer.seconds() - readyStart > MatchConstants.READY_TIME_SEC) {
                    flywheelReady = true;
                    stateTimer.reset(); // start feed timer
                }
            } else {
                readyStart = -1;
                if (stateTimer.seconds() > SPINUP_TIMEOUT_SEC) {
                    flywheelReady = true;
                    stateTimer.reset();
                }
            }
            return false;
        }

        robot.it.setPower(MatchConstants.INTAKE_FEED_PWR);
        robot.stopper.setVelocity(-MatchConstants.STOPPER_VELOCITY);

        if (stateTimer.seconds() > MatchConstants.FEED_TIME_SEC) {
            stopShooter();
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
                spinUp(); // spin up while driving to save time
                if (!pathStarted) {
                    follower.follow(lineBetween(startPose, shootPose));
                    pathStarted = true;
                } else if (!follower.isBusy()) {
                    flywheelReady = false;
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
                stopShooter();
                break;
        }
    }

    @Override
    public void init() {
        robot.init(hardwareMap);
        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        follower.update();
        route = buildRoute();
        state = AutoState.DRIVE_STRAIGHT;
    }

    @Override
    public void start() {
        stateTimer.reset();
    }

    @Override
    public void loop() {
        follower.update();
        stateUpdate();

        telemetry.addData("State", state);
        telemetry.addData("Route leg", (routeIndex + 1) + "/" + route.length);
        telemetry.addData("Follower mode", follower.mode());
        telemetry.addData("X", String.format("%.1f", follower.pose().x()));
        telemetry.addData("Y", String.format("%.1f", follower.pose().y()));
        telemetry.addData("Heading", String.format("%.1f", Math.toDegrees(follower.pose().heading())));
        telemetry.addData("Right Shooter Velocity", String.format("%.0f", robot.rs.getVelocity()));
        telemetry.addData("Left Shooter Velocity", String.format("%.0f", robot.ls.getVelocity()));
        telemetry.update();
    }

    @Override
    public void stop() {
        stopShooter();
    }
}