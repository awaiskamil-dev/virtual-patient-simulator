package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import java.util.Locale;
import javax.swing.JPanel;

/** A lightweight plot; all numerical results remain in the table and CSV. */
public class ConcentrationPlot extends JPanel {
  private SimulationService.Run run;
  private boolean showEffect;

  public ConcentrationPlot() {
    setBackground(Color.WHITE);
    setPreferredSize(new Dimension(720, 340));
  }

  public void setRun(SimulationService.Run run, boolean showEffect) {
    this.run = run;
    this.showEffect = showEffect;
    repaint();
  }

  @Override
  protected void paintComponent(Graphics graphics) {
    super.paintComponent(graphics);
    Graphics2D g = (Graphics2D) graphics.create();
    try {
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      if (run == null) {
        g.drawString("Run a simulation to view its profile.", 24, 32);
        return;
      }
      if (showEffect && "None".equals(run.settings.effectName)) {
        g.drawString("Pharmacodynamic model: None.", 24, 32);
        return;
      }
      int left = 80;
      int top = 48;
      int width = getWidth() - 110;
      int height = getHeight() - 105;
      if (width <= 0 || height <= 0) { return; }
      List<Double> values = showEffect ? run.effects : run.concentrations;
      double min = 0;
      double max = showEffect ? 1 : run.settings.drug.getChigh();
      for (double value : values) { min = Math.min(min, value); max = Math.max(max, value); }
      if (!showEffect && run.settings.effectSite) {
        for (double value : run.effectConcentrations) { max = Math.max(max, value); }
      }
      double span = max - min;
      max += span * 0.08;
      double end = run.times.get(run.times.size() - 1);
      g.setColor(new Color(232, 236, 240));
      for (int i = 0; i <= 5; i++) {
        int y = top + height - i * height / 5;
        int x = left + i * width / 5;
        g.drawLine(left, y, left + width, y);
        g.drawLine(x, top, x, top + height);
      }
      if (!showEffect) {
        int upper = y(run.settings.drug.getChigh(), min, max, top, height);
        int lower = y(run.settings.drug.getClow(), min, max, top, height);
        g.setColor(new Color(222, 242, 224, 150));
        g.fillRect(left, upper, width, lower - upper);
      }
      g.setColor(Color.DARK_GRAY);
      g.drawLine(left, top, left, top + height);
      g.drawLine(left, top + height, left + width, top + height);
      FontMetrics fm = g.getFontMetrics();
      for (int i = 0; i <= 5; i++) {
        String label = String.format(Locale.ROOT, "%.3g", min + (max - min) * i / 5);
        g.drawString(label, left - fm.stringWidth(label) - 8, top + height - i * height / 5 + 4);
        String time = String.format(Locale.ROOT, "%.3g", end * i / 5);
        g.drawString(time, left + i * width / 5 - fm.stringWidth(time) / 2, top + height + 20);
      }
      g.drawString("Time (h)", left + width / 2 - 20, getHeight() - 10);
      g.drawString(showEffect ? "Effect (model units)" : "Concentration (mg/L)", left, 20);
      g.setStroke(new BasicStroke(1.8f));
      g.setColor(new Color(30, 92, 170));
      drawSeries(g, values, min, max, end, left, top, width, height);
      if (!showEffect && run.settings.effectSite) {
        g.setColor(new Color(178, 78, 30));
        drawSeries(g, run.effectConcentrations, min, max, end, left, top, width, height);
      }
      g.setColor(Color.DARK_GRAY);
      g.drawString(showEffect ? run.settings.effectName + " response"
          : "Blue: plasma    Orange: effect site (if enabled)    Green: therapeutic window", left, 37);
      if (values.size() > 4000) {
        g.drawString("Display sampled; export includes every point.", left + 180, 20);
      }
    } finally {
      g.dispose();
    }
  }

  private void drawSeries(Graphics2D g, List<Double> values, double min, double max,
      double end, int left, int top, int width, int height) {
    int stride = Math.max(1, values.size() / 4000);
    int previous = 0;
    for (int i = stride; i < values.size() + stride; i += stride) {
      int current = Math.min(i, values.size() - 1);
      int x1 = left + (int) (run.times.get(previous) / end * width);
      int x2 = left + (int) (run.times.get(current) / end * width);
      g.drawLine(x1, y(values.get(previous), min, max, top, height),
          x2, y(values.get(current), min, max, top, height));
      previous = current;
    }
  }

  private int y(double value, double min, double max, int top, int height) {
    return top + height - (int) ((value - min) / (max - min) * height);
  }
}
