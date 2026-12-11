package com.cyberrange.backend.match.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.exercise.entity.ExerciseParticipant;
import com.cyberrange.backend.exercise.repository.ExerciseParticipantRepository;
import com.cyberrange.backend.team.repository.TeamMemberRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
public class MatchTeamValidationService {

    private final ExerciseParticipantRepository participants;
    private final TeamMemberRepository teamMembers;

    public MatchTeamValidationService(
            ExerciseParticipantRepository participants,
            TeamMemberRepository teamMembers
    ) {
        this.participants = participants;
        this.teamMembers = teamMembers;
    }

    /**
     * Caller must hold the parent Exercise write lock.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public TeamComposition validate(Long exerciseId) {

        var roster = participants
                .findByExercise_IdOrderByJoinedAtAsc(
                        exerciseId
                );

        Set<Long> redTeams = new HashSet<>();
        Set<Long> blueTeams = new HashSet<>();
        Set<Long> userIds = new HashSet<>();

        int redCount = 0;
        int blueCount = 0;
        int observerCount = 0;

        for (ExerciseParticipant participant : roster) {

            validateParticipant(participant);

            Long userId = participant.getUser().getId();

            if (!userIds.add(userId)) {
                throw new BusinessException(
                        "Duplicate match participant"
                );
            }

            switch (participant.getRole()) {

                case "RED" -> {
                    redTeams.add(
                            requireTeamMembership(participant)
                    );

                    redCount++;
                }

                case "BLUE" -> {
                    blueTeams.add(
                            requireTeamMembership(participant)
                    );

                    blueCount++;
                }

                case "WHITE" -> {
                    if (participant.getTeam() != null) {
                        requireTeamMembership(participant);
                    }

                    observerCount++;
                }

                default -> throw new BusinessException(
                        "Invalid match participant role"
                );
            }
        }

        if (redCount == 0) {
            throw new BusinessException(
                    "RED requires at least one participant"
            );
        }

        if (blueCount == 0) {
            throw new BusinessException(
                    "BLUE requires at least one participant"
            );
        }

        if (redTeams.size() != 1) {
            throw new BusinessException(
                    "RED must contain exactly one team"
            );
        }

        if (blueTeams.size() != 1) {
            throw new BusinessException(
                    "BLUE must contain exactly one team"
            );
        }

        Long redTeamId = redTeams.iterator().next();
        Long blueTeamId = blueTeams.iterator().next();

        if (redTeamId.equals(blueTeamId)) {
            throw new BusinessException(
                    "RED and BLUE must be different teams"
            );
        }

        return new TeamComposition(
                redTeamId,
                blueTeamId,
                redCount,
                blueCount,
                observerCount
        );
    }

    private void validateParticipant(
            ExerciseParticipant participant
    ) {
        var user = participant.getUser();

        if (user == null
                || !"ACTIVE".equals(user.getStatus())) {

            throw new BusinessException(
                    "All match participants must be active"
            );
        }

        if (user.getRole() == null) {
            throw new BusinessException(
                    "Participant has no system role"
            );
        }

        String systemRole = user.getRole().getName();

        if ("WHITE".equals(participant.getRole())) {
            if (!Set.of(
                    "STUDENT",
                    "INSTRUCTOR",
                    "ADMIN"
            ).contains(systemRole)) {
                throw new BusinessException(
                        "Invalid WHITE participant role"
                );
            }
        } else if (!"STUDENT".equals(systemRole)) {
            throw new BusinessException(
                    "RED and BLUE participants must be students"
            );
        }
    }

    private Long requireTeamMembership(
            ExerciseParticipant participant
    ) {
        if (participant.getTeam() == null) {
            throw new BusinessException(
                    "Competition participant requires a team"
            );
        }

        Long teamId = participant.getTeam().getId();
        Long userId = participant.getUser().getId();

        if (!teamMembers.existsByTeam_IdAndUser_Id(
                teamId,
                userId
        )) {
            throw new BusinessException(
                    "Participant is no longer a team member"
            );
        }

        return teamId;
    }

    public record TeamComposition(
            Long redTeamId,
            Long blueTeamId,
            int redParticipants,
            int blueParticipants,
            int whiteObservers
    ) {
    }
}
