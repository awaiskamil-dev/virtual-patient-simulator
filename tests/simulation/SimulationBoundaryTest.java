package tests.simulation;

import models.AdministrationRoute;
import models.Dose;
import models.OneCompartmentModel;
import simulation.DosingSchedule;
import simulation.NumericalSolver;
import simulation.RK45Solver;
import simulation.SimulationEngine;
import simulation.SimulationResult;

public class SimulationBoundaryTest {

  public static void main(String[] args) {
    OneCompartmentModel model = new OneCompartmentModel(
      30.0,
      0.2
    );

    DosingSchedule schedule = new DosingSchedule();

    schedule.addDose(
      new Dose(100, 0, AdministrationRoute.IV_BOLUS, 0)
    );

    schedule.addDose(
      new Dose(50, 2, AdministrationRoute.IV_BOLUS, 0)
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
      2,
      0.1,
      solver,
      model,
      schedule
    );

    double actualEndTime = result.getLastPoint().getTime();
    double actualAmount = result.getLastPoint().getState()[0];

    double expectedAmount =
      100 * Math.exp(-0.2 * 2) + 50;

    if (Math.abs(actualEndTime - 2) > 1e-9) {
      throw new AssertionError(
        "Simulation ended at the wrong time: " + actualEndTime
      );
    }

    if (Math.abs(actualAmount - expectedAmount) > 1e-5) {
      throw new AssertionError(
        "Dose at simulation boundary was not applied correctly. "
        + "Expected: " + expectedAmount
        + ", Actual: " + actualAmount
      );
    }

    System.out.println("Simulation boundary test passed!");
    System.out.println("Expected final amount: " + expectedAmount);
    System.out.println("Actual final amount: " + actualAmount);
  }
}
