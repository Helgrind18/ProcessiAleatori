package gui;

import simulation.SimulationResult;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ChartPanel extends JPanel {
    private List<SimulationResult> results = new ArrayList<>();
    private String metric = "Avg Response (ms)";

    private final Color[] colors = {
            new Color(66, 133, 244),
            new Color(219, 68, 55),
            new Color(15, 157, 88),
            new Color(244, 180, 0),
            new Color(171, 71, 188),
            new Color(0, 172, 193),
            new Color(255, 112, 67),
            new Color(124, 179, 66)
    };

    public ChartPanel() {
        setPreferredSize(new Dimension(900, 420));
        setBackground(Color.WHITE);
        setToolTipText("");
    }

    public void setResults(List<SimulationResult> results) {
        this.results = new ArrayList<>(results);
        repaint();
    }

    public void setMetric(String metric) {
        this.metric = metric;
        repaint();
    }

    private double getMetricValue(SimulationResult r) {
        return switch (metric) {
            case "Avg Wait (ms)" -> r.getAverageWaitingTime();
            case "Avg Service (ms)" -> r.getAverageServiceTime();
            case "Throughput" -> r.getThroughput();
            case "Utilization (%)" -> r.getUtilization();
            case "Avg Queue Length" -> r.getAverageQueueLength();
            case "Avg Users in System" -> r.getAverageUsersInSystem();
            case "Completed" -> r.getCompletedRequests();
            case "Rejected" -> r.getRejectedRequests();
            default -> r.getAverageResponseTime();
        };
    }

    @Override
    public String getToolTipText(java.awt.event.MouseEvent event) {
        if (results.isEmpty()) return null;

        int w = getWidth();
        int h = getHeight();

        int left = 70;
        int right = 20;
        int top = 45;
        int bottom = 150;

        double max = getMaxMetricValue();

        int chartWidth = w - left - right;
        int chartHeight = h - top - bottom;
        int count = results.size();

        int slotWidth = Math.max(90, chartWidth / Math.max(count, 1));

        for (int i = 0; i < results.size(); i++) {
            SimulationResult r = results.get(i);
            double value = getMetricValue(r);

            int x = left + i * slotWidth + slotWidth / 2;
            int y = h - bottom - (int) ((value / max) * chartHeight);

            Rectangle pointArea = new Rectangle(x - 8, y - 8, 16, 16);
            if (pointArea.contains(event.getPoint())) {
                return r.getScenarioLabel() + " | " + metric + " = " + String.format("%.2f", value);
            }
        }

        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        int left = 70;
        int right = 20;
        int top = 45;
        int bottom = 150;

        g2.setColor(Color.BLACK);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 16f));
        g2.drawString("Metrica: " + metric, 20, 25);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 12f));

        g2.drawLine(left, h - bottom, w - right, h - bottom);
        g2.drawLine(left, top, left, h - bottom);

        if (results.isEmpty()) {
            g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 16f));
            g2.drawString("Nessun dato da visualizzare", w / 2 - 90, h / 2);
            g2.dispose();
            return;
        }

        double max = getMaxMetricValue();

        drawYAxisTicks(g2, left, h - bottom, top, max);

        drawLineChart(g2, left, right, top, bottom, max);

        drawLegend(g2, left, h - 110);
        g2.dispose();
    }

    private double getMaxMetricValue() {
        double max = 0.0;

        for (SimulationResult r : results) {
            max = Math.max(max, getMetricValue(r));
        }

        if (max <= 0.0) {
            max = 1.0;
        }

        return max * 1.10;
    }

    private void drawBarChart(Graphics2D g2, int left, int right, int top, int bottom, double max) {
        int w = getWidth();
        int h = getHeight();

        int chartWidth = w - left - right;
        int chartHeight = h - top - bottom;
        int count = results.size();

        int slotWidth = Math.max(90, chartWidth / Math.max(count, 1));
        int barWidth = Math.max(42, slotWidth / 2);

        for (int i = 0; i < results.size(); i++) {
            SimulationResult r = results.get(i);
            double value = getMetricValue(r);

            int xCenter = left + i * slotWidth + slotWidth / 2;
            int x = xCenter - barWidth / 2;

            int barHeight = (int) ((value / max) * chartHeight);
            int y = h - bottom - barHeight;

            Color barColor = colors[i % colors.length];

            g2.setColor(barColor);
            g2.fillRoundRect(x, y, barWidth, barHeight, 10, 10);

            g2.setColor(Color.DARK_GRAY);
            g2.drawRoundRect(x, y, barWidth, barHeight, 10, 10);

            drawValueLabel(g2, String.format("%.2f", value), xCenter, y - 8);
            drawXLabel(g2, "S" + (i + 1), xCenter, h - bottom + 22);
        }
    }

    private void drawLineChart(Graphics2D g2, int left, int right, int top, int bottom, double max) {
        int w = getWidth();
        int h = getHeight();

        int chartWidth = w - left - right;
        int chartHeight = h - top - bottom;
        int count = results.size();

        int slotWidth = Math.max(90, chartWidth / Math.max(count, 1));

        int[] xs = new int[count];
        int[] ys = new int[count];

        for (int i = 0; i < count; i++) {
            double value = getMetricValue(results.get(i));

            xs[i] = left + i * slotWidth + slotWidth / 2;
            ys[i] = h - bottom - (int) ((value / max) * chartHeight);
        }

        g2.setStroke(new BasicStroke(3f));
        g2.setColor(new Color(66, 133, 244));

        for (int i = 0; i < count - 1; i++) {
            g2.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
        }

        g2.setStroke(new BasicStroke(1f));

        for (int i = 0; i < count; i++) {
            double value = getMetricValue(results.get(i));

            g2.setColor(colors[i % colors.length]);
            g2.fillOval(xs[i] - 6, ys[i] - 6, 12, 12);

            g2.setColor(Color.DARK_GRAY);
            g2.drawOval(xs[i] - 6, ys[i] - 6, 12, 12);

            drawValueLabel(g2, String.format("%.2f", value), xs[i], ys[i] - 12);
            drawXLabel(g2, "S" + (i + 1), xs[i], h - bottom + 22);
        }
    }

    private void drawValueLabel(Graphics2D g2, String text, int xCenter, int y) {
        FontMetrics fm = g2.getFontMetrics();
        int width = fm.stringWidth(text);

        g2.setColor(Color.BLACK);
        g2.drawString(text, xCenter - width / 2, y);
    }

    private void drawXLabel(Graphics2D g2, String text, int xCenter, int y) {
        FontMetrics fm = g2.getFontMetrics();
        int width = fm.stringWidth(text);

        g2.setColor(Color.BLACK);
        g2.drawString(text, xCenter - width / 2, y);
    }

    private void drawYAxisTicks(Graphics2D g2, int xAxis, int yBase, int top, double maxValue) {
        int ticks = 5;

        for (int i = 0; i <= ticks; i++) {
            double value = (maxValue / ticks) * i;
            int y = yBase - (int) (((double) i / ticks) * (yBase - top));

            g2.setColor(new Color(225, 225, 225));
            g2.drawLine(xAxis, y, getWidth() - 20, y);

            g2.setColor(Color.BLACK);
            g2.drawString(String.format("%.1f", value), 15, y + 5);
        }
    }

    private void drawLegend(Graphics2D g2, int startX, int startY) {
        g2.setColor(Color.BLACK);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 13f));
        g2.drawString("Legenda", startX, startY);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 12f));

        int y = startY + 22;
        int boxSize = 12;

        for (int i = 0; i < results.size(); i++) {
            Color c = colors[i % colors.length];
            String text = "S" + (i + 1) + " = " + results.get(i).getScenarioLabel();

            g2.setColor(c);
            g2.fillRoundRect(startX, y - 10, boxSize, boxSize, 4, 4);

            g2.setColor(Color.DARK_GRAY);
            g2.drawRoundRect(startX, y - 10, boxSize, boxSize, 4, 4);

            g2.setColor(Color.BLACK);
            g2.drawString(text, startX + 22, y);
            y += 20;
        }
    }
}