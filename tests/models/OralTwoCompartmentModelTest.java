package tests.models;

import models.OralTwoCompartmentModel;

public class OralTwoCompartmentModelTest {

  public static void main(String[] args) {

    // Test parameters
    double clearance = 6.0;
    double centralVolume = 30.0;
    double k12 = 0.1;
    double k21 = 0.05;
    double bioavailability = 0.8;
    double absorptionRate = 0.5;

    OralTwoCompartmentModel model =
      new OralTwoCompartmentModel(
        clearance,
        centralVolume,
        k12,
        k21,
        bioavailability,
        absorptionRate
      );

    // Initial amounts: gut, central, peripheral
    double[] state = {100.0, 40.0, 20.0};

    // Calculate derivatives
    double[] derivatives = model.calculate(0.0, state);

    // Expected values
    double expectedK10 = clearance / centralVolume;

    double expectedDg = -absorptionRate * 100.0;

    double expectedD1 =
      (bioavailability * absorptionRate * 100.0)
      - ((expectedK10 + k12) * 40.0)
      + (k21 * 20.0);

    double expectedD2 =
      (k12 * 40.0) - (k21 * 20.0);

    double expectedConcentration = 40.0 / centralVolume;

    // Display results
    System.out.println("Oral Two Compartment Model Test");
    System.out.println("--------------------------------");

    System.out.println("k10: " + model.getK10());
    System.out.println("dAg/dt: " + derivatives[0]);
    System.out.println("dA1/dt: " + derivatives[1]);
    System.out.println("dA2/dt: " + derivatives[2]);
    System.out.println(
      "Plasma Concentration: " +
      model.calculateConcentration(state)
    );

    // Assertions
    check(
      Math.abs(model.getK10() - expectedK10) < 1e-9,
      "k10 calculation"
    );

    check(
      Math.abs(derivatives[0] - expectedDg) < 1e-9,
      "Gut compartment derivative"
    );

    check(
      Math.abs(derivatives[1] - expectedD1) < 1e-9,
      "Central compartment derivative"
    );

    check(
      Math.abs(derivatives[2] - expectedD2) < 1e-9,
      "Peripheral compartment derivative"
    );

    check(
      Math.abs(
        model.calculateConcentration(state) -
        expectedConcentration
      ) < 1e-9,
      "Plasma concentration"
    );

    check(
      model.getStateSize() == 3,
      "State size"
    );

    System.out.println("--------------------------------");
    System.out.println("All tests passed!");
  }

  private static void check(boolean condition, String testName) {
    if (!condition) {
      throw new AssertionError(testName + " failed!");
    }

    System.out.println(testName + ": PASSED");
  }
}
