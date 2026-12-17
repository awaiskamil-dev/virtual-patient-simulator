package models;

import simulation.DerivativeFunction;

public class OneCompartmentModel extends CompartmentModel{

  private final double clearance;
  private final double eliminationRate;

  public OneCompartmentModel(double clearance, double volume) {

    if (!Double.isFinite(clearance) || clearance <= 0) {
      throw new IllegalArgumentException(
        "Clearance must be positive and finite."
      );
    }

    super(volume);
    this.clearance = clearance;
    this.eliminationRate = clearance / volume;
  }

  public double[] calculate(double time, double[] state) {

    if (!Double.isFinite(time)) {
      throw new IllegalArgumentException(
        "Time must be finite."
      );
    }

    if (state == null || state.length != 1) {
      throw new IllegalArgumentException(
        "One-compartment model requires exactly one state variable."
      );
    }

    if (!Double.isFinite(state[0])) {
      throw new IllegalArgumentException(
        "Drug amount must be finite."
      );
    }

    double amount = state[0];

    double elimination = eliminationRate * amount;

    return new double[]{-elimination};
  }

  public double calculateConcentration(double[] state) {
    
    if (!Double.isFinite(state[0])) {
      throw new IllegalArgumentException(
        "Drug amount must be finite."
      );
    }

    return state[0] / centralVolume;
  }

  public double getClearance() {
    return clearance;
  }

  public double getEliminationRate() {
    return eliminationRate;
  }

  public int getStateSize(){
    return 1;
  }
}
