# Robot profiles for the simulator

Our robots' profiles for the simulator. They live here, next to the CAD, so they never end up in
the public simulator repo (`ftc-sim-springphy`) or in the team's `FtcRobotController` repo.

```
cad_robots/
  RobotGoat.step              the robot's CAD, exported from Onshape
  RobotGoat.step.cadmesh      the CAD converted to triangles (made by tools/step2cadmesh.py)
  sim-profiles/
    robot-goat-red.json       our robot, starting at the red autonomous spot
    robot-goat-blue.json      the same robot, starting at the blue autonomous spot
    mecanum.json ...          robots copied from the simulator (see below)
    cad/                      the CAD of the copied CAD robots
    README.md                 this file
  tools/
    step2cadmesh.py           converts a STEP file into the .cadmesh file
    .venv/                    the Python setup the converter needs
```

## Running the simulator with our robot

From `ftc-sim-springphy/`:

```sh
sh run-sim.sh --project ../FtcRobotController --robot ../cad_robots/sim-profiles/robot-goat-red.json
```

The robot menu in the Driver Station lists the profiles in this folder: switch between
**RobotGoat RED start** and **RobotGoat BLUE start** there, no need to restart the simulator.

## robot-goat-red.json and robot-goat-blue.json

The same robot in two files that differ only in `start` (and `name`): red's is the red autonomous
spot, blue's the blue one, written as the blue spot itself. Start the simulator without
`--alliance` (the robot is then on red, so its side plates are drawn red even at the blue start; only
the drawing). **A change to the robot goes into both files.**

Our robot, from `RobotGoat.step`, set up for the coach's goBILDA mecanum StarterBot code
(`BioBuzzStarterbotTeleopMecanum`, `BioBuzzStarterbotAutoTimedSimple`,
`BioBuzzStarterbotAutoEncodersSimple`), which is the reference for how the hardware works:

| Device | Type | How the coach's code uses it |
|---|---|---|
| `left_front_drive`, `right_front_drive`, `left_back_drive`, `right_back_drive` | motors, 312 rpm (19.2:1), 104 mm mecanum | left side `REVERSE` |
| `intake` | motor, roller | **+ collects** (right trigger), − spits out |
| `left_intake_servo`, `right_intake_servo` | **position** servos (300°) | move the arm (Part 19/20) up and down; see "The arm" below. The coach's TeleOp drives them as continuous-rotation servos, so it stops at INIT on this robot, as it would on the real one: use `BioBuzzStarterbotTeleopArm` |
| `launcher` | motor, flywheel | velocity 1250 ticks/s while RB is held |
| `windmillServo` | continuous-rotation servo | feeds the launcher with `REVERSE` + power 1. Its `rpm` is −50 so that this turns the feeder forward, like a servo mounted the other way round |
| `pinpoint` | goBILDA Pinpoint, swingarm pods (goBILDA 3110-0001-0001, 48 mm wheels) | not used by the coach's code. Its pod offsets come from the CAD's odometry pods: the X pod (rolls forward) is 107 mm right of the center (`x_pod_offset_mm` −107), the Y pod (rolls sideways) 149 mm behind it (`y_pod_offset_mm` −149). In code: `pinpoint.setOffsets(-107, -149, DistanceUnit.MM)` |

The two autonomous programs run as they are. The encoder auto asks for a 90° turn and gets about
71°: its `TURN_INCHES_PER_DEGREE` (0.18) is the value to calibrate, as its comment says. For
driving, use `BioBuzzStarterbotTeleopArm` ("Mec BioBuzz StarterBot Teleop - Arm"), the coach's
TeleOp with the arm on position servos.

### The arm

The "Bobbert arm" is Part 19 and Part 20, the frame across the robot's front. Two goBILDA
2000-series servos in **position mode** turn it about a left-right hinge through their shafts,
188 mm in front of the wheel center and 97 mm above the floor. In the CAD it is up; it goes down by
tipping forward. At 90° it is level with its hinge, still 81 mm off the floor; it reaches the floor
at about 139°. Only the right servo is drawn in the CAD; the real robot has one on each side.

In `cad.links` the arm is the link `arm`:

| Field | Set to | Why |
|---|---|---|
| `parts` | `Part 19`, `Part 20` | the arm's plates |
| `axis_point_mm`, `axis_dir` | `[-156, -24, -8]`, `[1, 0, 0]` | the hinge, through the two servo splines (CAD coordinates) |
| `device` | `left_intake_servo` | a link has one driving device; the right servo does the same, so its torque is counted in `torque_nm` |
| `limits` | `[0, 138]` | 0° = up (the CAD pose); 138° = down, the arm's lowest edge about 2 mm above the floor |
| `servo_center`, `ratio` | `45`, `1` | `setPosition(0.35)` = arm up (0°), `0.763` = arm down (124°, low enough to reach into a FLOWER; `0.80` is 135°, near the floor): **placeholders**, see below |
| `torque_nm` | `1.8` | two goBILDA Speed servos, about 0.9 N·m each |
| `mass_kg` | `0.4` | a guess; weigh the real arm. Without it, the arm got 1.82 kg by volume and the servos couldn't lift it |

**Setting the real up and down values.** In the simulator, `setPosition(p)` turns the arm to
`servo_center + ratio × (p − 0.5) × 300` degrees (now `45 + (p − 0.5) × 300`). To match the real
robot, run `BioBuzzStarterbotTeleopArm` on it, nudge the arm with the D-pad to fully up and fully
down, and read "Arm position" on the telemetry. Put those numbers in the program's `ARM_UP` and
`ARM_DOWN`, then set here:

- `ratio`: `1` if `ARM_DOWN` is larger than `ARM_UP`, `−1` if smaller.
- `servo_center`: `−ratio × (ARM_UP − 0.5) × 300`, so that `ARM_UP` is 0° (for example
  `ARM_UP = 0.35` and `ratio = 1` give 45).
- `limits`: `[0, travel]`, how far the real arm can tip in degrees, at least
  `|ARM_DOWN − ARM_UP| × 300`. Now 138, where the CAD arm reaches the floor.

**From the CAD** (`../RobotGoat.step`): the robot's look, size, wheel positions, wheel diameter,
weight distribution and collision shape. The `cad` section tells the simulator how to read it:

| Field | Set to | Why |
|---|---|---|
| `forward`, `up` | `-z`, `-y` | Which CAD directions are the robot's front and up. The front is the Part 19/20 end (confirmed by the robot's designer) |
| `wheels` | the four *104mm Mecanum Wheel* parts | Which CAD wheel is which corner. With the front at the Part 19/20 end, the `<2>` wheels are the front ones |
| `ignore` | `*Nectar*` | The CAD includes two NECTARs, which aren't part of the robot. The odometry pods' wheels stay in: they sit 1 mm below the mecanum wheels (the pods are sprung), and the simulator draws them without letting them hold the robot up |

Anything on the chassis that comes within 4 mm of the floor can drag in the simulator: it warns
"some chassis parts reach N mm from the floor and may drag". An earlier export had Part 19 1 mm
off the floor; `RobotGoat.step` fixed it (82 mm, with Part 20 as its mirror twin).

**Not from the CAD**: the total weight (13 kg) and the motors, which follow the coach's code.

**Held balls** (`held_m`): the 4 POLLEN the robot holds are drawn on the flat floor plate behind
the intake roller (64 mm above the floor), where they fit without touching any part: the back row
first (15 mm and 5 mm forward of the wheel center), then the row by the roller (90 and 80 mm),
all on the left half; the right half has a servo, a gear and brackets. Only the drawing uses
these spots: picking up, holding (at most 4) and launching are the same without them.

## Starting position

`start` is where the robot is placed when the simulator starts and when you press Reset:

```json
"start": { "biobuzz": [-0.3238, -1.62, 90] }
```

That's x and y in **meters** and heading in **degrees**, in field coordinates: the field's center
is 0, 0, +x points toward the blue wall, +y away from the audience, and heading 0 faces the blue
wall. A profile's start is always the **red** station 1 spot; run with `--alliance blue` and the
simulator turns it half a turn for the blue side.

This one is the start of `BioBuzzRedHiveShootAndPark`: **back against the audience wall, facing
the red HIVE (away from the audience), centered on it**, so the robot's center is 12.75 in (0.324 m)
toward the red wall from the field's center line. From there the coach's launcher speed (1250
ticks/s) puts all 4 POLLEN into the HIVE's audience-side CELL, and still does with the robot 3 cm
to either side, 2 cm off the wall or turned 2°.

An autonomous that sets the Pinpoint to a field position at START must use the same spot, in
inches (inches = meters / 0.0254):

```java
pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, -12.75, -63.78, AngleUnit.DEGREES, 90));
```

For programs that start from different spots, make one profile per spot.

## The autonomous programs: one per alliance

| OpMode | File | Start |
|---|---|---|
| **RED: Shoot 4 + Park (encoders)** | `BioBuzzRedHiveShootAndPark.java` | back against the **audience** wall, facing the red HIVE, centered on it |
| **BLUE: Shoot 4 + Park (encoders)** | `BioBuzzBlueHiveShootAndPark.java` | back against the **rear** wall, facing the blue HIVE, centered on it |

Both are built from the coach's encoder auto and do the same moves, without turning. The field is
the same turned half a turn for blue, so from the blue start the same moves reach the blue HIVE and
the blue LOADING ZONE. A number tuned in one file (`STRAFE_CORRECTION`, `SHOOT_VELOCITY`, a
distance) should be changed in the other too.

In the simulator, pick **RobotGoat BLUE start** in the robot menu (or start with
`--robot ../cad_robots/sim-profiles/robot-goat-blue.json`) and run the BLUE program; **RobotGoat RED
start** for the RED one. Don't add `--alliance blue`: the blue profile's start is already the blue
spot, and `--alliance blue` would turn it back to the red side.

The moves (red; blue is the same with its own walls and HIVE):

1. shoot the 4 POLLEN into the red HIVE from the start
2. forward 8 in, off the audience wall (staying behind the balls the HIVE drops when it tips)
3. strafe left 36 in, to a lane clear of the HIVE, its dropped balls and the red FLOWER (x = −1.24 m)
4. forward 92 in, up the field
5. strafe left 9 in, into the red LOADING ZONE (partly in it is enough; it stops short of the
   POLLEN that wait along the red wall when the alliance partner isn't on the field)

In the simulator, red and blue: 4 of 4 POLLEN in the CELL, every move within a few centimeters,
parked about 15 cm into the zone, done in about 11 s. **On the real robot, calibrate `STRAFE_CORRECTION`**: it is
1.0 for the simulator, whose mecanum rollers barely slip sideways; real ones on foam tiles usually
need 1.05 to 1.15. Command a 24 in strafe, measure it, and set the correction to 24 / the distance.

## Robots copied from the simulator

Copies of the simulator's own robots (`ftc-sim-springphy/robots/`), so they're in the robot menu
next to ours. Edit these copies freely; the simulator's originals stay as they are.

| Profile | Robot | Device names |
|---|---|---|
| `mecanum.json` | 18 in mecanum robot, plain box (no CAD) | `front_left_drive`…, `imu`, `pinpoint`, `intake`, `launcher`, `hood`, `feeder`, `Webcam 1` and the sample sensors |
| `my-robot.json` | the same, starting facing the red HIVE (where `BiobuzzParkingAuto` starts) | same as `mecanum.json` |
| `tank.json` | six-wheel tank with an arm and claw (no CAD) | `left_drive`, `right_drive`, `left_arm`, `left_hand`, `right_hand` (the classic FTC samples), sensors and `Webcam 1` |
| `mecanum-cad.json` | `mecanum.json` built from a STEP file, with a moving hood | same as `mecanum.json`; CAD in `cad/biobuzz-bot.step` |
| `tank-urdf.json` | `tank.json` built from a URDF, with a moving arm and claw | same as `tank.json`; CAD in `cad/arm-bot/` |

The simulator's example programs (`BiobuzzTeleOp`, `BiobuzzParkingAuto`, `PinpointSquareAuto`)
use the `mecanum.json` device names, so run them on these robots, not on RobotGoat.

## After a new CAD export

1. Export the assembly from Onshape as STEP and save it over `cad_robots/RobotGoat.step`, with the
   same name.
2. Convert it **before** opening the simulator:

   ```sh
   cd cad_robots/tools
   .venv/bin/python step2cadmesh.py ../RobotGoat.step
   ```

   It takes about a minute and writes `RobotGoat.step.cadmesh` next to the STEP file. If the
   simulator is running, restart it.

Why not let the simulator convert it? The simulator's converter runs in the browser and can use at
most 2 GB of memory. Our assembly needs more, and the browser then saves a model with no shapes in
it, without an error. `step2cadmesh.py` uses the same OpenCascade library natively, with no such
limit, and writes the same file the browser would have.

If `tools/.venv` is missing, for example on another computer, set it up once (about 1 GB):

```sh
cd cad_robots/tools
python3 -m venv .venv
.venv/bin/pip install cadquery-ocp
```

## Still to set from the real robot

- **`chassis.mass_kg`**: weigh the robot (now 13 kg).
- **`drive.motor`**, **`external_gear_ratio`**: the coach's code assumes 312 rpm (19.2:1) direct
  drive; check the real gearing.
- **Pinpoint pod offsets**: they come from the CAD (−107, −149 mm); check them on the real robot
  before the team's code relies on the Pinpoint, and set them in the profile if they differ.
- **Moving parts** (arm, slides, hood, claw): one entry each in `cad.links`. See "Robots from CAD"
  in the simulator's README.
