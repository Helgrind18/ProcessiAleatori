package policy;

import model.Request;
import server.ServerNode;

import java.util.List;

public interface LoadBalancingPolicy {
    ServerNode selectServer(List<ServerNode> servers, Request request);
    String getPolicyName();
}