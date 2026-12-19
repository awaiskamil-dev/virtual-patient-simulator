package tests.gui;

import gui.ResultsController;
import gui.SimulationService;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class ResultsExportTest {
  public static void main(String[] args) throws Exception {
    Path file = Files.createTempFile("simulator-export-test", ".csv");
    try {
      SimulationService.Run run = new SimulationService().run(new SimulationService.Settings());
      ResultsController.exportCsv(file, run);
      String content = new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
      if (!content.contains("Completed run inputs") || !content.contains("Central (mg)")
          || !content.contains(run.times.get(run.times.size() - 1).toString())) {
        throw new AssertionError("Export must contain inputs, state units and final sample");
      }
      Files.write(file, "previous result".getBytes(StandardCharsets.UTF_8));
      Thread.currentThread().interrupt();
      try {
        ResultsController.exportCsv(file, run);
        throw new AssertionError("Interrupted export was accepted");
      } catch (IOException expected) {
        // Cancellation must leave the previous complete file intact.
      } finally {
        Thread.interrupted();
      }
      if (!"previous result".equals(new String(Files.readAllBytes(file), StandardCharsets.UTF_8))) {
        throw new AssertionError("Cancelled export replaced the previous file");
      }
    } finally {
      Files.deleteIfExists(file);
    }
    System.out.println("Individual CSV snapshot and cancellation tests passed.");
  }
}
