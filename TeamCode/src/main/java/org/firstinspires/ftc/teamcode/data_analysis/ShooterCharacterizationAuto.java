// used for testing in dual shooter analysis, no longer needed but keeping just in case


//package org.firstinspires.ftc.teamcode.data_analysis;
//
//import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
//import com.qualcomm.robotcore.eventloop.opmode.OpMode;
//import com.qualcomm.robotcore.util.ElapsedTime;
//
//import org.firstinspires.ftc.teamcode.Hardware;
//import org.firstinspires.ftc.teamcode.MatchConstants;
//import org.firstinspires.ftc.teamcode.TelemetryData;
//
//@Autonomous(name = "Shooter 30-Trial Test", group = "DataAnalysis")
//public class ShooterCharacterizationAuto extends OpMode {
//
//    private final Hardware robot = Hardware.getInstance();
//    private final TrialTelemetryData logger = new TrialTelemetryData(); // actually logs data for Python
//
//    // test parameters
//    private static final int TOTAL_TRIALS = 30;
//    private static final double SHOOT_DURATION_SEC = 15.0;
//    private static final double REST_DURATION_SEC = 5.0;
//    private static final double SPINUP_TIMEOUT_SEC = 4.0;
//    private static final double STOP_VELOCITY_THRESHOLD = 5.0;
//    private static final double SAMPLE_INTERVAL_SEC = 0.065;
//
//    private final ElapsedTime stateTimer = new ElapsedTime();
//    private final ElapsedTime trialTimer = new ElapsedTime();
//    private final ElapsedTime sampleTimer = new ElapsedTime();
//
//    private int currentTrial = 1;
//    private boolean flywheelReady = false;
//    private double readyStart = -1;
//    private boolean csvExported = false;
//
//    public enum TestState {
//        SHOOT,
//        COAST_DOWN,
//        REST,
//        DONE
//    }
//
//    private TestState state;
//
//    private void spinUp() {
//        robot.rs.setVelocity(-MatchConstants.TARGET_VELOCITY);
//        robot.ls.setVelocity(MatchConstants.TARGET_VELOCITY);
//    }
//
//    private void stopShooter() {
//        robot.rs.setVelocity(0);
//        robot.ls.setVelocity(0);
//        robot.it.setPower(0);
//        robot.stopper.setVelocity(0);
//    }
//
//    private boolean areFlywheelsStopped() {
//        return Math.abs(robot.rs.getVelocity()) < STOP_VELOCITY_THRESHOLD
//                && Math.abs(robot.ls.getVelocity()) < STOP_VELOCITY_THRESHOLD;
//    }
//
//    private boolean shootForDuration() {
//        spinUp();
//
//        boolean atSpeed = Math.abs(robot.rs.getVelocity()) > MatchConstants.TARGET_VELOCITY * MatchConstants.READY_THRESHOLD
//                && Math.abs(robot.ls.getVelocity()) > MatchConstants.TARGET_VELOCITY * MatchConstants.READY_THRESHOLD;
//
//        if (!flywheelReady) {
//            if (atSpeed) {
//                if (readyStart < 0) readyStart = stateTimer.seconds();
//                if (stateTimer.seconds() - readyStart > MatchConstants.READY_TIME_SEC) {
//                    flywheelReady = true;
//                }
//            } else {
//                readyStart = -1;
//                if (stateTimer.seconds() > SPINUP_TIMEOUT_SEC) {
//                    flywheelReady = true;
//                }
//            }
//        }
//
//        if (flywheelReady) {
//            robot.it.setPower(MatchConstants.INTAKE_FEED_PWR);
//            robot.stopper.setVelocity(-MatchConstants.STOPPER_VELOCITY);
//        } else {
//            robot.it.setPower(0);
//            robot.stopper.setVelocity(0);
//        }
//
//        if (stateTimer.seconds() >= SHOOT_DURATION_SEC) {
//            stopShooter();
//            return true;
//        }
//
//        return false;
//    }
//
//    private void recordSample() {
//        logger.addSample(
//                currentTrial,
//                trialTimer.seconds(),
//                robot.rf.getPower(),
//                robot.lf.getPower(),
//                robot.rb.getPower(),
//                robot.lb.getPower(),
//                robot.rs.getVelocity(),
//                robot.ls.getVelocity(),
//                robot.stopper.getPower(),
//                robot.it.getPower(),
//                robot.getBatteryVoltage()
//        );
//    }
//
//    private void logSampleIfDue() {
//        if (sampleTimer.seconds() >= SAMPLE_INTERVAL_SEC) {
//            recordSample();
//            sampleTimer.reset();
//        }
//    }
//
//    private void exportCsvOnce() {
//        if (!csvExported && logger.getSampleCount() > 0) {
//            logger.exportToCsv();
//            csvExported = true;
//        }
//    }
//
//    private void setState(TestState newState) {
//        state = newState;
//        stateTimer.reset();
//    }
//
//    private void stateUpdate() {
//        switch (state) {
//            case SHOOT:
//                logSampleIfDue();
//                if (shootForDuration()) {
//                    setState(TestState.COAST_DOWN);
//                }
//                break;
//
//            case COAST_DOWN:
//                stopShooter();
//                logSampleIfDue();
//
//                if (areFlywheelsStopped()) {
//                    recordSample(); // Final settled 0-velocity point for this trial
//                    if (currentTrial >= TOTAL_TRIALS) {
//                        setState(TestState.DONE);
//                    } else {
//                        setState(TestState.REST);
//                    }
//                }
//                break;
//
//            case REST:
//                stopShooter();
//                if (stateTimer.seconds() >= REST_DURATION_SEC) {
//                    currentTrial++;
//                    flywheelReady = false;
//                    readyStart = -1;
//                    trialTimer.reset();
//                    sampleTimer.reset();
//                    setState(TestState.SHOOT);
//                }
//                break;
//
//            case DONE:
//                stopShooter();
//                exportCsvOnce();
//                break;
//        }
//    }
//
//    @Override
//    public void init() {
//        robot.init(hardwareMap);
//        currentTrial = 1;
//        csvExported = false;
//        state = TestState.SHOOT;
//    }
//
//    @Override
//    public void start() {
//        stateTimer.reset();
//        trialTimer.reset();
//        sampleTimer.reset();
//        flywheelReady = false;
//        readyStart = -1;
//    }
//
//    @Override
//    public void loop() {
//        stateUpdate();
//
//        telemetry.addData("State", state);
//        telemetry.addData("Trial", currentTrial + " / " + TOTAL_TRIALS);
//        telemetry.addData("Trial Time", String.format("%.1f s", trialTimer.seconds()));
//        telemetry.addData("Right Shooter Velocity", String.format("%.0f", robot.rs.getVelocity()));
//        telemetry.addData("Left Shooter Velocity", String.format("%.0f", robot.ls.getVelocity()));
//        telemetry.addData("Battery", String.format("%.2f V", robot.getBatteryVoltage()));
//        if (csvExported) {
//            telemetry.addData("CSV", "EXPORTED (" + logger.getSampleCount() + " rows)");
//        }
//        telemetry.update();
//    }
//
//    @Override
//    public void stop() {
//        stopShooter();
//        exportCsvOnce();
//    }
//}
