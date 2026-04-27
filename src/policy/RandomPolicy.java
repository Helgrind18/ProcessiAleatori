package policy;

import model.Request;
import server.ServerNode;

import java.util.List;
import java.util.Random;

public class RandomPolicy implements LoadBalancingPolicy {
    private final Random random = new Random();

    @Override
    public ServerNode selectServer(List<ServerNode> servers, Request request) {
        if (servers == null || servers.isEmpty()) {
            throw new IllegalArgumentException("La lista dei server non può essere vuota.");
        }

        int index = random.nextInt(servers.size());
        return servers.get(index);
    }

    @Override
    public String getPolicyName() {
        return "Random";
    }
}