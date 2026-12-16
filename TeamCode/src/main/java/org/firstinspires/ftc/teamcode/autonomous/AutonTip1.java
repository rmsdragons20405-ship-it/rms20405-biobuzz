package org.firstinspires.ftc.teamcode.autonomous;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Launcher;
import org.firstinspires.ftc.teamcode.mechanisms.Transfer;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;

@Autonomous
public class AutonTip1 extends OpMode {
    private Follower follower;

    private Launcher counterRoller;

    private DcMotorEx launcherMotor;

    private Transfer transferMotor;

    private Intake intakeMotor;
    public double highVelocity = 1075 ; //It was 1140(too high)
    public double lowVelocity = 900;
    double P = 0.3;
    double F = 13;
    double curTargetVelocity = highVelocity;


    private Timer pathTimer, opModeTimer;
    public enum PathState {
        SHOOT_PRELOAD,
        DRIVE_TO_MID,

        MID_TO_PARK;
    }

    PathState pathState;

    private final Pose startPose = new Pose(85.84013605442178, 133.1360544217687, Math.toRadians(270));
    private final Pose middlePose = new Pose(118.81, 94.35, Math.toRadians(270));
    private final Pose parkPose = new Pose(135.48, 49.23, Math.toRadians(270));

    private PathChain driveStart_Middle, driveMiddle_Park;

    public void buildPaths() {
        driveStart_Middle = follower.pathBuilder()
                .addPath(new BezierLine(startPose, middlePose))
                .setLinearHeadingInterpolation(startPose.getHeading(), middlePose.getHeading())
                .build();
        driveMiddle_Park = follower.pathBuilder()
                .addPath(new BezierLine(middlePose, parkPose))
                .setLinearHeadingInterpolation(middlePose.getHeading(), parkPose.getHeading())
                .build();
    }

    public void statePathUpdate() {
        switch(pathState) {
            case SHOOT_PRELOAD:
                //launcherMotor.launcherOn();
                counterRoller.counterRollerOn();

                if (!follower.isBusy() && pathTimer.getElapsedTimeSeconds() > 7.5) {
                    intakeMotor.intakeOn();
                    transferMotor.transferOn();
                    setPathState(PathState.DRIVE_TO_MID);
                }
                break;
            case DRIVE_TO_MID:

                if (!follower.isBusy() && pathTimer.getElapsedTimeSeconds() > 3) {
                    transferMotor.transferOff();
                    intakeMotor.intakeOff();
                    follower.followPath(driveStart_Middle, true);
                    setPathState(PathState.MID_TO_PARK);
                }
                break;
            case MID_TO_PARK:

                if (!follower.isBusy()) {
                    follower.followPath(driveMiddle_Park, true);
                }
                break;


            default:
                telemetry.addLine("No State Running");
                break;
        }
    }
    public void setPathState(PathState newState) {
        pathState = newState;
        pathTimer.resetTimer();
    }

    @Override
    public void init() {
        pathState = PathState.SHOOT_PRELOAD;
        pathTimer = new Timer(); //These timers are used for flywheel logic, like turning on the intake on time.
        opModeTimer = new Timer();
        follower = Constants.createFollower(hardwareMap);
        intakeMotor = new Intake(hardwareMap);
        transferMotor = new Transfer(hardwareMap);
        launcherMotor = hardwareMap.get(DcMotorEx.class, "launcher");
        counterRoller = new Launcher(hardwareMap);
        buildPaths();
        follower.setPose(startPose);
        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(P, 0 ,0, F);
        launcherMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
    }

    @Override
    public void start() {
        opModeTimer.resetTimer();
        setPathState(pathState);
        super.start();
    }

    @Override
    public void loop() {
        follower.update(); //THIS IS THE MOST IMPORTANT LINE OF THE CODE! IT MAKES EVERYTHING RUN!!!!!
        statePathUpdate(); //THIS IS ALSO VERY IMPORTANT! IT CHANGES THE STATE

        telemetry.addData("path state", pathState.toString());
        telemetry.addData("x", follower.getPose().getX());
        telemetry.addData("y", follower.getPose().getY());
        telemetry.addData("heading", follower.getPose().getHeading());
        telemetry.addData("timer", pathTimer.getElapsedTimeSeconds());

        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(P, 0 ,0, F);
        launcherMotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
        launcherMotor.setVelocity(curTargetVelocity);

        double curVelocity = launcherMotor.getVelocity();
        double error = curTargetVelocity -(-curVelocity);

    }
}