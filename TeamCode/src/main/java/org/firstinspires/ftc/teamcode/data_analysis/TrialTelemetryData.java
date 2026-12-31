// used for testing in dual shooter analysis, no longer needed but keeping just in case


//package org.firstinspires.ftc.teamcode.data_analysis;
//
//import com.qualcomm.robotcore.util.RobotLog;
//
//import java.io.File;
//import java.io.FileWriter;
//import java.io.IOException;
//import java.io.PrintWriter;
//import java.text.SimpleDateFormat;
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.Locale;
//
//// this file pairs with ShooterCharacterizationAuto.java as an exporter for Python data analysis
//
//public class TrialTelemetryData {
//
//    private final ArrayList<Integer> trialIdLog = new ArrayList<>();
//    private final ArrayList<Double> timeLog = new ArrayList<>();
//    private final ArrayList<Double> rfPowerLog = new ArrayList<>();
//    private final ArrayList<Double> lfPowerLog = new ArrayList<>();
//    private final ArrayList<Double> rbPowerLog = new ArrayList<>();
//    private final ArrayList<Double> lbPowerLog = new ArrayList<>();
//    private final ArrayList<Double> shootPowerRs = new ArrayList<>();
//    private final ArrayList<Double> shootPowerLs = new ArrayList<>();
//    private final ArrayList<Double> stopperPowerLog = new ArrayList<>();
//    private final ArrayList<Double> itPowerLog = new ArrayList<>();
//    private final ArrayList<Double> batteryLog = new ArrayList<>();
//
//    public void addSample(
//            int trialId,
//            double time,
//            double rfPower,
//            double lfPower,
//            double rbPower,
//            double lbPower,
//            double shootPowerRight,
//            double shootPowerLeft,
//            double stopperPower,
//            double itPower,
//            double batteryVoltage
//    ) {
//        trialIdLog.add(trialId);
//        timeLog.add(time);
//        rfPowerLog.add(rfPower);
//        lfPowerLog.add(lfPower);
//        rbPowerLog.add(rbPower);
//        lbPowerLog.add(lbPower);
//        shootPowerRs.add(shootPowerRight);
//        shootPowerLs.add(shootPowerLeft);
//        stopperPowerLog.add(stopperPower);
//        itPowerLog.add(itPower);
//        batteryLog.add(batteryVoltage);
//    }
//
//    public int getSampleCount() {
//        return timeLog.size();
//    }
//
//    public void exportToCsv() {
//        File directory = new File("/sdcard/FIRST/data");
//        if (!directory.exists()) {
//            directory.mkdirs();
//        }
//
//        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
//        File file = new File(directory, "data_shooting_trials_" + timestamp + ".csv");
//
//        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
//            writer.println(
//                    "trial_id,time_seconds,rf_power,lf_power,rb_power,lb_power,shoot_rs,shoot_ls,stopper_power,it_power,battery_voltage"
//            );
//
//            for (int i = 0; i < timeLog.size(); i++) {
//                writer.println(
//                        trialIdLog.get(i) + "," +
//                                String.format(Locale.US, "%.3f", timeLog.get(i)) + "," +
//                                rfPowerLog.get(i) + "," +
//                                lfPowerLog.get(i) + "," +
//                                rbPowerLog.get(i) + "," +
//                                lbPowerLog.get(i) + "," +
//                                shootPowerRs.get(i) + "," +
//                                shootPowerLs.get(i) + "," +
//                                stopperPowerLog.get(i) + "," +
//                                itPowerLog.get(i) + "," +
//                                batteryLog.get(i)
//                );
//            }
//
//            RobotLog.ii("CSV_EXPORT", "Exported: " + file.getAbsolutePath());
//        } catch (IOException e) {
//            RobotLog.ee("CSV_EXPORT", "Write Error: " + e.getMessage());
//        }
//    }
//}
