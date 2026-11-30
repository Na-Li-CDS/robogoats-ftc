# RoboGoats FTC

Everything to drive our robot, **RobotGoat**, in a simulator on your computer, and to write and test
its code before it goes on the real robot.

| Folder | What's in it |
|---|---|
| `FtcRobotController/` | **Our robot's code.** The programs are in `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/` |
| `ftc-sim-springphy/` | **The simulator**: the field, the game, and the Driver Station page you drive from |
| `cad_robots/` | **Our robot**: its CAD (zipped) and the robot files the simulator uses (`sim-profiles/`) |

## 1. Install Java (once)

The simulator needs **Java 17 or newer**. Download the installer for your computer from
<https://adoptium.net> (the big "Latest LTS Release" button) and install it. If Android Studio is
installed, you already have it.

## 2. Unzip the robot's CAD (once)

In `cad_robots/`, unzip both files: double-click them (Mac) or right-click → *Extract All*
(Windows). When you're done, `cad_robots/` must have these two files directly inside it:

```
cad_robots/RobotGoat.step
cad_robots/RobotGoat.step.cadmesh
```

(On Windows, *Extract All* may put them in a new folder: move them up into `cad_robots/`.)
Without them the simulator still runs, but RobotGoat is a plain box with no arm.

## 3. Start the simulator

Open a terminal in the `ftc-sim-springphy` folder:

- **Mac**: open *Terminal*, type `cd ` (with a space), drag the `ftc-sim-springphy` folder into the
  window, press Enter, then:

  ```sh
  sh run-sim.sh --project ../FtcRobotController --robot ../cad_robots/sim-profiles/robot-goat-red.json
  ```

- **Windows**: open the `ftc-sim-springphy` folder, click the address bar, type `powershell`, press
  Enter, then:

  ```bat
  .\run-sim.bat --project ..\FtcRobotController --robot ..\cad_robots\sim-profiles\robot-goat-red.json
  ```

**The first start takes a few minutes**: it downloads what the simulator needs and builds it. After
that it starts in seconds. Your browser opens the Driver Station at <http://localhost:8080>. To
stop the simulator, press **Ctrl+C** in the terminal.

## 4. Drive

1. In the OpMode list, pick **Mec BioBuzz StarterBot Teleop - Arm**, press **INIT**, then **▶ START**.
2. Drive with a gamepad or the keyboard (click the field first):

| Do | Gamepad | Keyboard |
|---|---|---|
| drive and strafe | left stick | **W A S D** |
| turn | right stick | **← →** |
| intake in / out | RT / LT | **C** / **Z** |
| launch (hold) | RB | **E** |
| arm down / up | A / B | **K** / **L** |
| nudge the arm down / up | D-pad down / up | **G** / **T** |
| drive slowly | | hold **Shift** |

**Reset** (in the 3D view) puts the robot back at its start and resets the balls.

## 5. Run the autonomous

The robot starts at the red autonomous spot: back against the audience wall, facing the red HIVE.
Pick **RED: Shoot 4 + Park (encoders)**, press **INIT**, then **▶ START**: it shoots its 4 POLLEN
into the HIVE and parks in the red LOADING ZONE.

For blue, choose **RobotGoat BLUE start** in the robot menu (under INIT), then run
**BLUE: Shoot 4 + Park (encoders)**.

| Program | What it does |
|---|---|
| Mec BioBuzz StarterBot Teleop - Arm | driving, with our arm on A/B and the D-pad |
| RED / BLUE: Shoot 4 + Park (encoders) | our autonomous, one per alliance |
| BIOBUZZ Auto - Timed Simple | the coach's example: moves by time |
| BIOBUZZ Auto - Encoders Simple | the coach's example: moves by distance |
| Mec BioBuzz StarterBot Teleop | the coach's original TeleOp (it expects other arm servos: it stops at INIT on RobotGoat) |

## 6. Change the code

Open a program in `FtcRobotController/TeamCode/src/main/java/org/firstinspires/ftc/teamcode/`
in any editor (or click **</> Code** in the Driver Station), change a number, and save: the
simulator rebuilds by itself. Then INIT and START again to see what changed. Good first tries:

- `BioBuzzStarterbotAutoTimedSimple.java`: change a time in `move(...)` and watch how far it goes.
- `BioBuzzStarterbotTeleopArm.java`: change `ARM_DOWN` (0.01 = 3 degrees of arm).

## More

- `cad_robots/sim-profiles/README.md`: our robot files, the arm, the autonomous route, and what
  still has to be measured on the real robot.
- `ftc-sim-springphy/README.md`: everything about the simulator.
