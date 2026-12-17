package tests.simulation;

import models.Dose;
import models.AdministrationRoute;
import simulation.DosingSchedule;

public class DosingScheduleTest {

  public static void main(String[] args) {

    DosingSchedule schedule = new DosingSchedule();

    Dose dose1 = new Dose(
      500, 8, AdministrationRoute.IV_BOLUS, 0
    );

    Dose dose2 = new Dose(
      250, 0, AdministrationRoute.ORAL, 0
    );

    Dose dose3 = new Dose(
      1000, 16, AdministrationRoute.IV_INFUSION, 2
    );

    schedule.addDose(dose1);
    schedule.addDose(dose2);
    schedule.addDose(dose3);

    System.out.println("===== DOSING SCHEDULE =====");

    for (int i = 0; i < schedule.getDoseCount(); i++) {

      Dose dose = schedule.getDose(i);

      System.out.println(
        "Time: " + dose.getAdministrationTime()
        + " h | Amount: " + dose.getAmount()
        + " mg | Route: " + dose.getRoute()
      );
    }

    System.out.println(
      "\nTotal doses: " + schedule.getDoseCount()
    );

    System.out.println(
      "Schedule empty: " + schedule.isEmpty()
    );
  }
}
