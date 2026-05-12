package com.example.hci.core;

import com.example.hci.scheduler.Scheduler;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ClusterManager {
    private final Map<String, Node> nodes;
    private final Scheduler scheduler;
    private final FailureManager failureManager;

    public ClusterManager(Scheduler scheduler, FailureManager failureManager) {
        this.nodes = new LinkedHashMap<>();
        this.scheduler = scheduler;
        this.failureManager = failureManager;
    }

    public synchronized Node addNode(String nodeId, int totalCpu, int totalRam) {
        if (nodes.containsKey(nodeId)) {
            throw new IllegalArgumentException("Node already exists: " + nodeId);
        }

        Node node = new Node(nodeId, totalCpu, totalRam);
        nodes.put(nodeId, node);
        return node;
    }

    public synchronized String deployWorkload(String workloadId, int cpuRequired, int ramRequired) {
        Workload workload = new Workload(workloadId, cpuRequired, ramRequired);

        Optional<Node> targetNode = scheduler.selectLeastLoadedNode(getAllNodes(), workload);
        if (targetNode.isEmpty() || !targetNode.get().deployWorkload(workload)) {
            throw new IllegalStateException("Insufficient active resources to deploy workload: " + workloadId);
        }

        return targetNode.get().getId();
    }

    public synchronized List<String> failNode(String nodeId) {
        Node failedNode = nodes.get(nodeId);
        if (failedNode == null) {
            throw new IllegalArgumentException("Node not found: " + nodeId);
        }
        if (!failedNode.isActive()) {
            throw new IllegalStateException("Node already failed: " + nodeId);
        }

        List<Node> candidateNodes = getAllNodes().stream()
                .filter(node -> !node.getId().equals(nodeId) && node.isActive())
                .toList();

        List<Workload> undistributed = failureManager.failNodeAndRedistribute(failedNode, candidateNodes, scheduler);
        return undistributed.stream().map(Workload::getId).toList();
    }

    public synchronized Map<String, Object> getClusterStatus() {
        List<Map<String, Object>> nodeStatuses = new ArrayList<>();
        int totalCpu = 0;
        int totalRam = 0;
        int usedCpu = 0;
        int usedRam = 0;

        for (Node node : nodes.values()) {
            totalCpu += node.getTotalCpu();
            totalRam += node.getTotalRam();
            usedCpu += node.getUsedCpu();
            usedRam += node.getUsedRam();

            Map<String, Object> nodeInfo = new HashMap<>();
            nodeInfo.put("id", node.getId());
            nodeInfo.put("active", node.isActive());
            nodeInfo.put("totalCpu", node.getTotalCpu());
            nodeInfo.put("usedCpu", node.getUsedCpu());
            nodeInfo.put("totalRam", node.getTotalRam());
            nodeInfo.put("usedRam", node.getUsedRam());
            nodeInfo.put("workloads", node.getWorkloads().stream().map(Workload::getId).toList());
            nodeStatuses.add(nodeInfo);
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalNodes", nodes.size());
        summary.put("activeNodes", nodes.values().stream().filter(Node::isActive).count());
        summary.put("totalCpu", totalCpu);
        summary.put("usedCpu", usedCpu);
        summary.put("totalRam", totalRam);
        summary.put("usedRam", usedRam);

        Map<String, Object> status = new HashMap<>();
        status.put("summary", summary);
        status.put("nodes", nodeStatuses);
        return status;
    }

    private Collection<Node> getAllNodes() {
        return nodes.values();
    }
}
