package org.firstinspires.ftc.teamcode.mechanisms;

import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Gate {
    private Servo gate;

    public Gate(HardwareMap hardwareMap) {
        gate=hardwareMap.get(Servo.class,"gate");
    }
    public void gateClosed(){
        gate.setPosition(0.4);
    }
    public void gateOpen(){
        gate.setPosition(0.7);
    }
}
