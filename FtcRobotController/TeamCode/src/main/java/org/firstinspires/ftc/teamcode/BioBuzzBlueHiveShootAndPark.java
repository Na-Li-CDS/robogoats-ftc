package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

/**
 * BLUE autonomous: shoot the 4 pre-loaded POLLEN into the blue HIVE, then park in the blue LOADING ZONE.
 * Distances come from the drive motors' encoders, as in the coach's "BIOBUZZ Auto - Encoders Simple".
 *
 * START: back against the REAR wall (the wall far from the audience), facing the blue HIVE (toward
 * the audience), centered on the HIVE: the robot's center 12.75 in toward the blue wall from the
 * field's center line. From there the HIVE's rear-side CELL is straight ahead and up.
 *
 * ROUTE (the robot keeps facing the audience the whole time, no turns):
 *   1. shoot the 4 POLLEN from the start
 *   2. forward 8 in, off the rear wall (staying behind the balls the HIVE drops when it tips)
 *   3. strafe LEFT 36 in, to a lane clear of the HIVE and the blue FLOWER
 *   4. forward 92 in, down the field to the blue LOADING ZONE
 *   5. strafe LEFT 9 in, into the LOADING ZONE = PARKED (partly in the zone is enough; it stops
 *      short of the POLLEN that wait along the blue wall when the alliance partner isn't on the field)
 *
 * The moves are the same as in the RED file (BioBuzzRedHiveShootAndPark): the field is the same
 * turned half a turn for blue, so from the blue start the same moves reach the blue HIVE and zone.
 * If you tune a number in one file (STRAFE_CORRECTION, SHOOT_VELOCITY, a distance), change it here too.
 *
 * Tune on the real robot: SHOOT_VELOCITY if shots fall short or go long, and the distances if the
 * robot ends up somewhere else (mecanum wheels slip when strafing: STRAFE_CORRECTION).
 */
@Autonomous(name = "BLUE: Shoot 4 + Park (encoders)", group = "RoboGoats", preselectTeleOp = "Mec BioBuzz StarterBot Teleop - Arm")
public class BioBuzzBlueHiveShootAndPark extends LinearOpMode {

    // ---- drive: as the coach's encoder auto ----
    // 19.2:1 goBILDA Yellow Jacket: about 537.7 encoder ticks per motor output revolution.
    private static final double TICKS_PER_REVOLUTION = 537.7;
    // goBILDA mecanum wheels: 104 mm diameter.
    private static final double WHEEL_DIAMETER_INCHES = 104.0 / 25.4;
    private static final double TICKS_PER_INCH = TICKS_PER_REVOLUTION / (Math.PI * WHEEL_DIAMETER_INCHES);
    // Mecanum wheels slip sideways, so a strafe needs extra wheel travel. 1.0 is calibrated in the
    // simulator, whose rollers barely slip. A REAL robot on foam tiles usually needs 1.05 to 1.15 (the
    // coach's file uses 1.15): command a 24 in strafe, measure how far it really went, and set this
    // to 24 / that distance.
    private static final double STRAFE_CORRECTION = 1.0;
    private static final double DRIVE_SPEED = 0.5;
    private static final double STRAFE_SPEED = 0.45;

    // ---- the route, in inches (see the class comment) ----
    // Only a little off the wall before strafing: when the HIVE tips, it drops balls about 38 in out
    // from the wall, and a strafe through them can wedge one against the robot and turn it.
    private static final double OFF_THE_WALL_INCHES = 8;
    private static final double TO_THE_LANE_INCHES = 36;      // strafe left, to a lane 49 in from the center line
    private static final double UP_THE_FIELD_INCHES = 92;
    private static final double INTO_THE_ZONE_INCHES = 9;     // strafe left: well into the zone, short of the balls along the wall

    // ---- shooting: as the coach's TeleOp ----
    private static final double SHOOT_VELOCITY = 1250;        // launcher ticks/s (about 2678 RPM)
    private static final double SHOOT_MIN_VELOCITY = 1200;    // feed only when the launcher is this fast
    private static final double SHOOT_SECONDS = 4.0;          // spin-up and four feeds, with margin
    private static final double FEED_INTAKE_POWER = 0.5;      // helps the balls along while feeding

    // ---- the arm: kept UP (as in BioBuzzStarterbotTeleopArm), inside the starting size ----
    private static final double ARM_UP = 0.35;

    private DcMotor leftFrontDrive, rightFrontDrive, leftBackDrive, rightBackDrive;
    private DcMotor intake;
    private DcMotorEx launcher;
    private CRServo windmillServo;

    @Override
    public void runOpMode() {
        leftFrontDrive = hardwareMap.get(DcMotor.class, "left_front_drive");
        rightFrontDrive = hardwareMap.get(DcMotor.class, "right_front_drive");
        leftBackDrive = hardwareMap.get(DcMotor.class, "left_back_drive");
        rightBackDrive = hardwareMap.get(DcMotor.class, "right_back_drive");
        intake = hardwareMap.get(DcMotor.class, "intake");
        launcher = hardwareMap.get(DcMotorEx.class, "launcher");
        windmillServo = hardwareMap.get(CRServo.class, "windmillServo");
        Servo leftArmServo = hardwareMap.get(Servo.class, "left_intake_servo");
        Servo rightArmServo = hardwareMap.get(Servo.class, "right_intake_servo");

        // Same directions as the coach's code.
        leftFrontDrive.setDirection(DcMotor.Direction.REVERSE);
        leftBackDrive.setDirection(DcMotor.Direction.REVERSE);
        rightFrontDrive.setDirection(DcMotor.Direction.FORWARD);
        rightBackDrive.setDirection(DcMotor.Direction.FORWARD);
        for (DcMotor motor : new DcMotor[]{leftFrontDrive, rightFrontDrive, leftBackDrive, rightBackDrive}) {
            motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
            motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        launcher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        launcher.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(40, 0, 0, 12.5));
        windmillServo.setDirection(DcMotorSimple.Direction.REVERSE);
        windmillServo.setPower(0);

        // The arm moves UP as soon as INIT is pressed: keep hands clear.
        rightArmServo.setDirection(Servo.Direction.REVERSE);
        leftArmServo.setPosition(ARM_UP);
        rightArmServo.setPosition(ARM_UP);

        telemetry.addLine("BLUE: back against the rear wall, facing the blue HIVE, centered on it");
        telemetry.addData("Ticks per inch", "%.1f", TICKS_PER_INCH);
        telemetry.update();

        waitForStart();
        if (!opModeIsActive()) return;

        try {
            shoot();                                              // 1. 4 POLLEN into the blue HIVE
            driveInches(OFF_THE_WALL_INCHES);                     // 2. off the rear wall
            strafeInches(-TO_THE_LANE_INCHES);                    // 3. left, to the lane
            driveInches(UP_THE_FIELD_INCHES);                     // 4. down the field
            strafeInches(-INTO_THE_ZONE_INCHES);                  // 5. left, into the blue LOADING ZONE
        } finally {
            stopAll();
        }

        telemetry.addLine("Parked");
        telemetry.update();
        while (opModeIsActive()) idle();
    }

    /** Spins the launcher up and feeds while it is fast enough, for SHOOT_SECONDS. */
    private void shoot() {
        launcher.setVelocity(SHOOT_VELOCITY);
        ElapsedTime timer = new ElapsedTime();
        while (opModeIsActive() && timer.seconds() < SHOOT_SECONDS) {
            boolean ready = launcher.getVelocity() > SHOOT_MIN_VELOCITY;
            windmillServo.setPower(ready ? 1 : 0);
            intake.setPower(ready ? FEED_INTAKE_POWER : 0);
            telemetry.addData("Step", "1. shooting");
            telemetry.addData("Launcher", "%.0f / %.0f ticks/s %s", launcher.getVelocity(), SHOOT_VELOCITY, ready ? "FEEDING" : "");
            telemetry.update();
            idle();
        }
        windmillServo.setPower(0);
        intake.setPower(0);
        launcher.setVelocity(0);
    }

    // Positive = forward; negative = backward.
    private void driveInches(double inches) {
        moveWheels(inches, inches, inches, inches, DRIVE_SPEED, "Drive");
    }

    // Positive = right; negative = left (same mecanum signs as the coach's code).
    private void strafeInches(double inches) {
        double corrected = inches * STRAFE_CORRECTION;
        moveWheels(corrected, -corrected, -corrected, corrected, STRAFE_SPEED, "Strafe");
    }

    // Values are signed wheel travel in inches: LF, RF, LB, RB.
    private void moveWheels(double lfIn, double rfIn, double lbIn, double rbIn, double speed, String stepName) {
        if (!opModeIsActive()) return;

        leftFrontDrive.setTargetPosition(leftFrontDrive.getCurrentPosition() + (int) Math.round(lfIn * TICKS_PER_INCH));
        rightFrontDrive.setTargetPosition(rightFrontDrive.getCurrentPosition() + (int) Math.round(rfIn * TICKS_PER_INCH));
        leftBackDrive.setTargetPosition(leftBackDrive.getCurrentPosition() + (int) Math.round(lbIn * TICKS_PER_INCH));
        rightBackDrive.setTargetPosition(rightBackDrive.getCurrentPosition() + (int) Math.round(rbIn * TICKS_PER_INCH));
        for (DcMotor m : new DcMotor[]{leftFrontDrive, rightFrontDrive, leftBackDrive, rightBackDrive}) {
            m.setMode(DcMotor.RunMode.RUN_TO_POSITION);
            m.setPower(Math.abs(speed));   // RUN_TO_POSITION takes the direction from the target
        }

        // A longer move gets more time: 2 s plus about 1 s per 10 inches.
        double timeout = 2.0 + Math.abs(lfIn) / 10.0;
        ElapsedTime timer = new ElapsedTime();
        while (opModeIsActive() && timer.seconds() < timeout
                && (leftFrontDrive.isBusy() || rightFrontDrive.isBusy() || leftBackDrive.isBusy() || rightBackDrive.isBusy())) {
            telemetry.addData("Step", stepName);
            telemetry.addData("LF position/target", "%d / %d", leftFrontDrive.getCurrentPosition(), leftFrontDrive.getTargetPosition());
            telemetry.addData("RF position/target", "%d / %d", rightFrontDrive.getCurrentPosition(), rightFrontDrive.getTargetPosition());
            telemetry.update();
            idle();
        }
        stopDrive();
        for (DcMotor m : new DcMotor[]{leftFrontDrive, rightFrontDrive, leftBackDrive, rightBackDrive}) {
            m.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }
        sleep(150);   // settle before the next move
    }

    private void stopDrive() {
        leftFrontDrive.setPower(0);
        rightFrontDrive.setPower(0);
        leftBackDrive.setPower(0);
        rightBackDrive.setPower(0);
    }

    private void stopAll() {
        stopDrive();
        intake.setPower(0);
        launcher.setVelocity(0);
        windmillServo.setPower(0);
    }
}
