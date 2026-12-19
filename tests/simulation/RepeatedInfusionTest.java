package tests.simulation;

import models.AdministrationRoute;
import models.OneCompartmentModel;
import simulation.DosingSchedule;
import simulation.NumericalSolver;
import simulation.RK45Solver;
import simulation.SimulationEngine;
import simulation.SimulationResult;

public class RepeatedInfusionTest {

  public static void main(String[] args) {
    OneCompartmentModel model = new OneCompartmentModel(
      30.0,
      0.2
    );

    DosingSchedule schedule = new DosingSchedule();

    schedule.addRegularDoses(
      300,
      2,
      2,
      AdministrationRoute.IV_INFUSION,
      3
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
      5,
      0.1,
      solver,
      model,
      schedule
    );

    double actualAmount =
      result.getLastPoint().getState()[0];

    double contribution = (100.0 / 0.2)
      * (1 - Math.exp(-0.2 * 3));

    double expectedAmount =
      contribution * Math.exp(-0.2 * 2)
      + contribution;

    double error = Math.abs(actualAmount - expectedAmount);

    if (error > 1e-5) {
      throw new AssertionError(
        "Repeated infusion test failed. Expected: "
        + expectedAmount
        + ", Actual: "
        + actualAmount
      );
    }

    System.out.println("Repeated infusion test passed!");
    System.out.println("Expected amount: " + expectedAmount);
    System.out.println("Actual amount: " + actualAmount);
  }
}
