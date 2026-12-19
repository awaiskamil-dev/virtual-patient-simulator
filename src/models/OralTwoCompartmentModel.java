package models;

public class OralTwoCompartmentModel extends CompartmentModel {

  private final double clearance;
  private final double k10;
  private final double k12;
  private final double k21;
  private final double F;
  private final double ka;

  public OralTwoCompartmentModel(
    double clearance,
    double centralVolume,
    double k12,
    double k21,
    double F,
    double ka
  ) {
    super(centralVolume);

    if (!Double.isFinite(clearance) || clearance <= 0) {
      throw new IllegalArgumentException(
        "Clearance must be positive and finite."
      );
    }

    if (!Double.isFinite(k12) || k12 < 0 ||
        !Double.isFinite(k21) || k21 < 0) {
      throw new IllegalArgumentException(
        "k12 and k21 must be non-negative and finite."
      );
    }

    if (!Double.isFinite(F) ||
        F < 0 || F > 1) {
      throw new IllegalArgumentException(
        "Bioavailability must be between 0 and 1."
      );
    }

    if (!Double.isFinite(ka) || ka <= 0) {
      throw new IllegalArgumentException(
        "Absorption rate must be positive and finite."
      );
    }

    this.clearance = clearance;
    this.k10 = clearance / centralVolume;
    this.k12 = k12;
    this.k21 = k21;
    this.F = F;
    this.ka = ka;
  }

  public double[] calculate(double time, double[] state) {

    if (!Double.isFinite(time)) {
      throw new IllegalArgumentException(
        "Time must be finite."
      );
    }

    validateState(state);

    double Ag = state[0];
    double A1 = state[1];
    double A2 = state[2];

    double dAg_dt = - (ka * Ag);

    double absorption = F * ka * Ag;

    double dA1_dt = absorption - ((k10 + k12) * A1) + (k21 * A2);

    double dA2_dt = (k12 * A1) - (k21 * A2);

    return new double[]{
      dAg_dt,
      dA1_dt,
      dA2_dt
    };
  }

  public double calculateConcentration(double[] state) {
    validateState(state);
    return state[1] / centralVolume;
  }

  public int getStateSize() {
    return 3;
  }

  public double getClearance() {
    return clearance;
  }

  public double getK10() {
    return k10;
  }

  public double getK12() {
    return k12;
  }

  public double getK21() {
    return k21;
  }

  public double getF() {
    return F;
  }

  public double getKa() {
    return ka;
  }
}
