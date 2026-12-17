package com.cyberrange.backend.runtime;

import com.cyberrange.backend.lab.service.SshLabService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.event.ContextClosedEvent;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(name = "cyber.range.runtime.active", havingValue = "true")
final class ProductProcesses implements ApplicationRunner, ApplicationListener<ContextClosedEvent>, DisposableBean {
    private static final Logger LOG = LoggerFactory.getLogger(ProductProcesses.class);
    private final RuntimeTools tools;
    private final TrainingEnvironmentMonitor environmentMonitor;

    private volatile RuntimeStatus runtimeStatus =
            RuntimeStatus.STARTING;
    private final SshLabService labs;
    private final ConfigurableApplicationContext context;
    private WindowsProcessJob job;
    private WindowsProcessJob.Child frontend;
    private ScheduledExecutorService monitor;
    private Path frontendLog;
    private boolean frontendReady;

    ProductProcesses(
            RuntimeTools tools,
            SshLabService labs,
            ConfigurableApplicationContext context,
            TrainingEnvironmentMonitor environmentMonitor) {
        this.environmentMonitor = environmentMonitor;
        this.tools = tools;
        this.labs = labs;
        this.context = context;
        labs.allowStarts(false);
    }

    @Override
    public synchronized void run(ApplicationArguments arguments) throws IOException, InterruptedException {
        var logRoot = Files.createDirectories(tools.root().resolve("target/runtime-logs"));
        var logs = Files.createTempDirectory(logRoot, "startup-");
        frontendLog = logs.resolve("frontend.log");
        job = new WindowsProcessJob();
        try {
            var viteEnvironment = new HashMap<>(tools.childEnvironment());
            viteEnvironment.keySet().removeIf(name -> name.startsWith("DOCKER_"));
            viteEnvironment.put("VITE_BACKEND_PROXY_TARGET", ManagedRuntime.BACKEND);
            boolean lanDemo = "true".equalsIgnoreCase(
                    System.getenv("CYBER_RANGE_LAN_DEMO"));

            var frontendCommand = new java.util.ArrayList<String>();
            frontendCommand.add(tools.node());
            frontendCommand.add("node_modules/vite/bin/vite.js");

            if (lanDemo) {
                if (!Files.isRegularFile(
                        tools.root().resolve("frontend/dist/index.html"))) {
                    throw new IllegalStateException(
                            "Build the frontend before starting LAN Demo Mode.");
                }
                frontendCommand.add("preview");
            }

            frontendCommand.addAll(List.of(
                    "--host", lanDemo ? "0.0.0.0" : "127.0.0.1",
                    "--port", Integer.toString(ManagedRuntime.FRONTEND_PORT),
                    "--strictPort"));

            LOG.info("Frontend mode: {}", lanDemo ? "LAN_DEMO" : "LOCAL");

            frontend = job.start(frontendCommand,
                    tools.root().resolve("frontend"), viteEnvironment, frontendLog);
            awaitFrontend();
            frontendReady = true;
            labs.allowStarts(false);
            environmentMonitor.start();
            runtimeStatus = RuntimeStatus.READY;
            monitor = Executors.newSingleThreadScheduledExecutor(Thread.ofPlatform().daemon().name("cyber-range-process-monitor").factory());
            monitor.scheduleWithFixedDelay(this::checkProcesses, 2, 2, TimeUnit.SECONDS);
            LOG.info("Frontend ready at {} (PID {}, log {})", ManagedRuntime.FRONTEND, frontend.pid(), frontendLog);
        } catch (InterruptedException | RuntimeException error) {
            destroy();
            runtimeStatus = RuntimeStatus.FAILED;
            throw error;
        }
    }

    private void awaitFrontend() throws InterruptedException {
        long deadline = System.nanoTime() + Duration.ofSeconds(30).toNanos();
        do {
            requireAlive("Frontend", frontend, frontendLog);
            if (frontendResponds()) {
                return;
            }
            Thread.sleep(200);
        } while (System.nanoTime() < deadline);
        throw new IllegalStateException("Frontend did not respond on " + ManagedRuntime.FRONTEND + ". Review " + frontendLog);
    }

    private boolean frontendResponds() {
        HttpURLConnection request = null;
        try {
            request = (HttpURLConnection) URI.create(ManagedRuntime.FRONTEND).toURL().openConnection(Proxy.NO_PROXY);
            request.setConnectTimeout(500);
            request.setReadTimeout(1500);
            request.setInstanceFollowRedirects(false);
            return request.getResponseCode() == 200;
        } catch (IOException error) {
            return false;
        } finally {
            if (request != null) {
                request.disconnect();
            }
        }
    }

    private static void requireAlive(String name, WindowsProcessJob.Child child, Path log) {
        if (!child.alive()) {
            throw new IllegalStateException(name + " exited with code " + child.exitCode() + ". Review " + log);
        }
    }

    private synchronized void checkProcesses() {
        if (frontendReady && frontend != null && !frontend.alive()) {
            frontendReady = false;
            runtimeStatus = RuntimeStatus.DEGRADED;
            LOG.error("Frontend exited unexpectedly (code {}). Restart Cyber Range after reviewing {}", frontend.exitCode(), frontendLog);
        }
    }

    @Override
    public synchronized void onApplicationEvent(
            ContextClosedEvent event) {
        if (event.getApplicationContext() == context) {
            destroy();
        }
    }

    @Override
    public synchronized void destroy() {
        if (runtimeStatus == RuntimeStatus.STOPPED
                || runtimeStatus == RuntimeStatus.FAILED) {
            return;
        }

        runtimeStatus = RuntimeStatus.STOPPING;
        labs.allowStarts(false);
        environmentMonitor.close();
        if (monitor != null) {
            monitor.shutdownNow();
            monitor = null;
        }
        if (job != null) {
            frontendReady = false;
            job.close();
            job = null;
            LOG.info("Managed process tree closed.");
        }
        runtimeStatus = RuntimeStatus.STOPPED;
    }

    RuntimeStatus currentStatus() {
        return runtimeStatus;
    }
}
