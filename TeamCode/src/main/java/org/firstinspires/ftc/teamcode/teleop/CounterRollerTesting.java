package org.firstinspires.ftc.teamcode.teleop;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Launcher;
import org.firstinspires.ftc.teamcode.mechanisms.Transfer;
@TeleOp(name = "CounterRollerTesting")
public class CounterRollerTesting extends OpMode {
    private Intake intakeMotor;
    private Transfer transferMotor;
    private Launcher launcherMotor, counterRoller;
    @Override
    public void init(){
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
    public void loop(){
        telemetry.addData("CounterRoller Speed", counterRoller.getVelocity());
        telemetry.addData("Launcher Speed", launcherMotor.getVelocity());

        if (gamepad2.a) {
            intakeMotor.intakeOn();
            counterRoller.counterRollerOn();
            launcherMotor.launcherOn();
        }
        if (gamepad2.b) {
            intakeMotor.intakeOff();
            transferMotor.transferOff();
            counterRoller.counterRollerOff();
            launcherMotor.launcherOff();
        }
        if (gamepad2.x) {
            transferMotor.transferReverse();
            intakeMotor.intakeReverse();
            launcherMotor.launcherReverse();
        }
        if (gamepad2.left_bumper) {
            transferMotor.transferOn();
        }
        if (gamepad2.right_bumper) {
            transferMotor.transferOff();
            telemetry.update();
    }}}
