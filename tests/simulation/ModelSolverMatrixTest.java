
package tests.simulation;

import models.CompartmentModel;
import models.OneCompartmentModel;
import models.TwoCompartmentModel;
import models.OralTwoCompartmentModel;

import simulation.NumericalSolver;
import simulation.EulerSolver;
import simulation.RK4Solver;
import simulation.RK45Solver;
import simulation.SimulationEngine;
import simulation.SimulationResult;

public class ModelSolverMatrixTest {

  public static void main(String[] args) {

    CompartmentModel[] models = {
      new OneCompartmentModel(30.0, 0.2),
      new TwoCompartmentModel(6.0, 30.0, 0.1, 0.05),
      new OralTwoCompartmentModel(
        6.0, 30.0, 0.1, 0.05, 0.8, 0.5
      )
    };

    String[] modelNames = {
      "One-compartment",
      "Two-compartment",
      "Oral two-compartment"
    };

    double[][] initialStates = {
      {100.0},
      {100.0, 40.0},
      {100.0, 0.0, 0.0}
    };

    NumericalSolver[] solvers = {
      new EulerSolver(),
      new RK4Solver(),
      new RK45Solver(1e-7, 1e-6, 0.1)
    };

    String[] solverNames = {
      "Euler",
      "RK4",
      "RK45"
    };

    SimulationEngine engine = new SimulationEngine();

    int passedTests = 0;

    for (int i = 0; i < models.length; i++) {

      for (int j = 0; j < solvers.length; j++) {

        SimulationResult result = engine.run(
          0.0,
          initialStates[i],
          5.0,
          0.01,
          solvers[j],
          models[i]
        );

        double[] finalState =
          result.getLastPoint().getState();

        if (finalState.length != models[i].getStateSize()) {
          throw new AssertionError(
            modelNames[i] + " with " + solverNames[j]
            + " produced an incorrect state size."
          );
        }

        for (double amount : finalState) {
          if (!Double.isFinite(amount)) {
            throw new AssertionError(
              modelNames[i] + " with " + solverNames[j]
              + " produced a non-finite amount."
            );
          }
        }

        double concentration =
          models[i].calculateConcentration(finalState);

        if (!Double.isFinite(concentration)) {
          throw new AssertionError(
            modelNames[i] + " with " + solverNames[j]
            + " produced a non-finite concentration."
          );
        }

        double actualEndTime =
          result.getLastPoint().getTime();

        if (Math.abs(actualEndTime - 5.0) > 1e-9) {
          throw new AssertionError(
            modelNames[i] + " with " + solverNames[j]
            + " did not reach the correct end time."
          );
        }

        System.out.println(
          "PASSED: " + modelNames[i] + " + " + solverNames[j]
        );

        passedTests++;
      }
    }

    System.out.println(
      "\nAll " + passedTests + " model-solver combinations passed!"
    );
  }
}
