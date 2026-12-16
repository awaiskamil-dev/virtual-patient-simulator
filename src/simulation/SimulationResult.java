package simulation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SimulationResult {

  private final List<TimePoint> timePoints;

  public SimulationResult(List<TimePoint> timePoints) {

    if (timePoints == null || timePoints.isEmpty()) {
      throw new IllegalArgumentException(
        "Simulation results cannot be null or empty."
      );
    }

    for (TimePoint point : timePoints) {
      if (point == null) {
        throw new IllegalArgumentException(
          "Time points cannot contain null values."
        );
      }
    }

    this.timePoints = new ArrayList<>(timePoints);
  }

  public List<TimePoint> getTimePoints() {
    return Collections.unmodifiableList(timePoints);
  }

  public TimePoint getFirstPoint() {
    return timePoints.get(0);
  }

  public TimePoint getLastPoint() {
    return timePoints.get(timePoints.size() - 1);
  }

  public int getNumberOfPoints() {
    return timePoints.size();
  }
}
