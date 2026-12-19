package tests.simulation;

import models.OneCompartmentModel;
import models.TwoCompartmentModel;
import simulation.DerivativeFunction;
import simulation.InputDerivativeFunction;
import simulation.NumericalSolver;
import simulation.RK4Solver;
import simulation.StepResult;

public class InputDerivativeFunctionTest {

  public static void main(String[] args) {

    // Test 1: One-compartment model
    OneCompartmentModel one =
      new OneCompartmentModel(30.0, 0.2);

    DerivativeFunction oneDerivative =
      new InputDerivativeFunction(one, 50.0);

    double[] oneState = {100.0};

    double[] oneResult =
      oneDerivative.calculate(0.0, oneState);

    check(
      Math.abs(oneResult[0] - 30.0) < 1e-9,
      "One-compartment input"
    );

    // Test 2: Two-compartment model
    TwoCompartmentModel two =
      new TwoCompartmentModel(6.0, 30.0, 0.1, 0.05);

    DerivativeFunction twoDerivative =
      new InputDerivativeFunction(two, 50.0);

    double[] twoState = {100.0, 40.0};

    double[] twoResult =
      twoDerivative.calculate(0.0, twoState);

    check(
      Math.abs(twoResult[0] - 22.0) < 1e-9,
      "Two-compartment central input"
    );

    check(
      Math.abs(twoResult[1] - 8.0) < 1e-9,
      "Two-compartment peripheral input"
    );

    // Test 3: No external input
    DerivativeFunction noInput =
      new InputDerivativeFunction(two, 0.0);

    double[] noInputResult =
      noInput.calculate(0.0, twoState);

    check(
      Math.abs(noInputResult[0] - (-28.0)) < 1e-9,
      "Two-compartment without input"
    );

    // Test 4: Numerical solver compatibility
    NumericalSolver solver = new RK4Solver();

    StepResult stepResult =
      solver.step(0.0, oneState, 0.1, oneDerivative);

    check(
      stepResult.getNextState().length == 1,
      "Compatibility with RK4 solver"
    );

    System.out.println("All InputDerivativeFunction tests passed!");
  }

  private static void check(boolean condition, String name) {
    if (!condition) {
      throw new AssertionError(name + " failed!");
    }

    System.out.println(name + ": PASSED");
  }
}
