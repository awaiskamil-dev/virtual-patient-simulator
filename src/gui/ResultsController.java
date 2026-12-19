package gui;

import java.io.IOException;
import java.nio.file.Path;
import models.CompartmentModelType;

public final class ResultsController {
  private ResultsController() { }

  public static String[] columns(SimulationService.Run run) {
    if (run.settings.modelType == CompartmentModelType.ORAL_TWO_COMPARTMENT) {
      return new String[] {"Time (h)", "Plasma (mg/L)", "PD input (mg/L)", "Effect",
          "Gut (mg)", "Central (mg)", "Peripheral (mg)"};
    }
    if (run.settings.modelType == CompartmentModelType.TWO_COMPARTMENT) {
      return new String[] {"Time (h)", "Plasma (mg/L)", "PD input (mg/L)", "Effect",
          "Central (mg)", "Peripheral (mg)"};
    }
    return new String[] {"Time (h)", "Plasma (mg/L)", "PD input (mg/L)", "Effect", "Central (mg)"};
  }

  public static Object value(SimulationService.Run run, int row, int column) {
    switch (column) {
      case 0: return run.times.get(row);
      case 1: return run.concentrations.get(row);
      case 2: return run.effectConcentrations.get(row);
      case 3: return Double.isNaN(run.effects.get(row)) ? null : run.effects.get(row);
      default: return run.raw.getTimePoints().get(row).getState()[column - 4];
    }
  }

  public static void exportCsv(Path path, SimulationService.Run run) throws IOException {
    WorkspaceFiles.writeSafely(path, writer -> {
      String[] names = columns(run);
      writer.write("\"Input snapshot (first row)\"");
      for (String name : names) { writer.write(",\"" + name + "\""); }
      writer.newLine();
      for (int row = 0; row < run.times.size(); row++) {
        if (Thread.currentThread().isInterrupted()) { throw new IOException("Export cancelled."); }
        writer.write(row == 0 ? "\"" + run.summary.replace("\"", "\"\"") + "\"" : "\"\"");
        for (int column = 0; column < names.length; column++) {
          Object value = value(run, row, column);
          writer.write("," + (value == null ? "" : value.toString()));
        }
        writer.newLine();
      }
    });
  }
}
