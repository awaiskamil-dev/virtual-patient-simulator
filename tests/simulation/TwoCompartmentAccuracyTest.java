package tests.simulation;

import models.TwoCompartmentModel;

import simulation.SimulationEngine;
import simulation.SimulationResult;
import simulation.NumericalSolver;
import simulation.EulerSolver;
import simulation.RK4Solver;
import simulation.RK45Solver;

public class TwoCompartmentAccuracyTest {

  public static void main(String[] args) {

    double clearance = 5.0;
    double volume = 20.0;
    double k12 = 0.4;
    double k21 = 0.15;

    double k10 = clearance / volume;

    double initialAmount = 1000.0;
    double endTime = 8.0;
    double stepSize = 0.01;

    TwoCompartmentModel model =
      new TwoCompartmentModel(clearance, volume, k12, k21);

    NumericalSolver[] solvers = {
      new EulerSolver(),
      new RK4Solver(),
      new RK45Solver(1e-8, 1e-7, 0.5)
    };

    String[] names = {"Euler", "RK4", "RK45"};

    // Calculate the exact analytical solution.
    double b = k10 + k12 + k21;

    double discriminant =
      Math.sqrt(b * b - 4 * k10 * k21);

    double r1 = (-b + discriminant) / 2;
    double r2 = (-b - discriminant) / 2;

    double initialDerivative = -(k10 + k12);

    double c1 =
      (initialDerivative - r2) / (r1 - r2);

    double c2 =
      (r1 - initialDerivative) / (r1 - r2);

    double exactAmount =
      initialAmount * (
        c1 * Math.exp(r1 * endTime)
        + c2 * Math.exp(r2 * endTime)
      );

    double exactConcentration = exactAmount / volume;

    double[] maximumErrors = {
      0.001,
      1e-8,
      1e-6
    };

    SimulationEngine engine = new SimulationEngine();

    for (int i = 0; i < solvers.length; i++) {

      SimulationResult result = engine.run(
        0,
        new double[]{initialAmount, 0},
        endTime,
        stepSize,
        solvers[i],
        model
      );

      double[] finalState =
        result.getLastPoint().getState();

      double actualConcentration =
        model.calculateConcentration(finalState);

      double relativeError =
        Math.abs(actualConcentration - exactConcentration)
        / exactConcentration;

      System.out.println("\n" + names[i]);
      System.out.println(
        "Exact concentration: " + exactConcentration
      );
      System.out.println(
        "Calculated concentration: " + actualConcentration
      );
      System.out.println("Relative error: " + relativeError);

      if (relativeError > maximumErrors[i]) {
        throw new AssertionError(
          names[i] + " failed the accuracy test."
        );
      }

      System.out.println("Accuracy test passed!");
    }

    System.out.println(
      "\nAll two-compartment accuracy tests passed!"
    );
  }
}