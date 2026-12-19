package simulation;

import models.OneCompartmentModel;
import models.TwoCompartmentModel;
import models.CompartmentModel;
import models.OralTwoCompartmentModel;

public class InputDerivativeFunction implements DerivativeFunction {

  private final CompartmentModel model;
  private final double inputRate;

  public InputDerivativeFunction(CompartmentModel model, double inputRate) {
    if (model == null) {
      throw new IllegalArgumentException(
        "Compartment model cannot be null."
      );
    }

    if (!Double.isFinite(inputRate) || inputRate < 0) {
      throw new IllegalArgumentException(
        "Input rate must be non-negative and finite."
      );
    }

    this.model = model;
    this.inputRate = inputRate;
  }

  public double[] calculate(double time, double[] state) {

    if (model instanceof OneCompartmentModel) {
      return ((OneCompartmentModel) model)
        .calculateWithInput(time, state, inputRate);
    }

    if (model instanceof TwoCompartmentModel) {
      return ((TwoCompartmentModel) model)
        .calculateWithInput(time, state, inputRate);
    }

    double[] derivative = model.calculate(time, state);
    if (model instanceof OralTwoCompartmentModel) {
      derivative[1] += inputRate;
    }
    return derivative;
  }
}
