package simulation;

import models.AdministrationRoute;
import models.CompartmentModel;
import models.Dose;
import models.OneCompartmentModel;
import models.TwoCompartmentModel;
import models.OralTwoCompartmentModel;

public final class DoseAdministration {

  private DoseAdministration() {
  }

  public static double[] applyDose(Dose dose, CompartmentModel model, double[] state) {
    
    if (dose == null) {
      throw new IllegalArgumentException(
        "Dose cannot be null."
      );
    }

    if (model == null) {
      throw new IllegalArgumentException(
        "Compartment model cannot be null."
      );
    }

    if (state == null || state.length != model.getStateSize()) {
      throw new IllegalArgumentException(
        "Invalid state for compartment model."
      );
    }

    SolverValidation.validateFiniteArray(state, "State");

    double[] updatedState = state.clone();

    if (dose.getRoute() == AdministrationRoute.IV_INFUSION) {
      throw new IllegalArgumentException(
        "IV infusion cannot be applied as an instantaneous dose."
      );
    }

    if (dose.getRoute() == AdministrationRoute.IV_BOLUS) {

      if (model instanceof OneCompartmentModel ||
          model instanceof TwoCompartmentModel) {

        updatedState[0] += dose.getAmount();

      } else if (model instanceof OralTwoCompartmentModel) {

        updatedState[1] += dose.getAmount();

      } else {
        throw new IllegalArgumentException(
          "IV bolus is not supported by this model."
        );
      }

    } else if (dose.getRoute() == AdministrationRoute.ORAL) {

      if (model instanceof OralTwoCompartmentModel) {

        updatedState[0] += dose.getAmount();

      } else {
        throw new IllegalArgumentException(
          "Oral dosing requires an oral compartment model."
        );
      }
    }

    SolverValidation.validateFiniteArray(
      updatedState,
      "Updated state"
    );

    return updatedState;
  }
}
