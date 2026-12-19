package simulation;

import java.util.ArrayList;
import java.util.List;

import models.AdministrationRoute;
import models.Dose;

public class InfusionTracker {

  private final List<Dose> activeInfusions;

  public InfusionTracker() {
    activeInfusions = new ArrayList<>();
  }

  public void startInfusion(Dose dose) {

    if (dose == null) {
      throw new IllegalArgumentException(
        "Dose cannot be null."
      );
    }

    if (dose.getRoute() != AdministrationRoute.IV_INFUSION) {
      throw new IllegalArgumentException(
        "Only IV infusion doses can be tracked."
      );
    }

    if (activeInfusions.contains(dose)) {
      throw new IllegalArgumentException(
        "Infusion is already active."
      );
    }

    activeInfusions.add(dose);
  }

  public void removeFinishedInfusions(double currentTime) {

    if (!Double.isFinite(currentTime) || currentTime < 0) {
      throw new IllegalArgumentException(
        "Current time must be non-negative and finite."
      );
    }

    activeInfusions.removeIf(
      dose -> dose.getAdministrationTime()
        + dose.getInfusionDuration() <= currentTime
    );
  }

  public double getTotalInputRate(double currentTime) {

    if (!Double.isFinite(currentTime) || currentTime < 0) {
      throw new IllegalArgumentException(
        "Current time must be non-negative and finite."
      );
    }

    double totalRate = 0;

    for (Dose dose : activeInfusions) {

      double startTime = dose.getAdministrationTime();

      double endTime = startTime + dose.getInfusionDuration();

      if (currentTime >= startTime && currentTime < endTime) {
        totalRate += dose.getInfusionRate();
      }
    }

    return totalRate;
  }

  public double getNextInfusionEndTime() {

    double nextEndTime = Double.POSITIVE_INFINITY;

    for (Dose dose : activeInfusions) {

      double endTime =
        dose.getAdministrationTime()
        + dose.getInfusionDuration();

      if (endTime < nextEndTime) {
        nextEndTime = endTime;
      }
    }

    return nextEndTime;
  }

  public int getActiveInfusionCount() {
    return activeInfusions.size();
  }

  public void clear() {
    activeInfusions.clear();
  }
}
