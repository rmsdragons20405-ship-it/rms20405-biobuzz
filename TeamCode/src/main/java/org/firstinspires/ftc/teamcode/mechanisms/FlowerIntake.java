package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class FlowerIntake {
    private Servo FlowerIntake;

    public FlowerIntake(HardwareMap hwMap){
        FlowerIntake = hwMap.get(Servo.class, "ServoGate");
        }

    public void FlowerUp(){
        FlowerIntake.setPosition(0);
    }
}
