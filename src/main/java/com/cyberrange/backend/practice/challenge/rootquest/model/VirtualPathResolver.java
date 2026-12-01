package com.cyberrange.backend.practice.challenge.rootquest.model;

import java.util.ArrayDeque;
import java.util.Deque;

public final class VirtualPathResolver {

    private VirtualPathResolver() {
    }

    public static String resolve(
            String currentDirectory,
            String input,
            VirtualPrivilege privilege
    ) {

        if (currentDirectory == null
                || !currentDirectory.startsWith("/")
                || privilege == null) {

            throw new IllegalArgumentException(
                    "Invalid virtual path context"
            );
        }

        if (input == null || input.isBlank()) {
            return currentDirectory;
        }

        String path = input.strip();

        if (path.length() > 256
                || path.chars().anyMatch(Character::isISOControl)
                || path.contains("\\")) {

            throw new IllegalArgumentException(
                    "Invalid virtual path"
            );
        }

        String homeDirectory =
                privilege == VirtualPrivilege.ROOT
                        ? "/root"
                        : "/home/student";

        if ("~".equals(path)) {

            path = homeDirectory;

        } else if (path.startsWith("~/")) {

            path = homeDirectory + path.substring(1);
        }

        if (!path.startsWith("/")) {

            path = currentDirectory + "/" + path;
        }

        Deque<String> segments = new ArrayDeque<>();

        for (String segment : path.split("/")) {

            if (segment.isEmpty() || ".".equals(segment)) {
                continue;
            }

            if ("..".equals(segment)) {

                if (!segments.isEmpty()) {
                    segments.removeLast();
                }

                continue;
            }

            segments.addLast(segment);
        }

        if (segments.isEmpty()) {
            return "/";
        }

        return "/" + String.join("/", segments);
    }
}