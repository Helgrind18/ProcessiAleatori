package gui;

import simulation.ServerMetric;
import simulation.SimulationResult;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class ServerMetricsTableModel extends AbstractTableModel {
    private final String[] columns = {
            "Scenario", "Server", "Served", "Utilization (%)", "Avg Busy (ms)"
    };

    private final List<Row> rows = new ArrayList<>();

    public void setResults(List<SimulationResult> results) {
        rows.clear();

        for (int scenarioIndex = 0; scenarioIndex < results.size(); scenarioIndex++) {
            SimulationResult result = results.get(scenarioIndex);
            String scenarioName = "S" + (scenarioIndex + 1) + " - " + result.getScenarioLabel();

            for (ServerMetric metric : result.getServerMetrics()) {
                rows.add(new Row(scenarioName, metric));
            }
        }

        fireTableDataChanged();
    }

    public void clear() {
        rows.clear();
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Row row = rows.get(rowIndex);
        ServerMetric metric = row.metric;

        return switch (columnIndex) {
            case 0 -> row.scenarioName;
            case 1 -> metric.getServerId();
            case 2 -> metric.getServedRequests();
            case 3 -> String.format("%.2f", metric.getUtilization());
            case 4 -> String.format("%.2f", metric.getAverageBusyTimeMillis());
            default -> "";
        };
    }

    private static class Row {
        private final String scenarioName;
        private final ServerMetric metric;

        private Row(String scenarioName, ServerMetric metric) {
            this.scenarioName = scenarioName;
            this.metric = metric;
        }
    }
}
