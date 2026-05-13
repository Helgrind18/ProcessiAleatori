package simulation;

import java.util.ArrayList;
import java.util.List;

public class SimulationResult {
    private final String policyName;
    private final int numberOfServers;
    private final int maxQueueSize;
    private final long simulationDurationMillis;
    private final double lambdaPerSecond;
    private final long minServiceTime;
    private final long maxServiceTime;

    private final long completedRequests;
    private final long rejectedRequests;
    private final double averageWaitingTime;
    private final double averageResponseTime;
    private final double averageServiceTime;
    private final double throughput;

    private final double utilization;
    private final double averageQueueLength;
    private final double averageUsersInSystem;

    private final List<String> serverStats = new ArrayList<>();
    private final List<ServerMetric> serverMetrics = new ArrayList<>();

    public SimulationResult(String policyName,
                            int numberOfServers,
                            int maxQueueSize,
                            long simulationDurationMillis,
                            double lambdaPerSecond,
                            long minServiceTime,
                            long maxServiceTime,
                            long completedRequests,
                            long rejectedRequests,
                            double averageWaitingTime,
                            double averageResponseTime,
                            double averageServiceTime,
                            double throughput,
                            double utilization,
                            double averageQueueLength,
                            double averageUsersInSystem) {
        this.policyName = policyName;
        this.numberOfServers = numberOfServers;
        this.maxQueueSize = maxQueueSize;
        this.simulationDurationMillis = simulationDurationMillis;
        this.lambdaPerSecond = lambdaPerSecond;
        this.minServiceTime = minServiceTime;
        this.maxServiceTime = maxServiceTime;
        this.completedRequests = completedRequests;
        this.rejectedRequests = rejectedRequests;
        this.averageWaitingTime = averageWaitingTime;
        this.averageResponseTime = averageResponseTime;
        this.averageServiceTime = averageServiceTime;
        this.throughput = throughput;
        this.utilization = utilization;
        this.averageQueueLength = averageQueueLength;
        this.averageUsersInSystem = averageUsersInSystem;
    }

    public void addServerStat(String stat) {
        serverStats.add(stat);
    }

    public void addServerMetric(ServerMetric metric) {
        serverMetrics.add(metric);
    }

    public String getPolicyName() {
        return policyName;
    }

    public int getNumberOfServers() {
        return numberOfServers;
    }

    public int getMaxQueueSize() {
        return maxQueueSize;
    }

    public long getSimulationDurationMillis() {
        return simulationDurationMillis;
    }

    public double getLambdaPerSecond() {
        return lambdaPerSecond;
    }

    public long getMinServiceTime() {
        return minServiceTime;
    }

    public long getMaxServiceTime() {
        return maxServiceTime;
    }

    public long getCompletedRequests() {
        return completedRequests;
    }

    public long getRejectedRequests() {
        return rejectedRequests;
    }

    public double getAverageWaitingTime() {
        return averageWaitingTime;
    }

    public double getAverageResponseTime() {
        return averageResponseTime;
    }

    public double getAverageServiceTime() {
        return averageServiceTime;
    }

    public double getThroughput() {
        return throughput;
    }

    public double getUtilization() {
        return utilization;
    }

    public double getAverageQueueLength() {
        return averageQueueLength;
    }

    public double getAverageUsersInSystem() {
        return averageUsersInSystem;
    }

    public List<String> getServerStats() {
        return serverStats;
    }

    public List<ServerMetric> getServerMetrics() {
        return serverMetrics;
    }

    public String getScenarioLabel() {
        return policyName + " | srv=" + numberOfServers + " | λ=" + String.format("%.2f", lambdaPerSecond);
    }

    public String toFormattedString() {
        StringBuilder sb = new StringBuilder();

        sb.append("==========================================\n");
        sb.append("RISULTATI DELLA SIMULAZIONE\n");
        sb.append("==========================================\n");
        sb.append("Policy: ").append(policyName).append("\n");
        sb.append("Numero server: ").append(numberOfServers).append("\n");
        sb.append("Max queue size per server: ").append(maxQueueSize).append("\n");
        sb.append("Durata simulazione (ms): ").append(simulationDurationMillis).append("\n");
        sb.append("Lambda (req/s): ").append(lambdaPerSecond).append("\n");
        sb.append("Service time min (ms): ").append(minServiceTime).append("\n");
        sb.append("Service time max (ms): ").append(maxServiceTime).append("\n");
        sb.append("------------------------------------------\n");
        sb.append("Richieste completate: ").append(completedRequests).append("\n");
        sb.append("Richieste rifiutate: ").append(rejectedRequests).append("\n");
        sb.append(String.format("Tempo medio di attesa in coda (ms): %.2f%n", averageWaitingTime));
        sb.append(String.format("Tempo medio di risposta (ms): %.2f%n", averageResponseTime));
        sb.append(String.format("Tempo medio sotto servizio (ms): %.2f%n", averageServiceTime));
        sb.append(String.format("Produttività / Throughput (req/s): %.2f%n", throughput));
        sb.append(String.format("Fattore di utilizzazione medio: %.2f%%%n", utilization));
        sb.append(String.format("Lunghezza media della coda: %.2f%n", averageQueueLength));
        sb.append(String.format("Utenti medi presenti nel sistema: %.2f%n", averageUsersInSystem));
        sb.append("------------------------------------------\n");

        for (String stat : serverStats) {
            sb.append(stat).append("\n");
        }

        sb.append("==========================================\n");
        return sb.toString();
    }
}