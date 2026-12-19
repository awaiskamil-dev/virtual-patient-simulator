package tests.simulation;

import models.Patient;
import models.Drug;
import models.CompartmentModel;
import models.CompartmentModelType;
import models.CompartmentModelFactory;
import models.AdministrationRoute;
import models.Dose;

import simulation.SimulationEngine;
import simulation.SimulationResult;
import simulation.NumericalSolver;
import simulation.RK4Solver;
import simulation.DosingSchedule;

public class FullSimulationIntegrationTest {

  public static void main(String[] args) {

    // Create patient and drug
    Patient patient = new Patient(70, 0.1, 0.05);

    Drug drug = new Drug(
      0.8,
      1.2,
      5.0,
      20.0,
      0.4,
      0.15,
      1.0,
      10.0,
      5.0,
      0.0,
      100.0,
      2.0,
      1.0,
      0.5,
      1.0
    );

    SimulationEngine engine = new SimulationEngine();
    NumericalSolver solver = new RK4Solver();

    // Test one-compartment IV bolus
    runSimulation(
      engine,
      solver,
      patient,
      drug,
      CompartmentModelType.ONE_COMPARTMENT,
      AdministrationRoute.IV_BOLUS
    );

    // Test two-compartment IV bolus
    runSimulation(
      engine,
      solver,
      patient,
      drug,
      CompartmentModelType.TWO_COMPARTMENT,
      AdministrationRoute.IV_BOLUS
    );

    // Test oral two-compartment oral administration
    runSimulation(
      engine,
      solver,
      patient,
      drug,
      CompartmentModelType.ORAL_TWO_COMPARTMENT,
      AdministrationRoute.ORAL
    );

    System.out.println(
      "\nAll full simulation integration tests passed!"
    );
  }

  private static void runSimulation(
    SimulationEngine engine,
    NumericalSolver solver,
    Patient patient,
    Drug drug,
    CompartmentModelType modelType,
    AdministrationRoute route
  ) {

    // Construct the selected model using actual patient and drug data.
    CompartmentModel model =
      CompartmentModelFactory.create(
        modelType,
        patient,
        drug
      );

    // Create a single 500 mg dose at time zero.
    DosingSchedule schedule = new DosingSchedule();

    schedule.addDose(
      new Dose(
        500,
        0,
        route,
        0
      )
    );

    // Initialize all compartments to zero.
    double[] initialState = new double[model.getStateSize()];

    // Run simulation for 12 hours.
    SimulationResult result = engine.run(
      0,
      initialState,
      12,
      0.01,
      solver,
      model,
      schedule
    );

    // Retrieve final concentration.
    double[] finalState =
      result.getLastPoint().getState();

    double finalConcentration =
      model.calculateConcentration(finalState);

    // Basic result checks.
    if (result.getNumberOfPoints() <= 1) {
      throw new AssertionError(
        "Simulation did not generate enough time points."
      );
    }

    if (!Double.isFinite(finalConcentration)
        || finalConcentration <= 0) {
      throw new AssertionError(
        modelType + " produced an invalid final concentration: "
        + finalConcentration
      );
    }

    System.out.println("\n" + modelType);
    System.out.println(
      "Final concentration: " + finalConcentration
    );
    System.out.println(
      "Generated time points: " + result.getNumberOfPoints()
    );
    System.out.println("Integration test passed!");
  }
}