package tests.models;

import models.Patient;
import models.Drug;
import models.CompartmentModel;
import models.CompartmentModelType;
import models.CompartmentModelFactory;
import models.OneCompartmentModel;
import models.TwoCompartmentModel;
import models.OralTwoCompartmentModel;

public class CompartmentModelFactoryTest {

  public static void main(String[] args) {

    Patient patient = new Patient(70, 0.1, 0.05);

    Drug drug = new Drug(
      0.8,   // F
      1.2,   // ka
      5.0,   // CLstd
      20.0,  // Vstd
      0.4,   // k12
      0.15,  // k21
      1.0,   // Clow
      10.0,  // Chigh
      5.0,   // Ctarget
      0.0,   // E0
      100.0, // Emax
      2.0,   // EC50
      1.0,   // gamma
      0.5,   // ke0
      1.0    // slope
    );

    // Test one-compartment model
    CompartmentModel oneModel =
      CompartmentModelFactory.create(
        CompartmentModelType.ONE_COMPARTMENT,
        patient,
        drug
      );

    if (!(oneModel instanceof OneCompartmentModel)) {
      throw new AssertionError("One-compartment model creation failed.");
    }

    // Verify patient-specific elimination rate
    double expectedCL = 5.0 * Math.exp(0.1);
    double expectedV = 20.0 * Math.exp(0.05);
    double expectedKel = expectedCL / expectedV;

    OneCompartmentModel one =
      (OneCompartmentModel) oneModel;

    assertClose(
      one.getEliminationRate(),
      expectedKel,
      "One-compartment elimination rate"
    );

    // Test two-compartment model
    CompartmentModel twoModel =
      CompartmentModelFactory.create(
        CompartmentModelType.TWO_COMPARTMENT,
        patient,
        drug
      );

    if (!(twoModel instanceof TwoCompartmentModel)) {
      throw new AssertionError("Two-compartment model creation failed.");
    }

    TwoCompartmentModel two =
      (TwoCompartmentModel) twoModel;

    assertClose(
      two.getClearance(),
      expectedCL,
      "Two-compartment clearance"
    );

    // Test oral two-compartment model
    CompartmentModel oralModel =
      CompartmentModelFactory.create(
        CompartmentModelType.ORAL_TWO_COMPARTMENT,
        patient,
        drug
      );

    if (!(oralModel instanceof OralTwoCompartmentModel)) {
      throw new AssertionError("Oral model creation failed.");
    }

    System.out.println("One-compartment factory test passed.");
    System.out.println("Two-compartment factory test passed.");
    System.out.println("Oral two-compartment factory test passed.");

    System.out.println("\nAll factory integration tests passed!");
  }

  private static void assertClose(
    double actual,
    double expected,
    String description
  ) {
    double tolerance = 1e-9;

    if (Math.abs(actual - expected) > tolerance) {
      throw new AssertionError(
        description + " mismatch. Expected: "
        + expected + ", got: " + actual
      );
    }
  }
}