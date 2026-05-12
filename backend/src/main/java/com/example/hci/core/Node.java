package com.example.hci.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Node {
    private final String id;
    private final int totalCpu;
    private final int totalRam;
    private int usedCpu;
    private int usedRam;
    private boolean active;
    private final List<Workload> workloads;

    public Node(String id, int totalCpu, int totalRam) {
        this.id = id;
        this.totalCpu = totalCpu;
        this.totalRam = totalRam;
        this.usedCpu = 0;
        this.usedRam = 0;
        this.active = true;
        this.workloads = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public int getTotalCpu() {
        return totalCpu;
    }

    public int getTotalRam() {
        return totalRam;
    }

    public int getUsedCpu() {
        return usedCpu;
    }

    public int getUsedRam() {
        return usedRam;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<Workload> getWorkloads() {
        return Collections.unmodifiableList(workloads);
    }

    public boolean canHost(Workload workload) {
        if (!active) {
            return false;
        }
        return usedCpu + workload.getCpuRequired() <= totalCpu
                && usedRam + workload.getRamRequired() <= totalRam;
    }

    public boolean deployWorkload(Workload workload) {
        if (!canHost(workload)) {
            return false;
        }
        usedCpu += workload.getCpuRequired();
        usedRam += workload.getRamRequired();
        workloads.add(workload);
        workload.setAssignedNodeId(id);
        return true;
    }

    public void removeWorkload(Workload workload) {
        if (workloads.remove(workload)) {
            usedCpu -= workload.getCpuRequired();
            usedRam -= workload.getRamRequired();
            workload.setAssignedNodeId(null);
        }
    }

    public List<Workload> drainWorkloads() {
        List<Workload> drained = new ArrayList<>(workloads);
        for (Workload workload : drained) {
            workload.setAssignedNodeId(null);
        }
        workloads.clear();
        usedCpu = 0;
        usedRam = 0;
        return drained;
    }

    public double getLoadScore() {
        double cpuLoad = totalCpu == 0 ? 1.0 : (double) usedCpu / totalCpu;
        double ramLoad = totalRam == 0 ? 1.0 : (double) usedRam / totalRam;
        return (cpuLoad + ramLoad) / 2.0;
    }
}
