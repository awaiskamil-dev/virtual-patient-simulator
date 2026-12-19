package simulation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import models.AdministrationRoute;
import models.Dose;

public class DosingSchedule {

  private final List<Dose> doses;

  public DosingSchedule() {
    doses = new ArrayList<>();
  }

  public void addDose(Dose dose) {

    if (dose == null) {
      throw new IllegalArgumentException(
        "Dose cannot be null."
      );
    }

    int index = 0;

    while (index < doses.size()
        && doses.get(index).getAdministrationTime()
        <= dose.getAdministrationTime()) {
      index++;
    }

    doses.add(index, dose);
  }

  public void addRegularDoses(
    double amount,
    double interval,
    int numberOfDoses,
    AdministrationRoute route,
    double infusionDuration
  ) {
    // Validate schedule inputs
    if (!Double.isFinite(amount) || amount <= 0) {
      throw new IllegalArgumentException(
        "Dose amount must be positive and finite."
      );
    }

    if (!Double.isFinite(interval) || interval <= 0) {
      throw new IllegalArgumentException(
        "Dose interval must be positive and finite."
      );
    }

    if (numberOfDoses <= 0) {
      throw new IllegalArgumentException(
        "Number of doses must be positive."
      );
    }

    if (route == null) {
      throw new IllegalArgumentException(
        "Administration route cannot be null."
      );
    }

    if (route == AdministrationRoute.IV_INFUSION) {
      if (!Double.isFinite(infusionDuration)
          || infusionDuration <= 0) {
        throw new IllegalArgumentException(
          "IV infusion requires a positive finite duration."
        );
      }
    } else if (infusionDuration != 0) {
      throw new IllegalArgumentException(
        "Infusion duration is only applicable to IV infusion."
      );
    }

    // Generate all doses before modifying the actual schedule
    List<Dose> newDoses = new ArrayList<>();

    for (int i = 0; i < numberOfDoses; i++) {
      double administrationTime = i * interval;

      if (!Double.isFinite(administrationTime)) {
        throw new IllegalArgumentException(
          "Generated administration time is not finite."
        );
      }

      Dose dose = new Dose(
        amount,
        administrationTime,
        route,
        infusionDuration
      );

      newDoses.add(dose);
    }

    // Add doses while preserving chronological order
    for (Dose dose : newDoses) {
      addDose(dose);
    }
  }
  
  public void addLoadingDoseSchedule(
    double loadingDoseAmount,
    double maintenanceDoseAmount,
    double interval,
    int totalNumberOfDoses,
    AdministrationRoute route,
    double infusionDuration
  ) {
    if (!Double.isFinite(loadingDoseAmount)
        || loadingDoseAmount <= 0) {
      throw new IllegalArgumentException(
        "Loading dose must be positive and finite."
      );
    }

    if (!Double.isFinite(maintenanceDoseAmount)
        || maintenanceDoseAmount <= 0) {
      throw new IllegalArgumentException(
        "Maintenance dose must be positive and finite."
      );
    }

    if (!Double.isFinite(interval) || interval <= 0) {
      throw new IllegalArgumentException(
        "Dose interval must be positive and finite."
      );
    }

    if (totalNumberOfDoses <= 0) {
      throw new IllegalArgumentException(
        "Total number of doses must be positive."
      );
    }

    if (route == null) {
      throw new IllegalArgumentException(
        "Administration route cannot be null."
      );
    }

    if (route == AdministrationRoute.IV_INFUSION) {
      if (!Double.isFinite(infusionDuration)
          || infusionDuration <= 0) {
        throw new IllegalArgumentException(
          "IV infusion requires a positive finite duration."
        );
      }
    } else if (infusionDuration != 0) {
      throw new IllegalArgumentException(
        "Infusion duration is only applicable to IV infusion."
      );
    }

    // Generate doses before modifying the actual schedule
    List<Dose> newDoses = new ArrayList<>();

    for (int i = 0; i < totalNumberOfDoses; i++) {
      double amount = (i == 0)
        ? loadingDoseAmount
        : maintenanceDoseAmount;

      double administrationTime = i * interval;

      if (!Double.isFinite(administrationTime)) {
        throw new IllegalArgumentException(
          "Generated administration time is not finite."
        );
      }

      newDoses.add(
        new Dose(
          amount,
          administrationTime,
          route,
          infusionDuration
        )
      );
    }

    for (Dose dose : newDoses) {
      addDose(dose);
    }
  }

  public double calculateEndTime(double followUpDuration) {
    if (doses.isEmpty()) {
      throw new IllegalStateException(
        "Cannot calculate end time for an empty dosing schedule."
      );
    }

    if (!Double.isFinite(followUpDuration)
        || followUpDuration < 0) {
      throw new IllegalArgumentException(
        "Follow-up duration must be non-negative and finite."
      );
    }

    double lastAdministrationEndTime = 0;

    for (Dose dose : doses) {
      double completionTime = dose.getAdministrationTime();

      if (dose.getRoute() == AdministrationRoute.IV_INFUSION) {
        completionTime += dose.getInfusionDuration();
      }

      if (!Double.isFinite(completionTime)) {
        throw new ArithmeticException(
          "Dose completion time is not finite."
        );
      }

      lastAdministrationEndTime = Math.max(
        lastAdministrationEndTime,
        completionTime
      );
    }

    double endTime = lastAdministrationEndTime + followUpDuration;

    if (!Double.isFinite(endTime)) {
      throw new ArithmeticException(
        "Calculated simulation end time is not finite."
      );
    }

    return endTime;
  }

  public List<Dose> getDoses() {
    return Collections.unmodifiableList(
      new ArrayList<>(doses)
    );
  }

  public Dose getDose(int index) {
    return doses.get(index);
  }

  public int getDoseCount() {
    return doses.size();
  }

  public boolean isEmpty() {
    return doses.isEmpty();
  }
}
