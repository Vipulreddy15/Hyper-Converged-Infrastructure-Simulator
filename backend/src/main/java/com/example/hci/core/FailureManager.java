package com.example.hci.core;

import com.example.hci.scheduler.Scheduler;

import java.util.ArrayList;
import java.util.List;

public class FailureManager {

    public List<Workload> failNodeAndRedistribute(Node failedNode, List<Node> candidateNodes, Scheduler scheduler) {
        failedNode.setActive(false);
        List<Workload> workloadsToRedistribute = failedNode.drainWorkloads();
        List<Workload> undistributed = new ArrayList<>();

        for (Workload workload : workloadsToRedistribute) {
            boolean placed = scheduler.selectLeastLoadedNode(candidateNodes, workload)
                    .map(node -> node.deployWorkload(workload))
                    .orElse(false);

            if (!placed) {
                undistributed.add(workload);
            }
        }

        return undistributed;
    }
}
