package tests.simulation;

import models.AdministrationRoute;
import models.Dose;
import models.OneCompartmentModel;
import simulation.DosingSchedule;
import simulation.NumericalSolver;
import simulation.RK45Solver;
import simulation.SimulationEngine;
import simulation.SimulationResult;
import simulation.TimePoint;

public class SimulationEngineTest {

  private static final double TOLERANCE = 1e-6;

  public static void main(String[] args) {

    SimulationEngine engine = new SimulationEngine();

    OneCompartmentModel model =
      new OneCompartmentModel(30.0, 0.2);

    NumericalSolver solver = new RK45Solver(
      1e-6,
      1e-5,
      0.5
    );

    // Test 1: Simulation without doses
    DosingSchedule emptySchedule = new DosingSchedule();

    SimulationResult noDoseResult = engine.run(
      0.0,
      new double[]{100.0},
      1.0,
      0.1,
      solver,
      model,
      emptySchedule
    );

    double expectedNoDose =
      100.0 * Math.exp(-0.2);

    check(
      Math.abs(
        lastStateAt(noDoseResult, 1.0)[0]
        - expectedNoDose
      ) < TOLERANCE,
      "Simulation without doses"
    );

    // Test 2: IV bolus at hour 1
    DosingSchedule bolusSchedule = new DosingSchedule();

    bolusSchedule.addDose(
      new Dose(
        100.0,
        1.0,
        AdministrationRoute.IV_BOLUS,
        0.0
      )
    );

    SimulationResult bolusResult = engine.run(
      0.0,
      new double[]{0.0},
      2.0,
      0.1,
      solver,
      model,
      bolusSchedule
    );

    double amountAfterBolus =
      lastStateAt(bolusResult, 1.0)[0];

    check(
      Math.abs(amountAfterBolus - 100.0) < TOLERANCE,
      "IV bolus applied at scheduled time"
    );

    double expectedAfterBolus =
      100.0 * Math.exp(-0.2);

    check(
      Math.abs(
        lastStateAt(bolusResult, 2.0)[0]
        - expectedAfterBolus
      ) < TOLERANCE,
      "IV bolus followed by elimination"
    );

    // Test 3: IV infusion from hour 1 to hour 2
    DosingSchedule infusionSchedule = new DosingSchedule();

    infusionSchedule.addDose(
      new Dose(
        100.0,
        1.0,
        AdministrationRoute.IV_INFUSION,
        1.0
      )
    );

    SimulationResult infusionResult = engine.run(
      0.0,
      new double[]{0.0},
      3.0,
      0.1,
      solver,
      model,
      infusionSchedule
    );

    double expectedAfterInfusion =
      (100.0 / 0.2) * (1.0 - Math.exp(-0.2));

    check(
      Math.abs(
        lastStateAt(infusionResult, 2.0)[0]
        - expectedAfterInfusion
      ) < TOLERANCE,
      "IV infusion delivered over correct duration"
    );

    double expectedAfterInfusionEnds =
      expectedAfterInfusion * Math.exp(-0.2);

    check(
      Math.abs(
        lastStateAt(infusionResult, 3.0)[0]
        - expectedAfterInfusionEnds
      ) < TOLERANCE,
      "Elimination continues after infusion ends"
    );

    // Test 4: Repeated IV boluses
    DosingSchedule repeatedSchedule = new DosingSchedule();

    repeatedSchedule.addDose(
      new Dose(
        100.0,
        1.0,
        AdministrationRoute.IV_BOLUS,
        0.0
      )
    );

    repeatedSchedule.addDose(
      new Dose(
        100.0,
        2.0,
        AdministrationRoute.IV_BOLUS,
        0.0
      )
    );

    SimulationResult repeatedResult = engine.run(
      0.0,
      new double[]{0.0},
      3.0,
      0.1,
      solver,
      model,
      repeatedSchedule
    );

    double expectedAfterSecondBolus =
      100.0 * Math.exp(-0.2) + 100.0;

    check(
      Math.abs(
        lastStateAt(repeatedResult, 2.0)[0]
        - expectedAfterSecondBolus
      ) < TOLERANCE,
      "Repeated bolus preserves residual drug"
    );

    System.out.println(
      "All SimulationEngine tests passed!"
    );
  }

  private static double[] lastStateAt(
    SimulationResult result,
    double targetTime
  ) {
    double[] foundState = null;

    for (TimePoint point : result.getTimePoints()) {

      if (Math.abs(point.getTime() - targetTime) < TOLERANCE) {
        foundState = point.getState();
      }
    }

    if (foundState == null) {
      throw new AssertionError(
        "No result found at time " + targetTime
      );
    }

    return foundState;
  }

  private static void check(
    boolean condition,
    String testName
  ) {
    if (!condition) {
      throw new AssertionError(testName + " failed!");
    }

    System.out.println(testName + ": PASSED");
  }
}
