package com.cyberrange.backend.practice.challenge.rootquest.model;

import java.util.Objects;

public record VirtualFile(
        String path,
        String owner,
        boolean directory,
        boolean rootOnly,
        String content
) {

    public VirtualFile {
        Objects.requireNonNull(path, "Path is required");
        Objects.requireNonNull(owner, "Owner is required");

        if (!path.startsWith("/")) {
            throw new IllegalArgumentException(
                    "Virtual path must be absolute"
            );
        }

        if (directory && content != null) {
            throw new IllegalArgumentException(
                    "Directory cannot contain file content"
            );
        }

        if (!directory && content == null) {
            throw new IllegalArgumentException(
                    "File content is required"
            );
        }
    }

    public boolean canAccess(VirtualPrivilege privilege) {
        return privilege != null
                && (!rootOnly || privilege == VirtualPrivilege.ROOT);
    }
}