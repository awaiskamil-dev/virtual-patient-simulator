
package models;

public class Dose {

  private final double amount;
  private final double administrationTime;
  private final AdministrationRoute route;
  private final double infusionDuration;

  public Dose(
    double amount,
    double administrationTime,
    AdministrationRoute route,
    double infusionDuration
  ) {

    if (!Double.isFinite(amount) || amount <= 0) {
      throw new IllegalArgumentException(
        "Dose amount must be positive and finite."
      );
    }

    if (!Double.isFinite(administrationTime)
        || administrationTime < 0) {
      throw new IllegalArgumentException(
        "Administration time must be non-negative and finite."
      );
    }

    if (route == null) {
      throw new IllegalArgumentException(
        "Administration route cannot be null."
      );
    }

    if (!Double.isFinite(infusionDuration)
        || infusionDuration < 0) {
      throw new IllegalArgumentException(
        "Infusion duration must be non-negative and finite."
      );
    }

    if (route == AdministrationRoute.IV_INFUSION
        && infusionDuration <= 0) {
      throw new IllegalArgumentException(
        "IV infusion requires a positive duration."
      );
    }

    if (route != AdministrationRoute.IV_INFUSION
        && infusionDuration != 0) {
      throw new IllegalArgumentException(
        "Infusion duration is only applicable to IV infusion."
      );
    }

    this.amount = amount;
    this.administrationTime = administrationTime;
    this.route = route;
    this.infusionDuration = infusionDuration;
  }

  public double getAmount() {
    return amount;
  }

  public double getAdministrationTime() {
    return administrationTime;
  }

  public AdministrationRoute getRoute() {
    return route;
  }

  public double getInfusionDuration() {
    return infusionDuration;
  }

  public double getInfusionRate() {
    if (route != AdministrationRoute.IV_INFUSION) {
      return 0;
    }

    return amount / infusionDuration;
  }
}
