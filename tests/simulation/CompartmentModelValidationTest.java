package tests.simulation;

import models.OneCompartmentModel;
import models.TwoCompartmentModel;
import models.OralTwoCompartmentModel;

public class CompartmentModelValidationTest {

  private static int testsPassed = 0;

  public static void main(String[] args) {

    // One-compartment model
    expectInvalid(() -> new OneCompartmentModel(0, 0.2));
    expectInvalid(() -> new OneCompartmentModel(-30, 0.2));
    expectInvalid(() -> new OneCompartmentModel(30, 0));
    expectInvalid(() -> new OneCompartmentModel(30, -0.2));
    expectInvalid(() ->
      new OneCompartmentModel(30, Double.NaN)
    );

    // Two-compartment model
    expectInvalid(() -> new TwoCompartmentModel(0, 30, 0.1, 0.05));
    expectInvalid(() -> new TwoCompartmentModel(6, 0, 0.1, 0.05));
    expectInvalid(() -> new TwoCompartmentModel(6, 30, -0.1, 0.05));
    expectInvalid(() -> new TwoCompartmentModel(6, 30, 0.1, -0.05));
    expectInvalid(() ->
      new TwoCompartmentModel(6, 30, Double.NaN, 0.05)
    );
    expectInvalid(() ->
      new TwoCompartmentModel(6, 30, 0.1, Double.POSITIVE_INFINITY)
    );

    // Oral two-compartment model
    expectInvalid(() ->
      new OralTwoCompartmentModel(0, 30, 0.1, 0.05, 0.8, 0.5)
    );

    expectInvalid(() ->
      new OralTwoCompartmentModel(6, 0, 0.1, 0.05, 0.8, 0.5)
    );

    expectInvalid(() ->
      new OralTwoCompartmentModel(6, 30, 0.1, 0.05, -0.1, 0.5)
    );

    expectInvalid(() ->
      new OralTwoCompartmentModel(6, 30, 0.1, 0.05, 1.1, 0.5)
    );

    expectInvalid(() ->
      new OralTwoCompartmentModel(6, 30, 0.1, 0.05, 0.8, 0)
    );

    expectInvalid(() ->
      new OralTwoCompartmentModel(6, 30, 0.1, 0.05, 0.8, -0.5)
    );

    // Valid boundary cases: zero transfer rates
    new TwoCompartmentModel(6, 30, 0, 0);

    new OralTwoCompartmentModel(
      6, 30, 0, 0, 0.8, 0.5
    );

    System.out.println(
      "All " + testsPassed + " invalid-input tests passed."
    );

    System.out.println("Valid boundary cases passed!");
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
