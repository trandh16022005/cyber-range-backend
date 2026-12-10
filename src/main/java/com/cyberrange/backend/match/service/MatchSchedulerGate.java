package com.cyberrange.backend.match.service;

import com.cyberrange.backend.common.exception.BusinessException;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class MatchSchedulerGate {

    private final AtomicBoolean ready =
            new AtomicBoolean(false);

    public boolean isReady() {
        return ready.get();
    }

    public void markReady() {
        ready.set(true);
    }

    public void close() {
        ready.set(false);
    }

    public void requireReady() {

        if (!isReady()) {
            throw new BusinessException(
                    "Match recovery has not completed"
            );
        }
    }
}
