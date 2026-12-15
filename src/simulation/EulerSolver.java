package simulation;

public class EulerSolver implements NumericalSolver{
  public StepResult step(
    double time,
    double[] state,
    double stepSize,
    DerivativeFunction derivative
  ){
    SolverValidation.validateInputs(time, state, stepSize, derivative);

    double[] derivatives = SolverValidation.evaluate(derivative, time, state);
    double[] nextState = new double[state.length];

    for(int i = 0; i < state.length; i++){
      nextState[i] = state[i] + stepSize * derivatives[i];
    }

    return new StepResult(nextState, stepSize, stepSize);
  }
}
