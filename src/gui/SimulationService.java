package gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CancellationException;

import analysis.PKAnalyzer;
import models.AdministrationRoute;
import models.CompartmentModel;
import models.CompartmentModelFactory;
import models.CompartmentModelType;
import models.Dose;
import models.Drug;
import models.OneCompartmentModel;
import models.OralTwoCompartmentModel;
import models.Patient;
import pharmacodynamics.EffectModel;
import simulation.DerivativeFunction;
import simulation.DoseCalculator;
import simulation.DosingSchedule;
import simulation.EulerSolver;
import simulation.NumericalSolver;
import simulation.RK4Solver;
import simulation.RK45Solver;
import simulation.SimulationEngine;
import simulation.SimulationResult;
import simulation.StepResult;
import simulation.TimePoint;

/** Application logic shared by the individual and population screens. */
public class SimulationService {
  public static class Settings {
    public Patient patient = new Patient(70, 0, 0);
    public Drug drug = new Drug(0.8, 1.2, 5, 20, 0.4, 0.15,
        1, 10, 5, 0, 100, 2, 1, 0.5, 1);
    public CompartmentModelType modelType = CompartmentModelType.ONE_COMPARTMENT;
    public DosingSchedule schedule = new DosingSchedule();
    public String solverName = "RK4";
    public String effectName = "Emax";
    public double step = 0.05;
    public double tolerance = 1e-6;
    public double minStep = 1e-6;
    public double maxStep = 0.5;
    public double followUp = 24;
    public double interval = 8;
    public boolean effectSite;
    public double[] initialState;

    public Settings() {
      schedule.addDose(new Dose(100, 0, AdministrationRoute.IV_BOLUS, 0));
    }

    public Settings copy() {
      Settings copy = new Settings();
      copy.patient = new Patient(patient.getWT(), patient.getEtaCL(), patient.getEtaV());
      copy.drug = drug;
      copy.modelType = modelType;
      copy.schedule = new DosingSchedule();
      for (Dose dose : schedule.getDoses()) {
        copy.schedule.addDose(dose);
      }
      copy.solverName = solverName;
      copy.effectName = effectName;
      copy.step = step;
      copy.tolerance = tolerance;
      copy.minStep = minStep;
      copy.maxStep = maxStep;
      copy.followUp = followUp;
      copy.interval = interval;
      copy.effectSite = effectSite;
      copy.initialState = initialState == null ? null : initialState.clone();
      return copy;
    }
  }

  public static class Run {
    public final Settings settings;
    public final Patient patient;
    public final CompartmentModel model;
    public final SimulationResult raw;
    public final ArrayList<Double> times = new ArrayList<>();
    public final ArrayList<Double> concentrations = new ArrayList<>();
    public final ArrayList<Double> effectConcentrations = new ArrayList<>();
    public final ArrayList<Double> effects = new ArrayList<>();
    public final PKAnalyzer analyzer;
    public final Map<String, Double> metrics;
    public final String summary;

    private Run(Settings settings, CompartmentModel model, SimulationResult raw,
        CheckedSolver solver) {
      this.settings = settings;
      this.patient = settings.patient;
      this.model = model;
      this.raw = raw;
      EffectModel effect = new EffectModel(settings.drug);
      for (TimePoint point : raw.getTimePoints()) {
        checkCancelled();
        double concentration = model.calculateConcentration(point.getState());
        requireNonnegative(concentration, "Calculated concentration; reduce the step size");
        double ce = settings.effectSite ? solver.effectAt(point.getTime()) : concentration;
        double response;
        if ("Linear".equals(settings.effectName)) {
          response = effect.calculatelinear(ce);
        } else if ("Emax".equals(settings.effectName)) {
          response = effect.calculateEmax(ce);
        } else {
          response = Double.NaN;
        }
        if (!"None".equals(settings.effectName)) {
          requireFinite(response, "Calculated effect; check PD parameters");
        }
        times.add(point.getTime());
        concentrations.add(concentration);
        effectConcentrations.add(ce);
        effects.add(response);
      }
      analyzer = new PKAnalyzer(times, concentrations);
      metrics = Collections.unmodifiableMap(analyze(settings, analyzer, patient));
      summary = describe(settings, patient) + "\nAnalysis\n" + describeMetrics(metrics);
    }
  }

  /** Checks a configuration without running a simulation. */
  public void validate(Settings settings) {
    validateAndCreateModel(settings);
  }

  private CompartmentModel validateAndCreateModel(Settings settings) {
    validateSettings(settings);
    CompartmentModel model = createModel(settings.patient, settings.drug, settings.modelType);
    createSolver(settings);
    double[] initial = settings.initialState;
    if (initial != null) {
      if (initial.length != model.getStateSize()) {
        throw new IllegalArgumentException("Initial amounts do not match the selected model.");
      }
      for (double amount : initial) {
        requireNonnegative(amount, "Initial amount");
      }
    }
    for (Dose dose : settings.schedule.getDoses()) {
      if (dose.getRoute() == AdministrationRoute.ORAL
          && settings.modelType != CompartmentModelType.ORAL_TWO_COMPARTMENT) {
        throw new IllegalArgumentException("Oral dosing requires the oral two-compartment model.");
      }
    }
    double end = settings.schedule.calculateEndTime(settings.followUp);
    requirePositive(end, "Simulation end time");
    double largestStep = "RK45".equals(settings.solverName) ? settings.maxStep : settings.step;
    if (end / largestStep > 500000) {
      throw new IllegalArgumentException("Run requires more than 500,000 steps. "
          + "Increase the step (or RK45 maximum step), or shorten the run.");
    }
    return model;
  }

  public Run run(Settings inputs) {
    validateSettings(inputs);
    Settings settings = inputs.copy();
    CompartmentModel model = validateAndCreateModel(settings);
    double[] initial = settings.initialState == null
        ? new double[model.getStateSize()] : settings.initialState.clone();
    CheckedSolver solver = new CheckedSolver(createSolver(settings), model,
        settings.effectSite ? new EffectModel(settings.drug) : null);
    double end = settings.schedule.calculateEndTime(settings.followUp);
    SimulationResult result = new SimulationEngine().run(0, initial, end,
        settings.step, solver, model, settings.schedule);
    return new Run(settings, model, result, solver);
  }

  public Run run(Settings settings, Patient patient) {
    Settings copy = settings.copy();
    copy.patient = patient;
    return run(copy);
  }

  public NumericalSolver createSolver(Settings settings) {
    if ("Euler".equals(settings.solverName)) {
      return new EulerSolver();
    }
    if ("RK4".equals(settings.solverName)) {
      return new RK4Solver();
    }
    if ("RK45".equals(settings.solverName)) {
      return new RK45Solver(settings.tolerance, settings.minStep, settings.maxStep);
    }
    throw new IllegalArgumentException("Unknown numerical solver: " + settings.solverName);
  }

  public double[] calculateTargetDoses(Patient patient, Drug drug,
      AdministrationRoute route, double interval) {
    createModel(patient, drug, CompartmentModelType.ONE_COMPARTMENT);
    requirePositive(interval, "Dosing interval");
    if (route == null) {
      throw new IllegalArgumentException("Select an administration route.");
    }
    if (route == AdministrationRoute.ORAL && drug.getF() == 0) {
      throw new IllegalArgumentException("Target-based oral dosing requires bioavailability above zero.");
    }
    DoseCalculator calculator = new DoseCalculator(drug, patient);
    String routeName = route == AdministrationRoute.ORAL ? "oral" : "IV";
    double loading = calculator.calculatingDose(routeName);
    double maintenance = calculator.calculateRegularDose(routeName, interval);
    requireFinite(loading, "Calculated loading dose");
    requireFinite(maintenance, "Calculated maintenance dose");
    return new double[] {loading, maintenance};
  }

  public double findSuitableDose(Settings settings, double min, double max,
      double increment, AdministrationRoute route, double interval, int count,
      double duration) {
    validateSettings(settings);
    requirePositive(min, "Minimum dose");
    requirePositive(max, "Maximum dose");
    requirePositive(increment, "Dose increment");
    requirePositive(interval, "Dose interval");
    requireNonnegative(duration, "Infusion duration");
    if (max < min || (max - min) / increment > 999 || count < 1 || count > 10000) {
      throw new IllegalArgumentException("Search requires 1-1,000 candidates and 1-10,000 doses.");
    }
    if (settings.initialState != null) {
      for (double amount : settings.initialState) {
        if (amount != 0) {
          throw new IllegalArgumentException("The backend dose search requires zero initial amounts.");
        }
      }
    }
    CompartmentModel model = createModel(settings.patient, settings.drug, settings.modelType);
    OneCompartmentModel iv = null;
    OralTwoCompartmentModel oral = null;
    if (route == AdministrationRoute.ORAL
        && model instanceof OralTwoCompartmentModel) {
      oral = (OralTwoCompartmentModel) model;
    } else if (route != null && route != AdministrationRoute.ORAL
        && model instanceof OneCompartmentModel) {
      iv = (OneCompartmentModel) model;
    } else {
      throw new IllegalArgumentException("Backend dose search supports one-compartment IV "
          + "or oral two-compartment oral dosing only.");
    }
    NumericalSolver solver = new CheckedSolver(createSolver(settings), model, null);
    return new DoseCalculator(settings.drug, settings.patient).findSuitableDose(
        min, max, increment, interval, count, settings.followUp, settings.step,
        solver, route, iv, oral, duration);
  }

  private static void validateSettings(Settings settings) {
    checkCancelled();
    if (settings == null || settings.patient == null || settings.drug == null
        || settings.schedule == null || settings.modelType == null) {
      throw new IllegalArgumentException("Patient, drug, model and schedule are required.");
    }
    requirePositive(settings.step, "Initial step");
    requireNonnegative(settings.followUp, "Follow-up duration");
    if (settings.schedule.isEmpty() || settings.schedule.getDoseCount() > 10000) {
      throw new IllegalArgumentException("Provide 1-10,000 scheduled doses.");
    }
    if (!"None".equals(settings.effectName) && !"Linear".equals(settings.effectName)
        && !"Emax".equals(settings.effectName)) {
      throw new IllegalArgumentException("Unknown effect model.");
    }
  }

  private static CompartmentModel createModel(Patient patient, Drug drug,
      CompartmentModelType type) {
    if (patient == null || drug == null) {
      throw new IllegalArgumentException("Patient and drug are required.");
    }
    requirePositive(patient.getWT(), "Patient weight");
    requireFinite(patient.getEtaCL(), "Patient eta CL");
    requireFinite(patient.getEtaV(), "Patient eta V");
    double[] values = {drug.getF(), drug.getKa(), drug.getCLstd(), drug.getVstd(),
        drug.getK12(), drug.getK21(), drug.getClow(), drug.getChigh(),
        drug.getCtarget(), drug.getE0(), drug.getEmax(), drug.getEC50(),
        drug.getGamma(), drug.getKe0(), drug.getSlope()};
    for (double value : values) {
      requireFinite(value, "Drug parameter");
    }
    return CompartmentModelFactory.create(type, patient, drug);
  }

  private static Map<String, Double> analyze(Settings settings, PKAnalyzer analyzer,
      Patient patient) {
    Map<String, Double> metrics = new LinkedHashMap<>();
    double end = settings.schedule.calculateEndTime(settings.followUp);
    double lastAdministrationEnd = settings.schedule.calculateEndTime(0);
    metrics.put("Cmax (mg/L)", analyzer.getconcentrationmax());
    metrics.put("Tmax (h)", analyzer.gettimemax());
    metrics.put("AUC (mg h/L)", analyzer.calculatedrugexposure());
    double halfLife = analyzer.calculatehalflife(lastAdministrationEnd);
    metrics.put("Terminal half-life estimate (h)", available(halfLife));
    double[] window = analyzer.calculatetherapeuticwindow(
        settings.drug.getChigh(), settings.drug.getClow());
    metrics.put("Time below window (h)", window[0]);
    metrics.put("Time in window (h)", window[1]);
    metrics.put("Time above window (h)", window[2]);
    metrics.put("Time in window (%)", window[1] / end * 100);
    double interval = regularInterval(settings.schedule);
    double ratio = Double.NaN;
    double steady = Double.NaN;
    if (Double.isFinite(interval)) {
      Dose last = settings.schedule.getDose(settings.schedule.getDoseCount() - 1);
      if (end >= last.getAdministrationTime() + interval) {
        ratio = available(analyzer.calculateaccumulateratio(interval, last.getAdministrationTime()));
      }
      double f = last.getRoute() == AdministrationRoute.ORAL ? settings.drug.getF() : 1;
      // The backend Css formula assumes no irreversible loss into a peripheral compartment.
      if (settings.modelType == CompartmentModelType.ONE_COMPARTMENT
          || settings.drug.getK12() == 0 || settings.drug.getK21() > 0) {
        steady = PKAnalyzer.calculatesteadystate(f, last.getAmount(), patient.getCL(), interval);
      }
    }
    metrics.put("Accumulation ratio", ratio);
    metrics.put("Predicted average steady state (mg/L)", steady);
    return metrics;
  }

  private static double regularInterval(DosingSchedule schedule) {
    if (schedule.getDoseCount() < 2 || schedule.getDose(0).getAdministrationTime() != 0) {
      return Double.NaN;
    }
    Dose maintenance = schedule.getDose(1);
    double interval = maintenance.getAdministrationTime();
    if (interval <= 0 || schedule.getDose(0).getRoute() != maintenance.getRoute()) {
      return Double.NaN;
    }
    for (int i = 1; i < schedule.getDoseCount(); i++) {
      Dose dose = schedule.getDose(i);
      double expectedTime = i * interval;
      double timeTolerance = Math.max(8 * Math.ulp(expectedTime), 1e-9 * interval);
      if (Math.abs(dose.getAdministrationTime() - expectedTime) > timeTolerance
          || dose.getAmount() != maintenance.getAmount()
          || dose.getRoute() != maintenance.getRoute()
          || dose.getInfusionDuration() != maintenance.getInfusionDuration()) {
        return Double.NaN;
      }
    }
    return interval;
  }

  private static double available(double value) {
    return value < 0 ? Double.NaN : value;
  }

  private static String describe(Settings settings, Patient patient) {
    Drug d = settings.drug;
    StringBuilder text = new StringBuilder("Completed run inputs\n");
    text.append("Patient weight (kg): ").append(patient.getWT());
    text.append("; eta CL: ").append(patient.getEtaCL()).append("; eta V: ").append(patient.getEtaV());
    text.append("\nPatient CL (L/h): ").append(patient.getCL());
    text.append("; V (L): ").append(patient.getV()).append("; kel (1/h): ").append(patient.getKel());
    text.append("\nModel: ").append(settings.modelType).append("; solver: ").append(settings.solverName);
    text.append("\nStep (h): ").append(settings.step).append("; tolerance: ").append(settings.tolerance);
    text.append("; min/max step (h): ").append(settings.minStep).append('/').append(settings.maxStep);
    text.append("\nInitial amounts (mg): ").append(settings.initialState == null
        ? "all zero" : Arrays.toString(settings.initialState));
    text.append("\nFollow-up after last administration completes (h): ").append(settings.followUp);
    text.append("\nDrug F: ").append(d.getF()).append("; ka (1/h): ").append(d.getKa());
    text.append("; CLstd (L/h): ").append(d.getCLstd()).append("; Vstd (L): ").append(d.getVstd());
    text.append("\nk12/k21 (1/h): ").append(d.getK12()).append('/').append(d.getK21());
    text.append("; window/target (mg/L): ").append(d.getClow()).append('-').append(d.getChigh());
    text.append('/').append(d.getCtarget());
    text.append("\nPD: ").append(settings.effectName).append("; effect site: ").append(settings.effectSite);
    text.append("; E0/Emax: ").append(d.getE0()).append('/').append(d.getEmax());
    text.append("; EC50 (mg/L): ").append(d.getEC50()).append("; gamma: ").append(d.getGamma());
    text.append("; ke0 (1/h): ").append(d.getKe0()).append("; slope: ").append(d.getSlope());
    text.append("\nDoses: time (h), amount (mg), route, duration (h)\n");
    for (Dose dose : settings.schedule.getDoses()) {
      text.append(dose.getAdministrationTime()).append(", ").append(dose.getAmount()).append(", ");
      text.append(dose.getRoute()).append(", ").append(dose.getInfusionDuration()).append('\n');
    }
    return text.toString();
  }

  private static String describeMetrics(Map<String, Double> metrics) {
    StringBuilder text = new StringBuilder();
    for (Map.Entry<String, Double> entry : metrics.entrySet()) {
      text.append(entry.getKey()).append(": ");
      text.append(Double.isFinite(entry.getValue()) ? entry.getValue() : "N/A").append('\n');
    }
    text.append("Half-life: last five positive samples after administration ends; an estimate.\n");
    text.append("Accumulation and steady-state: regular schedules only, maintenance dose assumed ongoing.\n");
    text.append("Accumulation requires a complete final interval; Css excludes irreversible peripheral trapping.\n");
    text.append("Loading doses can change the reported accumulation ratio; N/A means insufficient/applicability limits.\n");
    return text.toString();
  }

  private static void requireFinite(double value, String name) {
    if (!Double.isFinite(value)) {
      throw new IllegalArgumentException(name + " must be finite.");
    }
  }

  private static void requirePositive(double value, String name) {
    requireFinite(value, name);
    if (value <= 0) {
      throw new IllegalArgumentException(name + " must be positive.");
    }
  }

  private static void requireNonnegative(double value, String name) {
    requireFinite(value, name);
    if (value < 0) {
      throw new IllegalArgumentException(name + " must be non-negative.");
    }
  }

  private static void checkCancelled() {
    if (Thread.currentThread().isInterrupted()) {
      throw new CancellationException("Simulation cancelled.");
    }
  }

  /** Integrates the existing effect-site derivative alongside the PK states. */
  private static class CheckedSolver implements NumericalSolver {
    private final NumericalSolver delegate;
    private final CompartmentModel model;
    private final EffectModel effect;
    private final TreeMap<Double, Double> effectHistory = new TreeMap<>();
    private double ce;
    private int steps;

    CheckedSolver(NumericalSolver delegate, CompartmentModel model, EffectModel effect) {
      this.delegate = delegate;
      this.model = model;
      this.effect = effect;
      effectHistory.put(0.0, 0.0);
    }

    public StepResult step(double time, double[] state, double stepSize,
        DerivativeFunction derivative) {
      checkCancelled();
      if (++steps > 500000) {
        throw new IllegalArgumentException("Run exceeds 500,000 steps; use a larger step or shorter run.");
      }
      if (effect == null) {
        StepResult result = delegate.step(time, state, stepSize, derivative);
        validateAmounts(result.getNextState());
        return result;
      }
      int count = state.length;
      double[] combined = Arrays.copyOf(state, count + 1);
      combined[count] = ce;
      DerivativeFunction combinedDerivative = (t, values) -> {
        checkCancelled();
        double[] pk = Arrays.copyOf(values, count);
        double[] rates = Arrays.copyOf(derivative.calculate(t, pk), count + 1);
        rates[count] = effect.effectsitederivative(model.calculateConcentration(pk), values[count]);
        return rates;
      };
      StepResult result = delegate.step(time, combined, stepSize, combinedDerivative);
      double[] next = result.getNextState();
      validateAmounts(next);
      ce = next[count];
      effectHistory.put(time + result.getStepSizeUsed(), ce);
      return new StepResult(Arrays.copyOf(next, count), result.getStepSizeUsed(),
          result.getNextStepSize());
    }

    private void validateAmounts(double[] state) {
      for (double value : state) {
        if (!Double.isFinite(value) || value < 0) {
          throw new ArithmeticException("Solver produced invalid or negative amounts. "
              + "Reduce the step size or use tighter RK45 settings.");
        }
      }
    }

    double effectAt(double time) {
      Map.Entry<Double, Double> before = effectHistory.floorEntry(time);
      Map.Entry<Double, Double> after = effectHistory.ceilingEntry(time);
      // Engine event snapping can differ from the solver time by rounding error.
      if (after != null && after.getKey() - time <= 1e-12 * Math.max(1, time)
          && (before == null || after.getKey() - time < time - before.getKey())) {
        return after.getValue();
      }
      return before == null ? 0 : before.getValue();
    }
  }
}
