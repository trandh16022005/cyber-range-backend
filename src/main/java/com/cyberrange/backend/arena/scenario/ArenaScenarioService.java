package com.cyberrange.backend.arena.scenario;

import com.cyberrange.backend.arena.enums.ArenaType;
import com.cyberrange.backend.common.exception.BusinessException;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class ArenaScenarioService {

    private final SshScenarioCatalog sshCatalog;

    public ArenaScenarioService(
            SshScenarioCatalog sshCatalog
    ) {
        this.sshCatalog = sshCatalog;
    }

    public List<ArenaScenarioDefinition> list(
            ArenaType type
    ) {
        Objects.requireNonNull(type, "type");

        return switch (type) {
            case SSH -> sshCatalog.list();
            case WEB -> List.of();
        };
    }

    public ArenaScenarioDefinition require(
            ArenaType type,
            String code
    ) {
        if (code == null || code.isBlank()) {
            throw new BusinessException(
                    "Scenario code is required"
            );
        }

        return list(type).stream()
                .filter(item -> item.code().equals(code))
                .findFirst()
                .orElseThrow(() ->
                        new BusinessException(
                                "Arena scenario is not available"
                        ));
    }

    public int count(ArenaType type) {
        return list(type).size();
    }
}
