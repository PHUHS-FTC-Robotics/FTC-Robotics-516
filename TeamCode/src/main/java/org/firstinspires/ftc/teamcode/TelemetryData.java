package org.firstinspires.ftc.teamcode;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.text.SimpleDateFormat;

public class TelemetryData {

    private final ArrayList<double[]> samples = new ArrayList<>();

    // Argument order must match the CSV header below
    public void addSample(
            double time,
            double rfPower,
            double lfPower,
            double rbPower,
            double lbPower,
            double shooterRpm,
            double stopperVelocity,
            double itPower,
            double batteryVoltage,
            double x,
            double y,
            double heading,
            double targetDistance,
            double redDistance,
            double blueDistance,
            double turretAngle,
            double turretTarget
    ) {
        samples.add(new double[] {
                time, rfPower, lfPower, rbPower, lbPower, shooterRpm, stopperVelocity, itPower, batteryVoltage, x, y, heading, targetDistance, redDistance, blueDistance, turretAngle, turretTarget
        });
    }

    public int getSampleCount() {
        return samples.size();
    }

    public void exportToCsv() {
        File directory = new File("/sdcard/FIRST/data");
        if (!directory.exists()) directory.mkdirs();

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        File file = new File(directory, "data_telemetry_" + timestamp + ".csv");

        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println("time_seconds,rf_power,lf_power,rb_power,lb_power,shooter_rpm,stopper_velocity,it_power,battery_voltage,x_in,y_in,heading_deg,target_distance_in,red_distance_in,blue_distance_in,turret_deg,turret_target_deg");
            for (double[] row : samples) {
                StringBuilder line = new StringBuilder();
                for (int i = 0; i < row.length; i++) {
                    if (i > 0) line.append(',');
                    line.append(row[i]);
                }
                writer.println(line);
            }
            com.qualcomm.robotcore.util.RobotLog.ii("CSV_EXPORT", "Exported: " + file.getAbsolutePath());
        } catch (IOException e) {
            com.qualcomm.robotcore.util.RobotLog.ee("CSV_EXPORT", "Write Error: " + e.getMessage());
        }
    }
}