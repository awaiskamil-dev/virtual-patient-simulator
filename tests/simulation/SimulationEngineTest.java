package tests.simulation;

import simulation.DerivativeFunction;
import simulation.NumericalSolver;
import simulation.SimulationEngine;
import simulation.RK4Solver;
import simulation.SimulationResult;
import simulation.TimePoint;

public class SimulationEngineTest {

  public static void main(String[] args) {

    // Define one-compartment elimination model
    DerivativeFunction model = (time, state) ->
      new double[]{-0.2 * state[0]};

    // Select numerical solver
    NumericalSolver solver = new RK4Solver();

    // Create simulation engine
    SimulationEngine engine = new SimulationEngine();

    // Run simulation
    SimulationResult result = engine.run(
      0.0,
      new double[]{500.0},
      10.0,
      0.1,
      solver,
      model
    );

    // Display results
    System.out.println("===== SIMULATION RESULTS =====");

    for (TimePoint point : result.getTimePoints()) {

      double time = point.getTime();
      double amount = point.getState()[0];

      System.out.printf(
        "Time: %.2f h | Amount: %.6f mg%n",
        time,
        amount
      );
    }

    // Compare final result with exact solution
    double actual = result.getLastPoint().getState()[0];
    double expected = 500.0 * Math.exp(-0.2 * 10.0);

    System.out.println("\n===== FINAL CHECK =====");

    System.out.println("Calculated: " + actual);
    System.out.println("Expected: " + expected);
    System.out.println(
      "Number of points: " + result.getNumberOfPoints()
    );

    if (Math.abs(actual - expected) < 0.001) {
      System.out.println("TEST PASSED");
    } else {
      System.out.println("TEST FAILED");
    }
  }
}