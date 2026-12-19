package tests.gui;

import gui.SimulationService;
import gui.SimulationService.Run;
import gui.SimulationService.Settings;
import models.AdministrationRoute;
import models.CompartmentModelType;
import models.Dose;
import models.Drug;
import models.Patient;
import simulation.DosingSchedule;

/** Headless integration checks through the same service used by Swing. */
public class SimulationServiceTest {
  public static void main(String[] args) {
    modelRouteSolverMatrix();
    effectSiteAndSnapshot();
    targetAndDoseSearch();
    analysisApplicability();
    preflightValidation();
    invalidAndCancelled();
    System.out.println("SimulationServiceTest passed");
  }

  private static void modelRouteSolverMatrix() {
    for (CompartmentModelType type : CompartmentModelType.values()) {
      for (AdministrationRoute route : AdministrationRoute.values()) {
        if (route == AdministrationRoute.ORAL
            && type != CompartmentModelType.ORAL_TWO_COMPARTMENT) {
          continue;
        }
        for (String solver : new String[] {"Euler", "RK4", "RK45"}) {
          for (int regimen = 0; regimen < 4; regimen++) {
            Settings s = new Settings();
            s.modelType = type;
            s.solverName = solver;
            s.followUp = 4;
            s.schedule = new DosingSchedule();
            double duration = route == AdministrationRoute.IV_INFUSION ? 2 : 0;
            if (regimen == 0) {
              s.schedule.addDose(new Dose(100, 0, route, duration));
            } else if (regimen == 1) {
              s.schedule.addRegularDoses(100, 3, 3, route, duration);
            } else if (regimen == 2) {
              s.schedule.addLoadingDoseSchedule(200, 100, 3, 3, route, duration);
            } else {
              s.schedule.addDose(new Dose(100, 0.5, route, duration));
              s.schedule.addDose(new Dose(70, 2, route, duration));
              s.schedule.addDose(new Dose(50, 5, route, duration));
            }
            Run run = new SimulationService().run(s);
            require(run.raw.getNumberOfPoints() > 2, "Missing simulation points");
            require(run.analyzer.calculatedrugexposure() > 0, "Missing exposure");
            near(run.raw.getLastPoint().getTime(), s.schedule.calculateEndTime(4),
                1e-10, "Follow-up duration");
            double[] window = run.analyzer.calculatetherapeuticwindow(10, 1);
            near(window[0] + window[1] + window[2], run.raw.getLastPoint().getTime(),
                1e-8, "Therapeutic durations must cover run including duplicate event times");
          }
        }
      }
    }
    Settings oralInfusion = new Settings();
    oralInfusion.modelType = CompartmentModelType.ORAL_TWO_COMPARTMENT;
    oralInfusion.schedule = new DosingSchedule();
    oralInfusion.schedule.addDose(new Dose(100, 0, AdministrationRoute.IV_INFUSION, 2));
    Settings twoInfusion = oralInfusion.copy();
    twoInfusion.modelType = CompartmentModelType.TWO_COMPARTMENT;
    Run oral = new SimulationService().run(oralInfusion);
    Run two = new SimulationService().run(twoInfusion);
    near(oral.analyzer.calculatedrugexposure(), two.analyzer.calculatedrugexposure(),
        1e-9, "Infusion enters central compartment in oral model");
  }

  private static void effectSiteAndSnapshot() {
    for (String solver : new String[] {"Euler", "RK4", "RK45"}) {
      Settings s = new Settings();
      s.solverName = solver;
      s.step = 0.001;
      s.followUp = 2;
      s.effectSite = true;
      s.effectName = "Linear";
      Run run = new SimulationService().run(s);
      int last = run.times.size() - 1;
      double t = run.times.get(last);
      double kel = run.patient.getKel();
      double ke0 = s.drug.getKe0();
      double expectedCe = ke0 * 5 * (Math.exp(-kel * t) - Math.exp(-ke0 * t)) / (ke0 - kel);
      near(run.effectConcentrations.get(last), expectedCe,
          solver.equals("Euler") ? 0.002 : 1e-5, "Effect-site integration " + solver);
      near(run.effects.get(last), s.drug.getE0() + s.drug.getSlope()
          * run.effectConcentrations.get(last), 1e-10, "Linear effect");
      s.schedule.addDose(new Dose(50, 100, AdministrationRoute.IV_BOLUS, 0));
      s.effectName = "None";
      require(run.settings.schedule.getDoseCount() == 1, "Run schedule must be a snapshot");
      require(run.settings.effectName.equals("Linear"), "Run settings must be a snapshot");
    }
    Settings s = new Settings();
    s.modelType = CompartmentModelType.ORAL_TWO_COMPARTMENT;
    s.effectSite = true;
    s.solverName = "RK45";
    s.schedule = new DosingSchedule();
    s.schedule.addDose(new Dose(100, 0, AdministrationRoute.ORAL, 0));
    s.schedule.addDose(new Dose(100, 1, AdministrationRoute.IV_BOLUS, 0));
    s.schedule.addDose(new Dose(100, 2, AdministrationRoute.IV_INFUSION, 2));
    Run run = new SimulationService().run(s);
    require(run.effects.get(run.effects.size() - 1) > 0, "Mixed route PD response");
    boolean foundDuplicate = false;
    for (int i = 1; i < run.times.size(); i++) {
      if (run.times.get(i).equals(run.times.get(i - 1))) {
        near(run.effectConcentrations.get(i), run.effectConcentrations.get(i - 1),
            1e-12, "Effect site must not jump when a bolus is administered");
        foundDuplicate = true;
      }
    }
    require(foundDuplicate, "Expected before/after bolus samples");
    Settings initial = new Settings();
    initial.initialState = new double[] {50};
    initial.effectName = "None";
    Run initialRun = new SimulationService().run(initial);
    near(initialRun.concentrations.get(0), 7.5, 1e-10, "Initial amount plus bolus");
    require(Double.isNaN(initialRun.effects.get(0)), "No PD model is represented as unavailable");
  }

  private static void targetAndDoseSearch() {
    SimulationService service = new SimulationService();
    Settings s = new Settings();
    double[] iv = service.calculateTargetDoses(s.patient, s.drug,
        AdministrationRoute.IV_BOLUS, 8);
    double[] oral = service.calculateTargetDoses(s.patient, s.drug,
        AdministrationRoute.ORAL, 8);
    near(iv[0], 100, 1e-10, "Target loading IV");
    near(iv[1], 200, 1e-10, "Target maintenance IV");
    near(oral[0], 125, 1e-10, "Target loading oral");
    near(oral[1], 250, 1e-10, "Target maintenance oral");
    double suitable = service.findSuitableDose(s, 100, 120, 10,
        AdministrationRoute.IV_BOLUS, 8, 2, 0);
    require(suitable >= 100 && suitable <= 120, "Suitable IV dose search");
    s.modelType = CompartmentModelType.ORAL_TWO_COMPARTMENT;
    suitable = service.findSuitableDose(s, 100, 120, 10, AdministrationRoute.ORAL, 8, 2, 0);
    require(suitable >= 100 && suitable <= 120, "Suitable oral dose search");
    s.modelType = CompartmentModelType.ONE_COMPARTMENT;
    suitable = service.findSuitableDose(s, 100, 120, 10, AdministrationRoute.IV_INFUSION, 8, 2, 2);
    require(suitable >= 100 && suitable <= 120, "Suitable infusion dose search");
    s.modelType = CompartmentModelType.TWO_COMPARTMENT;
    expectInvalid(() -> service.findSuitableDose(s, 100, 120, 10,
        AdministrationRoute.IV_BOLUS, 8, 2, 0));
  }

  private static void analysisApplicability() {
    Settings s = new Settings();
    Run single = new SimulationService().run(s);
    require(Double.isNaN(single.metrics.get("Accumulation ratio")), "Single-dose ratio is N/A");
    s.schedule = new DosingSchedule();
    s.schedule.addLoadingDoseSchedule(200, 100, 8, 3, AdministrationRoute.IV_BOLUS, 0);
    Run repeat = new SimulationService().run(s);
    near(repeat.metrics.get("Predicted average steady state (mg/L)"), 2.5, 1e-10, "Css");
    require(Double.isFinite(repeat.metrics.get("Accumulation ratio")), "Regular-dose ratio");
    s.schedule.addDose(new Dose(50, 19, AdministrationRoute.IV_BOLUS, 0));
    Run irregular = new SimulationService().run(s);
    require(Double.isNaN(irregular.metrics.get("Predicted average steady state (mg/L)")),
        "Irregular schedule Css is unavailable");
  }

  private static void preflightValidation() {
    SimulationService service = new SimulationService();
    service.validate(new Settings());
    Settings incompatible = new Settings();
    incompatible.schedule = new DosingSchedule();
    incompatible.schedule.addDose(new Dose(100, 0, AdministrationRoute.ORAL, 0));
    expectInvalid(() -> service.validate(incompatible));
    Settings dimension = new Settings();
    dimension.initialState = new double[] {0, 0};
    expectInvalid(() -> service.validate(dimension));
    Settings end = new Settings();
    end.followUp = 0;
    expectInvalid(() -> service.validate(end));
    Settings resource = new Settings();
    resource.step = 1e-12;
    expectInvalid(() -> service.validate(resource));
    Settings solver = new Settings();
    solver.solverName = "RK45";
    solver.tolerance = Double.NaN;
    expectInvalid(() -> service.validate(solver));
    Settings shortFollowup = new Settings();
    shortFollowup.schedule = new DosingSchedule();
    shortFollowup.schedule.addRegularDoses(100, 8, 2, AdministrationRoute.IV_BOLUS, 0);
    shortFollowup.followUp = 1;
    Run shortRun = service.run(shortFollowup);
    require(Double.isNaN(shortRun.metrics.get("Accumulation ratio")), "Truncated final interval ratio is N/A");
    require(Double.isFinite(shortRun.metrics.get("Predicted average steady state (mg/L)")),
        "Predicted Css does not require a complete final interval");
    Settings trapped = new Settings();
    trapped.modelType = CompartmentModelType.TWO_COMPARTMENT;
    trapped.drug = new Drug(1, 1, 5, 20, 0.4, 0, 1, 10, 5, 0, 100, 2, 1, 0.5, 1);
    trapped.schedule = shortFollowup.schedule;
    Run trapRun = service.run(trapped);
    require(Double.isNaN(trapRun.metrics.get("Predicted average steady state (mg/L)")),
        "Backend Css formula is inapplicable with irreversible peripheral trapping");
  }

  private static void invalidAndCancelled() {
    SimulationService service = new SimulationService();
    Settings s = new Settings();
    s.schedule = new DosingSchedule();
    s.schedule.addDose(new Dose(100, 0, AdministrationRoute.ORAL, 0));
    expectInvalid(() -> service.run(s));
    Settings nan = new Settings();
    nan.patient = new Patient(Double.NaN, 0, 0);
    expectInvalid(() -> service.run(nan));
    Settings invalidDrug = new Settings();
    invalidDrug.drug = new Drug(0.8, 1, 5, 20, 0, 0, 1, 10, 5,
        Double.NaN, 100, 2, 1, 0.5, 1);
    expectInvalid(() -> service.run(invalidDrug));
    Settings initial = new Settings();
    initial.initialState = new double[] {-1};
    expectInvalid(() -> service.run(initial));
    Thread.currentThread().interrupt();
    try {
      service.run(new Settings());
      throw new AssertionError("Expected cancellation");
    } catch (java.util.concurrent.CancellationException expected) {
      // Expected before any work is performed.
    } finally {
      Thread.interrupted();
    }
  }

  private static void expectInvalid(Runnable operation) {
    try {
      operation.run();
      throw new AssertionError("Expected input validation error");
    } catch (IllegalArgumentException expected) {
      // Correct validation result.
    }
  }

  private static void require(boolean condition, String message) {
    if (!condition) {
      throw new AssertionError(message);
    }
  }

  private static void near(double actual, double expected, double tolerance, String message) {
    require(Double.isFinite(actual) && Math.abs(actual - expected) <= tolerance,
        message + ": expected " + expected + ", got " + actual);
  }
}
