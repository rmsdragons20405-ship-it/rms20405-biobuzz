/*
This sample FTC OpMode uses methods of the Datalogger class to specify and
collect robot data to be logged in a CSV file, ready for download and charting.

For instructions, see the tutorial at the FTC Wiki:
https://github.com/FIRST-Tech-Challenge/FtcRobotController/wiki/Datalogging


The Datalogger class is suitable for FTC OnBot Java (OBJ) programmers.
Its methods can be made available for FTC Blocks, by creating myBlocks in OBJ.

Android Studio programmers can see instructions in the Datalogger class notes.

Credit to @Windwoes (https://github.com/Windwoes).

*/


package org.firstinspires.ftc.teamcode.datalogging;

import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.VoltageSensor;


import org.firstinspires.ftc.teamcode.mechanisms.Gate;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Transfer;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

@TeleOp(name = "DataLoggerLauncher", group = "Datalogging")
public class DataloggerLauncher extends LinearOpMode
{
    Datalog datalog;
    VoltageSensor battery;
    DcMotorEx launcherMotor, counterRoller;

    Gate gate;

    Intake intakeMotor;
    Transfer transferMotor;

    // Below will be PIDF tuning needs for the launcher motors

    public double highVelocity = 1140;

    double LauncherP = 0.2;
    double LauncherF = 14;
    double CounterP = 1;
    double CounterF = 9;
    double curTargetVelocity = highVelocity;

    Timer timer = new Timer();

    @Override
    public void runOpMode() throws InterruptedException
    {
        // Get devices from the hardwareMap.
        // If needed, change "Control Hub" to (e.g.) "Expansion Hub 1".
        battery = hardwareMap.voltageSensor.get("Control Hub");
        launcherMotor = hardwareMap.get(DcMotorEx.class, "launcher");
        launcherMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        counterRoller = hardwareMap.get(DcMotorEx.class, "counterRoller");
        counterRoller.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        intakeMotor = new Intake(hardwareMap);
        transferMotor = new Transfer(hardwareMap);
        gate = new Gate(hardwareMap);

        PIDFCoefficients launcherpidfCoefficients = new PIDFCoefficients(LauncherP, 0, 0, LauncherF);
        launcherMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, launcherpidfCoefficients);

        PIDFCoefficients counterRollerpidfCoefficients = new PIDFCoefficients(CounterP, 0, 0, CounterF);
        counterRoller.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, counterRollerpidfCoefficients);

        // Initialize the datalog
        String timestamp = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(new Date());
        String filename = "datalog_" + timestamp;

        datalog = new Datalog(filename);

        // You do not need to fill every field of the datalog
        // every time you call writeLine(); those fields will simply
        // contain the last value.
        datalog.opModeStatus.set("INIT");
        datalog.battery.set(battery.getVoltage());
        datalog.writeLine();


        telemetry.setMsTransmissionInterval(50);

        gate.gateClosed();

        waitForStart();

        datalog.opModeStatus.set("RUNNING");

        for (int i = 0; opModeIsActive(); i++)
        {
            // Note that the order in which we set datalog fields
            // does *not* matter! The order is configured inside
            // the Datalog class constructor.

            datalog.loopCounter.set(i);
            datalog.battery.set(battery.getVoltage());

            datalog.launcherRPM.set(-1 * launcherMotor.getVelocity());
            datalog.counterRPM.set(counterRoller.getVelocity());

            // The logged timestamp is taken when writeLine() is called.
            datalog.writeLine();

            // Datalog fields are stored as text only; do not format here.
            telemetry.addData("Launcher RPM", datalog.launcherRPM);
            telemetry.addData("Counter Roller RPM", datalog.counterRPM);
            telemetry.addData("Battery", datalog.battery);

            telemetry.addLine("--------------------------------");
            telemetry.addData("OpMode Status", datalog.opModeStatus);
            telemetry.addData("Loop Counter", datalog.loopCounter);

            telemetry.update();

            sleep(20);

            //Turning the subsystems on:
            intakeMotor.intakeOn();
            transferMotor.transferOn();

            launcherMotor.setVelocity(curTargetVelocity);
            counterRoller.setVelocity(curTargetVelocity);

            //Gate logic:

            if (timer.getElapsedTimeSeconds() > 5 && timer.getElapsedTimeSeconds() <= 7) {
                gate.gateOpen();
            } else if (timer.getElapsedTimeSeconds() > 7) {
                gate.gateClosed();
                timer.resetTimer();
            }




        }

        /*
         * The datalog is automatically closed and flushed to disk after 
         * the OpMode ends - no need to do that manually :')
         */
    }

    /*
     * This class encapsulates all the fields that will go into the datalog.
     */
    public static class Datalog
    {
        // The underlying datalogger object - it cares only about an array of loggable fields
        private final Datalogger datalogger;

        // These are fields that we want in the datalog.
        // Note that order here is NOT important. The order is important in the setFields() call below
        public Datalogger.GenericField opModeStatus = new Datalogger.GenericField("OpModeStatus");
        public Datalogger.GenericField loopCounter  = new Datalogger.GenericField("Loop Counter");
        public Datalogger.GenericField launcherRPM = new Datalogger.GenericField("Launcher RPM");
        public Datalogger.GenericField counterRPM = new Datalogger.GenericField("Counter RPM");
        public Datalogger.GenericField battery = new Datalogger.GenericField("Battery");

        public Datalog(String name)
        {
            // Build the underlying datalog object
            datalogger = new Datalogger.Builder()

                    // Pass through the filename
                    .setFilename(name)

                    // Request an automatic timestamp field
                    .setAutoTimestamp(Datalogger.AutoTimestamp.DECIMAL_SECONDS)

                    // Tell it about the fields we care to log.
                    // Note that order *IS* important here! The order in which we list
                    // the fields is the order in which they will appear in the log.
                    .setFields(
                            opModeStatus,
                            loopCounter,
                            launcherRPM,
                            counterRPM,
                            battery
                    )
                    .build();
        }

        // Tell the datalogger to gather the values of the fields
        // and write a new line in the log.
        public void writeLine()
        {
            datalogger.writeLine();
        }
    }
}
