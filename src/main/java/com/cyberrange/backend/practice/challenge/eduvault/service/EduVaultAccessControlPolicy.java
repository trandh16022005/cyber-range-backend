package com.cyberrange.backend.practice.challenge.eduvault.service;

import com.cyberrange.backend.practice.challenge.eduvault.data.EduVaultVirtualDatabase;
import com.cyberrange.backend.practice.challenge.eduvault.model.IdentityManagement.Account;
import com.cyberrange.backend.practice.challenge.eduvault.model.IdentityManagement.Role;
import com.cyberrange.backend.practice.challenge.eduvault.model.IdentityManagement.Permission;

import java.util.List;
import java.util.Optional;

public final class EduVaultAccessControlPolicy {

    private EduVaultAccessControlPolicy() {
    }

    // =========================================================
    // ACCOUNT RESOLUTION
    // =========================================================

    public static Optional<Account> findActiveAccount(
            long accountId
    ) {

        if (accountId <= 0) {
            return Optional.empty();
        }

        return EduVaultVirtualDatabase.dataset()
                .accounts()
                .stream()
                .filter(account ->
                        account.accountId() == accountId
                )
                .filter(account ->
                        "ACTIVE".equals(account.accountStatus())
                )
                .filter(account ->
                        findActiveRole(account.roleId())
                                .isPresent()
                )
                .findFirst();
    }

    public static Account requireActiveAccount(
            long accountId
    ) {

        return findActiveAccount(accountId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Active account is required."
                        )
                );
    }

    // =========================================================
    // ROLE RESOLUTION
    // =========================================================

    public static Optional<Role> findActiveRole(
            long roleId
    ) {

        return EduVaultVirtualDatabase.dataset()
                .roles()
                .stream()
                .filter(role ->
                        role.roleId() == roleId
                )
                .filter(role ->
                        "ACTIVE".equals(role.status())
                )
                .findFirst();
    }

    public static String roleCode(long accountId) {

        Account account =
                requireActiveAccount(accountId);

        return findActiveRole(account.roleId())
                .orElseThrow()
                .roleCode();
    }

    // =========================================================
    // PERMISSION RESOLUTION
    // =========================================================

    public static List<Permission> permissions(
            long accountId
    ) {

        return findActiveAccount(accountId)
                .map(account ->
                        EduVaultVirtualDatabase.dataset()
                                .permissions()
                                .stream()
                                .filter(permission ->
                                        permission.roleId()
                                                == account.roleId()
                                )
                                .toList()
                )
                .orElseGet(List::of);
    }

    public static Optional<Permission> findPermission(
            long accountId,
            String resourceName,
            String actionType
    ) {

        if (resourceName == null
                || resourceName.isBlank()
                || actionType == null
                || actionType.isBlank()) {

            return Optional.empty();
        }

        return permissions(accountId)
                .stream()
                .filter(permission ->
                        resourceName.equals(
                                permission.resourceName()
                        )
                )
                .filter(permission ->
                        actionType.equals(
                                permission.actionType()
                        )
                )
                .findFirst();
    }

    public static boolean hasPermission(
            long accountId,
            String resourceName,
            String actionType
    ) {

        return findPermission(
                accountId,
                resourceName,
                actionType
        ).isPresent();
    }

    public static Permission requirePermission(
            long accountId,
            String resourceName,
            String actionType
    ) {

        return findPermission(
                accountId,
                resourceName,
                actionType
        ).orElseThrow(() ->
                new IllegalStateException(
                        "Access denied by EduVault policy."
                )
        );
    }

    // =========================================================
    // READ PERMISSIONS
    // =========================================================

    public static boolean hasReadPermission(
            long accountId,
            String resourceName
    ) {

        return hasPermission(
                accountId,
                resourceName,
                "READ"
        );
    }

    public static List<String> readableTables(
            long accountId
    ) {

        return permissions(accountId)
                .stream()
                .filter(permission ->
                        "READ".equals(permission.actionType())
                )
                .map(Permission::resourceName)
                .filter(EduVaultVirtualDatabase::tableExists)
                .distinct()
                .sorted()
                .toList();
    }

    // =========================================================
    // ACADEMIC APPROVAL POLICY
    // =========================================================

    public static boolean canSubmitGradeChangeRequest(
            long accountId
    ) {

        return hasPermission(
                accountId,
                "grade_change_requests",
                "SUBMIT_REQUEST"
        );
    }

    public static boolean canReviewGradeChangeRequest(
            long reviewerAccountId,
            long requesterAccountId
    ) {

        if (reviewerAccountId == requesterAccountId) {
            return false;
        }

        if (findActiveAccount(requesterAccountId).isEmpty()) {
            return false;
        }

        return hasPermission(
                reviewerAccountId,
                "grade_change_requests",
                "REVIEW_REQUEST"
        );
    }

    // =========================================================
    // SECURITY REVIEW POLICY
    // =========================================================

    public static boolean canReviewSecurityAlert(
            long accountId
    ) {

        return hasPermission(
                accountId,
                "security_alerts",
                "REVIEW_ALERT"
        );
    }
}
