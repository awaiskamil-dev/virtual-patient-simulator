package tests.simulation;

import models.OneCompartmentModel;

import simulation.SimulationEngine;
import simulation.SimulationResult;
import simulation.NumericalSolver;
import simulation.EulerSolver;
import simulation.RK4Solver;
import simulation.RK45Solver;

public class OneCompartmentAccuracyTest {

  public static void main(String[] args) {

    double initialAmount = 1000.0;
    double volume = 20.0;
    double eliminationRate = 0.25;

    double initialTime = 0.0;
    double endTime = 8.0;
    double stepSize = 0.01;

    OneCompartmentModel model =
      new OneCompartmentModel(volume, eliminationRate);

    NumericalSolver[] solvers = {
      new EulerSolver(),
      new RK4Solver(),
      new RK45Solver(1e-8, 1e-7, 0.5)
    };

    String[] solverNames = {
      "Euler",
      "RK4",
      "RK45"
    };

    double exactAmount =
      initialAmount * Math.exp(-eliminationRate * endTime);

    double exactConcentration = exactAmount / volume;

    double[] maximumErrors = {
      0.003,
      1e-8,
      1e-6
    };

    SimulationEngine engine = new SimulationEngine();

    for (int i = 0; i < solvers.length; i++) {

      SimulationResult result = engine.run(
        initialTime,
        new double[]{initialAmount},
        endTime,
        stepSize,
        solvers[i],
        model
      );

      double[] finalState = result.getLastPoint().getState();

      double actualConcentration =
        model.calculateConcentration(finalState);

      double relativeError =
        Math.abs(actualConcentration - exactConcentration)
        / exactConcentration;

      System.out.println("\n" + solverNames[i]);
      System.out.println("Exact concentration: " + exactConcentration);
      System.out.println("Calculated concentration: " + actualConcentration);
      System.out.println("Relative error: " + relativeError);

      if (relativeError > maximumErrors[i]) {
        throw new AssertionError(
          solverNames[i] + " failed the accuracy test."
        );
      }

      System.out.println("Accuracy test passed!");
    }

    System.out.println("\nAll analytical accuracy tests passed!");
  }
}