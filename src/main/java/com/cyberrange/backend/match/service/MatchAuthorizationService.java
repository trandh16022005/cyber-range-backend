package com.cyberrange.backend.match.service;

import com.cyberrange.backend.exercise.repository.ExerciseParticipantRepository;
import com.cyberrange.backend.match.enums.MatchAccessRole;
import com.cyberrange.backend.user.entity.User;
import com.cyberrange.backend.user.repository.UserRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MatchAuthorizationService {

    private final UserRepository users;
    private final ExerciseParticipantRepository participants;

    public MatchAuthorizationService(
            UserRepository users,
            ExerciseParticipantRepository participants
    ) {
        this.users = users;
        this.participants = participants;
    }

    public User requireCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof Jwt jwt)) {

            throw denied();
        }

        Long userId;

        try {
            userId = Long.parseLong(jwt.getSubject());
        } catch (RuntimeException exception) {
            throw denied();
        }

        if (userId <= 0) {
            throw denied();
        }

        User user = users.findById(userId)
                .orElseThrow(this::denied);

        if (!"ACTIVE".equals(user.getStatus())) {
            throw denied();
        }

        if (user.getRole() == null) {
            throw denied();
        }

        String databaseRole = user.getRole().getName();

        if (!databaseRole.equals(
                jwt.getClaimAsString("role")
        )) {
            throw denied();
        }

        return user;
    }

    public User requireManager() {

        User user = requireCurrentUser();

        String role = user.getRole().getName();

        if (!"ADMIN".equals(role)
                && !"INSTRUCTOR".equals(role)) {
            throw denied();
        }

        return user;
    }

    public User requireAdmin() {

        User user = requireCurrentUser();

        if (!"ADMIN".equals(user.getRole().getName())) {
            throw denied();
        }

        return user;
    }

    public MatchAccessRole requireMatchAccess(
            Long exerciseId
    ) {
        User user = requireCurrentUser();

        String role = user.getRole().getName();

        if ("ADMIN".equals(role)) {
            return MatchAccessRole.ADMIN;
        }

        if ("INSTRUCTOR".equals(role)) {
            return MatchAccessRole.INSTRUCTOR;
        }

        if (!"STUDENT".equals(role)) {
            throw denied();
        }

        var participant = participants
                .findByExercise_IdAndUser_Id(
                        exerciseId,
                        user.getId()
                )
                .orElseThrow(this::denied);

        return switch (participant.getRole()) {
            case "RED" -> MatchAccessRole.RED;
            case "BLUE" -> MatchAccessRole.BLUE;
            case "WHITE" -> MatchAccessRole.WHITE_OBSERVER;
            default -> throw denied();
        };
    }

    public void requireObserverAccess(
            Long exerciseId
    ) {
        MatchAccessRole role =
                requireMatchAccess(exerciseId);

        if (!role.canObserve()) {
            throw denied();
        }
    }

    private AccessDeniedException denied() {
        return new AccessDeniedException(
                "Match access denied"
        );
    }
}
