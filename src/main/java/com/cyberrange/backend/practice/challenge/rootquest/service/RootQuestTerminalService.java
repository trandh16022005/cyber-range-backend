package com.cyberrange.backend.practice.challenge.rootquest.service;

import com.cyberrange.backend.practice.challenge.rootquest.data.RootQuestData;
import com.cyberrange.backend.practice.challenge.rootquest.data.RootQuestFileSystem;
import com.cyberrange.backend.practice.challenge.rootquest.model.RootQuestSession;
import com.cyberrange.backend.practice.challenge.rootquest.model.TerminalCommandResult;
import com.cyberrange.backend.practice.challenge.rootquest.model.VirtualFile;
import com.cyberrange.backend.practice.challenge.rootquest.model.VirtualPathResolver;
import com.cyberrange.backend.practice.challenge.rootquest.model.VirtualPrivilege;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.StringJoiner;

@Service
public class RootQuestTerminalService {

    private static final int MAX_COMMAND_LENGTH = 256;

    public TerminalCommandResult execute(
            RootQuestSession session,
            String rawCommand
    ) {

        String currentDirectory =
                session.currentDirectory();

        VirtualPrivilege privilege =
                session.stage().hasVirtualRootAccess()
                        ? VirtualPrivilege.ROOT
                        : VirtualPrivilege.USER;

        if (rawCommand == null
                || rawCommand.isBlank()) {

            return failure(
                    "Please enter a command.",
                    currentDirectory
            );
        }

        if (rawCommand.length() > MAX_COMMAND_LENGTH
                || rawCommand.chars()
                .anyMatch(Character::isISOControl)) {

            return failure(
                    "Invalid command.",
                    currentDirectory
            );
        }

        String command = rawCommand.strip();

        String[] tokens = command.split("\\s+");

        try {

            return switch (tokens[0]) {

                case "whoami" -> noArguments(
                        tokens,
                        privilege.getUsername(),
                        currentDirectory
                );

                case "id" -> noArguments(
                        tokens,
                        buildIdentity(privilege),
                        currentDirectory
                );

                case "hostname" -> noArguments(
                        tokens,
                        RootQuestData.HOSTNAME,
                        currentDirectory
                );

                case "pwd" -> noArguments(
                        tokens,
                        currentDirectory,
                        currentDirectory
                );

                case "ls" -> listDirectory(
                        tokens,
                        currentDirectory,
                        privilege
                );

                case "cd" -> changeDirectory(
                        tokens,
                        currentDirectory,
                        privilege
                );

                case "cat" -> readFile(
                        tokens,
                        currentDirectory,
                        privilege
                );

                case "help" -> noArguments(
                        tokens,
                        buildHelp(),
                        currentDirectory
                );

                default -> failure(
                        "Command not supported. Type 'help'.",
                        currentDirectory
                );
            };

        } catch (IllegalArgumentException exception) {

            return failure(
                    "Invalid virtual path or arguments.",
                    currentDirectory
            );
        }
    }

    // ==================================================
    // IDENTITY
    // ==================================================

    private String buildIdentity(
            VirtualPrivilege privilege
    ) {

        String username = privilege.getUsername();

        int uid = privilege.getUid();

        return "uid=" + uid + "(" + username + ")"
                + " gid=" + uid + "(" + username + ")"
                + " groups=" + uid + "(" + username + ")";
    }

    // ==================================================
    // SIMPLE COMMANDS
    // ==================================================

    private TerminalCommandResult noArguments(
            String[] tokens,
            String output,
            String currentDirectory
    ) {

        if (tokens.length != 1) {

            return failure(
                    "Unexpected command arguments.",
                    currentDirectory
            );
        }

        return success(output, currentDirectory);
    }

    // ==================================================
    // LS
    // ==================================================

    private TerminalCommandResult listDirectory(
            String[] tokens,
            String currentDirectory,
            VirtualPrivilege privilege
    ) {

        boolean longFormat = false;
        boolean showHidden = false;

        String target = null;

        for (int index = 1;
             index < tokens.length;
             index++) {

            String token = tokens[index];

            if (token.startsWith("-")) {

                switch (token) {

                    case "-l" -> longFormat = true;

                    case "-a" -> showHidden = true;

                    case "-la", "-al" -> {
                        longFormat = true;
                        showHidden = true;
                    }

                    default -> {

                        return failure(
                                "ls: unsupported option",
                                currentDirectory
                        );
                    }
                }

            } else {

                if (target != null) {

                    return failure(
                            "ls: too many arguments",
                            currentDirectory
                    );
                }

                target = token;
            }
        }

        String path = VirtualPathResolver.resolve(
                currentDirectory,
                target,
                privilege
        );

        VirtualFile entry =
                RootQuestFileSystem.find(path)
                        .orElse(null);

        if (entry == null) {

            return failure(
                    "ls: No such file or directory",
                    currentDirectory
            );
        }

        if (!RootQuestFileSystem.canAccess(
                path,
                privilege
        )) {

            return failure(
                    "ls: Permission denied",
                    currentDirectory
            );
        }

        if (!entry.directory()) {

            String output = longFormat
                    ? formatLongEntry(entry)
                    : RootQuestFileSystem.nameOf(path);

            return success(output, currentDirectory);
        }

        List<VirtualFile> children =
                RootQuestFileSystem.listChildren(path);

        StringJoiner output =
                new StringJoiner(
                        longFormat ? "\n" : "  "
                );

        for (VirtualFile child : children) {

            String name =
                    RootQuestFileSystem.nameOf(
                            child.path()
                    );

            if (!showHidden && name.startsWith(".")) {
                continue;
            }

            if (longFormat) {

                output.add(formatLongEntry(child));

            } else {

                output.add(
                        child.directory()
                                ? name + "/"
                                : name
                );
            }
        }

        return success(
                output.toString(),
                currentDirectory
        );
    }

    // ==================================================
    // CD
    // ==================================================

    private TerminalCommandResult changeDirectory(
            String[] tokens,
            String currentDirectory,
            VirtualPrivilege privilege
    ) {

        if (tokens.length > 2) {

            return failure(
                    "cd: too many arguments",
                    currentDirectory
            );
        }

        String target = tokens.length == 1
                ? "~"
                : tokens[1];

        String path = VirtualPathResolver.resolve(
                currentDirectory,
                target,
                privilege
        );

        VirtualFile entry =
                RootQuestFileSystem.find(path)
                        .orElse(null);

        if (entry == null) {

            return failure(
                    "cd: No such file or directory",
                    currentDirectory
            );
        }

        if (!RootQuestFileSystem.canAccess(
                path,
                privilege
        )) {

            return failure(
                    "cd: Permission denied",
                    currentDirectory
            );
        }

        if (!entry.directory()) {

            return failure(
                    "cd: Not a directory",
                    currentDirectory
            );
        }

        return success("", path);
    }

    // ==================================================
    // CAT
    // ==================================================

    private TerminalCommandResult readFile(
            String[] tokens,
            String currentDirectory,
            VirtualPrivilege privilege
    ) {

        if (tokens.length != 2) {

            return failure(
                    "Usage: cat <file>",
                    currentDirectory
            );
        }

        String path = VirtualPathResolver.resolve(
                currentDirectory,
                tokens[1],
                privilege
        );

        VirtualFile entry =
                RootQuestFileSystem.find(path)
                        .orElse(null);

        if (entry == null) {

            return failure(
                    "cat: No such file or directory",
                    currentDirectory
            );
        }

        if (!RootQuestFileSystem.canAccess(
                path,
                privilege
        )) {

            return failure(
                    "cat: Permission denied",
                    currentDirectory
            );
        }

        if (entry.directory()) {

            return failure(
                    "cat: Is a directory",
                    currentDirectory
            );
        }

        return success(
                entry.content(),
                currentDirectory
        );
    }

    // ==================================================
    // FILE DISPLAY
    // ==================================================

    private String formatLongEntry(
            VirtualFile entry
    ) {

        String permissions;

        if (entry.directory()) {

            permissions = entry.rootOnly()
                    ? "drwx------"
                    : "drwxr-xr-x";

        } else {

            permissions = entry.rootOnly()
                    ? "-rw-------"
                    : "-rw-r--r--";
        }

        int size = entry.directory()
                ? 0
                : entry.content()
                .getBytes(
                        java.nio.charset.StandardCharsets.UTF_8
                ).length;

        return String.format(
                "%s  %-8s %-8s %6d  %s",
                permissions,
                entry.owner(),
                entry.owner(),
                size,
                RootQuestFileSystem.nameOf(
                        entry.path()
                )
        );
    }

    // ==================================================
    // HELP
    // ==================================================

    private String buildHelp() {

        return """
                RootQuest Virtual Terminal

                Supported commands:

                  whoami       Display current user
                  id           Display user identity
                  hostname     Display virtual hostname
                  pwd          Display current directory
                  ls           List directory contents
                  ls -l        List detailed information
                  ls -a        Include hidden entries
                  ls -la       Detailed listing
                  cd <path>    Change virtual directory
                  cat <file>   Read virtual file
                  help         Display this help

                All commands operate on simulated data.
                """.strip();
    }

    // ==================================================
    // RESULT HELPERS
    // ==================================================

    private TerminalCommandResult success(
            String output,
            String currentDirectory
    ) {

        return TerminalCommandResult.success(
                output,
                currentDirectory
        );
    }

    private TerminalCommandResult failure(
            String output,
            String currentDirectory
    ) {

        return TerminalCommandResult.failure(
                output,
                currentDirectory
        );
    }
}