package simulation;

public class RK4Solver implements NumericalSolver{
  public StepResult step(
    double time,
    double[] state,
    double stepSize,
    DerivativeFunction derivative
  ){
    SolverValidation.validateInputs(time, state, stepSize, derivative);

    // calculate k1
    double[] k1 = SolverValidation.evaluate(derivative, time, state);

    // calculate k2
    double[] temp2 = new double[state.length];
    for(int i = 0; i < state.length; i++){
      temp2[i] = state[i] + stepSize/2.0 * k1[i];
    } 
    double[] k2 = SolverValidation.evaluate(derivative, time + stepSize/2, temp2);

    // calculate k3
    double[] temp3 = new double[state.length];
    for(int i = 0; i < state.length; i++){
      temp3[i] = state[i] + stepSize/2.0 * k2[i];
    } 
    double[] k3 = SolverValidation.evaluate(derivative, time + stepSize/2, temp3);

    // calculate k4
    double[] temp4 = new double[state.length];
    for(int i = 0; i < state.length; i++){
      temp4[i] = state[i] + stepSize * k3[i];
    } 
    double[] k4 = SolverValidation.evaluate(derivative, time + stepSize, temp4);

    // calculate next state
    double[] nextState = new double[state.length];
    for(int i = 0; i < state.length; i++){
      nextState[i] = state[i] + stepSize/6.0 * (k1[i] + 2*k2[i] + 2*k3[i] + k4[i]);
    }
    
    return new StepResult(nextState, stepSize, stepSize);
  }
}
