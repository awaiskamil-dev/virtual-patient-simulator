package simulation;

public class RK45Solver implements NumericalSolver {

  private final double tolerance;
  private final double minStepSize;
  private final double maxStepSize;

  private static final double EPSILON = 1e-9;
  private static final int MAX_ATTEMPTS = 100;

  public RK45Solver(
    double tolerance,
    double minStepSize,
    double maxStepSize
  ) {

    if (!Double.isFinite(tolerance) || tolerance <= 0) {
      throw new IllegalArgumentException(
        "Tolerance must be positive and finite."
      );
    }

    if (!Double.isFinite(minStepSize)
        || !Double.isFinite(maxStepSize)
        || minStepSize <= 0
        || maxStepSize < minStepSize) {
      throw new IllegalArgumentException(
        "Invalid minimum or maximum step size."
      );
    }

    this.tolerance = tolerance;
    this.minStepSize = minStepSize;
    this.maxStepSize = maxStepSize;
  }

  public StepResult step(
    double time,
    double[] state,
    double stepSize,
    DerivativeFunction derivative
  ) {

    // Validate inputs
    SolverValidation.validateInputs(
      time, state, stepSize, derivative
    );

    // Keep the initial step within the defined limits
    double h = Math.min(stepSize, maxStepSize);

    // Attempt the step until accepted
    for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {

      // Calculate k1
      double[] k1 = SolverValidation.evaluate(
        derivative, time, state
      );

      // Calculate k2
      double[] temp2 = new double[state.length];
      for (int i = 0; i < state.length; i++) {
        temp2[i] = state[i] + h * (1.0 / 5.0) * k1[i];
      }
      SolverValidation.validateFiniteArray(temp2, "Intermediate state");

      double[] k2 = SolverValidation.evaluate(
        derivative, time + h / 5.0, temp2
      );

      // Calculate k3
      double[] temp3 = new double[state.length];
      for (int i = 0; i < state.length; i++) {
        temp3[i] = state[i] + h * (
          (3.0 / 40.0) * k1[i]
          + (9.0 / 40.0) * k2[i]
        );
      }
      SolverValidation.validateFiniteArray(temp3, "Intermediate state");

      double[] k3 = SolverValidation.evaluate(
        derivative, time + 3.0 * h / 10.0, temp3
      );

      // Calculate k4
      double[] temp4 = new double[state.length];
      for (int i = 0; i < state.length; i++) {
        temp4[i] = state[i] + h * (
          (44.0 / 45.0) * k1[i]
          - (56.0 / 15.0) * k2[i]
          + (32.0 / 9.0) * k3[i]
        );
      }
      SolverValidation.validateFiniteArray(temp4, "Intermediate state");

      double[] k4 = SolverValidation.evaluate(
        derivative, time + 4.0 * h / 5.0, temp4
      );

      // Calculate k5
      double[] temp5 = new double[state.length];
      for (int i = 0; i < state.length; i++) {
        temp5[i] = state[i] + h * (
          (19372.0 / 6561.0) * k1[i]
          - (25360.0 / 2187.0) * k2[i]
          + (64448.0 / 6561.0) * k3[i]
          - (212.0 / 729.0) * k4[i]
        );
      }
      SolverValidation.validateFiniteArray(temp5, "Intermediate state");

      double[] k5 = SolverValidation.evaluate(
        derivative, time + 8.0 * h / 9.0, temp5
      );

      // Calculate k6
      double[] temp6 = new double[state.length];
      for (int i = 0; i < state.length; i++) {
        temp6[i] = state[i] + h * (
          (9017.0 / 3168.0) * k1[i]
          - (355.0 / 33.0) * k2[i]
          + (46732.0 / 5247.0) * k3[i]
          + (49.0 / 176.0) * k4[i]
          - (5103.0 / 18656.0) * k5[i]
        );
      }
      SolverValidation.validateFiniteArray(temp6, "Intermediate state");

      double[] k6 = SolverValidation.evaluate(
        derivative, time + h, temp6
      );

      // Calculate fifth-order estimate (x5)
      double[] x5 = new double[state.length];
      for (int i = 0; i < state.length; i++) {
        x5[i] = state[i] + h * (
          (35.0 / 384.0) * k1[i]
          + (500.0 / 1113.0) * k3[i]
          + (125.0 / 192.0) * k4[i]
          - (2187.0 / 6784.0) * k5[i]
          + (11.0 / 84.0) * k6[i]
        );
      }
      SolverValidation.validateFiniteArray(x5, "Intermediate state");

      // Calculate k7 using x5
      double[] k7 = SolverValidation.evaluate(
        derivative, time + h, x5
      );

      // Calculate fourth-order estimate (x4)
      double[] x4 = new double[state.length];
      for (int i = 0; i < state.length; i++) {
        x4[i] = state[i] + h * (
          (5179.0 / 57600.0) * k1[i]
          + (7571.0 / 16695.0) * k3[i]
          + (393.0 / 640.0) * k4[i]
          - (92097.0 / 339200.0) * k5[i]
          + (187.0 / 2100.0) * k6[i]
          + (1.0 / 40.0) * k7[i]
        );
      }
      SolverValidation.validateFiniteArray(x4, "Intermediate state");

      // Calculate normalized error
      double error = 0.0;

      for (int i = 0; i < state.length; i++) {

        double denominator = Math.max(
          Math.abs(x5[i]), EPSILON
        );

        double componentError = Math.abs(x5[i] - x4[i]) / denominator;

        error = Math.max(error, componentError);
      }

      if (!Double.isFinite(error)) {
        throw new ArithmeticException(
          "RK45 produced an invalid error estimate."
        );
      }

      // Calculate the adaptive step-size factor
      double factor;

      if (error == 0.0) {
        factor = 5.0;
      } else {
        factor = 0.9 * Math.pow(tolerance / error, 0.2);
        factor = Math.min(5.0, Math.max(0.2, factor));
      }

      // Calculate proposed next step size
      double proposedStepSize = h * factor;

      // Accept or reject the step
      if (error <= tolerance) {
        double nextStepSize = Math.max(
          minStepSize,
          Math.min(maxStepSize, proposedStepSize)
        );

        return new StepResult(
          x5,
          h,
          nextStepSize
        );
      }

      // Reject: state and time remain unchanged.
      // Do not retry below the minimum step size.
      if (h <= minStepSize) {
        throw new ArithmeticException(
          "Required accuracy cannot be achieved "
          + "at the minimum step size."
        );
      }

      h = Math.max(
        minStepSize,
        Math.min(maxStepSize, proposedStepSize)
      );
    }
    
    throw new ArithmeticException(
      "RK45 exceeded the maximum number of attempts."
    );
  }
}