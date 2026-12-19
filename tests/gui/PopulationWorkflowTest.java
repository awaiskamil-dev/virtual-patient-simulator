package tests.gui;

import java.awt.Component;
import java.awt.Container;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;

import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import gui.PopulationPanel;
import gui.SimulationService;
import models.Patient;
import population.VirtualPopulation;

public class PopulationWorkflowTest {
    public static void main(String[] args) throws Exception {
        SimulationService.Settings settings = new SimulationService.Settings();
        VirtualPopulation first = new VirtualPopulation(70, 10, 5, 42, .2, .2);
        VirtualPopulation repeated = new VirtualPopulation(70, 10, 5, 42, .2, .2);
        first.generatePopulation(settings.drug);
        repeated.generatePopulation(settings.drug);
        for (int i = 0; i < first.getPatients().size(); i++) {
            Patient a = first.getPatients().get(i);
            Patient b = repeated.getPatients().get(i);
            check(a.getWT() == b.getWT() && a.getCL() == b.getCL() && a.getV() == b.getV(),
                "Same seed must reproduce all patient parameters");
            double previousCl = a.getCL();
            SimulationService.Run run = new SimulationService().run(settings, a);
            check(a.getCL() == previousCl, "Run must not mutate generated patient");
            check(run.patient.getEtaCL() == a.getEtaCL(), "Run must preserve generated variability");
        }
        try {
            new VirtualPopulation(Double.NaN, 10, 5, 42, .2, .2);
            throw new AssertionError("Nonfinite mean accepted");
        } catch (IllegalArgumentException expected) {
        }
        VirtualPopulation impossible = new VirtualPopulation(1, .00001, 1, 42, 0, 0);
        try {
            impossible.generatePopulation(settings.drug);
            throw new AssertionError("Impossible weight sampling did not fail");
        } catch (IllegalArgumentException expected) {
        }
        Thread.currentThread().interrupt();
        try {
            first.generatePopulation(settings.drug);
            throw new AssertionError("Generation ignored interruption");
        } catch (java.util.concurrent.CancellationException expected) {
        } finally {
            Thread.interrupted();
        }

        settings.followUp = 2;
        AtomicReference<PopulationPanel> panelReference = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            PopulationPanel panel = new PopulationPanel(() -> settings);
            panelReference.set(panel);
            ((JTextField) named(panel, "populationCount")).setText("2");
            button(panel, "Generate population").doClick();
        });
        PopulationPanel panel = panelReference.get();
        await(() -> button(panel, "Simulate generated population").isEnabled());
        SwingUtilities.invokeAndWait(() -> {
            JTable patients = (JTable) named(panel, "populationPatients");
            check(patients.getRowCount() == 2, "Generated patient rows");
            button(panel, "Simulate generated population").doClick();
        });
        await(() -> button(panel, "Export population report").isEnabled());
        SwingUtilities.invokeAndWait(() -> {
            JTable patients = (JTable) named(panel, "populationPatients");
            JTable samples = (JTable) named(panel, "populationSamples");
            check(patients.getValueAt(0, 5) instanceof Double, "Patient Cmax connected");
            check("N/A".equals(patients.getValueAt(0, 9)), "Single dose accumulation unavailable");
            check(samples.getRowCount() > 1, "Selected patient sample data connected");
            button(panel, "Generate population").doClick();
        });
        await(() -> button(panel, "Simulate generated population").isEnabled());
        SwingUtilities.invokeAndWait(() -> {
            check(!button(panel, "Export population report").isEnabled(), "New generation clears old results");
            check(((JTable) named(panel, "populationSamples")).getRowCount() == 0,
                "Generation after selecting samples clears the data safely");
        });
        System.out.println("Population generation and headless GUI workflow tests passed.");
    }

    private static void await(BooleanSupplier completed) throws Exception {
        long end = System.currentTimeMillis() + 10000;
        while (System.currentTimeMillis() < end) {
            final boolean[] ready = {false};
            SwingUtilities.invokeAndWait(() -> ready[0] = completed.getAsBoolean());
            if (ready[0]) return;
            Thread.sleep(20);
        }
        throw new AssertionError("Population worker did not complete in 10 seconds");
    }

    private static Component named(Container parent, String name) {
        for (Component child : parent.getComponents()) {
            if (name.equals(child.getName())) return child;
            if (child instanceof Container) {
                Component match = named((Container) child, name);
                if (match != null) return match;
            }
        }
        return null;
    }

    private static JButton button(Container parent, String text) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JButton && text.equals(((JButton) child).getText())) return (JButton) child;
            if (child instanceof Container) {
                JButton match = button((Container) child, text);
                if (match != null) return match;
            }
        }
        return null;
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
