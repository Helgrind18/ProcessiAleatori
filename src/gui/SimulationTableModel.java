package gui;

import simulation.SimulationResult;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class SimulationTableModel extends AbstractTableModel {
    private final String[] columns = {
            "Policy", "Servers", "Queue", "Lambda", "Completed", "Rejected",
            "Avg Wait (ms)", "Avg Response (ms)", "Throughput", "Utilization (%)"
    };

    private final List<SimulationResult> results = new ArrayList<>();

    public void addResult(SimulationResult result) {
        results.add(result);
        fireTableRowsInserted(results.size() - 1, results.size() - 1);
    }

    public void clear() {
        results.clear();
        fireTableDataChanged();
    }

    public List<SimulationResult> getResults() {
        return results;
    }

    @Override
    public int getRowCount() {
        return results.size();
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
        SimulationResult r = results.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> r.getPolicyName();
            case 1 -> r.getNumberOfServers();
            case 2 -> r.getMaxQueueSize();
            case 3 -> r.getLambdaPerSecond();
            case 4 -> r.getCompletedRequests();
            case 5 -> r.getRejectedRequests();
            case 6 -> String.format("%.2f", r.getAverageWaitingTime());
            case 7 -> String.format("%.2f", r.getAverageResponseTime());
            case 8 -> String.format("%.2f", r.getThroughput());
            case 9 -> String.format("%.2f", r.getUtilization());
            default -> "";
        };
    }
}