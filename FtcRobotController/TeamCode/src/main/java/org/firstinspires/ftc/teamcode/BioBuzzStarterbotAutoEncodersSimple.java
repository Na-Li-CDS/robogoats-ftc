package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * Simple encoder autonomous for the 2026-27 goBILDA mecanum StarterBot.
 * No camera, intake, launcher, or servos.
 *
 * IMPORTANT: Check your actual motor ratio, wheel size, and wiring.
 * The distance and turn calibration values below are starting points.
 */
@Autonomous(name = "BIOBUZZ Auto - Encoders Simple", group = "StarterBot")
public class BioBuzzStarterbotAutoEncodersSimple extends LinearOpMode {

    private DcMotor leftFrontDrive;
    private DcMotor rightFrontDrive;
    private DcMotor leftBackDrive;
    private DcMotor rightBackDrive;

    // EDIT THESE SETTINGS after confirming the hardware.
    // 19.2:1 goBILDA Yellow Jacket: approximately 537.7 encoder ticks per motor output revolution.
    private static final double TICKS_PER_REVOLUTION = 537.7;
    // goBILDA Strafer mecanum wheels: 104 mm diameter.
    private static final double WHEEL_DIAMETER_INCHES = 104.0 / 25.4;
    private static final double TICKS_PER_INCH =
            TICKS_PER_REVOLUTION / (Math.PI * WHEEL_DIAMETER_INCHES);

    // Mecanum sideways motion often needs correction because wheels slip.
    private static final double STRAFE_CORRECTION = 1.15;

    // Approximate wheel travel (inches) needed for each degree of robot rotation.
    // This MUST be calibrated on your actual robot; it is not a gyro measurement.
    private static final double TURN_INCHES_PER_DEGREE = 0.18;

    private static final double DRIVE_SPEED = 0.35;
    private static final double TURN_SPEED = 0.30;
    private static final double MOVE_TIMEOUT_SECONDS = 5.0;

    @Override
    public void runOpMode() throws InterruptedException {
        // SAME configuration names and directions as your working TeleOp.
        leftFrontDrive = hardwareMap.get(DcMotor.class, "left_front_drive");
        rightFrontDrive = hardwareMap.get(DcMotor.class, "right_front_drive");
        leftBackDrive = hardwareMap.get(DcMotor.class, "left_back_drive");
        rightBackDrive = hardwareMap.get(DcMotor.class, "right_back_drive");

        leftFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        leftBackDrive.setDirection(DcMotor.Direction.REVERSE);
        rightFrontDrive.setDirection(DcMotor.Direction.FORWARD);
        rightBackDrive.setDirection(DcMotor.Direction.FORWARD);

        for (DcMotor motor : new DcMotor[]{
                leftFrontDrive, rightFrontDrive, leftBackDrive, rightBackDrive}) {
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }

        telemetry.addLine("Encoder Auto ready. Keep the floor area clear.");
        telemetry.addData("Ticks per inch", "%.1f", TICKS_PER_INCH);
        telemetry.update();

        waitForStart();
        if (!opModeIsActive()) return;

        try {
            // STUDENTS: Start by testing ONLY the first line.
            driveInches(12);          // Forward 12 inches
            pause(250);

            strafeInches(8);          // Right 8 inches
            pause(250);

            turnDegrees(90);          // Clockwise ~90 degrees (calibrate!)
            pause(250);

            driveInches(-6);          // Backward 6 inches

        } finally {
            stopDrive();
        }

        telemetry.addLine("Autonomous finished");
        telemetry.update();
    }

    // Positive = forward; negative = backward.
    private void driveInches(double inches) {
        moveWheels(inches, inches, inches, inches, DRIVE_SPEED, "Drive");
    }

    // Positive = right; negative = left (same mecanum signs as TeleOp).
    private void strafeInches(double inches) {
        double corrected = inches * STRAFE_CORRECTION;
        moveWheels(corrected, -corrected, -corrected, corrected,
                DRIVE_SPEED, "Strafe");
    }

    // Positive = clockwise; negative = counterclockwise.
    private void turnDegrees(double degrees) {
        double inches = degrees * TURN_INCHES_PER_DEGREE;
        moveWheels(inches, -inches, inches, -inches,
                TURN_SPEED, "Turn");
    }

    // Values are signed wheel travel in inches: LF, RF, LB, RB.
    private void moveWheels(double lfIn, double rfIn, double lbIn, double rbIn,
                            double speed, String stepName) {
        if (!opModeIsActive()) return;

        leftFrontDrive.setTargetPosition(leftFrontDrive.getCurrentPosition()
                + (int) Math.round(lfIn * TICKS_PER_INCH));
        rightFrontDrive.setTargetPosition(rightFrontDrive.getCurrentPosition()
                + (int) Math.round(rfIn * TICKS_PER_INCH));
        leftBackDrive.setTargetPosition(leftBackDrive.getCurrentPosition()
                + (int) Math.round(lbIn * TICKS_PER_INCH));
        rightBackDrive.setTargetPosition(rightBackDrive.getCurrentPosition()
                + (int) Math.round(rbIn * TICKS_PER_INCH));

        leftFrontDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        rightFrontDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        leftBackDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        rightBackDrive.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        // RUN_TO_POSITION determines direction from the signed target;
        // the power magnitude should be positive for ALL four motors.
        double power = Math.abs(speed);
        leftFrontDrive.setPower(power);
        rightFrontDrive.setPower(power);
        leftBackDrive.setPower(power);
        rightBackDrive.setPower(power);

        ElapsedTime timer = new ElapsedTime();
        timer.reset();

        // OR means keep going while ANY motor is still traveling.
        while (opModeIsActive() && timer.seconds() < MOVE_TIMEOUT_SECONDS &&
                (leftFrontDrive.isBusy() || rightFrontDrive.isBusy() ||
                 leftBackDrive.isBusy() || rightBackDrive.isBusy())) {
            telemetry.addData("Movement", stepName);
            telemetry.addData("LF position/target", "%d / %d",
                    leftFrontDrive.getCurrentPosition(), leftFrontDrive.getTargetPosition());
            telemetry.addData("RF position/target", "%d / %d",
                    rightFrontDrive.getCurrentPosition(), rightFrontDrive.getTargetPosition());
            telemetry.addData("LB position/target", "%d / %d",
                    leftBackDrive.getCurrentPosition(), leftBackDrive.getTargetPosition());
            telemetry.addData("RB position/target", "%d / %d",
                    rightBackDrive.getCurrentPosition(), rightBackDrive.getTargetPosition());
            telemetry.update();
            idle();
        }

        boolean timedOut = opModeIsActive() &&
                (leftFrontDrive.isBusy() || rightFrontDrive.isBusy() ||
                 leftBackDrive.isBusy() || rightBackDrive.isBusy());
        stopDrive();

        // Restore encoder mode between commands.
        leftFrontDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightFrontDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        leftBackDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightBackDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        if (timedOut) {
            telemetry.addData("Warning", "%s stopped before all motors reached targets", stepName);
            telemetry.update();
        }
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
