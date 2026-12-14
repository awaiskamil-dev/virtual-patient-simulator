package tests.simulation;

import simulation.DerivativeFunction;
import simulation.RK4Solver;
import simulation.StepResult;

public class RK4SolverTest {
  public static void main(String[] args) {

    // Model: drug elimination
    DerivativeFunction testModel = (time, state) ->
      new double[]{-0.2 * state[0]};

    RK4Solver solver = new RK4Solver();

    double[] initialState = {300.0};

    StepResult result = solver.step(
      0.0,
      initialState,
      0.1,
      testModel
    );

    double actual = result.getNextState()[0];

    // Exact solution: A(t) = A0 * e^(-kel*t)
    double expected = 300.0 * Math.exp(-0.2 * 0.1);

    System.out.println("RK4 result: " + actual);
    System.out.println("Exact result: " + expected);
    System.out.println("Absolute error: " +
      Math.abs(actual - expected));

    if (Math.abs(actual - expected) < 0.000001) {
      System.out.println("TEST PASSED");
    } else {
      System.out.println("TEST FAILED");
    }
  }
}
