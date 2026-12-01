package com.cyberrange.backend.practice.challenge.rootquest.model;

public record TerminalCommandResult(
        boolean successful,
        String output,
        String currentDirectory
) {

    public static TerminalCommandResult success(
            String output,
            String currentDirectory
    ) {

        return new TerminalCommandResult(
                true,
                output,
                currentDirectory
        );
    }

    public static TerminalCommandResult failure(
            String output,
            String currentDirectory
    ) {

        return new TerminalCommandResult(
                false,
                output,
                currentDirectory
        );
    }
}