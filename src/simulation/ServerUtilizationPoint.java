package simulation;

public class ServerUtilizationPoint {
    private final int serverId;
    private final long elapsedMillis;
    private final double utilization;

    public ServerUtilizationPoint(int serverId, long elapsedMillis, double utilization) {
        this.serverId = serverId;
        this.elapsedMillis = elapsedMillis;
        this.utilization = utilization;
    }

    public int getServerId() {
        return serverId;
    }

    public long getElapsedMillis() {
        return elapsedMillis;
    }

    public double getUtilization() {
        return utilization;
    }
}
