package gui;

public class ScenarioConfig {
    private final int numberOfServers;
    private final int maxQueueSize;
    private final long durationMillis;
    private final double lambda;
    private final long minServiceTime;
    private final long maxServiceTime;
    private final String policyName;
    private final int numberOfRuns;

    public ScenarioConfig(int numberOfServers,
                          int maxQueueSize,
                          long durationMillis,
                          double lambda,
                          long minServiceTime,
                          long maxServiceTime,
                          String policyName,
                          int numberOfRuns) {
        this.numberOfServers = numberOfServers;
        this.maxQueueSize = maxQueueSize;
        this.durationMillis = durationMillis;
        this.lambda = lambda;
        this.minServiceTime = minServiceTime;
        this.maxServiceTime = maxServiceTime;
        this.policyName = policyName;
        this.numberOfRuns = numberOfRuns;
    }

    public int getNumberOfServers() {
        return numberOfServers;
    }

    public int getMaxQueueSize() {
        return maxQueueSize;
    }

    public long getDurationMillis() {
        return durationMillis;
    }

    public double getLambda() {
        return lambda;
    }

    public long getMinServiceTime() {
        return minServiceTime;
    }

    public long getMaxServiceTime() {
        return maxServiceTime;
    }

    public String getPolicyName() {
        return policyName;
    }

    public int getNumberOfRuns() {
        return numberOfRuns;
    }

    public String[] toRow() {
        return new String[]{
                policyName,
                String.valueOf(numberOfServers),
                String.valueOf(maxQueueSize),
                String.valueOf(durationMillis),
                String.valueOf(lambda),
                String.valueOf(minServiceTime),
                String.valueOf(maxServiceTime),
                String.valueOf(numberOfRuns)
        };
    }

    @Override
    public String toString() {
        return policyName
                + " | srv=" + numberOfServers
                + " | queue=" + maxQueueSize
                + " | λ=" + lambda
                + " | runs=" + numberOfRuns;
    }
}