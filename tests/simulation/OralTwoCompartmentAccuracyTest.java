package tests.simulation;

import models.OralTwoCompartmentModel;

import simulation.SimulationEngine;
import simulation.SimulationResult;
import simulation.NumericalSolver;
import simulation.EulerSolver;
import simulation.RK4Solver;
import simulation.RK45Solver;

public class OralTwoCompartmentAccuracyTest {

  public static void main(String[] args) {

    double clearance = 5.0;
    double volume = 20.0;
    double k12 = 0.4;
    double k21 = 0.15;
    double bioavailability = 0.8;
    double absorptionRate = 1.2;

    double dose = 1000.0;
    double endTime = 8.0;
    double stepSize = 0.01;

    OralTwoCompartmentModel model =
      new OralTwoCompartmentModel(
        clearance,
        volume,
        k12,
        k21,
        bioavailability,
        absorptionRate
      );

    NumericalSolver[] solvers = {
      new EulerSolver(),
      new RK4Solver(),
      new RK45Solver(1e-8, 1e-7, 0.5)
    };

    String[] names = {"Euler", "RK4", "RK45"};

    SimulationEngine engine = new SimulationEngine();

    // Reference solution using RK4 with a very small step.
    SimulationResult reference = engine.run(
      0,
      new double[]{dose, 0, 0},
      endTime,
      0.0001,
      new RK4Solver(),
      model
    );

    double referenceConcentration =
      model.calculateConcentration(
        reference.getLastPoint().getState()
      );

    double[] maximumErrors = {
      0.002,
      1e-7,
      1e-6
    };

    System.out.println(
      "Reference concentration: " + referenceConcentration
    );

    for (int i = 0; i < solvers.length; i++) {

      SimulationResult result = engine.run(
        0,
        new double[]{dose, 0, 0},
        endTime,
        stepSize,
        solvers[i],
        model
      );

      double actualConcentration =
        model.calculateConcentration(
          result.getLastPoint().getState()
        );

      double relativeError =
        Math.abs(actualConcentration - referenceConcentration)
        / referenceConcentration;

      System.out.println("\n" + names[i]);
      System.out.println(
        "Calculated concentration: " + actualConcentration
      );
      System.out.println("Relative error: " + relativeError);

      if (relativeError > maximumErrors[i]) {
        throw new AssertionError(
          names[i] + " failed the oral accuracy test."
        );
      }

      System.out.println("Accuracy test passed!");
    }

    System.out.println(
      "\nAll oral two-compartment accuracy tests passed!"
    );
  }
}