package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.practice.challenge.eduvault.model.*;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class EduVaultWorkspaceAccessService {

    private final EduVaultService service;
    private final EduVaultDatabaseExplorer explorer;

    public EduVaultWorkspaceAccessService(
            EduVaultService service,
            EduVaultDatabaseExplorer explorer
    ) {
        this.service = service;
        this.explorer = explorer;
    }

    public List<EduVaultTableSchema> getTables(Long userId) {

        service.getSession(userId);

        return EduVaultWorkspaceAccessPolicy.readableTables()
                .stream()
                .map(table ->
                        explorer.schema(
                                EduVaultWorkspaceAccessPolicy
                                        .requireScope(table),
                                table
                        )
                )
                .toList();
    }

    public EduVaultTableSchema getSchema(
            Long userId,
            String tableName
    ) {

        service.getSession(userId);

        return explorer.schema(
                EduVaultWorkspaceAccessPolicy
                        .requireScope(tableName),
                tableName
        );
    }

    public EduVaultTablePage browse(
            Long userId,
            String tableName,
            int page,
            int size,
            String search
    ) {

        service.getSession(userId);

        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException(
                    "Invalid pagination parameters."
            );
        }

        if (search != null && search.length() > 200) {
            throw new BusinessException(
                    "Search text is too long."
            );
        }

        return explorer.browse(
                EduVaultWorkspaceAccessPolicy
                        .requireScope(tableName),
                tableName,
                page,
                size,
                search
        );
    }

    public Map<String, Object> getRecord(
            Long userId,
            String tableName,
            long recordId
    ) {

        service.getSession(userId);

        return requireReadableRecord(
                tableName,
                recordId
        );
    }

    public Map<String, Object> requireReadableRecord(
            String tableName,
            long recordId
    ) {

        return EduVaultWorkspaceAccessPolicy
                .requireReadableRecord(
                        explorer,
                        tableName,
                        recordId
                );
    }
}