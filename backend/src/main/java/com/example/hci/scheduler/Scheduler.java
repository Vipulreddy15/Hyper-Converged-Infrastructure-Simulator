package com.example.hci.scheduler;

import com.example.hci.core.Node;
import com.example.hci.core.Workload;

import java.util.Collection;
import java.util.Comparator;
import java.util.Optional;

public class Scheduler {
    public Optional<Node> selectLeastLoadedNode(Collection<Node> nodes, Workload workload) {
        return nodes.stream()
                .filter(node -> node.canHost(workload))
                .min(Comparator.comparingDouble(Node::getLoadScore));
    }
}
