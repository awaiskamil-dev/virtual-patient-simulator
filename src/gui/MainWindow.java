package gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.Callable;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;

public class MainWindow extends JFrame {
  private PatientDrugPanel patient;
  private DosingPanel dosing;
  private SimulationPanel simulation;
  private ResultsPanel results;
  private PopulationPanel population;
  private InputController input;
  private JTabbedPane tabs;
  private JButton runButton;
  private JButton cancelButton;
  private JButton openButton;
  private JButton saveButton;
  private JButton csvButton;
  private JButton reportButton;
  private JLabel status;
  private JProgressBar progress;
  private SwingWorker<?, ?> worker;

  public MainWindow() {
    initialize();
  }

  private void initialize() {
    setTitle("Virtual Patient Simulator");
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setMinimumSize(new Dimension(900, 620));
    setSize(1180, 850);
    setLocationByPlatform(true);
    JPanel content = new JPanel(new BorderLayout(8, 8));
    content.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
    setContentPane(content);

    JPanel header = new JPanel(new BorderLayout(5, 5));
    header.add(new JLabel("Virtual Patient Simulator — illustrative defaults for learning and model exploration"), BorderLayout.NORTH);
    JPanel files = new JPanel(new FlowLayout(FlowLayout.LEFT));
    openButton = new JButton("Open configuration…");
    files.add(openButton);
    saveButton = new JButton("Save configuration…");
    files.add(saveButton);
    csvButton = new JButton("Export individual CSV…");
    csvButton.setEnabled(false);
    files.add(csvButton);
    reportButton = new JButton("Export individual report…");
    reportButton.setEnabled(false);
    files.add(reportButton);
    header.add(files, BorderLayout.CENTER);
    content.add(header, BorderLayout.NORTH);

    tabs = new JTabbedPane();
    patient = new PatientDrugPanel();
    tabs.addTab("1  Patient and drug", new JScrollPane(patient));
    dosing = new DosingPanel();
    tabs.addTab("2  Dosing", new JScrollPane(dosing));
    simulation = new SimulationPanel();
    tabs.addTab("3  Model and simulation", new JScrollPane(simulation));
    results = new ResultsPanel();
    tabs.addTab("4  Individual results", results);
    input = new InputController(patient, dosing, simulation);
    population = new PopulationPanel(input::readSettings);
    tabs.addTab("5  Virtual population", population);
    content.add(tabs, BorderLayout.CENTER);

    JPanel footer = new JPanel(new BorderLayout(8, 8));
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
    runButton = new JButton("Run individual simulation");
    actions.add(runButton);
    cancelButton = new JButton("Cancel current task");
    cancelButton.setEnabled(false);
    actions.add(cancelButton);
    progress = new JProgressBar();
    progress.setPreferredSize(new Dimension(180, 20));
    actions.add(progress);
    footer.add(actions, BorderLayout.NORTH);
    status = new JLabel("Ready. Edit inputs, build a dose schedule, then run. Population has separate run controls.");
    footer.add(status, BorderLayout.SOUTH);
    content.add(footer, BorderLayout.SOUTH);

    runButton.addActionListener(e -> runIndividual());
    cancelButton.addActionListener(e -> cancelTask());
    openButton.addActionListener(e -> openConfiguration());
    saveButton.addActionListener(e -> saveConfiguration());
    csvButton.addActionListener(e -> exportResult(true));
    reportButton.addActionListener(e -> exportResult(false));
    dosing.onTarget(this::calculateTarget);
    dosing.onSearch(this::searchDose);
    addWindowListener(new WindowAdapter() {
      @Override public void windowClosed(WindowEvent event) {
        cancelTask();
        population.cancelWork();
      }
    });
  }

  private void runIndividual() {
    try {
      SimulationService.Settings settings = input.readSettings();
      startTask("Running individual simulation…", () -> new SimulationService().run(settings), result -> {
        results.showRun(result);
        tabs.setSelectedIndex(3);
        status.setText("Completed individual simulation. Results and exports retain the inputs used for this run.");
      });
    } catch (RuntimeException ex) { showError(ex); }
  }

  private void calculateTarget() {
    try {
      double[] doses = new SimulationService().calculateTargetDoses(patient.readPatient(),
          patient.readDrug(), dosing.getRoute(), dosing.getInterval());
      dosing.showTargetDoses(doses);
      status.setText("Target doses calculated. Build a schedule to use the generator values.");
    } catch (RuntimeException ex) { showError(ex); }
  }

  private void searchDose() {
    try {
      SimulationService.Settings settings = input.readSettings();
      double min = dosing.getMinDose();
      double max = dosing.getMaxDose();
      double increment = dosing.getIncrement();
      models.AdministrationRoute route = dosing.getRoute();
      double interval = dosing.getInterval();
      int count = dosing.getCount();
      double duration = dosing.getDuration();
      startTask("Searching doses with the backend repeated-regimen model…",
          () -> new SimulationService().findSuitableDose(settings, min, max, increment,
              route, interval, count, duration), dose -> {
            dosing.showSuitableDose(dose);
            status.setText("Dose search complete. Build a repeated schedule to apply its result.");
          });
    } catch (RuntimeException ex) { showError(ex); }
  }

  private void saveConfiguration() {
    try {
      new SimulationService().validate(input.readSettings());
      Properties values = input.save();
      population.saveTo(values);
      Path path = choosePath(true, "properties", "Simulator configuration");
      if (path == null) { return; }
      startTask("Saving configuration…", () -> {
        WorkspaceFiles.saveConfiguration(path, values);
        return path;
      }, saved -> status.setText("Saved configuration: " + saved));
    } catch (RuntimeException ex) { showError(ex); }
  }

  private void openConfiguration() {
    Path path = choosePath(false, "properties", "Simulator configuration");
    if (path == null) { return; }
    startTask("Opening configuration…", () -> WorkspaceFiles.loadConfiguration(path), values -> {
      Properties previous = input.snapshot();
      population.saveTo(previous);
      try {
        input.load(values);
        population.loadFrom(values);
        status.setText("Opened configuration: " + path + ". Completed results retain their previous inputs.");
      } catch (RuntimeException ex) {
        input.restore(previous);
        population.restoreFrom(previous);
        throw ex;
      }
    });
  }

  private void exportResult(boolean csv) {
    SimulationService.Run completed = results.getRun();
    if (completed == null) { return; }
    Path path = choosePath(true, csv ? "csv" : "txt", csv ? "Simulation CSV" : "Simulation report");
    if (path == null) { return; }
    startTask("Exporting completed individual result…", () -> {
      if (csv) { ResultsController.exportCsv(path, completed); }
      else { WorkspaceFiles.writeReport(path, completed.summary); }
      return path;
    }, saved -> status.setText("Exported completed individual result: " + saved));
  }

  private Path choosePath(boolean save, String extension, String description) {
    JFileChooser chooser = new JFileChooser();
    chooser.setFileFilter(new FileNameExtensionFilter(description + " (*." + extension + ")", extension));
    int choice = save ? chooser.showSaveDialog(this) : chooser.showOpenDialog(this);
    if (choice != JFileChooser.APPROVE_OPTION) { return null; }
    Path path = chooser.getSelectedFile().toPath();
    if (save && !path.getFileName().toString().contains(".")) {
      path = path.resolveSibling(path.getFileName() + "." + extension);
    }
    if (save && Files.exists(path) && JOptionPane.showConfirmDialog(this,
        "Replace " + path.getFileName() + "?", "Replace file", JOptionPane.YES_NO_OPTION)
        != JOptionPane.YES_OPTION) { return null; }
    return path;
  }

  private <T> void startTask(String message, Callable<T> task, Consumer<T> completed) {
    if (worker != null) { return; }
    setBusy(true);
    status.setText(message);
    worker = new SwingWorker<T, Void>() {
      @Override protected T doInBackground() throws Exception { return task.call(); }
      @Override protected void done() {
        try {
          if (isCancelled()) { status.setText("Task cancelled. Previous completed results are retained."); }
          else { completed.accept(get()); }
        } catch (CancellationException ex) {
          status.setText("Task cancelled. Previous completed results are retained.");
        } catch (InterruptedException ex) {
          Thread.currentThread().interrupt();
          status.setText("Task interrupted.");
        } catch (ExecutionException ex) {
          showError(ex.getCause());
        } catch (RuntimeException ex) {
          showError(ex);
        } finally {
          worker = null;
          setBusy(false);
        }
      }
    };
    worker.execute();
  }

  private void setBusy(boolean busy) {
    runButton.setEnabled(!busy);
    openButton.setEnabled(!busy);
    saveButton.setEnabled(!busy);
    cancelButton.setEnabled(busy);
    csvButton.setEnabled(!busy && results.getRun() != null);
    reportButton.setEnabled(!busy && results.getRun() != null);
    dosing.setBusy(busy);
    progress.setIndeterminate(busy);
  }

  private void cancelTask() {
    if (worker != null) { worker.cancel(true); }
  }

  private void showError(Throwable error) {
    String message = error.getMessage();
    if (message == null || message.trim().isEmpty()) { message = error.getClass().getSimpleName(); }
    status.setText("Task failed: " + message);
    JOptionPane.showMessageDialog(this, message, "Cannot complete task", JOptionPane.ERROR_MESSAGE);
  }

  public static void main(String[] args) {
    if (GraphicsEnvironment.isHeadless()) {
      System.err.println("A graphical display is required. Run ./test.sh for headless validation.");
      return;
    }
    SwingUtilities.invokeLater(() -> {
      try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
      catch (Exception ex) { /* The standard Swing look and feel remains available. */ }
      new MainWindow().setVisible(true);
    });
  }
}
