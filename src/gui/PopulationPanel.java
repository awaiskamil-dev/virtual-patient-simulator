package gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

import analysis.PKAnalyzer;
import models.Patient;
import population.PopulationAnalyzer;
import population.VirtualPopulation;

public class PopulationPanel extends JPanel {
    private JTextField countField;
    private JTextField meanField;
    private JTextField sdField;
    private JTextField clearanceField;
    private JTextField volumeField;
    private JTextField seedField;
    private JButton generateButton;
    private JButton runButton;
    private JButton cancelButton;
    private JButton csvButton;
    private JButton reportButton;
    private JProgressBar progress;
    private JTable patientTable;
    private JTable sampleTable;
    private JTextArea summary;
    private JTextArea individualSummary;
    private final Supplier<SimulationService.Settings> settingsSupplier;
    private SwingWorker<?, ?> worker;
    private List<Patient> patients = new ArrayList<>();
    private List<SimulationService.Run> completedRuns = new ArrayList<>();
    private String generationDescription = "";
    private String completedDescription = "";
    private String completedReport = "";
    private static final String[] PATIENT_COLUMNS = {
        "Patient", "Weight (kg)", "CL (L/h)", "V (L)", "kel (1/h)",
        "Cmax (mg/L)", "Tmax (h)", "AUC (mg h/L)", "Half-life (h)",
        "Accumulation ratio", "Below window (h)", "In window (h)", "Above window (h)",
        "Predicted average steady state (mg/L)"
    };

    public PopulationPanel() {
        this(() -> new SimulationService.Settings());
    }

    public PopulationPanel(Supplier<SimulationService.Settings> settingsSupplier) {
        this.settingsSupplier = settingsSupplier;
        initialize();
    }

    private void initialize() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel north = new JPanel(new BorderLayout(6, 6));
        north.add(new JLabel("Illustrative population; generated weights are restricted to 40–150 kg."),
            BorderLayout.NORTH);
        JPanel inputs = new JPanel(new GridLayout(3, 4, 8, 6));
        inputs.add(new JLabel("Patients (1–1000)"));
        countField = new JTextField("100", 10);
        countField.setName("populationCount");
        inputs.add(countField);
        inputs.add(new JLabel("Weight mean (kg)"));
        meanField = new JTextField("70", 10);
        inputs.add(meanField);
        inputs.add(new JLabel("Weight SD (kg)"));
        sdField = new JTextField("10", 10);
        inputs.add(sdField);
        inputs.add(new JLabel("Random seed (integer)"));
        seedField = new JTextField("42", 10);
        inputs.add(seedField);
        inputs.add(new JLabel("CL log variability (omega)"));
        clearanceField = new JTextField("0.2", 10);
        inputs.add(clearanceField);
        inputs.add(new JLabel("V log variability (omega)"));
        volumeField = new JTextField("0.2", 10);
        inputs.add(volumeField);
        north.add(inputs, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        generateButton = new JButton("Generate population");
        generateButton.addActionListener(event -> generatePopulation());
        actions.add(generateButton);
        runButton = new JButton("Simulate generated population");
        runButton.setEnabled(false);
        runButton.addActionListener(event -> simulatePopulation());
        actions.add(runButton);
        cancelButton = new JButton("Cancel");
        cancelButton.setEnabled(false);
        cancelButton.addActionListener(event -> cancelWork());
        actions.add(cancelButton);
        north.add(actions, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        patientTable = new JTable(readOnlyModel(PATIENT_COLUMNS));
        patientTable.setName("populationPatients");
        patientTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        patientTable.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        patientTable.setAutoCreateRowSorter(true);
        patientTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                showSelectedPatient();
            }
        });
        JTabbedPane resultTabs = new JTabbedPane();
        resultTabs.addTab("Patients and metrics", new JScrollPane(patientTable));
        JPanel individual = new JPanel(new BorderLayout(5, 5));
        individualSummary = new JTextArea(5, 40);
        individualSummary.setEditable(false);
        individualSummary.setLineWrap(true);
        individualSummary.setWrapStyleWord(true);
        individual.add(new JScrollPane(individualSummary), BorderLayout.NORTH);
        sampleTable = new JTable(readOnlyModel(new String[] {
            "Time (h)", "Plasma (mg/L)", "Effect-site (mg/L)", "Effect"
        }));
        sampleTable.setName("populationSamples");
        individual.add(new JScrollPane(sampleTable), BorderLayout.CENTER);
        resultTabs.addTab("Selected patient samples", individual);
        summary = new JTextArea(8, 60);
        summary.setEditable(false);
        summary.setLineWrap(true);
        summary.setWrapStyleWord(true);
        summary.setText("Generate patients, then simulate using the current drug, dosing, model, solver "
            + "and effect settings. The same dose schedule is applied to every patient. "
            + "Select a patient row to inspect its completed simulation.");
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            resultTabs, new JScrollPane(summary));
        split.setResizeWeight(0.75);
        add(split, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(6, 6));
        JPanel exports = new JPanel(new FlowLayout(FlowLayout.LEFT));
        csvButton = new JButton("Export patient metrics CSV");
        csvButton.setEnabled(false);
        csvButton.addActionListener(event -> export(false));
        exports.add(csvButton);
        reportButton = new JButton("Export population report");
        reportButton.setEnabled(false);
        reportButton.addActionListener(event -> export(true));
        exports.add(reportButton);
        bottom.add(exports, BorderLayout.WEST);
        progress = new JProgressBar(0, 100);
        progress.setStringPainted(true);
        progress.setString("Ready");
        bottom.add(progress, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    private static DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void generatePopulation() {
        try {
            int count = Integer.parseInt(countField.getText().trim());
            if (count < 1 || count > 1000) {
                throw new IllegalArgumentException("Choose between 1 and 1000 patients.");
            }
            double mean = finite(meanField, "Weight mean");
            double sd = finite(sdField, "Weight SD");
            double omegaCl = finite(clearanceField, "CL variability");
            double omegaV = finite(volumeField, "V variability");
            long seed = Long.parseLong(seedField.getText().trim());
            VirtualPopulation population = new VirtualPopulation(mean, sd, count, seed, omegaCl, omegaV);
            SimulationService.Settings settings = settingsSupplier.get().copy();
            String description = "N=" + count + ", weight mean=" + mean + " kg, SD=" + sd
                + " kg, CL omega=" + omegaCl + ", V omega=" + omegaV + ", seed=" + seed;
            setBusy(true, "Generating patients…");
            worker = new SwingWorker<List<Patient>, Void>() {
                @Override
                protected List<Patient> doInBackground() {
                    population.generatePopulation(settings.drug);
                    return new ArrayList<>(population.getPatients());
                }

                @Override
                protected void done() {
                    try {
                        patients = get();
                        generationDescription = description;
                        completedRuns = new ArrayList<>();
                        completedReport = "";
                        completedDescription = "";
                        showPatients(patientRows(patients, completedRuns));
                        summary.setText("Generated population: " + description
                            + "\nCL and V below use the drug settings at generation. "
                            + "Simulation recalculates them with the drug settings captured when Run is pressed.");
                        progress.setString("Generated " + patients.size() + " patients");
                    } catch (CancellationException exception) {
                        progress.setString("Generation cancelled; previous population retained");
                    } catch (Exception exception) {
                        showError(exception);
                    } finally {
                        setBusy(false, null);
                    }
                }
            };
            worker.execute();
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    private void simulatePopulation() {
        if (patients.isEmpty()) {
            return;
        }
        try {
            SimulationService.Settings settings = settingsSupplier.get().copy();
            List<Patient> source = new ArrayList<>(patients);
            String sourceDescription = generationDescription;
            setBusy(true, "Simulating 0 / " + source.size());
            progress.setIndeterminate(false);
            worker = new SwingWorker<PopulationResult, Integer>() {
                @Override
                protected PopulationResult doInBackground() {
                    List<SimulationService.Run> runs = new ArrayList<>();
                    SimulationService service = new SimulationService();
                    long points = 0;
                    for (Patient patient : source) {
                        if (isCancelled()) {
                            throw new CancellationException();
                        }
                        SimulationService.Run run = service.run(settings, patient);
                        points += run.times.size();
                        if (points > 1000000) {
                            throw new IllegalArgumentException("Population exceeded 1,000,000 retained samples. "
                                + "Use fewer patients, a shorter duration, or a larger step size.");
                        }
                        runs.add(run);
                        publish(runs.size());
                    }
                    return new PopulationResult(runs, patientRows(source, runs),
                        populationReport(sourceDescription, runs));
                }

                @Override
                protected void process(List<Integer> counts) {
                    int complete = counts.get(counts.size() - 1);
                    progress.setValue(100 * complete / source.size());
                    progress.setString("Simulating " + complete + " / " + source.size());
                }

                @Override
                protected void done() {
                    try {
                        PopulationResult result = get();
                        List<SimulationService.Run> runs = result.runs;
                        String report = result.report;
                        completedRuns = runs;
                        completedDescription = sourceDescription;
                        completedReport = report;
                        showPatients(result.rows);
                        summary.setText(report);
                        summary.setCaretPosition(0);
                        progress.setValue(100);
                        progress.setString("Completed " + runs.size() + " patients");
                    } catch (CancellationException exception) {
                        progress.setString("Cancelled; previous completed results retained");
                    } catch (Exception exception) {
                        showError(exception);
                    } finally {
                        setBusy(false, null);
                    }
                }
            };
            worker.execute();
        } catch (RuntimeException exception) {
            showError(exception);
        }
    }

    static String populationReport(String description, List<SimulationService.Run> runs) {
        ArrayList<PKAnalyzer> analyzers = new ArrayList<>();
        for (SimulationService.Run run : runs) {
            analyzers.add(run.analyzer);
        }
        PopulationAnalyzer analyzer = new PopulationAnalyzer(analyzers);
        SimulationService.Run first = runs.get(0);
        SimulationService.Settings settings = first.settings;
        double lastDose = settings.schedule.getDose(settings.schedule.getDoseCount() - 1)
            .getAdministrationTime();
        double lastEnd = settings.schedule.calculateEndTime(0);
        double accumulation = Double.NaN;
        if (Double.isFinite(first.metrics.get("Predicted average steady state (mg/L)"))) {
            double interval = settings.schedule.getDose(1).getAdministrationTime();
            accumulation = analyzer.getavgaccumulationratio(interval, lastDose);
        }
        double end = first.times.get(first.times.size() - 1);
        double[] window = analyzer.getavgtherapeuticwindow(
            settings.drug.getChigh(), settings.drug.getClow(), end);
        return "Completed population: " + description
            + "\nAll patients received the same captured dose schedule."
            + "\nMean Cmax (mg/L): " + number(analyzer.getavgCmax())
            + "\nMean Tmax (h): " + number(analyzer.getavgtmax())
            + "\nMean AUC (mg h/L): " + number(analyzer.getavgAUC())
            + "\nMean estimable terminal half-life (h): " + number(analyzer.getavghalflife(lastEnd))
            + "\nMean estimable accumulation ratio: "
            + number(accumulation)
            + "\nMean time below / within / above therapeutic window (%): "
            + number(window[0]) + " / " + number(window[1]) + " / " + number(window[2])
            + "\nN/A means the backend could not estimate the metric. "
            + "Half-life uses the last five positive samples after administration ends."
            + " Accumulation applies only to regular schedules beginning at time zero; "
            + "a loading dose can change this ratio."
            + "\n\nFirst patient and captured simulation settings:\n" + first.summary;
    }

    private static Object[][] patientRows(List<Patient> generated, List<SimulationService.Run> runs) {
        Object[][] rows = new Object[generated.size()][PATIENT_COLUMNS.length];
        for (int index = 0; index < generated.size(); index++) {
            Patient patient = runs.isEmpty() ? generated.get(index) : runs.get(index).patient;
            Object[] row = rows[index];
            row[0] = index + 1;
            row[1] = patient.getWT();
            row[2] = patient.getCL();
            row[3] = patient.getV();
            row[4] = patient.getKel();
            if (!runs.isEmpty()) {
                java.util.Map<String, Double> metrics = runs.get(index).metrics;
                row[5] = available(metrics.get("Cmax (mg/L)"));
                row[6] = available(metrics.get("Tmax (h)"));
                row[7] = available(metrics.get("AUC (mg h/L)"));
                row[8] = available(metrics.get("Terminal half-life estimate (h)"));
                row[9] = available(metrics.get("Accumulation ratio"));
                row[10] = available(metrics.get("Time below window (h)"));
                row[11] = available(metrics.get("Time in window (h)"));
                row[12] = available(metrics.get("Time above window (h)"));
                row[13] = available(metrics.get("Predicted average steady state (mg/L)"));
            }
        }
        return rows;
    }

    private void showPatients(Object[][] rows) {
        DefaultTableModel model = readOnlyModel(PATIENT_COLUMNS);
        for (Object[] row : rows) model.addRow(row);
        patientTable.setModel(model);
        for (int column = 0; column < patientTable.getColumnCount(); column++) {
            patientTable.getColumnModel().getColumn(column).setPreferredWidth(170);
        }
        individualSummary.setText("");
        sampleTable.setModel(readOnlyModel(new String[] {
            "Time (h)", "Plasma (mg/L)", "Effect-site (mg/L)", "Effect"
        }));
        if (!completedRuns.isEmpty()) patientTable.setRowSelectionInterval(0, 0);
    }

    private static class PopulationResult {
        final List<SimulationService.Run> runs;
        final Object[][] rows;
        final String report;

        PopulationResult(List<SimulationService.Run> runs, Object[][] rows, String report) {
            this.runs = runs;
            this.rows = rows;
            this.report = report;
        }
    }

    private void showSelectedPatient() {
        int selected = patientTable.getSelectedRow();
        if (selected < 0 || completedRuns.isEmpty()) {
            return;
        }
        int index = patientTable.convertRowIndexToModel(selected);
        if (index >= completedRuns.size()) {
            return;
        }
        SimulationService.Run run = completedRuns.get(index);
        individualSummary.setText("Patient " + (index + 1) + "\n" + run.summary);
        individualSummary.setCaretPosition(0);
        sampleTable.setModel(new javax.swing.table.AbstractTableModel() {
            private final String[] names = {"Time (h)", "Plasma (mg/L)", "Effect-site (mg/L)", "Effect"};
            public int getRowCount() { return run.times.size(); }
            public int getColumnCount() { return names.length; }
            public String getColumnName(int column) { return names[column]; }
            public Object getValueAt(int row, int column) {
                if (column == 0) return run.times.get(row);
                if (column == 1) return run.concentrations.get(row);
                if (column == 2) return run.settings.effectSite ? run.effectConcentrations.get(row) : "N/A";
                return Double.isFinite(run.effects.get(row)) ? run.effects.get(row) : "N/A";
            }
        });
    }

    private void export(boolean report) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File(report ? "population-report.txt" : "population-metrics.csv"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path path = chooser.getSelectedFile().toPath();
        if (Files.exists(path) && JOptionPane.showConfirmDialog(this, "Replace " + path.getFileName() + "?",
            "Replace file", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        String text = completedReport;
        String[] headers = java.util.Arrays.copyOf(PATIENT_COLUMNS, PATIENT_COLUMNS.length + 1);
        headers[headers.length - 1] = "Captured population and simulation settings";
        Object[][] rows = new Object[patientTable.getRowCount()][headers.length];
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < PATIENT_COLUMNS.length; col++) {
                rows[row][col] = patientTable.getModel().getValueAt(row, col);
            }
            rows[row][headers.length - 1] = completedDescription + "\n" + completedRuns.get(row).summary;
        }
        setBusy(true, "Exporting…");
        worker = new SwingWorker<Void, Void>() {
            protected Void doInBackground() throws IOException {
                if (report) {
                    WorkspaceFiles.writeReport(path, text);
                } else {
                    WorkspaceFiles.writeCsv(path, headers, rows);
                }
                return null;
            }
            protected void done() {
                try {
                    get();
                    progress.setString("Saved " + path.getFileName());
                } catch (Exception exception) {
                    showError(exception);
                } finally {
                    setBusy(false, null);
                }
            }
        };
        cancelButton.setEnabled(false);
        worker.execute();
    }

    public void cancelWork() {
        if (worker != null && !worker.isDone()) {
            worker.cancel(true);
        }
    }

    private void setBusy(boolean busy, String message) {
        generateButton.setEnabled(!busy);
        runButton.setEnabled(!busy && !patients.isEmpty());
        cancelButton.setEnabled(busy);
        csvButton.setEnabled(!busy && !completedRuns.isEmpty());
        reportButton.setEnabled(!busy && !completedRuns.isEmpty());
        progress.setIndeterminate(busy);
        if (message != null) progress.setString(message);
    }

    private void showError(Exception exception) {
        Throwable cause = exception instanceof ExecutionException ? exception.getCause() : exception;
        progress.setString("Operation failed; previous completed results retained");
        JOptionPane.showMessageDialog(this, cause.getMessage(), "Population", JOptionPane.ERROR_MESSAGE);
    }

    private static double finite(JTextField field, String label) {
        double value = Double.parseDouble(field.getText().trim());
        if (!Double.isFinite(value)) throw new IllegalArgumentException(label + " must be finite.");
        return value;
    }

    private static Object available(double value) {
        return value < 0 || !Double.isFinite(value) ? "N/A" : value;
    }

    private static String number(double value) {
        return value < 0 || !Double.isFinite(value) ? "N/A" : String.format(Locale.ROOT, "%.6g", value);
    }

    public void saveTo(Properties values) {
        values.setProperty("population.count", countField.getText());
        values.setProperty("population.mean", meanField.getText());
        values.setProperty("population.sd", sdField.getText());
        values.setProperty("population.omegaCl", clearanceField.getText());
        values.setProperty("population.omegaV", volumeField.getText());
        values.setProperty("population.seed", seedField.getText());
    }

    public void loadFrom(Properties values) {
        int count = InputController.integer(values.getProperty("population.count", "100"),
            "Population count", 1, 1000);
        double mean = InputController.number(values.getProperty("population.mean", "70"), "Weight mean");
        double sd = InputController.number(values.getProperty("population.sd", "10"), "Weight SD");
        double cl = InputController.number(values.getProperty("population.omegaCl", "0.2"), "CL variability");
        double volume = InputController.number(values.getProperty("population.omegaV", "0.2"), "V variability");
        long seed = Long.parseLong(values.getProperty("population.seed", "42"));
        new VirtualPopulation(mean, sd, count, seed, cl, volume);
        restoreFrom(values);
    }

    public void restoreFrom(Properties values) {
        countField.setText(values.getProperty("population.count", "100"));
        meanField.setText(values.getProperty("population.mean", "70"));
        sdField.setText(values.getProperty("population.sd", "10"));
        clearanceField.setText(values.getProperty("population.omegaCl", "0.2"));
        volumeField.setText(values.getProperty("population.omegaV", "0.2"));
        seedField.setText(values.getProperty("population.seed", "42"));
    }
}
