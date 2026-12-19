package tests.simulation;

import simulation.RK45Solver;

public class RK45SolverValidationTest {

  private static int testsPassed = 0;

  public static void main(String[] args) {

    // Invalid tolerances
    expectInvalid(() -> new RK45Solver(0, 0.001, 1.0));
    expectInvalid(() -> new RK45Solver(-1, 0.001, 1.0));
    expectInvalid(() -> new RK45Solver(Double.NaN, 0.001, 1.0));
    expectInvalid(() -> new RK45Solver(Double.POSITIVE_INFINITY, 0.001, 1.0));

    // Invalid minimum step sizes
    expectInvalid(() -> new RK45Solver(1e-6, 0, 1.0));
    expectInvalid(() -> new RK45Solver(1e-6, -0.001, 1.0));
    expectInvalid(() -> new RK45Solver(1e-6, Double.NaN, 1.0));

    // Invalid maximum step sizes
    expectInvalid(() -> new RK45Solver(1e-6, 0.001, 0));
    expectInvalid(() -> new RK45Solver(1e-6, 0.001, -1));
    expectInvalid(() -> new RK45Solver(1e-6, 0.001, Double.NaN));

    // Maximum step size smaller than minimum
    expectInvalid(() -> new RK45Solver(1e-6, 1.0, 0.5));

    // Valid configuration
    RK45Solver solver = new RK45Solver(1e-6, 0.001, 1.0);

    if (solver == null) {
      throw new AssertionError("Valid RK45 configuration was rejected.");
    }

    System.out.println(
      "All " + testsPassed + " invalid-constructor tests passed."
    );
    System.out.println("Valid RK45 constructor test passed!");
  }

  private static void expectInvalid(Runnable action) {
    try {
      action.run();
      throw new AssertionError(
        "Expected IllegalArgumentException, but none was thrown."
      );
    } catch (IllegalArgumentException exception) {
      testsPassed++;
    }
  }
}