package simulation;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SimulationAggregator {

    private SimulationAggregator() {
    }

    public static SimulationResult averageResults(List<SimulationResult> results) {
        if (results == null || results.isEmpty()) {
            throw new IllegalArgumentException("La lista dei risultati non può essere vuota.");
        }

        SimulationResult first = results.get(0);

        double totalCompleted = 0.0;
        double totalRejected = 0.0;
        double totalAverageWaitingTime = 0.0;
        double totalAverageResponseTime = 0.0;
        double totalAverageServiceTime = 0.0;
        double totalThroughput = 0.0;
        double totalUtilization = 0.0;
        double totalAverageQueueLength = 0.0;
        double totalAverageUsersInSystem = 0.0;

        for (SimulationResult r : results) {
            totalCompleted += r.getCompletedRequests();
            totalRejected += r.getRejectedRequests();
            totalAverageWaitingTime += r.getAverageWaitingTime();
            totalAverageResponseTime += r.getAverageResponseTime();
            totalAverageServiceTime += r.getAverageServiceTime();
            totalThroughput += r.getThroughput();
            totalUtilization += r.getUtilization();
            totalAverageQueueLength += r.getAverageQueueLength();
            totalAverageUsersInSystem += r.getAverageUsersInSystem();
        }

        int n = results.size();

        SimulationResult averaged = new SimulationResult(
                first.getPolicyName() + " (avg " + n + " run)",
                first.getNumberOfServers(),
                first.getMaxQueueSize(),
                first.getSimulationDurationMillis(),
                first.getLambdaPerSecond(),
                first.getMinServiceTime(),
                first.getMaxServiceTime(),
                Math.round(totalCompleted / n),
                Math.round(totalRejected / n),
                totalAverageWaitingTime / n,
                totalAverageResponseTime / n,
                totalAverageServiceTime / n,
                totalThroughput / n,
                totalUtilization / n,
                totalAverageQueueLength / n,
                totalAverageUsersInSystem / n
        );

        Map<Integer, double[]> perServerTotals = new HashMap<>();

        for (SimulationResult r : results) {
            for (ServerMetric metric : r.getServerMetrics()) {
                double[] totals = perServerTotals.computeIfAbsent(metric.getServerId(), id -> new double[3]);
                totals[0] += metric.getServedRequests();
                totals[1] += metric.getUtilization();
                totals[2] += metric.getAverageBusyTimeMillis();
            }
        }

        averaged.addServerStat("Risultato medio calcolato su " + n + " run.");

        perServerTotals.keySet().stream().sorted().forEach(serverId -> {
            double[] totals = perServerTotals.get(serverId);
            long avgServedRequests = Math.round(totals[0] / n);
            double avgUtilization = totals[1] / n;
            double avgBusyTime = totals[2] / n;

            averaged.addServerMetric(new ServerMetric(
                    serverId,
                    avgServedRequests,
                    avgUtilization,
                    avgBusyTime
            ));

            averaged.addServerStat(String.format(
                    "Server %d -> richieste servite medie: %d, utilizzo medio: %.2f%%, busy medio: %.2f ms",
                    serverId,
                    avgServedRequests,
                    avgUtilization,
                    avgBusyTime
            ));
        });

        return averaged;
    }
}