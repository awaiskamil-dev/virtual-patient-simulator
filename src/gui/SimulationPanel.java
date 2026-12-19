package gui;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Properties;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import models.CompartmentModelType;

public class SimulationPanel extends JPanel {
  private JComboBox<CompartmentModelType> model;
  private JComboBox<String> solver;
  private JComboBox<String> effect;
  private JCheckBox effectSite;
  private JTextField step;
  private JTextField tolerance;
  private JTextField minStep;
  private JTextField maxStep;
  private JTextField followUp;
  private JTextField initialState;

  public SimulationPanel() {
    initialize();
  }

  private void initialize() {
    setLayout(new BorderLayout());
    setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    JPanel form = new JPanel(new GridBagLayout());
    GridBagConstraints c = new GridBagConstraints();
    c.insets = new Insets(6, 6, 6, 6);
    c.anchor = GridBagConstraints.WEST;
    c.fill = GridBagConstraints.HORIZONTAL;
    c.gridx = 0;
    c.gridy = 0;
    form.add(new JLabel("Compartment model"), c);
    model = new JComboBox<>(CompartmentModelType.values());
    c.gridx = 1;
    c.weightx = 1;
    form.add(model, c);
    c.gridx = 0;
    c.gridy = 1;
    form.add(new JLabel("Numerical solver"), c);
    solver = new JComboBox<>(new String[] {"Euler", "RK4", "RK45"});
    solver.setSelectedItem("RK4");
    c.gridx = 1;
    form.add(solver, c);
    c.gridx = 0;
    c.gridy = 2;
    form.add(new JLabel("Initial / fixed step (h)"), c);
    step = new JTextField("0.05", 14);
    c.gridx = 1;
    form.add(step, c);
    c.gridx = 0;
    c.gridy = 3;
    form.add(new JLabel("RK45 relative tolerance"), c);
    tolerance = new JTextField("0.000001", 14);
    c.gridx = 1;
    form.add(tolerance, c);
    c.gridx = 0;
    c.gridy = 4;
    form.add(new JLabel("RK45 minimum step (h)"), c);
    minStep = new JTextField("0.000001", 14);
    c.gridx = 1;
    form.add(minStep, c);
    c.gridx = 0;
    c.gridy = 5;
    form.add(new JLabel("RK45 maximum step (h)"), c);
    maxStep = new JTextField("0.5", 14);
    c.gridx = 1;
    form.add(maxStep, c);
    c.gridx = 0;
    c.gridy = 6;
    form.add(new JLabel("Follow-up after final administration ends (h)"), c);
    followUp = new JTextField("24", 14);
    c.gridx = 1;
    form.add(followUp, c);
    c.gridx = 0;
    c.gridy = 7;
    form.add(new JLabel("Initial amounts (mg), comma separated; blank = zero"), c);
    initialState = new JTextField("", 20);
    initialState.setToolTipText("One: central; two: central, peripheral; oral: gut, central, peripheral.");
    c.gridx = 1;
    form.add(initialState, c);
    c.gridx = 0;
    c.gridy = 8;
    form.add(new JLabel("Pharmacodynamic model"), c);
    effect = new JComboBox<>(new String[] {"Emax", "Linear", "None"});
    c.gridx = 1;
    form.add(effect, c);
    effectSite = new JCheckBox("Use effect-site concentration (initial Ce = 0 mg/L)");
    c.gridx = 0;
    c.gridy = 9;
    c.gridwidth = 2;
    form.add(effectSite, c);
    c.gridy = 10;
    form.add(new JLabel("Initial state order: central; central, peripheral; or gut, central, peripheral."), c);
    c.gridy = 11;
    form.add(new JLabel("Simulation starts at 0 h. Oral doses require the oral two-compartment model."), c);
    c.gridy = 12;
    c.weighty = 1;
    form.add(new JPanel(), c);
    add(form, BorderLayout.CENTER);
    solver.addActionListener(e -> updateSolverFields());
    updateSolverFields();
  }

  private void updateSolverFields() {
    boolean adaptive = "RK45".equals(solver.getSelectedItem());
    tolerance.setEnabled(adaptive);
    minStep.setEnabled(adaptive);
    maxStep.setEnabled(adaptive);
  }

  public void readInto(SimulationService.Settings s) {
    s.modelType = (CompartmentModelType) model.getSelectedItem();
    s.solverName = (String) solver.getSelectedItem();
    s.effectName = (String) effect.getSelectedItem();
    s.effectSite = effectSite.isSelected();
    s.step = InputController.positive(step.getText(), "Step");
    s.tolerance = InputController.positive(tolerance.getText(), "Tolerance");
    s.minStep = InputController.positive(minStep.getText(), "Minimum step");
    s.maxStep = InputController.positive(maxStep.getText(), "Maximum step");
    if (s.maxStep < s.minStep) {
      throw new IllegalArgumentException("Maximum step must be at least the minimum step.");
    }
    s.followUp = InputController.number(followUp.getText(), "Follow-up");
    if (s.followUp < 0) {
      throw new IllegalArgumentException("Follow-up cannot be negative.");
    }
    String text = initialState.getText().trim();
    if (!text.isEmpty()) {
      String[] parts = text.split(",", -1);
      s.initialState = new double[parts.length];
      for (int i = 0; i < parts.length; i++) {
        s.initialState[i] = InputController.number(parts[i], "Initial amount " + (i + 1));
        if (s.initialState[i] < 0) {
          throw new IllegalArgumentException("Initial amounts cannot be negative.");
        }
      }
    }
  }

  public void save(Properties p) {
    p.setProperty("simulation.model", model.getSelectedItem().toString());
    p.setProperty("simulation.solver", solver.getSelectedItem().toString());
    p.setProperty("simulation.effect", effect.getSelectedItem().toString());
    p.setProperty("simulation.effectSite", Boolean.toString(effectSite.isSelected()));
    p.setProperty("simulation.step", step.getText());
    p.setProperty("simulation.tolerance", tolerance.getText());
    p.setProperty("simulation.minStep", minStep.getText());
    p.setProperty("simulation.maxStep", maxStep.getText());
    p.setProperty("simulation.followUp", followUp.getText());
    p.setProperty("simulation.initialState", initialState.getText());
  }

  public void load(Properties p) {
    model.setSelectedItem(CompartmentModelType.valueOf(p.getProperty("simulation.model")));
    InputController.select(solver, p.getProperty("simulation.solver"));
    InputController.select(effect, p.getProperty("simulation.effect"));
    String enabled = p.getProperty("simulation.effectSite");
    if (!"true".equals(enabled) && !"false".equals(enabled)) {
      throw new IllegalArgumentException("Effect-site setting must be true or false.");
    }
    effectSite.setSelected(Boolean.parseBoolean(enabled));
    step.setText(p.getProperty("simulation.step"));
    tolerance.setText(p.getProperty("simulation.tolerance"));
    minStep.setText(p.getProperty("simulation.minStep"));
    maxStep.setText(p.getProperty("simulation.maxStep"));
    followUp.setText(p.getProperty("simulation.followUp"));
    initialState.setText(p.getProperty("simulation.initialState", ""));
  }
}
