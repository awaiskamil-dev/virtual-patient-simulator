package tests.gui;

import gui.DosingPanel;
import gui.InputController;
import gui.PatientDrugPanel;
import gui.PopulationPanel;
import gui.SimulationPanel;
import gui.SimulationService;
import java.awt.Component;
import java.awt.Container;
import java.util.Properties;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import models.AdministrationRoute;
import models.CompartmentModelType;

public class PanelIntegrationTest {
  private static SimulationService.Settings captured;

  public static void main(String[] args) throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      PatientDrugPanel patient = new PatientDrugPanel();
      DosingPanel dosing = new DosingPanel();
      SimulationPanel simulation = new SimulationPanel();
      InputController inputs = new InputController(patient, dosing, simulation);
      Properties saved = inputs.save();
      saved.setProperty("patient.weight", "82");
      saved.setProperty("patient.etaCl", "0.1");
      saved.setProperty("drug.cl", "6");
      saved.setProperty("simulation.model", "ORAL_TWO_COMPARTMENT");
      saved.setProperty("simulation.solver", "RK45");
      saved.setProperty("simulation.effect", "Linear");
      saved.setProperty("simulation.effectSite", "true");
      saved.setProperty("simulation.initialState", "10,20,30");
      saved.setProperty("schedule.count", "3");
      saved.setProperty("schedule.0", "0.0,100.0,ORAL,0.0");
      saved.setProperty("schedule.1", "2.0,80.0,IV_INFUSION,2.0");
      saved.setProperty("schedule.2", "3.0,40.0,IV_BOLUS,0.0");
      inputs.load(saved);
      require(saved.equals(inputs.save()), "Configuration roundtrip lost a form value");

      JTable schedule = findTable(dosing);
      require(schedule.editCellAt(2, 1), "Dose table should be editable");
      ((JTextField) schedule.getEditorComponent()).setText("125");
      captured = inputs.readSettings();
      require(!schedule.isEditing(), "Reading inputs must commit active table editing");
      require(captured.schedule.getDose(2).getAmount() == 125,
          "Simulation must receive the edited dose");
      require(captured.patient.getWT() == 82 && captured.drug.getCLstd() == 6,
          "Patient and drug inputs were not connected");
      require(captured.modelType == CompartmentModelType.ORAL_TWO_COMPARTMENT
          && captured.effectSite && captured.initialState[2] == 30,
          "Model, effect-site and initial amounts were not connected");

      saved.setProperty("dosing.route", "IV_INFUSION");
      saved.setProperty("dosing.start", "1");
      saved.setProperty("dosing.count", "3");
      saved.setProperty("dosing.interval", "8");
      saved.setProperty("dosing.loading", "200");
      saved.setProperty("dosing.amount", "80");
      saved.setProperty("dosing.duration", "2");
      inputs.load(saved);
      findButton(dosing, "Build loading + maintenance").doClick();
      SimulationService.Settings loading = inputs.readSettings();
      require(loading.schedule.getDoseCount() == 3, "Loading builder lost doses");
      require(loading.schedule.getDose(0).getAmount() == 200
          && loading.schedule.getDose(0).getAdministrationTime() == 1
          && loading.schedule.getDose(2).getAdministrationTime() == 17
          && loading.schedule.getDose(2).getRoute() == AdministrationRoute.IV_INFUSION,
          "Loading builder did not apply time, amount and route inputs");
      require(captured.schedule.getDose(2).getAmount() == 125,
          "Editing the form changed previously captured inputs");
      findButton(dosing, "Build single").doClick();
      require(inputs.readSettings().schedule.getDoseCount() == 1,
          "Single builder did not replace active schedule");
      findButton(dosing, "Build repeated").doClick();
      require(inputs.readSettings().schedule.getDose(0).getAmount() == 80,
          "Repeated builder incorrectly retained the loading dose");

      Properties valid = inputs.save();
      schedule.setValueAt("unfinished, edit", 0, 1);
      Properties draft = inputs.snapshot();
      inputs.load(valid);
      inputs.restore(draft);
      require("unfinished, edit".equals(schedule.getValueAt(0, 1)),
          "Import rollback must preserve even invalid unfinished dose cells");
      inputs.load(valid);
      Properties invalid = inputs.save();
      invalid.setProperty("patient.weight", "NaN");
      expectInvalid(() -> inputs.load(invalid));
      invalid.setProperty("patient.weight", "70");
      invalid.setProperty("simulation.solver", "unknown solver");
      expectInvalid(() -> inputs.load(invalid));
      expectInvalid(() -> InputController.integer("1.5", "Patient count", 1, 1000));
      expectInvalid(() -> InputController.positive("Infinity", "Step"));

      PopulationPanel population = new PopulationPanel();
      Properties populationValues = new Properties();
      population.saveTo(populationValues);
      populationValues.setProperty("population.seed", "12345");
      populationValues.setProperty("population.count", "7");
      population.loadFrom(populationValues);
      Properties restored = new Properties();
      population.saveTo(restored);
      require(restored.equals(populationValues), "Population inputs did not roundtrip");
      populationValues.setProperty("population.mean", "NaN");
      expectInvalid(() -> population.loadFrom(populationValues));
      Properties afterInvalid = new Properties();
      population.saveTo(afterInvalid);
      require(afterInvalid.equals(restored), "Rejected population import changed the form");
    });
    SimulationService.Run run = new SimulationService().run(captured);
    require(run.times.size() > 3 && run.settings.effectSite,
        "Captured GUI configuration did not run through the backend");
    require(Double.isFinite(run.effects.get(run.effects.size() - 1)),
        "GUI-selected pharmacodynamics did not produce a finite response");
    System.out.println("Panel configuration, schedule actions, validation and backend integration passed.");
  }

  private static JTable findTable(Container parent) {
    for (Component component : parent.getComponents()) {
      if (component instanceof JTable) return (JTable) component;
      if (component instanceof Container) {
        JTable found = findTable((Container) component);
        if (found != null) return found;
      }
    }
    return null;
  }

  private static JButton findButton(Container parent, String text) {
    for (Component component : parent.getComponents()) {
      if (component instanceof JButton && text.equals(((JButton) component).getText())) {
        return (JButton) component;
      }
      if (component instanceof Container) {
        JButton found = findButton((Container) component, text);
        if (found != null) return found;
      }
    }
    return null;
  }

  private static void expectInvalid(Runnable operation) {
    try {
      operation.run();
      throw new AssertionError("Invalid input was accepted");
    } catch (IllegalArgumentException expected) {
      // Expected validation result.
    }
  }

  private static void require(boolean condition, String message) {
    if (!condition) throw new AssertionError(message);
  }
}
