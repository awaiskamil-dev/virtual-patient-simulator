package tests.simulation;

import models.AdministrationRoute;
import models.Drug;
import models.OneCompartmentModel;
import models.Patient;
import simulation.DoseCalculator;
import simulation.NumericalSolver;
import simulation.RK4Solver;

/** The infusion segment must supply input at all RK stages, including its end. */
public class DoseSearchInfusionTest {
  public static void main(String[] args) {
    Drug drug = new Drug(1, 1, 5, 20, 0, 0, 0, 100, 5, 0, 100, 2, 1, 0.5, 1);
    Patient patient = new Patient(70, 0, 0);
    patient.calculateCL(drug);
    patient.calculateV(drug);
    patient.calculatekel();
    OneCompartmentModel model = new OneCompartmentModel(20, 0.25);
    final boolean[] checkedEndpoint = {false};
    NumericalSolver solver = (time, state, step, derivative) -> {
      if (time < 2 && Math.abs(time + step - 2) < 1e-10) {
        double[] zeroState = {0};
        double input = derivative.calculate(2, zeroState)[0];
        if (Math.abs(input - 50) > 1e-10) {
          throw new AssertionError("Infusion endpoint input should be 50 mg/h; got " + input);
        }
        checkedEndpoint[0] = true;
      }
      return new RK4Solver().step(time, state, step, derivative);
    };
    new DoseCalculator(drug, patient).findSuitableDose(100, 100, 1,
        8, 1, 4, 0.1, solver, AdministrationRoute.IV_INFUSION, model, null, 2);
    if (!checkedEndpoint[0]) {
      throw new AssertionError("Infusion endpoint was not tested");
    }
    System.out.println("DoseSearchInfusionTest passed");
  }
}
