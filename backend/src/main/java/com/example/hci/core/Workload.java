package com.example.hci.core;

public class Workload {
    private String id;
    private int cpuRequired;
    private int ramRequired;
    private String assignedNodeId;

    public Workload(String id, int cpuRequired, int ramRequired) {
        this.id = id;
        this.cpuRequired = cpuRequired;
        this.ramRequired = ramRequired;
    }

    public String getId() {
        return id;
    }

    public int getCpuRequired() {
        return cpuRequired;
    }

    public int getRamRequired() {
        return ramRequired;
    }

    public String getAssignedNodeId() {
        return assignedNodeId;
    }

    public void setAssignedNodeId(String assignedNodeId) {
        this.assignedNodeId = assignedNodeId;
    }
}
