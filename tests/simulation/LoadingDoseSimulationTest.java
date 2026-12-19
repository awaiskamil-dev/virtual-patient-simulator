package tests.simulation;

import models.AdministrationRoute;
import models.OneCompartmentModel;
import simulation.DosingSchedule;
import simulation.NumericalSolver;
import simulation.RK45Solver;
import simulation.SimulationEngine;
import simulation.SimulationResult;

public class LoadingDoseSimulationTest {

  public static void main(String[] args) {
    OneCompartmentModel model = new OneCompartmentModel(
      30.0,
      0.2
    );

    DosingSchedule schedule = new DosingSchedule();

    schedule.addLoadingDoseSchedule(
      200,
      100,
      8,
      3,
      AdministrationRoute.IV_BOLUS,
      0
    );

    NumericalSolver solver = new RK45Solver(
      1e-7,
      1e-5,
      0.5
    );

    SimulationEngine engine = new SimulationEngine();

    SimulationResult result = engine.run(
      0,
      new double[]{0},
      18,
      0.1,
      solver,
      model,
      schedule
    );

    double actualAmount =
      result.getLastPoint().getState()[0];

    // Loading dose at hour 0 has 18 hours to eliminate.
    // First maintenance dose at hour 8 has 10 hours.
    // Second maintenance dose at hour 16 has 2 hours.
    double expectedAmount =
      200 * Math.exp(-0.2 * 18)
      + 100 * Math.exp(-0.2 * 10)
      + 100 * Math.exp(-0.2 * 2);

    double error = Math.abs(actualAmount - expectedAmount);

    if (error > 1e-5) {
      throw new AssertionError(
        "Loading dose simulation failed. Expected: "
        + expectedAmount
        + ", Actual: "
        + actualAmount
      );
    }

    System.out.println("Loading dose simulation test passed!");
    System.out.println("Expected amount: " + expectedAmount);
    System.out.println("Actual amount: " + actualAmount);
  }
}
