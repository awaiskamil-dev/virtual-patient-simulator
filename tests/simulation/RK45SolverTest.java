package tests.simulation;

import simulation.DerivativeFunction;
import simulation.RK45Solver;
import simulation.StepResult;

public class RK45SolverTest {

  public static void main(String[] args) {
    testStepSmallerThanMinimum();

    // Drug elimination model: dA/dt = -0.2A
    DerivativeFunction testModel = (time, state) ->
      new double[]{-0.2 * state[0]};

    // Create RK45 solver
    RK45Solver solver = new RK45Solver(
      1e-6,   // Tolerance
      1e-5,   // Minimum step size
      0.5     // Maximum step size
    );

    double[] initialState = {300.0};

    // Perform one simulation step
    StepResult result = solver.step(
      0.0,
      initialState,
      0.1,
      testModel
    );

    // Get calculated result
    double actual = result.getNextState()[0];

    // Calculate exact mathematical solution
    double expected = 300.0 * Math.exp(-0.2 * 0.1);

    // Calculate absolute error
    double error = Math.abs(actual - expected);

    System.out.println("===== RK45 TEST =====");

    System.out.println("Initial amount: 300 mg");
    System.out.println("Requested step: 0.1 hours");

    System.out.println("RK45 result: " + actual);
    System.out.println("Exact result: " + expected);
    System.out.println("Absolute error: " + error);

    System.out.println(
      "Step size used: " + result.getStepSizeUsed()
    );

    System.out.println(
      "Next step size: " + result.getNextStepSize()
    );

    // Verify result
    if (error < 1e-5
        && result.getStepSizeUsed() > 0
        && result.getNextStepSize() > 0) {

      System.out.println("\nTEST PASSED");

    } else {
      System.out.println("\nTEST FAILED");
    }
  }

  public static void testStepSmallerThanMinimum() {
    RK45Solver solver = new RK45Solver(
      1e-6,
      0.001,
      0.5
    );

    DerivativeFunction model = (time, state) ->
      new double[]{0.0};

    StepResult result = solver.step(
      0.0,
      new double[]{100.0},
      0.0005,
      model
    );

    if (Math.abs(result.getStepSizeUsed() - 0.0005) > 1e-12) {
      throw new AssertionError(
        "RK45 did not accept the short event-boundary step."
      );
    }

    System.out.println("Short step test passed.");
  }
}