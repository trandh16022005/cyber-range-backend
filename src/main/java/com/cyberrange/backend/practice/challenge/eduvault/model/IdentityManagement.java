package com.cyberrange.backend.practice.challenge.eduvault.model;

import java.time.Instant;

public final class IdentityManagement {

    private IdentityManagement() {
    }

    public record Account(
            long accountId,
            String username,
            String displayName,
            long roleId,
            Long studentId,
            Long lecturerId,
            Long facultyId,
            String accountStatus,
            Instant lastLoginAt,
            Instant createdAt
    ) {
    }

    public record Role(
            long roleId,
            String roleCode,
            String roleName,
            String description,
            String status
    ) {
    }

    public record Permission(
            long permissionId,
            long roleId,
            String resourceName,
            String actionType,
            String accessScope,
            String dataVisibility,
            String policyReference,
            Instant grantedAt
    ) {
    }
}
