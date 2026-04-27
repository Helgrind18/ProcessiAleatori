package stats;

import java.util.concurrent.atomic.AtomicLong;

public class StatisticsCollector {
    private final AtomicLong completedRequests = new AtomicLong(0);
    private final AtomicLong rejectedRequests = new AtomicLong(0);
    private final AtomicLong totalWaitingTime = new AtomicLong(0);
    private final AtomicLong totalResponseTime = new AtomicLong(0);
    private final AtomicLong totalServiceTime = new AtomicLong(0);

    public void recordCompletedRequest(long waitingTime, long responseTime, long serviceTime) {
        completedRequests.incrementAndGet();
        totalWaitingTime.addAndGet(waitingTime);
        totalResponseTime.addAndGet(responseTime);
        totalServiceTime.addAndGet(serviceTime);
    }

    public void recordRejectedRequest() {
        rejectedRequests.incrementAndGet();
    }

    public long getCompletedRequests() {
        return completedRequests.get();
    }

    public long getRejectedRequests() {
        return rejectedRequests.get();
    }

    public double getAverageWaitingTime() {
        long completed = completedRequests.get();
        return completed == 0 ? 0.0 : (double) totalWaitingTime.get() / completed;
    }

    public double getAverageResponseTime() {
        long completed = completedRequests.get();
        return completed == 0 ? 0.0 : (double) totalResponseTime.get() / completed;
    }

    public double getAverageServiceTime() {
        long completed = completedRequests.get();
        return completed == 0 ? 0.0 : (double) totalServiceTime.get() / completed;
    }
}