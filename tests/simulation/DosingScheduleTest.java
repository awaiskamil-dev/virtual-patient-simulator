package tests.simulation;

import models.AdministrationRoute;
import models.Dose;
import simulation.DosingSchedule;

public class DosingScheduleTest {

  public static void main(String[] args) {
    DosingSchedule schedule = new DosingSchedule();

    schedule.addRegularDoses(
      100,
      8,
      4,
      AdministrationRoute.IV_BOLUS,
      0
    );

    if (schedule.getDoseCount() != 4) {
      throw new AssertionError("Incorrect dose count.");
    }

    double[] expectedTimes = {0, 8, 16, 24};

    for (int i = 0; i < schedule.getDoseCount(); i++) {
      Dose dose = schedule.getDose(i);

      if (dose.getAmount() != 100) {
        throw new AssertionError("Incorrect dose amount.");
      }

      if (dose.getAdministrationTime() != expectedTimes[i]) {
        throw new AssertionError("Incorrect administration time.");
      }

      if (dose.getRoute() != AdministrationRoute.IV_BOLUS) {
        throw new AssertionError("Incorrect administration route.");
      }
    }

    System.out.println("Regular dosing schedule test passed!");

    // Test regular IV infusions
    DosingSchedule infusionSchedule = new DosingSchedule();

    infusionSchedule.addRegularDoses(
      500,
      12,
      3,
      AdministrationRoute.IV_INFUSION,
      4
    );

    if (infusionSchedule.getDoseCount() != 3) {
      throw new AssertionError("Incorrect infusion count.");
    }

    for (Dose dose : infusionSchedule.getDoses()) {
      if (dose.getInfusionRate() != 125) {
        throw new AssertionError("Incorrect infusion rate.");
      }
    }

    System.out.println("Regular infusion schedule test passed!");
  }
}
