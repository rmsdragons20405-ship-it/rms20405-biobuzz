package org.firstinspires.ftc.teamcode.teleop;

import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.mechanisms.FlowerIntake;
import org.firstinspires.ftc.teamcode.mechanisms.Gate;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Launcher;
import org.firstinspires.ftc.teamcode.mechanisms.MecanumDrivetrain;
import org.firstinspires.ftc.teamcode.mechanisms.Transfer;

@TeleOp(name = "biobuzzTeleopV1")
public class biobuzzTeleOpV1 extends OpMode {
    private MecanumDrivetrain drivetrain;
    private Intake intakeMotor;
    private Transfer transferMotor;
    private Launcher launcherMotor, counterRoller;
    private Gate gate;

    private boolean isLauncherRunning = false;
    public double highVelocity = 1140;
    public double lowVelocity = 900;
    double LauncherP = 0.2;
    double LauncherF = 4;
    double CounterP = 1;
    double CounterF = 9;

    double[] stepSizes = {10.0, 1.0, 0.1, 0.01, 0.001};
    int stepIndex = 1;
    double curTargetVelocity = highVelocity;
    private Timer timer;

    @Override
    public void init() {
        drivetrain = new MecanumDrivetrain(hardwareMap);
        intakeMotor = new Intake(hardwareMap);
        transferMotor = new Transfer(hardwareMap);
        launcherMotor = new Launcher(hardwareMap);
        counterRoller = new Launcher(hardwareMap);
        gate = new Gate(hardwareMap);

        PIDFCoefficients launcherpidfCoefficients = new PIDFCoefficients(LauncherP, 0, 0, LauncherF);
        launcherMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, launcherpidfCoefficients);

        PIDFCoefficients counterRollerpidfCoefficients = new PIDFCoefficients(CounterP, 0, 0, CounterF);
        counterRoller.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, counterRollerpidfCoefficients);

        timer = new Timer();
        timer.resetTimer();
        telemetry.addLine("Init Complete");
    }

    @Override
    public void start() {
        super.start();
    }

    @Override
    public void loop() {
        drivetrain.drive(-gamepad1.left_stick_y, gamepad1.right_stick_x, gamepad1.left_stick_x);


        if (gamepad1.rightBumperWasPressed()) {
            curTargetVelocity = (curTargetVelocity == highVelocity) ? lowVelocity : highVelocity;
        }


        if (gamepad1.leftBumperWasPressed()) {
            stepIndex = (stepIndex + 1) % stepSizes.length;
        }


        if (gamepad1.dpadUpWasPressed()) {
            LauncherP += stepSizes[stepIndex];
        }
        if (gamepad1.dpadDownWasPressed()) {
            LauncherP -= stepSizes[stepIndex];
        }
        if (gamepad1.dpadRightWasPressed()) {
            LauncherF += stepSizes[stepIndex];
        }
        if (gamepad1.dpadLeftWasPressed()) {
            LauncherF -= stepSizes[stepIndex];
        }


        if (gamepad1.yWasPressed()) {
            CounterP += stepSizes[stepIndex];
        }
        if (gamepad1.aWasPressed()) {
            CounterP -= stepSizes[stepIndex];
        }
        if (gamepad1.bWasPressed()) {
            CounterF += stepSizes[stepIndex];
        }
        if (gamepad1.xWasPressed()) {
            CounterF -= stepSizes[stepIndex];
        }


        if (gamepad2.a) {
            intakeMotor.intakeOn();
            counterRoller.counterRollerOn();
            isLauncherRunning = true;
        }


        if (gamepad2.b) {
            intakeMotor.intakeOff();
            transferMotor.transferOff();
            counterRoller.counterRollerOff();
            isLauncherRunning = false;
        }


        if (gamepad2.x) {
            transferMotor.transferReverse();
            intakeMotor.intakeReverse();
            isLauncherRunning = false;
        }


        if (gamepad2.left_bumper) {
            transferMotor.transferOn();
        }
        if (gamepad2.right_bumper) {
            transferMotor.transferOff();
        }

        if(gamepad2.left_trigger_pressed) {
            gate.gateClosed();
        }

        if(gamepad2.right_trigger_pressed) {
            gate.gateOpen();
        }



        PIDFCoefficients launcherpidfCoefficients = new PIDFCoefficients(LauncherP, 0, 0, LauncherF);
        launcherMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, launcherpidfCoefficients);

        PIDFCoefficients counterRollerpidfCoefficients = new PIDFCoefficients(CounterP, 0, 0, CounterF);
        counterRoller.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, counterRollerpidfCoefficients);

        if (isLauncherRunning) {
            launcherMotor.setVelocity(curTargetVelocity);
            counterRoller.setVelocity(curTargetVelocity);
        } else {
            launcherMotor.setVelocity(0);
            counterRoller.setVelocity(0);
        }

        // Telemetry
        double curLauncherVel = launcherMotor.getVelocity();
        double launcherError = curTargetVelocity - curLauncherVel;

        double curCounterVel = counterRoller.getVelocity();
        double counterError = curTargetVelocity - curCounterVel;

        double actualLVelo = -1 * curLauncherVel;
        double actualCRVelo = -1 * curCounterVel;



        telemetry.addData("Target Velocity", "%.2f (G1 RB to toggle)", curTargetVelocity);
        telemetry.addData("Step Size", "%.4f (G1 LB to cycle)", stepSizes[stepIndex]);
        telemetry.addLine("--------------------------------");
        telemetry.addData("Launcher Vel / Err", "%.2f / %.2f", actualLVelo, launcherError);
        telemetry.addData("Launcher P", "%.4f (D-Pad U/D)", LauncherP);
        telemetry.addData("Launcher F", "%.4f (D-Pad L/R)", LauncherF);
        telemetry.addLine("-----------------------------");
        telemetry.addData("Counter Vel / Err", "%.2f / %.2f", actualCRVelo, counterError);
        telemetry.addData("Counter P", "%.4f (Y/A)", CounterP);
        telemetry.addData("Counter F", "%.4f (B/X)", CounterF);
    }
}
