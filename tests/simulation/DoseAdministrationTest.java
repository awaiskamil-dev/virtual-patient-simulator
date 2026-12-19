package tests.simulation;

import models.AdministrationRoute;
import models.Dose;
import models.OneCompartmentModel;
import models.TwoCompartmentModel;
import models.OralTwoCompartmentModel;
import simulation.DoseAdministration;

public class DoseAdministrationTest {

  public static void main(String[] args) {

    // Test 1: One-compartment IV bolus
    OneCompartmentModel one =
      new OneCompartmentModel(30.0, 0.2);

    Dose bolus = new Dose(
      50.0, 0.0, AdministrationRoute.IV_BOLUS, 0.0
    );

    double[] oneState = {100.0};

    double[] oneUpdated =
      DoseAdministration.applyDose(bolus, one, oneState);

    check(oneUpdated[0] == 150.0, "One-compartment bolus");
    check(oneState[0] == 100.0, "Original state preserved");

    // Test 2: Two-compartment IV bolus
    TwoCompartmentModel two =
      new TwoCompartmentModel(6.0, 30.0, 0.1, 0.05);

    double[] twoState = {100.0, 40.0};

    double[] twoUpdated =
      DoseAdministration.applyDose(bolus, two, twoState);

    check(twoUpdated[0] == 150.0, "Two-compartment central bolus");
    check(twoUpdated[1] == 40.0, "Peripheral amount preserved");

    // Test 3: Oral dose
    OralTwoCompartmentModel oral =
      new OralTwoCompartmentModel(
        6.0, 30.0, 0.1, 0.05, 0.8, 0.5
      );

    Dose oralDose = new Dose(
      100.0, 0.0, AdministrationRoute.ORAL, 0.0
    );

    double[] oralState = {0.0, 40.0, 20.0};

    double[] oralUpdated =
      DoseAdministration.applyDose(oralDose, oral, oralState);

    check(oralUpdated[0] == 100.0, "Oral dose enters gut");
    check(oralUpdated[1] == 40.0, "Oral central amount preserved");
    check(oralUpdated[2] == 20.0, "Oral peripheral amount preserved");

    System.out.println("All dose administration tests passed!");
  }

  private static void check(boolean condition, String name) {
    if (!condition) {
      throw new AssertionError(name + " failed!");
    }

    System.out.println(name + ": PASSED");
  }
}
