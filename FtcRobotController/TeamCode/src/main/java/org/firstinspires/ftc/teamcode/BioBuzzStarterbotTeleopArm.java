/*   MIT License
 *   Copyright (c) [2026] [Base 10 Assets, LLC]
 *
 *   Permission is hereby granted, free of charge, to any person obtaining a copy
 *   of this software and associated documentation files (the "Software"), to deal
 *   in the Software without restriction, including without limitation the rights
 *   to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *   copies of the Software, and to permit persons to whom the Software is
 *   furnished to do so, subject to the following conditions:

 *   The above copyright notice and this permission notice shall be included in all
 *   copies or substantial portions of the Software.

 *   THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *   IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *   FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *   AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *   LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *   OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 *   SOFTWARE.
 */

package org.firstinspires.ftc.teamcode;

import static com.qualcomm.robotcore.hardware.DcMotor.ZeroPowerBehavior.BRAKE;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

/*
 * A copy of the coach's "Mec BioBuzz StarterBot Teleop" (BioBuzzStarterbotTeleopMecanum) for our
 * robot, whose two arm servos are in POSITION mode instead of continuous rotation.
 *
 * What changed from the coach's file:
 *   - left_intake_servo and right_intake_servo are position Servos (setPosition) that move the
 *     arm (the "Bobbert arm", Part 19/20 in the CAD). They are configured as "Servo", not
 *     "Continuous Rotation Servo", on the Driver Station.
 *   - The triggers now only run the intake roller. The arm has its own buttons:
 *         A          arm DOWN  (jumps to ARM_DOWN)
 *         B          arm UP    (jumps to ARM_UP)
 *         D-pad up   nudge the arm up by ARM_STEP
 *         D-pad down nudge the arm down by ARM_STEP
 *     Telemetry shows the arm's position value, so the right ARM_UP and ARM_DOWN for the real
 *     robot can be found with the D-pad and copied into the constants below.
 *   - Everything else (mecanum drive, intake, launcher, windmill feeder) is the coach's code.
 *
 * Controls (gamepad 1):
 *   left stick         drive and strafe
 *   right stick X      turn
 *   right trigger      intake in;  left trigger: intake out
 *   right bumper       hold to spin up the launcher; it feeds once fast enough
 *   A / B              arm down / up
 *   D-pad up / down    nudge the arm up / down
 */

@TeleOp(name = "Mec BioBuzz StarterBot Teleop - Arm", group = "StarterBot")
//@Disabled
public class BioBuzzStarterbotTeleopArm extends OpMode {

    /*
     * Arm positions, from 0.0 to 1.0 (setPosition). A goBILDA 2000-series servo turns about 300
     * degrees over 0..1, so 0.1 is about 30 degrees of servo travel.
     *
     * THESE ARE PLACEHOLDERS: the right values depend on how the servo horns were mounted on the
     * arm, so they must be measured on the real robot. Nudge the arm with the D-pad until it is
     * fully up (then fully down), read "Arm position" on the telemetry, and copy the values here.
     * Going past the real stops makes the servos push against the robot or the floor.
     */
    public static final double ARM_UP = 0.35;
    /** About 11 degrees short of the floor-level 0.80, so the arm reaches into a FLOWER (0.01 = 3 degrees). */
    public static final double ARM_DOWN = 0.763;
    /** How much one D-pad press moves the arm (0.02 is about 6 degrees). */
    public static final double ARM_STEP = 0.02;

    // Declare OpMode members.
    private DcMotor leftFrontDrive = null;
    private DcMotor leftBackDrive = null;
    private DcMotor rightFrontDrive = null;
    private DcMotor rightBackDrive = null;
    private DcMotorEx launcher = null;
    private DcMotor intake = null;
    private Servo leftArmServo = null;
    private Servo rightArmServo = null;
    private CRServo windmillServo = null;

    /*
     * Launcher speed in encoder ticks per second, as in the coach's code: 28 ticks per motor
     * revolution, so 1250 ticks/s is about 2678 RPM.
     */
    public final int LAUNCHER_TARGET_VELOCITY = 1250; //2678 RPM
    public final int LAUNCHER_MIN_VELOCITY = 1200; //2571 RPM

    double leftFrontPower;
    double rightFrontPower;
    double leftBackPower;
    double rightBackPower;

    double intakePower;

    /** Where the arm is being told to go (0.0 to 1.0). */
    double armPosition = ARM_UP;

    @Override
    public void init() {
        leftFrontDrive = hardwareMap.get(DcMotor.class, "left_front_drive");
        rightFrontDrive = hardwareMap.get(DcMotor.class, "right_front_drive");
        leftBackDrive = hardwareMap.get(DcMotor.class, "left_back_drive");
        rightBackDrive = hardwareMap.get(DcMotor.class, "right_back_drive");
        intake = hardwareMap.get(DcMotor.class, "intake");
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        windmillServo = hardwareMap.get(CRServo.class, "windmillServo");
        // The arm's servos: POSITION servos (configured as "Servo" on the Driver Station).
        leftArmServo = hardwareMap.get(Servo.class, "left_intake_servo");
        rightArmServo = hardwareMap.get(Servo.class, "right_intake_servo");

        leftFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        rightFrontDrive.setDirection(DcMotor.Direction.FORWARD);
        leftBackDrive.setDirection(DcMotor.Direction.REVERSE);
        rightBackDrive.setDirection(DcMotor.Direction.FORWARD);

        leftFrontDrive.setZeroPowerBehavior(BRAKE);
        rightFrontDrive.setZeroPowerBehavior(BRAKE);
        leftBackDrive.setZeroPowerBehavior(BRAKE);
        rightBackDrive.setZeroPowerBehavior(BRAKE);
        intake.setZeroPowerBehavior(BRAKE);

        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));

        windmillServo.setPower(0);
        windmillServo.setDirection(DcMotorSimple.Direction.REVERSE);

        /*
         * The two arm servos face each other from opposite sides of the arm, so one is reversed:
         * the same setPosition value then turns both the same way. (The coach's file reverses the
         * right one too.) If they fight each other on the real robot, check this first.
         */
        rightArmServo.setDirection(Servo.Direction.REVERSE);

        /*
         * Move the arm UP at INIT, so the robot starts inside its starting size. Note: position
         * servos move as soon as INIT is pressed, so keep hands clear of the arm.
         */
        armPosition = ARM_UP;
        setArm(armPosition);

        telemetry.addData("Status", "Initialized: arm up");
    }

    @Override
    public void init_loop() {
    }

    @Override
    public void start() {
    }

    @Override
    public void loop() {
        mecanumDrive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);

        // The triggers run only the intake roller now (+ = in, - = out).
        intakePower = gamepad1.right_trigger - gamepad1.left_trigger;

        launch();
        intake.setPower(intakePower);

        arm();

        telemetry.addData("Motors", "left (%.2f), right (%.2f)", leftFrontPower, rightFrontPower);
        telemetry.addData("Triggers", "left (%.2f), right (%.2f)", gamepad1.left_trigger, gamepad1.right_trigger);
        telemetry.addData("Arm position", "%.2f  (up %.2f, down %.2f)", armPosition, ARM_UP, ARM_DOWN);
        telemetry.addData("Arm", "A down, B up, D-pad nudges by %.2f", ARM_STEP);
    }

    @Override
    public void stop() {
    }

    /** A/B jump the arm down/up; each D-pad press nudges it by ARM_STEP. */
    void arm() {
        if (gamepad1.aWasPressed()) armPosition = ARM_DOWN;
        if (gamepad1.bWasPressed()) armPosition = ARM_UP;

        // "Down" is whichever way ARM_DOWN lies from ARM_UP, so the D-pad stays right if the two
        // values are measured the other way round (ARM_DOWN smaller than ARM_UP).
        double towardDown = Math.signum(ARM_DOWN - ARM_UP);
        if (gamepad1.dpadDownWasPressed()) armPosition += towardDown * ARM_STEP;
        if (gamepad1.dpadUpWasPressed()) armPosition -= towardDown * ARM_STEP;

        // The whole servo range is allowed, so values past the placeholders can be explored;
        // watch the real arm and stop before it pushes hard against anything.
        armPosition = Range.clip(armPosition, 0.0, 1.0);
        setArm(armPosition);
    }

    void setArm(double position) {
        leftArmServo.setPosition(position);
        rightArmServo.setPosition(position);
    }

    void mecanumDrive(double forward, double strafe, double rotate) {
        leftFrontPower = forward + strafe + rotate;
        rightFrontPower = forward - strafe - rotate;
        leftBackPower = forward - strafe + rotate;
        rightBackPower = forward + strafe - rotate;

        double max = Math.max(Math.abs(leftFrontPower), Math.abs(rightFrontPower));
        max = Math.max(max, Math.abs(leftBackPower));
        max = Math.max(max, Math.abs(rightBackPower));

        if (max > 1.0) {
            leftFrontPower /= max;
            rightFrontPower /= max;
            leftBackPower /= max;
            rightBackPower /= max;
        }

        leftFrontDrive.setPower(leftFrontPower);
        rightFrontDrive.setPower(rightFrontPower);
        leftBackDrive.setPower(leftBackPower);
        rightBackDrive.setPower(rightBackPower);
    }

    /** As in the coach's file: hold the right bumper to spin up the launcher and feed when fast enough. */
    void launch() {
        if (gamepad1.right_bumper) {
            launcher.setVelocity(LAUNCHER_TARGET_VELOCITY);
        } else {
            launcher.setVelocity(0);
        }

        if (gamepad1.right_bumper && launcher.getVelocity() > LAUNCHER_MIN_VELOCITY) {
            windmillServo.setPower(1);
            intakePower += 0.5;
        } else {
            windmillServo.setPower(0);
        }
    }
}
