package com.cyberrange.backend.runtime;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class RuntimeStatusService {

    private final ObjectProvider<ProductProcesses> processes;
    private final ObjectProvider<TrainingEnvironmentMonitor> monitors;

    public RuntimeStatusService(
            ObjectProvider<ProductProcesses> processes,
            ObjectProvider<TrainingEnvironmentMonitor> monitors
    ) {
        this.processes = processes;
        this.monitors = monitors;
    }

    public RuntimeStatusResponse current() {
        return resolve(false);
    }

    public RuntimeStatusResponse refresh() {
        return resolve(true);
    }

    private RuntimeStatusResponse resolve(boolean refresh) {

        var process = processes.getIfAvailable();
        var monitor = monitors.getIfAvailable();

        if (process == null || monitor == null) {
            return new RuntimeStatusResponse(
                    false,
                    null,
                    TrainingEnvironmentStatus.UNAVAILABLE,
                    null,
                    "Managed runtime monitoring is disabled.",
                    0,
                    false
            );
        }

        var runtime = process.currentStatus();

        boolean refreshAvailable =
                runtime == RuntimeStatus.READY
                        || runtime == RuntimeStatus.DEGRADED;

        var snapshot = refresh && refreshAvailable
                ? monitor.refresh()
                : monitor.current();

        runtime = process.currentStatus();

        refreshAvailable =
                runtime == RuntimeStatus.READY
                        || runtime == RuntimeStatus.DEGRADED;

        return new RuntimeStatusResponse(
                true,
                runtime,
                snapshot.status(),
                snapshot.checkedAt(),
                snapshot.message(),
                TrainingEnvironmentMonitor.CHECK_INTERVAL_SECONDS,
                refreshAvailable
        );
    }
}