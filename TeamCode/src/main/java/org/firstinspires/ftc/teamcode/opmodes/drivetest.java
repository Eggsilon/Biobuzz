package org.firstinspires.ftc.teamcode.opmodes;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.IMU;
import com.seattlesolvers.solverslib.drivebase.MecanumDrive;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@TeleOp(group = "", name = "drivetest")
public class drivetest extends OpMode {
    private MotorEx frontLeft, frontRight, backLeft, backRight;
    private IMU imu;
    private MecanumDrive mecanumDrive;

    private double speedMultiplier = 1.0;
    private boolean lastA = false;
    private boolean lastDpadUp = false;
    private boolean lastDpadDown = false;

    @Override
    public void init() {
        frontLeft = new MotorEx(hardwareMap, "leftFront");
        frontRight = new MotorEx(hardwareMap, "rightFront");
        backLeft = new MotorEx(hardwareMap, "leftRear");
        backRight = new MotorEx(hardwareMap, "rightRear");

        frontLeft.setInverted(true);
        backLeft.setInverted(true);

        for (MotorEx m : new MotorEx[]{frontLeft, frontRight, backLeft, backRight}) {
            m.setRunMode(Motor.RunMode.RawPower);
            m.setZeroPowerBehavior(Motor.ZeroPowerBehavior.BRAKE);
        }

        mecanumDrive = new MecanumDrive(frontLeft, frontRight, backLeft, backRight);

        // IMU
        imu = hardwareMap.get(IMU.class, "imu");
        RevHubOrientationOnRobot orientation = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD);
        imu.initialize(new IMU.Parameters(orientation));
        imu.resetYaw();

        telemetry.addLine("Initialized");
        telemetry.update();
    }

    @Override
    public void loop() {
        // Speed controls
        if (gamepad1.a && !lastA) {
            speedMultiplier = (speedMultiplier == 1.0) ? 0.5 : 1.0;
        }
        lastA = gamepad1.a;

        if (gamepad1.dpad_up && !lastDpadUp) {
            speedMultiplier = Math.min(speedMultiplier + 0.1, 1.0);
        }
        lastDpadUp = gamepad1.dpad_up;

        if (gamepad1.dpad_down && !lastDpadDown) {
            speedMultiplier = Math.max(speedMultiplier - 0.1, 0.2);
        }
        lastDpadDown = gamepad1.dpad_down;

        // Reset heading
        if (gamepad1.start) {
            imu.resetYaw();
        }

        mecanumDrive.setMaxSpeed(speedMultiplier);

        double heading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES);

        mecanumDrive.driveFieldCentric(
                -gamepad1.left_stick_x,
                gamepad1.left_stick_y,
                -gamepad1.right_stick_x,
                heading
        );

        telemetry.addData("Speed", "%.0f%%", speedMultiplier * 100);
        telemetry.addData("Heading", "%.1f deg", heading);
        telemetry.update();
    }
}