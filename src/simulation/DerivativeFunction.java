package simulation;

public interface DerivativeFunction {
  double[] calculate(double time, double[] state);
}
