package com.cyberrange.backend.lab.dto;

import jakarta.validation.constraints.*;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public final class WebStudentWork {
    private WebStudentWork() {}

    public record ReadJob(UUID id) {}
    public record ReadResult(@NotNull @Min(0) @Max(599) Integer status) {}
    public record RedRead(UUID id, OffsetDateTime requestedAt, Integer httpStatus, OffsetDateTime finishedAt,
                          Long eventId, int simulationEvents) {}
    public record NoteInput(@NotNull @Pattern(regexp="ACTIVATED|DETECTED|ACKNOWLEDGED|SUBMITTED|PUBLISHED") String milestone,
                            @NotNull @Size(max=4000) String note) {}
    public record Note(long actorId, String author, String milestone, String note, OffsetDateTime updatedAt,
                       OffsetDateTime submittedAt) {}
    public record Milestone(String kind, OffsetDateTime at) {}
    public record Observation(List<Milestone> timeline, List<Note> notes) {}
}
