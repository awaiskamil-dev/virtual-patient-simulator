package models;

public class OneCompartmentModel extends CompartmentModel{

  private final double eliminationRate;

  public OneCompartmentModel(double volume, double eliminationRate) {
    super(volume);
    this.eliminationRate = eliminationRate;
  }

  public double[] calculate(double time, double[] state) {

    if (!Double.isFinite(time)) {
      throw new IllegalArgumentException(
        "Time must be finite."
      );
    }

    validateState(state);

    double amount = state[0];

    double elimination = eliminationRate * amount;

    return new double[]{-elimination};
  }

  public double calculateConcentration(double[] state) {
    validateState(state);

    return state[0] / centralVolume;
  }

  public double getEliminationRate() {
    return eliminationRate;
  }

  public int getStateSize(){
    return 1;
  }
}
