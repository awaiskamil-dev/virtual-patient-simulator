package simulation;

public class SolverValidation {

  // Prevent objects of this utility class from being created
  private SolverValidation() {
  }

  // Validate the arguments supplied to a solver
  public static void validateInputs(
    double time,
    double[] state,
    double stepSize,
    DerivativeFunction derivative
  ) {

    if (!Double.isFinite(time)) {
      throw new IllegalArgumentException(
        "Time must be finite."
      );
    }

    if (state == null || state.length == 0) {
      throw new IllegalArgumentException(
        "State array cannot be null or empty."
      );
    }

    if (!Double.isFinite(stepSize) || stepSize <= 0) {
      throw new IllegalArgumentException(
        "Step size must be positive and finite."
      );
    }

    if (derivative == null) {
      throw new IllegalArgumentException(
        "Derivative function cannot be null."
      );
    }

    validateFiniteArray(state, "State");
  }

  // Calculate derivatives safely
  public static double[] evaluate(
    DerivativeFunction derivative,
    double time,
    double[] state
  ) {

    // Give the model a copy to protect the original state
    double[] result = derivative.calculate(time, state.clone());

    // Check returned array
    if (result == null || result.length != state.length) {
      throw new IllegalArgumentException(
        "Derivative array must match state array length."
      );
    }

    validateFiniteArray(result, "Derivative");

    return result;
  }

  // Check whether all array elements are finite
  public static void validateFiniteArray(
    double[] values,
    String arrayName
  ) {

    if (values == null) {
      throw new IllegalArgumentException(
        arrayName + " array cannot be null."
      );
    }

    for (double value : values) {
      if (!Double.isFinite(value)) {
        throw new ArithmeticException(
          arrayName + " contains NaN or Infinity."
        );
      }
    }
  }
}
