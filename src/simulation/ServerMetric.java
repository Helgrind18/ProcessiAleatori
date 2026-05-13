package simulation;

public class ServerMetric {
    private final int serverId;
    private final long servedRequests;
    private final double utilization;
    private final double averageBusyTimeMillis;

    public ServerMetric(int serverId, long servedRequests, double utilization, double averageBusyTimeMillis) {
        this.serverId = serverId;
        this.servedRequests = servedRequests;
        this.utilization = utilization;
        this.averageBusyTimeMillis = averageBusyTimeMillis;
    }

    public int getServerId() {
        return serverId;
    }

    public long getServedRequests() {
        return servedRequests;
    }

    public double getUtilization() {
        return utilization;
    }

    public double getAverageBusyTimeMillis() {
        return averageBusyTimeMillis;
    }
}
