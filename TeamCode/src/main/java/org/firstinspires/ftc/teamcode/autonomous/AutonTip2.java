package org.firstinspires.ftc.teamcode.autonomous;

import com.pedropathing.geometry.Pose;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Launcher;
import org.firstinspires.ftc.teamcode.mechanisms.Transfer;

public class AutonTip2 extends OpMode {

    private Launcher counterRoller;

    private DcMotorEx launcherMotor;

    private Transfer transferMotor;

    private Intake intakeMotor;

    public double highVelocity = 1075; //It was 1140(too high)
    public double lowVelocity = 900;
    double P = 0.3;
    double F = 13;
    double curTargetVelocity = highVelocity;


    private Timer pathTimer, opModeTimer;

    public enum PathState {
        SHOOT_PRELOAD,
        MOVE_TO_FLOWER_1,
        INTAKE_FLOWER,
        GO_TO_SHOOT_1,
        MOVE_TO_FLOWER_2,
        INTAKE_FLOWER_2,
        AWAY_FROM_FLOWER,
        GO_TO_SHOOT_2,
        PARK


    }
    PathState pathState;

    private final Pose startPose = new Pose(85.84013605442178, 133.1360544217687, Math.toRadians(270));
    private final Pose nearFlower = new Pose(118.43, 94.57, Math.toRadians(0));
    private final Pose intakedFlower = new Pose(130.65, 94.42, Math.toRadians(0));
    private final Pose controlPoint1 = new Pose(103.03, 25.59);
    private final Pose shootPose = new Pose(83.42, 14.56, Math.toRadians(90));




    @Override
    public void init() {

    }

    @Override
    public void loop() {

    }
}