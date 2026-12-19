package gui;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.table.AbstractTableModel;

public class ResultsPanel extends JPanel {
  private JTextArea summary;
  private JTable samples;
  private ConcentrationPlot concentration;
  private ConcentrationPlot effect;
  private JLabel title;
  private SimulationService.Run run;

  public ResultsPanel() { initialize(); }

  private void initialize() {
    setLayout(new BorderLayout(8, 8));
    setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    title = new JLabel("No completed individual simulation. Inputs may be edited independently of completed results.");
    add(title, BorderLayout.NORTH);
    JTabbedPane views = new JTabbedPane();
    concentration = new ConcentrationPlot();
    views.addTab("Concentration", concentration);
    effect = new ConcentrationPlot();
    views.addTab("Effect", effect);
    summary = new JTextArea();
    summary.setEditable(false);
    summary.setLineWrap(true);
    summary.setWrapStyleWord(true);
    views.addTab("Inputs and analysis", new JScrollPane(summary));
    samples = new JTable();
    samples.setFillsViewportHeight(true);
    samples.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    views.addTab("All samples", new JScrollPane(samples));
    add(views, BorderLayout.CENTER);
  }

  public void showRun(SimulationService.Run completed) {
    run = completed;
    title.setText("Completed " + java.time.LocalDateTime.now().withNano(0) + " — "
        + run.settings.modelType + " / " + run.settings.solverName + " / " + run.times.size() + " samples");
    summary.setText(run.summary);
    summary.setCaretPosition(0);
    concentration.setRun(run, false);
    effect.setRun(run, true);
    samples.setModel(new AbstractTableModel() {
      private final String[] columns = ResultsController.columns(completed);
      public int getRowCount() { return completed.times.size(); }
      public int getColumnCount() { return columns.length; }
      public String getColumnName(int column) { return columns[column]; }
      public Class<?> getColumnClass(int column) { return Double.class; }
      public Object getValueAt(int row, int column) { return ResultsController.value(completed, row, column); }
      public boolean isCellEditable(int row, int column) { return false; }
    });
    for (int column = 0; column < samples.getColumnCount(); column++) {
      samples.getColumnModel().getColumn(column).setPreferredWidth(155);
    }
  }

  public SimulationService.Run getRun() { return run; }
}
