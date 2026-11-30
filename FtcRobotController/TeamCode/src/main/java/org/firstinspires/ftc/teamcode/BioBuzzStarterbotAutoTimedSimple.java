package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * Simple timed autonomous for the goBILDA mecanum StarterBot.
 * No encoders, camera, intake, launcher, or other mechanisms are used.
 * Motor configuration names and directions match the team's TeleOp.
 *
 * Timed movement is approximate: tune power and duration on the practice field.
 */
@Autonomous(name = "BIOBUZZ Auto - Timed Simple", group = "StarterBot")
public class BioBuzzStarterbotAutoTimedSimple extends LinearOpMode {

    private DcMotor leftFrontDrive;
    private DcMotor rightFrontDrive;
    private DcMotor leftBackDrive;
    private DcMotor rightBackDrive;

    private static final double DRIVE_POWER = 0.35;
    private static final double STRAFE_POWER = 0.35;
    private static final double TURN_POWER = 0.30;

    @Override
    public void runOpMode() {
        // These are the SAME configuration names used in TeleOp.
        leftFrontDrive = hardwareMap.get(DcMotor.class, "left_front_drive");
        rightFrontDrive = hardwareMap.get(DcMotor.class, "right_front_drive");
        leftBackDrive = hardwareMap.get(DcMotor.class, "left_back_drive");
        rightBackDrive = hardwareMap.get(DcMotor.class, "right_back_drive");

        // These directions also match TeleOp.
        leftFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        leftBackDrive.setDirection(DcMotor.Direction.REVERSE);
        rightFrontDrive.setDirection(DcMotor.Direction.FORWARD);
        rightBackDrive.setDirection(DcMotor.Direction.FORWARD);

        for (DcMotor motor : new DcMotor[] {
                leftFrontDrive, rightFrontDrive, leftBackDrive, rightBackDrive}) {
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        }

        stopDrive();
        telemetry.addLine("Ready: timed autonomous (no camera/encoders)");
        telemetry.addLine("Press START to begin movement test.");
        telemetry.update();

        waitForStart();
        if (isStopRequested()) return;

        try {
            // move(forward, strafeRight, clockwiseTurn, durationMilliseconds)
            move(DRIVE_POWER, 0, 0, 1000);      // Forward: 1.0 second
            pause(300);                        // Pause: 0.3 seconds
            move(0, STRAFE_POWER, 0, 800);      // Strafe right: 0.8 seconds
            pause(300);
            move(0, 0, TURN_POWER, 500);        // Turn clockwise: 0.5 seconds
            pause(300);
            move(-DRIVE_POWER, 0, 0, 600);      // Backward: 0.6 seconds
        } finally {
            stopDrive();
        }

        telemetry.addLine("Autonomous finished.");
        telemetry.update();
    }

    /** Drive using time, not encoder distance. */
    private void move(double forward, double strafeRight,
                      double clockwiseTurn, long milliseconds) {
        // Same mecanum mixing formula as the team's TeleOp.
        double lf = forward + strafeRight + clockwiseTurn;
        double rf = forward - strafeRight - clockwiseTurn;
        double lb = forward - strafeRight + clockwiseTurn;
        double rb = forward + strafeRight - clockwiseTurn;

        // Ensure none of the motor powers exceeds +/-1.
        double max = Math.max(1.0, Math.max(
                Math.max(Math.abs(lf), Math.abs(rf)),
                Math.max(Math.abs(lb), Math.abs(rb))));
        leftFrontDrive.setPower(lf / max);
        rightFrontDrive.setPower(rf / max);
        leftBackDrive.setPower(lb / max);
        rightBackDrive.setPower(rb / max);

        ElapsedTime timer = new ElapsedTime();
        while (opModeIsActive() && timer.milliseconds() < milliseconds) {
            telemetry.addData("Movement time (ms)", "%.0f / %d",
                    timer.milliseconds(), milliseconds);
            telemetry.update();
            idle();
        }
        stopDrive();
    }

    private void pause(long milliseconds) {
        if (opModeIsActive()) sleep(milliseconds);
    }

    private void stopDrive() {
        leftFrontDrive.setPower(0);
        rightFrontDrive.setPower(0);
        leftBackDrive.setPower(0);
        rightBackDrive.setPower(0);
    }
}
