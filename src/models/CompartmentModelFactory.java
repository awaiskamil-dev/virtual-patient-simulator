package models;

public class CompartmentModelFactory {

  public static CompartmentModel create(
    CompartmentModelType type,
    Patient patient,
    Drug drug
  ) {

    if (type == null) {
      throw new IllegalArgumentException(
        "Compartment model type cannot be null."
      );
    }

    if (patient == null) {
      throw new IllegalArgumentException(
        "Patient cannot be null."
      );
    }

    if (drug == null) {
      throw new IllegalArgumentException(
        "Drug cannot be null."
      );
    }

    // Calculate patient-specific parameters.
    patient.calculateCL(drug);
    patient.calculateV(drug);
    patient.calculatekel();

    double clearance = patient.getCL();
    double volume = patient.getV();
    double eliminationRate = patient.getKel();

    switch (type) {

      case ONE_COMPARTMENT:
        return new OneCompartmentModel(
          volume,
          eliminationRate
        );

      case TWO_COMPARTMENT:
        return new TwoCompartmentModel(
          clearance,
          volume,
          drug.getK12(),
          drug.getK21()
        );

      case ORAL_TWO_COMPARTMENT:
        return new OralTwoCompartmentModel(
          clearance,
          volume,
          drug.getK12(),
          drug.getK21(),
          drug.getF(),
          drug.getKa()
        );

      default:
        throw new IllegalArgumentException(
          "Unsupported compartment model type."
        );
    }
  }
}