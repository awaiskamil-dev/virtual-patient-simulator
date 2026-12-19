package tests.simulation;

import models.AdministrationRoute;
import models.OneCompartmentModel;
import simulation.DosingSchedule;
import simulation.NumericalSolver;
import simulation.RK45Solver;
import simulation.SimulationEngine;
import simulation.SimulationResult;

public class PostDoseFollowUpTest {

  public static void main(String[] args) {
    OneCompartmentModel model = new OneCompartmentModel(
      30.0,
      0.2
    );

    DosingSchedule schedule = new DosingSchedule();

    schedule.addRegularDoses(
      200,
      8,
      1,
      AdministrationRoute.IV_INFUSION,
      2
    );

    double followUpDuration = 3;

    double endTime = schedule.calculateEndTime(
      followUpDuration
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
      endTime,
      0.1,
      solver,
      model,
      schedule
    );

    double actualEndTime = result.getLastPoint().getTime();
    double actualAmount = result.getLastPoint().getState()[0];

    // Amount after 2 hours of infusion
    double amountAtInfusionEnd =
      (100.0 / 0.2) * (1 - Math.exp(-0.2 * 2));

    // Then 3 hours of elimination without further input
    double expectedAmount =
      amountAtInfusionEnd * Math.exp(-0.2 * 3);

    if (Math.abs(actualEndTime - 5) > 1e-9) {
      throw new AssertionError(
        "Incorrect simulation end time: " + actualEndTime
      );
    }

    if (Math.abs(actualAmount - expectedAmount) > 1e-5) {
      throw new AssertionError(
        "Incorrect final amount. Expected: "
        + expectedAmount
        + ", Actual: "
        + actualAmount
      );
    }

    System.out.println("Post-dose follow-up test passed!");
    System.out.println("Simulation ended at: " + actualEndTime);
    System.out.println("Expected final amount: " + expectedAmount);
    System.out.println("Actual final amount: " + actualAmount);
  }
}
