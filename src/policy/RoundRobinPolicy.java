package policy;

import model.Request;
import server.ServerNode;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class RoundRobinPolicy implements LoadBalancingPolicy {
    private final AtomicInteger currentIndex = new AtomicInteger(0);

    @Override
    public ServerNode selectServer(List<ServerNode> servers, Request request) {
        if (servers == null || servers.isEmpty()) {
            throw new IllegalArgumentException("La lista dei server non può essere vuota.");
        }

        int index = Math.floorMod(currentIndex.getAndIncrement(), servers.size());
        return servers.get(index);
    }

    @Override
    public String getPolicyName() {
        return "Round Robin";
    }
}