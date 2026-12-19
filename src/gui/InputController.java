package gui;

import java.util.Properties;
import javax.swing.JComboBox;

/** Reads form values on the event dispatch thread before work starts. */
public class InputController {
  private final PatientDrugPanel patient;
  private final DosingPanel dosing;
  private final SimulationPanel simulation;

  public InputController(PatientDrugPanel patient, DosingPanel dosing, SimulationPanel simulation) {
    this.patient = patient;
    this.dosing = dosing;
    this.simulation = simulation;
  }

  public SimulationService.Settings readSettings() {
    SimulationService.Settings settings = new SimulationService.Settings();
    settings.patient = patient.readPatient();
    settings.drug = patient.readDrug();
    settings.schedule = dosing.readSchedule();
    settings.interval = dosing.getInterval();
    simulation.readInto(settings);
    return settings;
  }

  public Properties save() {
    Properties p = new Properties();
    patient.save(p);
    dosing.save(p);
    simulation.save(p);
    return p;
  }

  public Properties snapshot() {
    Properties p = save();
    dosing.saveDraft(p);
    return p;
  }

  public void load(Properties p) {
    patient.load(p);
    dosing.load(p);
    simulation.load(p);
    new SimulationService().validate(readSettings());
  }

  public void restore(Properties p) {
    patient.load(p);
    dosing.restore(p);
    simulation.load(p);
  }

  public static double number(String text, String name) {
    try {
      double value = Double.parseDouble(text.trim());
      if (Double.isFinite(value)) { return value; }
    } catch (RuntimeException ex) {
      // Present the field name rather than a parser exception.
    }
    throw new IllegalArgumentException(name + " must be a finite number.");
  }

  public static double positive(String text, String name) {
    double value = number(text, name);
    if (value <= 0) { throw new IllegalArgumentException(name + " must be greater than zero."); }
    return value;
  }

  public static int integer(String text, String name, int min, int max) {
    double value = number(text, name);
    if (value != Math.rint(value) || value < min || value > max) {
      throw new IllegalArgumentException(name + " must be a whole number from " + min + " to " + max + ".");
    }
    return (int) value;
  }

  public static void select(JComboBox<String> box, String value) {
    for (int i = 0; i < box.getItemCount(); i++) {
      if (box.getItemAt(i).equals(value)) { box.setSelectedIndex(i); return; }
    }
    throw new IllegalArgumentException("Unknown saved option: " + value);
  }
}
