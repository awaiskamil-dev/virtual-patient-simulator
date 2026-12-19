package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Properties;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.DefaultCellEditor;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import models.AdministrationRoute;
import models.Dose;
import simulation.DosingSchedule;

public class DosingPanel extends JPanel {
  private JComboBox<AdministrationRoute> route;
  private JTextField amount;
  private JTextField loading;
  private JTextField start;
  private JTextField interval;
  private JTextField count;
  private JTextField duration;
  private JTextField minDose;
  private JTextField maxDose;
  private JTextField increment;
  private JTable table;
  private DefaultTableModel rows;
  private JLabel calculation;
  private JButton targetButton;
  private JButton searchButton;

  public DosingPanel() {
    initialize();
  }

  private void initialize() {
    setLayout(new BorderLayout(8, 8));
    setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    JPanel top = new JPanel(new BorderLayout());
    JPanel form = new JPanel(new GridBagLayout());
    form.setBorder(BorderFactory.createTitledBorder("Schedule generator — build to replace the table below"));
    GridBagConstraints c = new GridBagConstraints();
    c.insets = new Insets(4, 5, 4, 5);
    c.fill = GridBagConstraints.HORIZONTAL;
    c.anchor = GridBagConstraints.WEST;
    c.gridx = 0;
    c.gridy = 0;
    form.add(new JLabel("Route"), c);
    route = new JComboBox<>(AdministrationRoute.values());
    c.gridx = 1;
    form.add(route, c);
    c.gridx = 2;
    form.add(new JLabel("Dose / maintenance (mg)"), c);
    amount = new JTextField("100", 9);
    c.gridx = 3;
    form.add(amount, c);
    c.gridx = 0;
    c.gridy = 1;
    form.add(new JLabel("Loading dose (mg)"), c);
    loading = new JTextField("100", 9);
    c.gridx = 1;
    form.add(loading, c);
    c.gridx = 2;
    form.add(new JLabel("First dose time (h)"), c);
    start = new JTextField("0", 9);
    c.gridx = 3;
    form.add(start, c);
    c.gridx = 0;
    c.gridy = 2;
    form.add(new JLabel("Generator interval (h)"), c);
    interval = new JTextField("8", 9);
    c.gridx = 1;
    form.add(interval, c);
    c.gridx = 2;
    form.add(new JLabel("Number of doses (includes loading)"), c);
    count = new JTextField("3", 9);
    c.gridx = 3;
    form.add(count, c);
    c.gridx = 0;
    c.gridy = 3;
    form.add(new JLabel("Infusion duration (h)"), c);
    duration = new JTextField("1", 9);
    c.gridx = 1;
    form.add(duration, c);
    JPanel builders = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JButton single = new JButton("Build single");
    builders.add(single);
    JButton repeated = new JButton("Build repeated");
    builders.add(repeated);
    JButton withLoading = new JButton("Build loading + maintenance");
    builders.add(withLoading);
    top.add(form, BorderLayout.CENTER);
    top.add(builders, BorderLayout.SOUTH);
    add(top, BorderLayout.NORTH);

    JPanel schedule = new JPanel(new BorderLayout(5, 5));
    schedule.setBorder(BorderFactory.createTitledBorder("Active schedule — editable; mixed routes and overlapping infusions allowed"));
    rows = new DefaultTableModel(new Object[] {"Time (h)", "Amount (mg)", "Route", "Infusion duration (h)"}, 0);
    rows.addRow(new Object[] {0.0, 100.0, AdministrationRoute.IV_BOLUS, 0.0});
    table = new JTable(rows);
    table.setFillsViewportHeight(true);
    table.getColumnModel().getColumn(2).setCellEditor(
        new DefaultCellEditor(new JComboBox<>(AdministrationRoute.values())));
    JScrollPane scheduleScroll = new JScrollPane(table);
    scheduleScroll.setPreferredSize(new java.awt.Dimension(700, 180));
    schedule.add(scheduleScroll, BorderLayout.CENTER);
    JPanel edits = new JPanel(new FlowLayout(FlowLayout.LEFT));
    JButton add = new JButton("Add dose");
    edits.add(add);
    JButton remove = new JButton("Remove selected");
    edits.add(remove);
    edits.add(new JLabel("Only this table is simulated. Non-infusion durations must be 0."));
    schedule.add(edits, BorderLayout.SOUTH);
    add(schedule, BorderLayout.CENTER);

    JPanel calculator = new JPanel(new BorderLayout(5, 5));
    calculator.setBorder(BorderFactory.createTitledBorder("Backend dose calculations — update generator values, then build a schedule"));
    JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
    targetButton = new JButton("Calculate target doses");
    search.add(targetButton);
    search.add(new JLabel("Search min / max / increment (mg)"));
    minDose = new JTextField("20", 5);
    search.add(minDose);
    maxDose = new JTextField("200", 5);
    search.add(maxDose);
    increment = new JTextField("10", 5);
    search.add(increment);
    searchButton = new JButton("Find suitable dose");
    search.add(searchButton);
    calculation = new JLabel("Search uses a repeated regimen from 0 h, zero initial amounts, and the generator interval/count.");
    calculator.add(search, BorderLayout.NORTH);
    calculator.add(calculation, BorderLayout.CENTER);
    calculator.add(new JLabel("Search supports one-compartment IV or oral two-compartment oral dosing. It ranks time in the window."), BorderLayout.SOUTH);
    add(calculator, BorderLayout.SOUTH);
    single.addActionListener(e -> build("single"));
    repeated.addActionListener(e -> build("repeated"));
    withLoading.addActionListener(e -> build("loading"));
    add.addActionListener(e -> rows.addRow(new Object[] {0.0, 100.0, AdministrationRoute.IV_BOLUS, 0.0}));
    remove.addActionListener(e -> removeSelected());
    route.addActionListener(e -> duration.setEnabled(getRoute() == AdministrationRoute.IV_INFUSION));
    duration.setEnabled(false);
  }

  private void removeSelected() {
    int[] selected = table.getSelectedRows();
    for (int i = selected.length - 1; i >= 0; i--) {
      rows.removeRow(selected[i]);
    }
  }

  private void build(String kind) {
    try {
      DosingSchedule generated = new DosingSchedule();
      double dose = InputController.positive(amount.getText(), "Dose amount");
      if (kind.equals("single")) {
        generated.addDose(new Dose(dose, 0, getRoute(), getDuration()));
      } else if (kind.equals("loading")) {
        generated.addLoadingDoseSchedule(InputController.positive(loading.getText(), "Loading dose"),
            dose, getInterval(), getCount(), getRoute(), getDuration());
      } else {
        generated.addRegularDoses(dose, getInterval(), getCount(), getRoute(), getDuration());
      }
      double first = InputController.number(start.getText(), "First dose time");
      DosingSchedule shifted = new DosingSchedule();
      for (Dose d : generated.getDoses()) {
        shifted.addDose(new Dose(d.getAmount(), d.getAdministrationTime() + first,
            d.getRoute(), d.getInfusionDuration()));
      }
      showSchedule(shifted);
      calculation.setText("Built " + shifted.getDoseCount() + " dose(s). The table is ready to simulate.");
    } catch (RuntimeException ex) {
      JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid schedule", JOptionPane.ERROR_MESSAGE);
    }
  }

  private void showSchedule(DosingSchedule schedule) {
    if (table.isEditing()) {
      table.getCellEditor().cancelCellEditing();
    }
    rows.setRowCount(0);
    for (Dose d : schedule.getDoses()) {
      rows.addRow(new Object[] {d.getAdministrationTime(), d.getAmount(),
          d.getRoute(), d.getInfusionDuration()});
    }
  }

  public DosingSchedule readSchedule() {
    if (table.isEditing() && !table.getCellEditor().stopCellEditing()) {
      throw new IllegalArgumentException("Finish editing the dose table first.");
    }
    if (rows.getRowCount() == 0 || rows.getRowCount() > 10000) {
      throw new IllegalArgumentException("Enter between 1 and 10,000 doses.");
    }
    DosingSchedule schedule = new DosingSchedule();
    for (int i = 0; i < rows.getRowCount(); i++) {
      String label = "Dose row " + (i + 1);
      schedule.addDose(new Dose(InputController.number(value(i, 1), label + " amount"),
          InputController.number(value(i, 0), label + " time"),
          AdministrationRoute.valueOf(value(i, 2)),
          InputController.number(value(i, 3), label + " infusion duration")));
    }
    return schedule;
  }

  private String value(int row, int column) {
    Object value = rows.getValueAt(row, column);
    return value == null ? "" : value.toString();
  }

  public AdministrationRoute getRoute() { return (AdministrationRoute) route.getSelectedItem(); }
  public double getInterval() { return InputController.positive(interval.getText(), "Interval"); }
  public int getCount() { return InputController.integer(count.getText(), "Dose count", 1, 10000); }
  public double getDuration() {
    return getRoute() == AdministrationRoute.IV_INFUSION
        ? InputController.positive(duration.getText(), "Infusion duration") : 0;
  }
  public double getMinDose() { return InputController.positive(minDose.getText(), "Minimum dose"); }
  public double getMaxDose() { return InputController.positive(maxDose.getText(), "Maximum dose"); }
  public double getIncrement() { return InputController.positive(increment.getText(), "Dose increment"); }

  public void onTarget(Runnable action) { targetButton.addActionListener(e -> action.run()); }
  public void onSearch(Runnable action) { searchButton.addActionListener(e -> action.run()); }
  public void setBusy(boolean busy) { targetButton.setEnabled(!busy); searchButton.setEnabled(!busy); }
  public void showTargetDoses(double[] doses) {
    loading.setText(Double.toString(doses[0]));
    amount.setText(Double.toString(doses[1]));
    calculation.setText("Target loading: " + doses[0] + " mg; maintenance: " + doses[1] + " mg. Build to apply.");
  }
  public void showSuitableDose(double dose) {
    amount.setText(Double.toString(dose));
    calculation.setText("Backend search selected " + dose + " mg. Build repeated to apply; review the resulting profile.");
  }

  public void save(Properties p) {
    if (table.isEditing()) { table.getCellEditor().stopCellEditing(); }
    p.setProperty("dosing.route", getRoute().name());
    p.setProperty("dosing.amount", amount.getText());
    p.setProperty("dosing.loading", loading.getText());
    p.setProperty("dosing.start", start.getText());
    p.setProperty("dosing.interval", interval.getText());
    p.setProperty("dosing.count", count.getText());
    p.setProperty("dosing.duration", duration.getText());
    p.setProperty("dosing.min", minDose.getText());
    p.setProperty("dosing.max", maxDose.getText());
    p.setProperty("dosing.increment", increment.getText());
    p.setProperty("schedule.count", Integer.toString(rows.getRowCount()));
    for (int i = 0; i < rows.getRowCount(); i++) {
      p.setProperty("schedule." + i, value(i, 0) + "," + value(i, 1)
          + "," + value(i, 2) + "," + value(i, 3));
    }
  }

  public void saveDraft(Properties p) {
    for (int i = 0; i < rows.getRowCount(); i++) {
      // Preserve unfinished edits separately from the saved configuration format.
      for (int column = 0; column < 4; column++) {
        p.setProperty("draft." + i + "." + column, value(i, column));
      }
    }
  }

  public void load(Properties p) {
    DosingSchedule schedule = new DosingSchedule();
    int size = InputController.integer(p.getProperty("schedule.count"), "Schedule count", 1, 10000);
    for (int i = 0; i < size; i++) {
      String[] values = p.getProperty("schedule." + i, "").split(",", -1);
      if (values.length != 4) { throw new IllegalArgumentException("Invalid saved dose row " + i); }
      schedule.addDose(new Dose(InputController.number(values[1], "Saved amount"),
          InputController.number(values[0], "Saved time"), AdministrationRoute.valueOf(values[2]),
          InputController.number(values[3], "Saved duration")));
    }
    restoreFields(p);
    showSchedule(schedule);
  }

  public void restore(Properties p) {
    restoreFields(p);
    if (table.isEditing()) { table.getCellEditor().cancelCellEditing(); }
    rows.setRowCount(0);
    int size = Integer.parseInt(p.getProperty("schedule.count"));
    for (int i = 0; i < size; i++) {
      rows.addRow(new Object[] {p.getProperty("draft." + i + ".0"),
          p.getProperty("draft." + i + ".1"), p.getProperty("draft." + i + ".2"),
          p.getProperty("draft." + i + ".3")});
    }
  }

  private void restoreFields(Properties p) {
    route.setSelectedItem(AdministrationRoute.valueOf(p.getProperty("dosing.route")));
    amount.setText(p.getProperty("dosing.amount"));
    loading.setText(p.getProperty("dosing.loading"));
    start.setText(p.getProperty("dosing.start"));
    interval.setText(p.getProperty("dosing.interval"));
    count.setText(p.getProperty("dosing.count"));
    duration.setText(p.getProperty("dosing.duration"));
    minDose.setText(p.getProperty("dosing.min"));
    maxDose.setText(p.getProperty("dosing.max"));
    increment.setText(p.getProperty("dosing.increment"));
  }
}
