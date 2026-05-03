package simulation;

import model.Request;
import policy.LoadBalancingPolicy;
import server.ServerNode;
import stats.StatisticsCollector;
import util.RandomUtils;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiConsumer;

public class RequestGenerator implements Runnable {
    private final List<ServerNode> servers;
    private final LoadBalancingPolicy policy;
    private final StatisticsCollector statisticsCollector;
    private final double lambdaPerSecond;
    private final long minServiceTime;
    private final long maxServiceTime;
    private final long simulationDurationMillis;
    private final BiConsumer<Integer, Boolean> requestListener;

    private final AtomicLong requestIdGenerator = new AtomicLong(0);
    private volatile boolean running = true;

    public RequestGenerator(List<ServerNode> servers,
                            LoadBalancingPolicy policy,
                            StatisticsCollector statisticsCollector,
                            double lambdaPerSecond,
                            long minServiceTime,
                            long maxServiceTime,
                            long simulationDurationMillis,
                            BiConsumer<Integer, Boolean> requestListener) {
        this.servers = servers;
        this.policy = policy;
        this.statisticsCollector = statisticsCollector;
        this.lambdaPerSecond = lambdaPerSecond;
        this.minServiceTime = minServiceTime;
        this.maxServiceTime = maxServiceTime;
        this.simulationDurationMillis = simulationDurationMillis;
        this.requestListener = requestListener;
    }

    public void stopGenerator() {
        running = false;
    }

    @Override
    public void run() {
        long simulationStart = System.currentTimeMillis();

        while (running && (System.currentTimeMillis() - simulationStart < simulationDurationMillis)) {
            try {
                long interArrival = RandomUtils.exponentialTimeMillis(lambdaPerSecond);
                Thread.sleep(interArrival);

                long now = System.currentTimeMillis();
                long elapsed = now - simulationStart;
                if (elapsed > simulationDurationMillis) {
                    break;
                }

                long serviceTime = RandomUtils.uniformTimeMillis(minServiceTime, maxServiceTime);

                Request request = new Request(
                        requestIdGenerator.incrementAndGet(),
                        now,
                        serviceTime
                );

                ServerNode selectedServer = policy.selectServer(servers, request);
                boolean accepted = selectedServer.submitRequest(request);

                if (requestListener != null) {
                    requestListener.accept(selectedServer.getServerId(), accepted);
                }

                if (!accepted) {
                    statisticsCollector.recordRejectedRequest();
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}