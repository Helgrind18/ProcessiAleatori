package simulation;

import java.util.List;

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

        averaged.addServerStat("Risultato medio calcolato su " + n + " run.");

        return averaged;
    }
}