package com.example.hci.controller;

import com.example.hci.core.ClusterManager;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/")
@CrossOrigin(origins = "*")
public class ClusterController {

    private final ClusterManager clusterManager;

    public ClusterController(ClusterManager clusterManager) {
        this.clusterManager = clusterManager;
    }

    @PostMapping("/nodes")
    public ResponseEntity<Map<String, Object>> addNode(@RequestBody AddNodeRequest request) {
        clusterManager.addNode(request.id(), request.totalCpu(), request.totalRam());

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Node added successfully");
        response.put("nodeId", request.id());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/deploy")
    public ResponseEntity<Map<String, Object>> deployWorkload(@RequestBody DeployWorkloadRequest request) {
        String nodeId = clusterManager.deployWorkload(request.id(), request.cpuRequired(), request.ramRequired());

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Workload deployed successfully");
        response.put("workloadId", request.id());
        response.put("nodeId", nodeId);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/fail-node")
    public ResponseEntity<Map<String, Object>> failNode(@RequestBody FailNodeRequest request) {
        List<String> undistributed = clusterManager.failNode(request.nodeId());

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Node failed and workloads redistributed");
        response.put("nodeId", request.nodeId());
        response.put("undistributedWorkloads", undistributed);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/cluster-status")
    public ResponseEntity<Map<String, Object>> getClusterStatus() {
        return ResponseEntity.ok(clusterManager.getClusterStatus());
    }

    public record AddNodeRequest(String id, int totalCpu, int totalRam) {}

    public record DeployWorkloadRequest(String id, int cpuRequired, int ramRequired) {}

    public record FailNodeRequest(String nodeId) {}
}
