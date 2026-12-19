package tests.simulation;

import models.AdministrationRoute;
import simulation.DosingSchedule;

public class DosingScheduleEndTimeTest {

  public static void main(String[] args) {
    // Test regular IV bolus schedule
    DosingSchedule bolusSchedule = new DosingSchedule();

    bolusSchedule.addRegularDoses(
      100,
      8,
      4,
      AdministrationRoute.IV_BOLUS,
      0
    );

    double bolusEndTime = bolusSchedule.calculateEndTime(24);

    if (bolusEndTime != 48) {
      throw new AssertionError(
        "Incorrect bolus end time: " + bolusEndTime
      );
    }

    // Test IV infusion completion
    DosingSchedule infusionSchedule = new DosingSchedule();

    infusionSchedule.addRegularDoses(
      300,
      2,
      2,
      AdministrationRoute.IV_INFUSION,
      3
    );

    double infusionEndTime =
      infusionSchedule.calculateEndTime(5);

    if (infusionEndTime != 10) {
      throw new AssertionError(
        "Incorrect infusion end time: " + infusionEndTime
      );
    }

    // Test an earlier infusion finishing after a later dose starts
    DosingSchedule overlappingSchedule = new DosingSchedule();

    overlappingSchedule.addDose(
      new models.Dose(
        500,
        0,
        AdministrationRoute.IV_INFUSION,
        20
      )
    );

    overlappingSchedule.addDose(
      new models.Dose(
        100,
        16,
        AdministrationRoute.IV_BOLUS,
        0
      )
    );

    double overlappingEndTime =
      overlappingSchedule.calculateEndTime(5);

    if (overlappingEndTime != 25) {
      throw new AssertionError(
        "Incorrect overlapping schedule end time: "
        + overlappingEndTime
      );
    }

    System.out.println("Dosing schedule end-time tests passed!");
  }
}
