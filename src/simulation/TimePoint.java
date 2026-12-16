package simulation;

public class TimePoint {

  private final double time;
  private final double[] state;

  public TimePoint(double time, double[] state) {

    if (!Double.isFinite(time)) {
      throw new IllegalArgumentException(
        "Time must be finite."
      );
    }

    SolverValidation.validateFiniteArray(
      state, "State"
    );

    this.time = time;
    this.state = state.clone();
  }

  public double getTime() {
    return time;
  }

  public double[] getState() {
    return state.clone();
  }
}
