package tests.simulation;

import models.AdministrationRoute;
import models.Dose;
import simulation.InfusionTracker;

public class InfusionTrackerTest {

  public static void main(String[] args) {

    InfusionTracker tracker = new InfusionTracker();

    Dose first = new Dose(
      500.0,
      2.0,
      AdministrationRoute.IV_INFUSION,
      4.0
    );

    // Before infusion
    check(
      tracker.getTotalInputRate(1.0) == 0.0,
      "No infusion before start"
    );

    // Start first infusion
    tracker.startInfusion(first);

    check(
      tracker.getTotalInputRate(2.0) == 125.0,
      "Infusion starts at correct time"
    );

    check(
      tracker.getTotalInputRate(4.0) == 125.0,
      "Infusion continues"
    );

    check(
      tracker.getTotalInputRate(6.0) == 0.0,
      "Infusion stops at correct time"
    );

    // Add a second overlapping infusion
    // Add a second overlapping infusion
    Dose second = new Dose(
      300.0,
      3.0,
      AdministrationRoute.IV_INFUSION,
      4.0
    );

    tracker.startInfusion(second);

    check(
      tracker.getTotalInputRate(4.0) == 200.0,
      "Overlapping infusion rates are added"
    );

    // Remove completed infusions at hour 6
    tracker.removeFinishedInfusions(6.0);

    check(
      tracker.getActiveInfusionCount() == 1,
      "Finished infusion removed"
    );

    check(
      tracker.getTotalInputRate(6.0) == 75.0,
      "Second infusion remains active"
    );

    // Remove second infusion at hour 7
    tracker.removeFinishedInfusions(7.0);

    check(
      tracker.getActiveInfusionCount() == 0,
      "Second infusion removed after completion"
    );

    System.out.println("All InfusionTracker tests passed!");
  }

  private static void check(boolean condition, String name) {
    if (!condition) {
      throw new AssertionError(name + " failed!");
    }

    System.out.println(name + ": PASSED");
  }
}
