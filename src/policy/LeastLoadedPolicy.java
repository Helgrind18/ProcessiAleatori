package policy;

import model.Request;
import server.ServerNode;

import java.util.List;

public class LeastLoadedPolicy implements LoadBalancingPolicy {

    @Override
    public ServerNode selectServer(List<ServerNode> servers, Request request) {
        if (servers == null || servers.isEmpty()) {
            throw new IllegalArgumentException("La lista dei server non può essere vuota.");
        }

        ServerNode best = servers.get(0);

        for (ServerNode server : servers) {
            if (server.getQueueLength() < best.getQueueLength()) {
                best = server;
            }
        }

        return best;
    }

    @Override
    public String getPolicyName() {
        return "Least Loaded";
    }
}