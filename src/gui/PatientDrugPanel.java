package gui;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.Properties;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import models.Drug;
import models.Patient;

public class PatientDrugPanel extends JPanel {
  private JTextField weight;
  private JTextField etaCl;
  private JTextField etaV;
  private JTextField bioavailability;
  private JTextField ka;
  private JTextField clearance;
  private JTextField volume;
  private JTextField k12;
  private JTextField k21;
  private JTextField low;
  private JTextField high;
  private JTextField target;
  private JTextField baseline;
  private JTextField emax;
  private JTextField ec50;
  private JTextField gamma;
  private JTextField ke0;
  private JTextField slope;

  public PatientDrugPanel() {
    initialize();
  }

  private void initialize() {
    setLayout(new BorderLayout(10, 10));
    setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    JLabel note = new JLabel("Illustrative parameters only. Units: mg, L, hours; standard patient weight: 70 kg.");
    add(note, BorderLayout.NORTH);
    JPanel groups = new JPanel(new GridLayout(1, 3, 12, 0));
    groups.add(patientFields());
    groups.add(drugFields());
    groups.add(effectFields());
    add(groups, BorderLayout.CENTER);
  }

  private JPanel patientFields() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBorder(BorderFactory.createTitledBorder("Patient"));
    GridBagConstraints c = new GridBagConstraints();
    c.insets = new Insets(5, 5, 5, 5);
    c.anchor = GridBagConstraints.WEST;
    c.fill = GridBagConstraints.HORIZONTAL;
    c.gridy = 0;
    c.weightx = 1;
    panel.add(new JLabel("Weight (kg)"), c);
    weight = new JTextField("70", 12);
    c.gridy = 1;
    panel.add(weight, c);
    c.gridy = 2;
    c.weightx = 1;
    panel.add(new JLabel("Clearance eta (log scale)"), c);
    etaCl = new JTextField("0", 12);
    c.gridy = 3;
    panel.add(etaCl, c);
    c.gridy = 4;
    c.weightx = 1;
    panel.add(new JLabel("Volume eta (log scale)"), c);
    etaV = new JTextField("0", 12);
    c.gridy = 5;
    panel.add(etaV, c);
    c.gridy = 6;
    c.weighty = 1;
    panel.add(new JPanel(), c);
    return panel;
  }

  private JPanel drugFields() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBorder(BorderFactory.createTitledBorder("Pharmacokinetics and target"));
    GridBagConstraints c = new GridBagConstraints();
    c.insets = new Insets(5, 5, 5, 5);
    c.anchor = GridBagConstraints.WEST;
    c.fill = GridBagConstraints.HORIZONTAL;
    c.gridy = 0;
    c.weightx = 1;
    panel.add(new JLabel("Bioavailability F (0–1)"), c);
    bioavailability = new JTextField("0.8", 12);
    c.gridy = 1;
    panel.add(bioavailability, c);
    c.gridy = 2;
    c.weightx = 1;
    panel.add(new JLabel("Absorption ka (1/h)"), c);
    ka = new JTextField("1.2", 12);
    c.gridy = 3;
    panel.add(ka, c);
    c.gridy = 4;
    c.weightx = 1;
    panel.add(new JLabel("Standard clearance (L/h)"), c);
    clearance = new JTextField("4", 12);
    c.gridy = 5;
    panel.add(clearance, c);
    c.gridy = 6;
    c.weightx = 1;
    panel.add(new JLabel("Standard central volume (L)"), c);
    volume = new JTextField("40", 12);
    c.gridy = 7;
    panel.add(volume, c);
    c.gridy = 8;
    c.weightx = 1;
    panel.add(new JLabel("Transfer k12 (1/h)"), c);
    k12 = new JTextField("0.3", 12);
    c.gridy = 9;
    panel.add(k12, c);
    c.gridy = 10;
    c.weightx = 1;
    panel.add(new JLabel("Transfer k21 (1/h)"), c);
    k21 = new JTextField("0.2", 12);
    c.gridy = 11;
    panel.add(k21, c);
    c.gridy = 12;
    c.weightx = 1;
    panel.add(new JLabel("Window lower bound (mg/L)"), c);
    low = new JTextField("1", 12);
    c.gridy = 13;
    panel.add(low, c);
    c.gridy = 14;
    c.weightx = 1;
    panel.add(new JLabel("Window upper bound (mg/L)"), c);
    high = new JTextField("5", 12);
    c.gridy = 15;
    panel.add(high, c);
    c.gridy = 16;
    c.weightx = 1;
    panel.add(new JLabel("Target concentration (mg/L)"), c);
    target = new JTextField("2", 12);
    c.gridy = 17;
    panel.add(target, c);
    c.gridy = 18;
    c.weighty = 1;
    panel.add(new JPanel(), c);
    return panel;
  }

  private JPanel effectFields() {
    JPanel panel = new JPanel(new GridBagLayout());
    panel.setBorder(BorderFactory.createTitledBorder("Pharmacodynamics"));
    GridBagConstraints c = new GridBagConstraints();
    c.insets = new Insets(5, 5, 5, 5);
    c.anchor = GridBagConstraints.WEST;
    c.fill = GridBagConstraints.HORIZONTAL;
    c.gridy = 0;
    c.weightx = 1;
    panel.add(new JLabel("Baseline E0 (effect units)"), c);
    baseline = new JTextField("0", 12);
    c.gridy = 1;
    panel.add(baseline, c);
    c.gridy = 2;
    c.weightx = 1;
    panel.add(new JLabel("Maximum increase (effect units)"), c);
    emax = new JTextField("100", 12);
    c.gridy = 3;
    panel.add(emax, c);
    c.gridy = 4;
    c.weightx = 1;
    panel.add(new JLabel("EC50 (mg/L)"), c);
    ec50 = new JTextField("2", 12);
    c.gridy = 5;
    panel.add(ec50, c);
    c.gridy = 6;
    c.weightx = 1;
    panel.add(new JLabel("Hill coefficient (unitless)"), c);
    gamma = new JTextField("1", 12);
    c.gridy = 7;
    panel.add(gamma, c);
    c.gridy = 8;
    c.weightx = 1;
    panel.add(new JLabel("Effect-site ke0 (1/h)"), c);
    ke0 = new JTextField("0.5", 12);
    c.gridy = 9;
    panel.add(ke0, c);
    c.gridy = 10;
    c.weightx = 1;
    panel.add(new JLabel("Linear slope (effect units per mg/L)"), c);
    slope = new JTextField("10", 12);
    c.gridy = 11;
    panel.add(slope, c);
    c.gridy = 12;
    c.weighty = 1;
    panel.add(new JPanel(), c);
    return panel;
  }

  public Patient readPatient() {
    return new Patient(InputController.positive(weight.getText(), "Weight"),
        InputController.number(etaCl.getText(), "Clearance eta"),
        InputController.number(etaV.getText(), "Volume eta"));
  }

  public Drug readDrug() {
    return new Drug(
        InputController.number(bioavailability.getText(), "Bioavailability F (0–1)"),
        InputController.number(ka.getText(), "Absorption ka (1/h)"),
        InputController.number(clearance.getText(), "Standard clearance (L/h)"),
        InputController.number(volume.getText(), "Standard central volume (L)"),
        InputController.number(k12.getText(), "Transfer k12 (1/h)"),
        InputController.number(k21.getText(), "Transfer k21 (1/h)"),
        InputController.number(low.getText(), "Window lower bound (mg/L)"),
        InputController.number(high.getText(), "Window upper bound (mg/L)"),
        InputController.number(target.getText(), "Target concentration (mg/L)"),
        InputController.number(baseline.getText(), "Baseline E0 (effect units)"),
        InputController.number(emax.getText(), "Maximum increase (effect units)"),
        InputController.number(ec50.getText(), "EC50 (mg/L)"),
        InputController.number(gamma.getText(), "Hill coefficient (unitless)"),
        InputController.number(ke0.getText(), "Effect-site ke0 (1/h)"),
        InputController.number(slope.getText(), "Linear slope (effect units per mg/L)"));
  }

  public void save(Properties p) {
    p.setProperty("patient.weight", weight.getText());
    p.setProperty("patient.etaCl", etaCl.getText());
    p.setProperty("patient.etaV", etaV.getText());
    p.setProperty("drug.f", bioavailability.getText());
    p.setProperty("drug.ka", ka.getText());
    p.setProperty("drug.cl", clearance.getText());
    p.setProperty("drug.v", volume.getText());
    p.setProperty("drug.k12", k12.getText());
    p.setProperty("drug.k21", k21.getText());
    p.setProperty("drug.low", low.getText());
    p.setProperty("drug.high", high.getText());
    p.setProperty("drug.target", target.getText());
    p.setProperty("drug.e0", baseline.getText());
    p.setProperty("drug.emax", emax.getText());
    p.setProperty("drug.ec50", ec50.getText());
    p.setProperty("drug.gamma", gamma.getText());
    p.setProperty("drug.ke0", ke0.getText());
    p.setProperty("drug.slope", slope.getText());
  }

  public void load(Properties p) {
    weight.setText(p.getProperty("patient.weight", "70"));
    etaCl.setText(p.getProperty("patient.etaCl", "0"));
    etaV.setText(p.getProperty("patient.etaV", "0"));
    bioavailability.setText(p.getProperty("drug.f", "0.8"));
    ka.setText(p.getProperty("drug.ka", "1.2"));
    clearance.setText(p.getProperty("drug.cl", "4"));
    volume.setText(p.getProperty("drug.v", "40"));
    k12.setText(p.getProperty("drug.k12", "0.3"));
    k21.setText(p.getProperty("drug.k21", "0.2"));
    low.setText(p.getProperty("drug.low", "1"));
    high.setText(p.getProperty("drug.high", "5"));
    target.setText(p.getProperty("drug.target", "2"));
    baseline.setText(p.getProperty("drug.e0", "0"));
    emax.setText(p.getProperty("drug.emax", "100"));
    ec50.setText(p.getProperty("drug.ec50", "2"));
    gamma.setText(p.getProperty("drug.gamma", "1"));
    ke0.setText(p.getProperty("drug.ke0", "0.5"));
    slope.setText(p.getProperty("drug.slope", "10"));
  }
}
