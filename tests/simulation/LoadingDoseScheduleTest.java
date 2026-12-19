package tests.simulation;

import models.AdministrationRoute;
import models.Dose;
import simulation.DosingSchedule;

public class LoadingDoseScheduleTest {

  public static void main(String[] args) {
    DosingSchedule schedule = new DosingSchedule();

    schedule.addLoadingDoseSchedule(
      200,
      100,
      8,
      4,
      AdministrationRoute.IV_BOLUS,
      0
    );

    double[] expectedAmounts = {200, 100, 100, 100};
    double[] expectedTimes = {0, 8, 16, 24};

    if (schedule.getDoseCount() != 4) {
      throw new AssertionError("Incorrect number of doses.");
    }

    for (int i = 0; i < 4; i++) {
      Dose dose = schedule.getDose(i);

      if (dose.getAmount() != expectedAmounts[i]) {
        throw new AssertionError(
          "Incorrect dose amount at index " + i
        );
      }

      if (dose.getAdministrationTime() != expectedTimes[i]) {
        throw new AssertionError(
          "Incorrect administration time at index " + i
        );
      }
    }

    System.out.println("Loading dose schedule test passed!");
  }
}
