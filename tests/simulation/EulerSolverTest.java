package tests.simulation;

import simulation.DerivativeFunction;
import simulation.EulerSolver;
import simulation.StepResult;

public class EulerSolverTest {
  public static void main(String[] args) {

    // A simple model: derivative is always -60
    DerivativeFunction testModel = (time, state) ->
      new double[]{-60.0};

    EulerSolver solver = new EulerSolver();

    double[] initialState = {300.0};

    StepResult result = solver.step(
      2.0,
      initialState,
      0.1,
      testModel
    );

    System.out.println("Next state: " +
      result.getNextState()[0]);

    System.out.println("Step size used: " +
      result.getStepSizeUsed());

    System.out.println("Next step size: " +
      result.getNextStepSize());
  }
}

