package simulation;

public interface NumericalSolver {
  StepResult step(
    double time,
    double[] state,
    double stepSize,
    DerivativeFunction derivative
  );
}
