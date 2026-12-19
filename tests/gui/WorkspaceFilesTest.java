package tests.gui;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import gui.WorkspaceFiles;

public class WorkspaceFilesTest {
    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("simulator-files-test");
        Path config = directory.resolve("settings.properties");
        Path csv = directory.resolve("results.csv");
        Path report = directory.resolve("report.txt");
        try {
            Properties source = new Properties();
            source.setProperty("schedule", "0,100,IV_BOLUS,0\n8,50,IV_BOLUS,0");
            source.setProperty("description", "Patient: Ω");
            WorkspaceFiles.saveConfiguration(config, source);
            Properties loaded = WorkspaceFiles.loadConfiguration(config);
            check(source.getProperty("schedule").equals(loaded.getProperty("schedule")), "Schedule round trip");
            check(source.getProperty("description").equals(loaded.getProperty("description")), "Unicode round trip");
            check(source.getProperty("simulator.format") == null, "Save must not mutate input");
            WorkspaceFiles.writeCsv(csv, new String[] {"Value", "Details"},
                new Object[][] {{1.23456789012345, "comma, quote\"\nand newline"}});
            String content = new String(Files.readAllBytes(csv), StandardCharsets.UTF_8);
            check(content.contains("\"1.23456789012345\""), "Full numeric precision");
            check(content.contains("\"comma, quote\"\"\nand newline\""), "CSV quotes and newlines");
            WorkspaceFiles.writeReport(report, "Captured settings\nΩ");
            check(new String(Files.readAllBytes(report), StandardCharsets.UTF_8).endsWith("Ω"), "UTF-8 report");
            Files.write(config, "simulator.format=99".getBytes(StandardCharsets.UTF_8));
            try {
                WorkspaceFiles.loadConfiguration(config);
                throw new AssertionError("Unsupported format accepted");
            } catch (java.io.IOException expected) {
                check(expected.getMessage().contains("Unsupported"), "Useful format error");
            }
        } finally {
            Files.deleteIfExists(config);
            Files.deleteIfExists(csv);
            Files.deleteIfExists(report);
            Files.deleteIfExists(directory);
        }
        System.out.println("Workspace file tests passed.");
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
