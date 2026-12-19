package tests.models;

import models.TwoCompartmentModel;

public class TwoCompartmentModelTest {

  public static void main(String[] args) {

    // Test parameters
    double clearance = 6.0;
    double centralVolume = 30.0;
    double k12 = 0.1;
    double k21 = 0.05;

    TwoCompartmentModel model = new TwoCompartmentModel(
      clearance,
      centralVolume,
      k12,
      k21
    );

    // Initial compartment amounts
    double[] state = {100.0, 40.0};

    // Calculate derivatives
    double[] derivatives = model.calculate(0.0, state);

    // Expected values
    double expectedK10 = 6.0 / 30.0;

    // dA1/dt = -(k10 + k12)A1 + k21*A2
    double expectedD1 =
      -((expectedK10 + k12) * 100.0) + (k21 * 40.0);

    // dA2/dt = k12*A1 - k21*A2
    double expectedD2 =
      (k12 * 100.0) - (k21 * 40.0);

    double expectedConcentration = 100.0 / 30.0;

    // Display results
    System.out.println("Two Compartment Model Test");
    System.out.println("--------------------------");

    System.out.println("k10: " + model.getK10());
    System.out.println("dA1/dt: " + derivatives[0]);
    System.out.println("dA2/dt: " + derivatives[1]);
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
      Math.abs(derivatives[0] - expectedD1) < 1e-9,
      "Central compartment derivative"
    );

    check(
      Math.abs(derivatives[1] - expectedD2) < 1e-9,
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
      model.getStateSize() == 2,
      "State size"
    );

    System.out.println("--------------------------");
    System.out.println("All tests passed!");
  }

  private static void check(boolean condition, String testName) {
    if (!condition) {
      throw new AssertionError(testName + " failed!");
    }

    System.out.println(testName + ": PASSED");
  }
}