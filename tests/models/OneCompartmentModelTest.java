package tests.models;

import models.OneCompartmentModel;


public class OneCompartmentModelTest {

  public static void main(String[] args) {

    OneCompartmentModel model = new OneCompartmentModel(5.0, 50.0);

    double[] state = {500.0};

    double[] derivative = model.calculate(0.0, state);

    double concentration = model.calculateConcentration(state);

    System.out.println("===== ONE COMPARTMENT TEST =====");

    System.out.println(
      "Elimination rate: "
      + model.getEliminationRate() + " /hour"
    );

    System.out.println(
      "Drug amount: " + state[0] + " mg"
    );

    System.out.println(
      "Rate of change: " + derivative[0] + " mg/hour"
    );

    System.out.println(
      "Plasma concentration: "
      + concentration + " mg/L"
    );
  }
}
