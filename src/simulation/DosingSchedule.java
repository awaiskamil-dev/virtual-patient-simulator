
package simulation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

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
