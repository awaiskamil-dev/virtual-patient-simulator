package tests.models;

import models.OneCompartmentModel;
import models.TwoCompartmentModel;

public class IVInputTest {

  public static void main(String[] args) {

    // One-compartment test
    OneCompartmentModel one =
      new OneCompartmentModel(30.0, 0.2);

    double[] oneState = {100.0};

    double[] oneResult =
      one.calculateWithInput(0.0, oneState, 50.0);

    check(
      Math.abs(oneResult[0] - 30.0) < 1e-9,
      "One-compartment IV input"
    );

    // Two-compartment test
    TwoCompartmentModel two =
      new TwoCompartmentModel(6.0, 30.0, 0.1, 0.05);

    double[] twoState = {100.0, 40.0};

    double[] twoResult =
      two.calculateWithInput(0.0, twoState, 50.0);

    check(
      Math.abs(twoResult[0] - 22.0) < 1e-9,
      "Two-compartment central input"
    );

    check(
      Math.abs(twoResult[1] - 8.0) < 1e-9,
      "Two-compartment peripheral equation"
    );

    System.out.println("All IV input tests passed!");
  }

  private static void check(boolean condition, String name) {
    if (!condition) {
      throw new AssertionError(name + " failed!");
    }

    System.out.println(name + ": PASSED");
  }
}
