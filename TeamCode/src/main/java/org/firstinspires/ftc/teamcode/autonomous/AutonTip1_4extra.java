package org.firstinspires.ftc.teamcode.autonomous;

import com.pedropathing.follower.Follower;
import com.pedropathing.geometry.BezierCurve;
import com.pedropathing.geometry.BezierLine;
import com.pedropathing.geometry.Pose;
import com.pedropathing.paths.PathChain;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.pedropathing.util.Timer;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.mechanisms.Intake;
import org.firstinspires.ftc.teamcode.mechanisms.Launcher;
import org.firstinspires.ftc.teamcode.mechanisms.Transfer;
import org.firstinspires.ftc.teamcode.pedroPathing.Constants;
@Disabled // TODO REMOVE THIS WHEN IT IS READY TO TEST
@Autonomous
public class AutonTip1_4extra extends OpMode {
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
        DRIVE_TO_FLOWER,

        INTAKE_FLOWER,

        AWAY_FROM_FLOWER,

        GO_TO_SHOOT,
        SHOOT_TO_PARK
    }

    PathState pathState;

    private final Pose startPose = new Pose(84.44, 133.3, Math.toRadians(270));
    private final Pose nearTheFlower = new Pose(118.88, 94.17, Math.toRadians(0));
    private final Pose nextToFlower = new Pose(126.78, 94.17, Math.toRadians(0));
    private final Pose controlPoint = new Pose(121.41, 43.13);
    private final Pose shootPose = new Pose(82.79, 14.69, Math.toRadians(90));
    private final Pose parkPose = new Pose(128.19, 24.94, Math.toRadians(90));

    private PathChain driveStart_Flower, driveInto_Flower, driveFrom_Flower, driveTo_Shoot, driveShoot_Park;

    public void buildPaths() {
        driveStart_Flower = follower.pathBuilder()
                .addPath(new BezierLine(startPose, nearTheFlower))
                .setLinearHeadingInterpolation(startPose.getHeading(), nearTheFlower.getHeading())
                .build();
        driveInto_Flower = follower.pathBuilder()
                .addPath(new BezierLine(nearTheFlower, nextToFlower))
                .setLinearHeadingInterpolation(nearTheFlower.getHeading(), nextToFlower.getHeading())
                .build();
        driveFrom_Flower = follower.pathBuilder()
                .addPath(new BezierLine(nextToFlower, nearTheFlower))
                .setLinearHeadingInterpolation(nextToFlower.getHeading(), nearTheFlower.getHeading())
                .build();
        driveTo_Shoot = follower.pathBuilder()
                .addPath(new BezierCurve(nearTheFlower, controlPoint, shootPose))
                .setLinearHeadingInterpolation(nearTheFlower.getHeading(), shootPose.getHeading())
                .build();
        driveShoot_Park = follower.pathBuilder()
                .addPath(new BezierLine(shootPose, parkPose))
                .setLinearHeadingInterpolation(shootPose.getHeading(), parkPose.getHeading())
                .build();

    }
    //TODO FINISH THE STATE PATH UPDATE UNDERNEATH HERE!!! IT IS NOT NOT NOT DONE!!!`
    public void statePathUpdate() {
        switch(pathState) {
            case SHOOT_PRELOAD:
                //launcherMotor.launcherOn();
                //counterRoller.counterRollerOn();

                if (!follower.isBusy() && pathTimer.getElapsedTimeSeconds() > 7.5) {
                    //intakeMotor.intakeOn();
                    //transferMotor.transferOn();
                    setPathState(PathState.DRIVE_TO_FLOWER);
                }
                break;
            case DRIVE_TO_FLOWER:

                if (!follower.isBusy() && pathTimer.getElapsedTimeSeconds() > 3) {
                    transferMotor.transferOff();
                    intakeMotor.intakeOff();
                    follower.followPath(driveStart_Flower, true);
                    setPathState(PathState.INTAKE_FLOWER);
                }
                break;
            case INTAKE_FLOWER:

                if (!follower.isBusy()) {
                    follower.followPath(driveInto_Flower, true);
                    setPathState(PathState.AWAY_FROM_FLOWER);
                }
                break;
            case AWAY_FROM_FLOWER:

                if (!follower.isBusy()) {
                    follower.followPath(driveFrom_Flower, true);
                    setPathState(PathState.GO_TO_SHOOT);
                }
            case GO_TO_SHOOT:

                if (!follower.isBusy()) {
                    follower.followPath(driveTo_Shoot, true);
                    setPathState(PathState.SHOOT_TO_PARK);
                }
            case SHOOT_TO_PARK:

                if (!follower.isBusy()) {
                    follower.followPath(driveShoot_Park, true);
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