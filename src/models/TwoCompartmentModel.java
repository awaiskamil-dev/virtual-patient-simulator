package models;

public class TwoCompartmentModel extends CompartmentModel{
  private final double clearance;
  private final double k10;
  private final double k12;
  private final double k21;

  public TwoCompartmentModel(double clearance, double centralVolume, double k12, double k21){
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

    this.clearance = clearance;
    this.k10 = clearance / centralVolume;   
    this.k12 = k12;
    this.k21 = k21;
  }

  public double[] calculate(double time, double[] state){
    return calculateWithInput(time, state, 0);
  }

  public double[] calculateWithInput(double time, double[] state, double inputRate){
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

    double A1 = state[0];
    double A2 = state[1];

    double dA1_dt = inputRate - ((k10 + k12) * A1) + (k21*A2);
    double dA2_dt = (k12*A1) - (k21*A2); 

    return new double[]{dA1_dt, dA2_dt};
  }

  public double calculateConcentration(double[] state){
    validateState(state);
    return state[0] / centralVolume;
  }

  public int getStateSize(){
    return 2;
  }

  public double getClearance(){
    return clearance;
  }

  public double getK10(){
    return k10;
  }

  public double getK12(){
    return k12;
  }

  public double getK21(){
    return k21;
  }
}
