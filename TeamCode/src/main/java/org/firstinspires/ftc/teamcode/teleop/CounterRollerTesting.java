package org.firstinspires.ftc.teamcode.teleop;

import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Launcher;
import org.firstinspires.ftc.teamcode.mechanisms.Transfer;
@TeleOp(name = "CounterRollerTesting")
public class CounterRollerTesting extends OpMode {
    private TelemetryManager panelsTelemetry;
    private Intake intakeMotor;
    private Transfer transferMotor;
    private Launcher launcherMotor, counterRoller;

    @Override
    public void init() {
        panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
        intakeMotor = new Intake(hardwareMap);
        transferMotor = new Transfer(hardwareMap);
        launcherMotor = new Launcher(hardwareMap);
        counterRoller = new Launcher(hardwareMap);
    }

    @Override
    public void start() {
        super.start();
    }

    @Override
    public void loop() {

        if (gamepad2.a) {
           // intakeMotor.intakeOn();
            counterRoller.counterRollerOn();
            launcherMotor.launcherOn();
        }
        if (gamepad2.b) {
           // intakeMotor.intakeOff();
           // transferMotor.transferOff();
            counterRoller.counterRollerOff();
            launcherMotor.launcherOff();
        }
        if (gamepad2.x) {
            transferMotor.transferReverse();
           // intakeMotor.intakeReverse();
            launcherMotor.launcherReverse();
        }
        if (gamepad2.left_bumper) {
            transferMotor.transferOn();
        }
        if (gamepad2.right_bumper) {
            transferMotor.transferOff();
        }

        panelsTelemetry.addData("CounterRoller Velocity", counterRoller.getVelocity());
        panelsTelemetry.addData("Launcher Velocity", launcherMotor.getVelocity());
        panelsTelemetry.update(telemetry);
    }
}
