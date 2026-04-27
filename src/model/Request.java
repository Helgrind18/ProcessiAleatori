package model;

public class Request {
    private final long id;
    private final long arrivalTime;
    private final long serviceTimeMillis;

    private long startServiceTime;
    private long completionTime;

    public Request(long id, long arrivalTime, long serviceTimeMillis) {
        this.id = id;
        this.arrivalTime = arrivalTime;
        this.serviceTimeMillis = serviceTimeMillis;
        this.startServiceTime = -1;
        this.completionTime = -1;
    }

    public long getId() {
        return id;
    }

    public long getArrivalTime() {
        return arrivalTime;
    }

    public long getServiceTimeMillis() {
        return serviceTimeMillis;
    }

    public long getStartServiceTime() {
        return startServiceTime;
    }

    public void setStartServiceTime(long startServiceTime) {
        this.startServiceTime = startServiceTime;
    }

    public long getCompletionTime() {
        return completionTime;
    }

    public void setCompletionTime(long completionTime) {
        this.completionTime = completionTime;
    }

    public long getWaitingTime() {
        if (startServiceTime < 0) return 0;
        return startServiceTime - arrivalTime;
    }

    public long getResponseTime() {
        if (completionTime < 0) return 0;
        return completionTime - arrivalTime;
    }

    @Override
    public String toString() {
        return "Request{id=" + id +
                ", arrivalTime=" + arrivalTime +
                ", serviceTimeMillis=" + serviceTimeMillis +
                '}';
    }
}