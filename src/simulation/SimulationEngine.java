package simulation;

import policy.LoadBalancingPolicy;
import server.ServerNode;
import stats.StatisticsCollector;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class SimulationEngine {
    private final int numberOfServers;
    private final int maxQueueSize;
    private final long simulationDurationMillis;
    private final double lambdaPerSecond;
    private final long minServiceTime;
    private final long maxServiceTime;
    private final LoadBalancingPolicy policy;
    private final BiConsumer<Integer, Boolean> requestListener;

    public SimulationEngine(int numberOfServers,
                            int maxQueueSize,
                            long simulationDurationMillis,
                            double lambdaPerSecond,
                            long minServiceTime,
                            long maxServiceTime,
                            LoadBalancingPolicy policy) {
        this(numberOfServers, maxQueueSize, simulationDurationMillis, lambdaPerSecond, minServiceTime, maxServiceTime, policy, null);
    }

    public SimulationEngine(int numberOfServers,
                            int maxQueueSize,
                            long simulationDurationMillis,
                            double lambdaPerSecond,
                            long minServiceTime,
                            long maxServiceTime,
                            LoadBalancingPolicy policy,
                            BiConsumer<Integer, Boolean> requestListener) {

        if (numberOfServers <= 0) {
            throw new IllegalArgumentException("Il numero di server deve essere > 0");
        }
        if (maxQueueSize <= 0) {
            throw new IllegalArgumentException("La dimensione massima della coda deve essere > 0");
        }
        if (simulationDurationMillis <= 0) {
            throw new IllegalArgumentException("La durata della simulazione deve essere > 0");
        }
        if (lambdaPerSecond <= 0) {
            throw new IllegalArgumentException("lambdaPerSecond deve essere > 0");
        }
        if (minServiceTime < 0 || maxServiceTime < minServiceTime) {
            throw new IllegalArgumentException("Intervallo service time non valido");
        }
        if (policy == null) {
            throw new IllegalArgumentException("La policy non può essere null");
        }

        this.numberOfServers = numberOfServers;
        this.maxQueueSize = maxQueueSize;
        this.simulationDurationMillis = simulationDurationMillis;
        this.lambdaPerSecond = lambdaPerSecond;
        this.minServiceTime = minServiceTime;
        this.maxServiceTime = maxServiceTime;
        this.policy = policy;
        this.requestListener = requestListener;
    }

    public SimulationResult runSimulation() throws InterruptedException {
        StatisticsCollector statisticsCollector = new StatisticsCollector();
        List<ServerNode> servers = new ArrayList<>();
        List<Thread> serverThreads = new ArrayList<>();

        for (int i = 0; i < numberOfServers; i++) {
            ServerNode server = new ServerNode(i, maxQueueSize, statisticsCollector);
            servers.add(server);

            Thread serverThread = new Thread(server, "Server-" + i);
            serverThreads.add(serverThread);
            serverThread.start();
        }

        RequestGenerator generator = new RequestGenerator(
                servers,
                policy,
                statisticsCollector,
                lambdaPerSecond,
                minServiceTime,
                maxServiceTime,
                simulationDurationMillis,
                requestListener
        );

        Thread generatorThread = new Thread(generator, "RequestGenerator");

        long realStart = System.currentTimeMillis();
        generatorThread.start();
        generatorThread.join();

        for (ServerNode server : servers) {
            server.stopServer();
        }

        for (Thread t : serverThreads) {
            t.join();
        }

        long realEnd = System.currentTimeMillis();
        long totalElapsedTime = realEnd - realStart;

        return buildResult(statisticsCollector, servers, totalElapsedTime);
    }

    private SimulationResult buildResult(StatisticsCollector stats, List<ServerNode> servers, long totalTimeMillis) {
        double throughput = totalTimeMillis == 0
                ? 0.0
                : (stats.getCompletedRequests() * 1000.0) / totalTimeMillis;

        double totalUtilization = 0.0;

        for (ServerNode server : servers) {
            double utilization = totalTimeMillis == 0
                    ? 0.0
                    : (server.getBusyTime() * 100.0) / totalTimeMillis;

            totalUtilization += utilization;
        }

        double averageUtilization = servers.isEmpty()
                ? 0.0
                : totalUtilization / servers.size();

        double averageQueueLength = lambdaPerSecond * (stats.getAverageWaitingTime() / 1000.0);

        double averageUsersInSystem = lambdaPerSecond * (stats.getAverageResponseTime() / 1000.0);

        SimulationResult result = new SimulationResult(
                policy.getPolicyName(),
                numberOfServers,
                maxQueueSize,
                simulationDurationMillis,
                lambdaPerSecond,
                minServiceTime,
                maxServiceTime,
                stats.getCompletedRequests(),
                stats.getRejectedRequests(),
                stats.getAverageWaitingTime(),
                stats.getAverageResponseTime(),
                stats.getAverageServiceTime(),
                throughput,
                averageUtilization,
                averageQueueLength,
                averageUsersInSystem
        );

        for (ServerNode server : servers) {
            double utilization = totalTimeMillis == 0
                    ? 0.0
                    : (server.getBusyTime() * 100.0) / totalTimeMillis;

            result.addServerStat(String.format(
                    "Server %d -> richieste servite: %d, utilizzo: %.2f%%",
                    server.getServerId(),
                    server.getServedRequests(),
                    utilization
            ));
        }

        return result;
    }
}