package simulation;

import java.util.ArrayList;
import java.util.List;

import models.AdministrationRoute;
import models.CompartmentModel;
import models.Dose;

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
  
  public SimulationResult run(
    double initialTime,
    double[] initialState,
    double endTime,
    double initialStepSize,
    NumericalSolver solver,
    CompartmentModel model,
    DosingSchedule schedule
  ) {

    // 1. Validate simulation inputs
    if (!Double.isFinite(initialTime)
        || !Double.isFinite(endTime)
        || endTime <= initialTime) {
      throw new IllegalArgumentException(
        "End time must be finite and greater than initial time."
      );
    }

    if (initialTime < 0) {
      throw new IllegalArgumentException(
        "Initial time cannot be negative."
      );
    }

    if (!Double.isFinite(initialStepSize) || initialStepSize <= 0) {
      throw new IllegalArgumentException(
        "Initial step size must be positive and finite."
      );
    }

    if (solver == null || model == null || schedule == null) {
      throw new IllegalArgumentException(
        "Solver, model and dosing schedule cannot be null."
      );
    }

    if (initialState == null
        || initialState.length != model.getStateSize()) {
      throw new IllegalArgumentException(
        "Initial state does not match the compartment model."
      );
    }

    SolverValidation.validateFiniteArray(initialState, "Initial state");

    // 2. Get the scheduled doses
    List<Dose> doses = schedule.getDoses();

    for (Dose dose : doses) {
      if (dose.getAdministrationTime() < initialTime) {
        throw new IllegalArgumentException(
          "A scheduled dose cannot occur before simulation start."
        );
      }
    }

    // 3. Initialize simulation variables
    double time = initialTime;
    double[] state = initialState.clone();
    double stepSize = initialStepSize;

    int doseIndex = 0;

    InfusionTracker infusionTracker = new InfusionTracker();

    List<TimePoint> points = new ArrayList<>();

    // 4. Process events and advance simulation
    while (true) {

      double timeTolerance =
        1e-12 * Math.max(1.0, Math.abs(time));

      // Remove infusions that have finished
      infusionTracker.removeFinishedInfusions(time);

      // Process all doses scheduled at the current time
      boolean instantaneousDoseApplied = false;

      while (doseIndex < doses.size()
          && doses.get(doseIndex).getAdministrationTime()
          <= time + timeTolerance) {

        Dose dose = doses.get(doseIndex);

        if (dose.getRoute() == AdministrationRoute.IV_INFUSION) {

          infusionTracker.startInfusion(dose);

        } else {

          state = DoseAdministration.applyDose(
            dose,
            model,
            state
          );

          instantaneousDoseApplied = true;
        }

        doseIndex++;
      }

      // Record initial state or state changes caused by doses
      if (points.isEmpty() || instantaneousDoseApplied) {
        points.add(new TimePoint(time, state));
      }

      // Stop after processing events at the simulation end
      if (time >= endTime) {
        break;
      }

      // 5. Find the next event
      double nextEventTime = endTime;

      // Next scheduled dose
      if (doseIndex < doses.size()) {

        double nextDoseTime = doses.get(doseIndex).getAdministrationTime();

        nextEventTime = Math.min(
          nextEventTime,
          nextDoseTime
        );
      }

      // Next infusion ending
      double infusionEndTime = infusionTracker.getNextInfusionEndTime();

      nextEventTime = Math.min(
        nextEventTime,
        infusionEndTime
      );

      if (nextEventTime <= time) {
        throw new IllegalStateException(
          "Simulation cannot advance to the next event."
        );
      }

      // 6. Integrate until the next event
      while (time < nextEventTime) {

        double remainingTime = nextEventTime - time;

        double currentStepSize = Math.min(
          stepSize,
          remainingTime
        );

        // Calculate the total input rate from active infusions
        double inputRate = infusionTracker.getTotalInputRate(time);

        // Wrap the compartment model for the numerical solver
        DerivativeFunction derivative = new InputDerivativeFunction(model, inputRate);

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
          nextState,
          "Next state"
        );

        // Update time and state
        double nextTime = time + usedStep;

        if (nextTime <= time) {
          throw new IllegalStateException(
            "Simulation time failed to advance."
          );
        }

        // Snap to the event time when the difference is only rounding error
        double eventTolerance =
          1e-12 * Math.max(1.0, Math.abs(nextEventTime));

        if (Math.abs(nextEventTime - nextTime) <= eventTolerance) {
          nextTime = nextEventTime;
        }

        time = nextTime;
        state = nextState;

        // Record accepted step
        points.add(new TimePoint(time, state));

        // Update adaptive step size
        stepSize = nextStep;
      }
    }

    return new SimulationResult(points);
  }
}