
package simulation;

import java.util.ArrayList;
import java.util.List;

public class SimulationEngine {

  public SimulationResult run(
    double initialTime,
    double[] initialState,
    double endTime,
    double initialStepSize,
    NumericalSolver solver,
    DerivativeFunction derivative
  ) {

    // Validate simulation inputs
    if (!Double.isFinite(initialTime)
        || !Double.isFinite(endTime)
        || endTime <= initialTime) {
      throw new IllegalArgumentException(
        "End time must be finite and greater than initial time."
      );
    }

    SolverValidation.validateInputs(
      initialTime,
      initialState,
      initialStepSize,
      derivative
    );

    if (solver == null) {
      throw new IllegalArgumentException(
        "Numerical solver cannot be null."
      );
    }

    // Initialize simulation variables
    double time = initialTime;
    double[] state = initialState.clone();
    double stepSize = initialStepSize;

    // Create collection for simulation results
    List<TimePoint> points = new ArrayList<>();

    // Record initial state
    points.add(new TimePoint(time, state));

    // Run simulation until end time
    while (time < endTime) {

      // Prevent the solver from stepping beyond end time
      double remainingTime = endTime - time;
      double currentStepSize = Math.min(
        stepSize,
        remainingTime
      );

      // Calculate next step
      StepResult result = solver.step(
        time,
        state,
        currentStepSize,
        derivative
      );

      if (result == null) {
        throw new IllegalStateException(
          "Solver returned a null result."
        );
      }

      double usedStep = result.getStepSizeUsed();
      double nextStep = result.getNextStepSize();
      double[] nextState = result.getNextState();

      // Validate solver output
      if (!Double.isFinite(usedStep)
          || usedStep <= 0
          || usedStep > remainingTime
          || !Double.isFinite(nextStep)
          || nextStep <= 0) {
        throw new IllegalStateException(
          "Solver returned invalid step sizes."
        );
      }

      if (nextState == null
          || nextState.length != state.length) {
        throw new IllegalStateException(
          "Solver returned an invalid state."
        );
      }

      SolverValidation.validateFiniteArray(
        nextState, "Next state"
      );

      // Update simulation state
      time += usedStep;
      state = nextState;

      // Avoid floating-point overshoot at the endpoint
      if (Math.abs(endTime - time)
          <= 1e-12 * Math.max(1.0, Math.abs(endTime))) { 
        time = endTime;
      }

      // Record accepted simulation step
      points.add(new TimePoint(time, state));

      // Use suggested step size for next iteration
      stepSize = nextStep;
    }

    // Return complete simulation results
    return new SimulationResult(points);
  }
}