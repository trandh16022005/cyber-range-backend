package com.cyberrange.backend.practice.challenge.rootquest.data;

import com.cyberrange.backend.practice.challenge.rootquest.model.VirtualFile;
import com.cyberrange.backend.practice.challenge.rootquest.model.VirtualPrivilege;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class RootQuestFileSystem {

    private static final Map<String, VirtualFile> FILES =
            createFileSystem();

    private RootQuestFileSystem() {
    }

    private static Map<String, VirtualFile> createFileSystem() {

        Map<String, VirtualFile> files =
                new LinkedHashMap<>();

        // ROOT DIRECTORY

        addDirectory(files, "/", "root", false);

        // HOME

        addDirectory(files, "/home", "root", false);

        addDirectory(
                files,
                "/home/student",
                "student",
                false
        );

        addFile(
                files,
                "/home/student/welcome.txt",
                "student",
                false,
                """
                Welcome to NovaTech Linux Training.

                This environment is a virtual file system.
                All files belong to the RootQuest simulation.
                """
        );

        addDirectory(
                files,
                "/home/student/documents",
                "student",
                false
        );

        addFile(
                files,
                "/home/student/documents/notes.txt",
                "student",
                false,
                """
                NovaTech Training Notes

                Use the guided workspace to complete
                the assigned challenge.
                """
        );

        // ETC

        addDirectory(files, "/etc", "root", false);

        addFile(
                files,
                "/etc/hostname",
                "root",
                false,
                RootQuestData.HOSTNAME
        );

        addFile(
                files,
                "/etc/os-release",
                "root",
                false,
                """
                NAME="Ubuntu"
                VERSION="24.04 LTS"
                ID=ubuntu
                VERSION_ID="24.04"
                """
        );

        // OPT

        addDirectory(files, "/opt", "root", false);

        addDirectory(
                files,
                "/opt/novatech",
                "root",
                false
        );

        addFile(
                files,
                "/opt/novatech/README.txt",
                "root",
                false,
                """
                NovaTech Training Environment

                Workspace version: 1
                Environment type: Simulation
                """
        );

        // ROOT HOME

        addDirectory(files, "/root", "root", true);

        addDirectory(
                files,
                "/root/documents",
                "root",
                true
        );

        addFile(
                files,
                "/root/documents/readme.txt",
                "root",
                true,
                """
                Virtual administrator workspace.

                These documents are simulated training data.
                """
        );

        // VIRTUAL CHALLENGE REWARD

        addDirectory(
                files,
                "/root/.rootquest",
                "root",
                true
        );

        addFile(
                files,
                "/root/.rootquest/completion.txt",
                "root",
                true,
                RootQuestRewardData.flagContent()
        );

        // VAR

        addDirectory(files, "/var", "root", false);

        addDirectory(files, "/var/log", "root", false);

        addFile(
                files,
                "/var/log/training.log",
                "root",
                false,
                """
                [INFO] Training environment initialized.
                [INFO] Virtual file system loaded.
                [INFO] RootQuest workspace ready.
                """
        );

        // OTHER DIRECTORIES

        addDirectory(files, "/bin", "root", false);
        addDirectory(files, "/usr", "root", false);
        addDirectory(files, "/srv", "root", false);
        addDirectory(files, "/tmp", "root", false);

        return Collections.unmodifiableMap(files);
    }

    private static void addDirectory(
            Map<String, VirtualFile> files,
            String path,
            String owner,
            boolean rootOnly
    ) {

        addEntry(
                files,
                new VirtualFile(
                        path,
                        owner,
                        true,
                        rootOnly,
                        null
                )
        );
    }

    private static void addFile(
            Map<String, VirtualFile> files,
            String path,
            String owner,
            boolean rootOnly,
            String content
    ) {

        addEntry(
                files,
                new VirtualFile(
                        path,
                        owner,
                        false,
                        rootOnly,
                        content.strip()
                )
        );
    }

    private static void addEntry(
            Map<String, VirtualFile> files,
            VirtualFile file
    ) {

        if (files.putIfAbsent(file.path(), file) != null) {
            throw new IllegalStateException(
                    "Duplicate virtual path: " + file.path()
            );
        }
    }

    public static Optional<VirtualFile> find(String path) {

        if (path == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(FILES.get(path));
    }

    public static boolean exists(String path) {
        return path != null && FILES.containsKey(path);
    }

    public static boolean canAccess(
            String path,
            VirtualPrivilege privilege
    ) {

        if (path == null || privilege == null) {
            return false;
        }

        String currentPath = path;

        while (true) {

            VirtualFile entry = FILES.get(currentPath);

            if (entry == null
                    || !entry.canAccess(privilege)) {
                return false;
            }

            if ("/".equals(currentPath)) {
                return true;
            }

            currentPath = parentOf(currentPath);
        }
    }

    public static List<VirtualFile> listChildren(
            String directory
    ) {

        VirtualFile entry = FILES.get(directory);

        if (entry == null || !entry.directory()) {
            return List.of();
        }

        return FILES.values()
                .stream()
                .filter(file -> !file.path().equals(directory))
                .filter(file ->
                        parentOf(file.path()).equals(directory)
                )
                .sorted((first, second) ->
                        first.path().compareTo(second.path())
                )
                .toList();
    }

    public static String parentOf(String path) {

        if ("/".equals(path)) {
            return "/";
        }

        int separator = path.lastIndexOf('/');

        return separator <= 0
                ? "/"
                : path.substring(0, separator);
    }

    public static String nameOf(String path) {

        if ("/".equals(path)) {
            return "/";
        }

        return path.substring(
                path.lastIndexOf('/') + 1
        );
    }
}