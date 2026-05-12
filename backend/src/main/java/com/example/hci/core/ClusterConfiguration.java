package com.example.hci.core;

import com.example.hci.scheduler.Scheduler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClusterConfiguration {

    @Bean
    public Scheduler scheduler() {
        return new Scheduler();
    }

    @Bean
    public FailureManager failureManager() {
        return new FailureManager();
    }

    @Bean
    public ClusterManager clusterManager(Scheduler scheduler, FailureManager failureManager) {
        return new ClusterManager(scheduler, failureManager);
    }
}
