package server;

import model.Request;
import stats.StatisticsCollector;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class ServerNode implements Runnable {
    private final int serverId;
    private final BlockingQueue<Request> queue;
    private final StatisticsCollector statisticsCollector;

    private volatile boolean running = true;
    private long busyTime = 0L;
    private long servedRequests = 0L;

    public ServerNode(int serverId, int maxQueueSize, StatisticsCollector statisticsCollector) {
        this.serverId = serverId;
        this.queue = new LinkedBlockingQueue<>(maxQueueSize);
        this.statisticsCollector = statisticsCollector;
    }

    public int getServerId() {
        return serverId;
    }

    public int getQueueLength() {
        return queue.size();
    }

    public long getBusyTime() {
        return busyTime;
    }

    public long getServedRequests() {
        return servedRequests;
    }

    public boolean submitRequest(Request request) {
        return queue.offer(request);
    }

    public void stopServer() {
        running = false;
    }

    @Override
    public void run() {
        while (running || !queue.isEmpty()) {
            try {
                Request request = queue.poll(100, TimeUnit.MILLISECONDS);

                if (request == null) {
                    continue;
                }

                long start = System.currentTimeMillis();
                request.setStartServiceTime(start);

                long serviceTime = request.getServiceTimeMillis();
                Thread.sleep(serviceTime);

                long completion = System.currentTimeMillis();
                request.setCompletionTime(completion);

                busyTime += serviceTime;
                servedRequests++;

                statisticsCollector.recordCompletedRequest(
                        request.getWaitingTime(),
                        request.getResponseTime(),
                        serviceTime
                );

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}