package tests.simulation;

import simulation.DerivativeFunction;
import simulation.SolverValidation;

public class SolverValidationTest {

  private static int testsPassed = 0;

  public static void main(String[] args) {

    DerivativeFunction validDerivative =
      (time, state) -> new double[]{-0.2 * state[0]};

    double[] validState = {100};

    // Invalid time
    expectInvalid(() ->
      SolverValidation.validateInputs(
        Double.NaN, validState, 0.1, validDerivative
      )
    );

    // Invalid state
    expectInvalid(() ->
      SolverValidation.validateInputs(
        0, null, 0.1, validDerivative
      )
    );

    expectInvalid(() ->
      SolverValidation.validateInputs(
        0, new double[0], 0.1, validDerivative
      )
    );

    // Invalid step sizes
    expectInvalid(() ->
      SolverValidation.validateInputs(
        0, validState, 0, validDerivative
      )
    );

    expectInvalid(() ->
      SolverValidation.validateInputs(
        0, validState, -0.1, validDerivative
      )
    );

    expectInvalid(() ->
      SolverValidation.validateInputs(
        0, validState, Double.NaN, validDerivative
      )
    );

    // Null derivative
    expectInvalid(() ->
      SolverValidation.validateInputs(
        0, validState, 0.1, null
      )
    );

    // Invalid derivative outputs
    expectInvalid(() ->
      SolverValidation.evaluate(
        (time, state) -> null, 0, validState
      )
    );

    expectInvalid(() ->
      SolverValidation.evaluate(
        (time, state) -> new double[]{1, 2},
        0, validState
      )
    );

    expectInvalid(() ->
      SolverValidation.evaluate(
        (time, state) -> new double[]{Double.NaN},
        0, validState
      )
    );

    // Valid derivative
    double[] result = SolverValidation.evaluate(
      validDerivative, 0, validState
    );

    if (result.length != 1 || result[0] != -20) {
      throw new AssertionError("Valid derivative evaluation failed.");
    }

    System.out.println(
      "All " + testsPassed + " invalid-input tests passed."
    );
    System.out.println("Valid derivative test passed!");
  }

  private static void expectInvalid(Runnable action) {
    try {
      action.run();
      throw new AssertionError(
        "Expected an exception, but none was thrown."
      );
    } catch (IllegalArgumentException | ArithmeticException exception) {
      testsPassed++;
    }
  }
}
