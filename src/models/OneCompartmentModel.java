package models;

public class OneCompartmentModel extends CompartmentModel{

  private final double eliminationRate;

  public OneCompartmentModel(double volume, double eliminationRate) {
    super(volume);
    if (!Double.isFinite(eliminationRate) || eliminationRate <= 0) {
      throw new IllegalArgumentException(
        "Elimination rate must be positive and finite."
      );
    }
    this.eliminationRate = eliminationRate;
  }

  public double[] calculate(double time, double[] state){
    return calculateWithInput(time, state, 0);
  }

  public double[] calculateWithInput(double time, double[] state, double inputRate) {

    if (!Double.isFinite(time)) {
      throw new IllegalArgumentException(
        "Time must be finite."
      );
    }
    if (!Double.isFinite(inputRate) || inputRate < 0) {
      throw new IllegalArgumentException(
        "Input rate must be non-negative and finite."
      );
    }

    validateState(state);

    double amount = state[0];

    double dA_dt = inputRate - (eliminationRate * amount);

    return new double[]{dA_dt};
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
