package models;

import simulation.DerivativeFunction;

public abstract class CompartmentModel implements DerivativeFunction {

  protected final double centralVolume;

  public CompartmentModel(double centralVolume) {

    if (!Double.isFinite(centralVolume) || centralVolume <= 0) {
      throw new IllegalArgumentException(
        "Central volume must be positive and finite."
      );
    }

    this.centralVolume = centralVolume;
  }

  public abstract double calculateConcentration(double[] state);

  public abstract int getStateSize();

  protected void validateState(double[] state) {

    if (state == null || state.length != getStateSize()) {
      throw new IllegalArgumentException(
        "Invalid state size for compartment model."
      );
    }
  }

  public double getCentralVolume() {
    return centralVolume;
  }
}