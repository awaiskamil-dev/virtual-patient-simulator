package tests.simulation;

import models.AdministrationRoute;
import models.Dose;

public class DoseValidationTest {

  private static int testsPassed = 0;

  public static void main(String[] args) {

    // Invalid dose amounts
    expectInvalid(() ->
      new Dose(0, 0, AdministrationRoute.IV_BOLUS, 0)
    );

    expectInvalid(() ->
      new Dose(-100, 0, AdministrationRoute.IV_BOLUS, 0)
    );

    expectInvalid(() ->
      new Dose(Double.NaN, 0, AdministrationRoute.IV_BOLUS, 0)
    );

    expectInvalid(() ->
      new Dose(Double.POSITIVE_INFINITY, 0,
        AdministrationRoute.IV_BOLUS, 0)
    );

    // Invalid administration times
    expectInvalid(() ->
      new Dose(100, -1, AdministrationRoute.IV_BOLUS, 0)
    );

    expectInvalid(() ->
      new Dose(100, Double.NaN, AdministrationRoute.IV_BOLUS, 0)
    );

    // Invalid routes
    expectInvalid(() ->
      new Dose(100, 0, null, 0)
    );

    // Invalid infusion durations
    expectInvalid(() ->
      new Dose(100, 0, AdministrationRoute.IV_INFUSION, 0)
    );

    expectInvalid(() ->
      new Dose(100, 0, AdministrationRoute.IV_INFUSION, -2)
    );

    expectInvalid(() ->
      new Dose(100, 0, AdministrationRoute.IV_INFUSION,
        Double.POSITIVE_INFINITY)
    );

    // Infusion duration must be zero for non-infusion routes
    expectInvalid(() ->
      new Dose(100, 0, AdministrationRoute.IV_BOLUS, 2)
    );

    expectInvalid(() ->
      new Dose(100, 0, AdministrationRoute.ORAL, 2)
    );

    // Valid inputs should still work
    Dose validBolus = new Dose(
      100, 0, AdministrationRoute.IV_BOLUS, 0
    );

    Dose validInfusion = new Dose(
      500, 0, AdministrationRoute.IV_INFUSION, 4
    );

    Dose validOral = new Dose(
      100, 2, AdministrationRoute.ORAL, 0
    );

    if (validBolus.getAmount() != 100
        || validInfusion.getInfusionRate() != 125
        || validOral.getAdministrationTime() != 2) {
      throw new AssertionError("Valid dose construction failed.");
    }

    System.out.println("All " + testsPassed
      + " invalid-input tests passed.");

    System.out.println("Valid dose construction tests passed!");
  }

  private static void expectInvalid(Runnable action) {
    try {
      action.run();
      throw new AssertionError(
        "Expected IllegalArgumentException, but none was thrown."
      );
    } catch (IllegalArgumentException exception) {
      testsPassed++;
    }
  }
}
