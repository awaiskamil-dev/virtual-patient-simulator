package tests.simulation;

import models.AdministrationRoute;
import models.OralTwoCompartmentModel;
import simulation.DosingSchedule;
import simulation.NumericalSolver;
import simulation.RK45Solver;
import simulation.SimulationEngine;
import simulation.SimulationResult;

public class RepeatedOralDosingTest {

  public static void main(String[] args) {
    OralTwoCompartmentModel model = new OralTwoCompartmentModel(
      6.0,
      30.0,
      0.1,
      0.05,
      0.8,
      0.5
    );

    DosingSchedule schedule = new DosingSchedule();

    schedule.addRegularDoses(
      100,
      1,
      2,
      AdministrationRoute.ORAL,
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
      new double[]{0, 0, 0},
      2,
      0.1,
      solver,
      model,
      schedule
    );

    double[] finalState = result.getLastPoint().getState();

    // Gut amount after two oral doses
    double expectedGutAmount =
      100 * Math.exp(-0.5 * 2)
      + 100 * Math.exp(-0.5 * 1);

    double actualGutAmount = finalState[0];

    double error = Math.abs(
      actualGutAmount - expectedGutAmount
    );

    if (error > 1e-5) {
      throw new AssertionError(
        "Repeated oral dosing failed. Expected: "
        + expectedGutAmount
        + ", Actual: "
        + actualGutAmount
      );
    }

    System.out.println("Repeated oral dosing test passed!");
    System.out.println("Expected gut amount: " + expectedGutAmount);
    System.out.println("Actual gut amount: " + actualGutAmount);
  }
}
