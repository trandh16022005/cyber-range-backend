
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

    // ==================================================
    // CREATE VIRTUAL FILE SYSTEM
    // ==================================================

    private static Map<String, VirtualFile> createFileSystem() {

        Map<String, VirtualFile> files =
                new LinkedHashMap<>();

        addDirectory(files, "/", "root", false);

        populateStudentWorkspace(files);
        populateSystemInformation(files);
        populateNovaTechWorkspace(files);
        populateAdministratorWorkspace(files);
        populateVirtualLogs(files);
        populateServiceWorkspace(files);
        populateTemporaryWorkspace(files);
        populateSharedDocuments(files);

        addDirectory(files, "/bin", "root", false);

        validateFileSystem(files);

        return Collections.unmodifiableMap(files);
    }

    // ==================================================
    // HOME - STUDENT WORKSPACE
    // ==================================================

    private static void populateStudentWorkspace(
            Map<String, VirtualFile> files
    ) {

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

        addFileGroup(
                files,
                "/home/student",
                "student",
                false,
                Map.ofEntries(
                        Map.entry(
                                ".profile",
                                "NovaTech student training profile."
                        ),
                        Map.entry(
                                ".workspace",
                                "Workspace: RootQuest\nMode: Simulation"
                        ),
                        Map.entry(
                                "README.txt",
                                "Welcome to the student workspace."
                        ),
                        Map.entry(
                                "schedule.txt",
                                "Monday: Linux fundamentals\nTuesday: Security awareness"
                        ),
                        Map.entry(
                                "todo.txt",
                                "Review training materials.\nComplete assigned exercises."
                        ),
                        Map.entry(
                                "contact.txt",
                                "Department: NovaTech Training Center"
                        )
                )
        );

        // DOCUMENTS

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

        addFileGroup(
                files,
                "/home/student/documents",
                "student",
                false,
                Map.ofEntries(
                        Map.entry(
                                "linux-basics.txt",
                                "Linux organizes information into a hierarchical file system."
                        ),
                        Map.entry(
                                "security-awareness.txt",
                                "Always follow the principle of least privilege."
                        ),
                        Map.entry(
                                "meeting-notes.txt",
                                "Training review scheduled for Friday."
                        ),
                        Map.entry(
                                "assignment-01.txt",
                                "Topic: Linux file organization."
                        ),
                        Map.entry(
                                "assignment-02.txt",
                                "Topic: User roles and responsibilities."
                        ),
                        Map.entry(
                                "report-draft.txt",
                                "NovaTech student progress report.\nStatus: Draft."
                        ),
                        Map.entry(
                                "references.txt",
                                "Reference material: NovaTech training handbook."
                        )
                )
        );

        // DOWNLOADS

        addDirectory(
                files,
                "/home/student/downloads",
                "student",
                false
        );

        addFileGroup(
                files,
                "/home/student/downloads",
                "student",
                false,
                Map.of(
                        "handbook.txt",
                        "NovaTech Training Handbook - Edition 2026.",

                        "course-outline.txt",
                        "Module 1: Linux basics\nModule 2: Security principles",

                        "release-notes.txt",
                        "Training content updated to version 1.0.",

                        "reading-list.txt",
                        "File systems, access control and system administration.",

                        "sample-data.csv",
                        "id,name,status\n1,Training,Active\n2,Review,Pending"
                )
        );

        // PROJECTS

        addDirectory(
                files,
                "/home/student/projects",
                "student",
                false
        );

        addFileGroup(
                files,
                "/home/student/projects",
                "student",
                false,
                Map.of(
                        "README.md",
                        "# Student Projects\nPractice workspace for training activities.",

                        "project-plan.txt",
                        "Phase 1: Research\nPhase 2: Documentation\nPhase 3: Review",

                        "inventory.csv",
                        "asset,type\nTraining-PC,Virtual\nWorkspace,Simulation",

                        "progress.txt",
                        "Training project is in progress.",

                        "summary.txt",
                        "Project objective: understand Linux fundamentals."
                )
        );

        // CACHE

        addDirectory(
                files,
                "/home/student/.cache",
                "student",
                false
        );

        addFileGroup(
                files,
                "/home/student/.cache",
                "student",
                false,
                Map.of(
                        "index.dat",
                        "Virtual document cache index.",

                        "workspace-state.txt",
                        "Cache status: READY",

                        "last-session.txt",
                        "Previous training session initialized."
                )
        );

        // STUDENT CONFIGURATION

        addDirectory(
                files,
                "/home/student/.config",
                "student",
                false
        );

        addFileGroup(
                files,
                "/home/student/.config",
                "student",
                false,
                Map.of(
                        "preferences.conf",
                        "theme=dark\nlanguage=en",

                        "training.conf",
                        "workspace=rootquest\nmode=simulation",

                        "display.conf",
                        "layout=standard\nfontSize=14"
                )
        );
    }

    // ==================================================
    // ETC - VIRTUAL SYSTEM INFORMATION
    // ==================================================

    private static void populateSystemInformation(
            Map<String, VirtualFile> files
    ) {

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

        addFileGroup(
                files,
                "/etc",
                "root",
                false,
                Map.ofEntries(
                        Map.entry(
                                "issue",
                                "NovaTech Ubuntu 24.04 LTS Training Environment"
                        ),
                        Map.entry(
                                "timezone",
                                "Asia/Ho_Chi_Minh"
                        ),
                        Map.entry(
                                "environment",
                                "TRAINING_MODE=SIMULATION"
                        ),
                        Map.entry(
                                "motd",
                                "Welcome to the NovaTech virtual training environment."
                        ),
                        Map.entry(
                                "machine-info",
                                "HOSTNAME=novatech-linux\nENVIRONMENT=training"
                        ),
                        Map.entry(
                                "training.conf",
                                "workspace=RootQuest\nversion=1\nmode=virtual"
                        ),
                        Map.entry(
                                "system-policy.txt",
                                "All training activities are restricted to the virtual workspace."
                        ),
                        Map.entry(
                                "access-policy.txt",
                                "Users receive permissions according to their assigned training roles."
                        )
                )
        );

        // NOVATECH CONFIGURATION

        addDirectory(
                files,
                "/etc/novatech",
                "root",
                false
        );

        addFileGroup(
                files,
                "/etc/novatech",
                "root",
                false,
                Map.of(
                        "application.conf",
                        "application=NovaTech Training\nstatus=active",

                        "workspace.conf",
                        "workspace=rootquest\nmode=simulation",

                        "logging.conf",
                        "level=INFO\nsource=virtual",

                        "version.conf",
                        "major=1\nminor=0",

                        "features.conf",
                        "terminal=enabled\ntraining=enabled"
                )
        );

        // TRAINING CONFIGURATION

        addDirectory(
                files,
                "/etc/training",
                "root",
                false
        );

        addFileGroup(
                files,
                "/etc/training",
                "root",
                false,
                Map.of(
                        "roles.txt",
                        "Student: standard training role.\nAdministrator: virtual management role.",

                        "guidelines.txt",
                        "Respect workspace boundaries and assigned permissions.",

                        "modules.txt",
                        "Linux fundamentals\nAccess control\nSecurity awareness",

                        "assessment.txt",
                        "Assessment results are managed by the training platform."
                )
        );
    }

    // ==================================================
    // OPT - NOVATECH APPLICATION WORKSPACE
    // ==================================================

    private static void populateNovaTechWorkspace(
            Map<String, VirtualFile> files
    ) {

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

        // COMPANY DOCUMENTATION

        addDirectory(
                files,
                "/opt/novatech/docs",
                "root",
                false
        );

        addFileGroup(
                files,
                "/opt/novatech/docs",
                "root",
                false,
                Map.ofEntries(
                        Map.entry(
                                "company-overview.txt",
                                "NovaTech provides fictional enterprise training services."
                        ),
                        Map.entry(
                                "architecture.txt",
                                "Components: Training Portal, Workspace and Assessment Service."
                        ),
                        Map.entry(
                                "deployment-guide.txt",
                                "This document describes the virtual training environment."
                        ),
                        Map.entry(
                                "maintenance-guide.txt",
                                "Review service status and training documentation."
                        ),
                        Map.entry(
                                "user-guide.txt",
                                "Complete assigned exercises through the training portal."
                        ),
                        Map.entry(
                                "changelog.txt",
                                "Version 1.0: Initial RootQuest workspace."
                        ),
                        Map.entry(
                                "faq.txt",
                                "Q: Is this a real Linux server?\nA: No. It is an application simulation."
                        )
                )
        );

        // APPLICATION

        addDirectory(
                files,
                "/opt/novatech/application",
                "root",
                false
        );

        addFileGroup(
                files,
                "/opt/novatech/application",
                "root",
                false,
                Map.of(
                        "application.properties",
                        "application.name=NovaTech\napplication.mode=training",

                        "manifest.json",
                        "{\"name\":\"novatech-training\",\"version\":\"1.0\"}",

                        "status.txt",
                        "Application status: RUNNING",

                        "modules.txt",
                        "Workspace\nDocumentation\nAssessment",

                        "build-info.txt",
                        "Build: NT-2026-001\nChannel: Training"
                )
        );

        // REPORTS

        addDirectory(
                files,
                "/opt/novatech/reports",
                "root",
                false
        );

        addFileGroup(
                files,
                "/opt/novatech/reports",
                "root",
                false,
                Map.of(
                        "availability.txt",
                        "Training services are available.",

                        "weekly-summary.txt",
                        "Documentation reviewed.\nTraining materials updated.",

                        "inventory.csv",
                        "id,component,status\n1,Portal,Active\n2,Workspace,Active",

                        "quality-review.txt",
                        "Review status: Accepted."
                )
        );

        // ARCHIVED DOCUMENTS

        addDirectory(
                files,
                "/opt/novatech/archive",
                "root",
                false
        );

        addNumberedDocuments(
                files,
                "/opt/novatech/archive",
                "root",
                false,
                "release",
                8,
                "NovaTech archived release document"
        );
    }

    // ==================================================
    // ROOT - VIRTUAL ADMINISTRATOR WORKSPACE
    // ==================================================

    private static void populateAdministratorWorkspace(
            Map<String, VirtualFile> files
    ) {

        addDirectory(files, "/root", "root", true);

        addFileGroup(
                files,
                "/root",
                "root",
                true,
                Map.ofEntries(
                        Map.entry(
                                ".profile",
                                "Virtual administrator training profile."
                        ),
                        Map.entry(
                                ".workspace",
                                "Administrator workspace\nMode: Simulation"
                        ),
                        Map.entry(
                                "README.txt",
                                "NovaTech virtual administration documents."
                        ),
                        Map.entry(
                                "maintenance.txt",
                                "Scheduled review: Friday\nStatus: Pending"
                        ),
                        Map.entry(
                                "inventory.txt",
                                "Training Portal\nAssessment Service\nVirtual Workspace"
                        ),
                        Map.entry(
                                "review-notes.txt",
                                "Review documentation and training service availability."
                        )
                )
        );

        // ADMINISTRATOR DOCUMENTS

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

        addFileGroup(
                files,
                "/root/documents",
                "root",
                true,
                Map.ofEntries(
                        Map.entry(
                                "administration-guide.txt",
                                "NovaTech virtual administrator handbook."
                        ),
                        Map.entry(
                                "security-policy.txt",
                                "Access should follow assigned roles and least privilege."
                        ),
                        Map.entry(
                                "system-overview.txt",
                                "This workspace contains fictional administration data."
                        ),
                        Map.entry(
                                "incident-summary.txt",
                                "Training incident review completed."
                        ),
                        Map.entry(
                                "meeting-minutes.txt",
                                "Agenda: Training quality and documentation."
                        ),
                        Map.entry(
                                "review-checklist.txt",
                                "Documentation: Reviewed\nInventory: Reviewed"
                        ),
                        Map.entry(
                                "annual-report.txt",
                                "NovaTech Training Department - Annual Summary 2026."
                        )
                )
        );

        // ADMINISTRATOR REPORTS

        addDirectory(
                files,
                "/root/reports",
                "root",
                true
        );

        addFileGroup(
                files,
                "/root/reports",
                "root",
                true,
                Map.of(
                        "audit-summary.txt",
                        "Virtual workspace review completed.",

                        "service-review.txt",
                        "Training service status: Available.",

                        "access-review.txt",
                        "Assigned virtual roles reviewed.",

                        "training-summary.txt",
                        "Training records prepared for review.",

                        "completion-report.txt",
                        "Documentation review completed.\nRecord type: Internal report."
                )
        );

        // ARCHIVE

        addDirectory(
                files,
                "/root/archive",
                "root",
                true
        );

        addNumberedDocuments(
                files,
                "/root/archive",
                "root",
                true,
                "report",
                10,
                "Archived NovaTech administration report"
        );

        // BACKUPS

        addDirectory(
                files,
                "/root/backups",
                "root",
                true
        );

        addFileGroup(
                files,
                "/root/backups",
                "root",
                true,
                Map.of(
                        "manifest.txt",
                        "Virtual backup inventory.",

                        "backup-01.txt",
                        "Documentation snapshot 01.",

                        "backup-02.txt",
                        "Documentation snapshot 02.",

                        "backup-03.txt",
                        "Documentation snapshot 03.",

                        "verification.txt",
                        "Document snapshot review: Complete."
                )
        );

        // CONFIGURATION

        addDirectory(
                files,
                "/root/.config",
                "root",
                true
        );

        addFileGroup(
                files,
                "/root/.config",
                "root",
                true,
                Map.of(
                        "workspace.conf",
                        "theme=dark\nworkspace=administration",

                        "preferences.conf",
                        "language=en\nnotifications=enabled",

                        "display.conf",
                        "layout=standard",

                        "session.conf",
                        "mode=virtual"
                )
        );

        // CACHE

        addDirectory(
                files,
                "/root/.cache",
                "root",
                true
        );

        addFileGroup(
                files,
                "/root/.cache",
                "root",
                true,
                Map.of(
                        "index.dat",
                        "Virtual administrator document cache.",

                        "metadata.txt",
                        "Cache version: 1",

                        "document-list.txt",
                        "Administration documents indexed."
                )
        );

        // LOCAL DOCUMENTS

        addDirectory(
                files,
                "/root/.local",
                "root",
                true
        );

        addDirectory(
                files,
                "/root/.local/share",
                "root",
                true
        );

        addFileGroup(
                files,
                "/root/.local/share",
                "root",
                true,
                Map.of(
                        "workspace-info.txt",
                        "Local virtual workspace information.",

                        "history-index.txt",
                        "Training document history index.",

                        "preferences.txt",
                        "Default administrator preferences."
                )
        );

        // VIRTUAL CHALLENGE REWARD
        // Preserve the existing reward and path.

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
    }

    // ==================================================
    // VAR - VIRTUAL LOGS AND BACKUPS
    // ==================================================

    private static void populateVirtualLogs(
            Map<String, VirtualFile> files
    ) {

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

        addFileGroup(
                files,
                "/var/log",
                "root",
                false,
                Map.ofEntries(
                        Map.entry(
                                "syslog",
                                "[INFO] Virtual system initialized.\n[INFO] Training services ready."
                        ),
                        Map.entry(
                                "auth.log",
                                "[INFO] Training account session initialized."
                        ),
                        Map.entry(
                                "boot.log",
                                "[OK] Virtual workspace loaded.\n[OK] Training environment ready."
                        ),
                        Map.entry(
                                "application.log",
                                "[INFO] NovaTech training application available."
                        ),
                        Map.entry(
                                "maintenance.log",
                                "[INFO] Documentation review completed."
                        ),
                        Map.entry(
                                "workspace.log",
                                "[INFO] Virtual workspace configuration loaded."
                        ),
                        Map.entry(
                                "assessment.log",
                                "[INFO] Assessment module initialized."
                        )
                )
        );

        // APPLICATION LOGS

        addDirectory(
                files,
                "/var/log/novatech",
                "root",
                false
        );

        addFileGroup(
                files,
                "/var/log/novatech",
                "root",
                false,
                Map.of(
                        "portal.log",
                        "[INFO] Training portal ready.",

                        "documents.log",
                        "[INFO] Document inventory loaded.",

                        "workspace.log",
                        "[INFO] Simulation workspace registered.",

                        "review.log",
                        "[INFO] Training content review completed."
                )
        );

        // ARCHIVED LOGS

        addDirectory(
                files,
                "/var/log/archive",
                "root",
                false
        );

        addNumberedDocuments(
                files,
                "/var/log/archive",
                "root",
                false,
                "training-log",
                6,
                "Archived virtual training activity"
        );

        // SYSTEM BACKUPS

        addDirectory(
                files,
                "/var/backups",
                "root",
                true
        );

        addFileGroup(
                files,
                "/var/backups",
                "root",
                true,
                Map.of(
                        "inventory.txt",
                        "Virtual backup document inventory.",

                        "documentation.txt",
                        "Training documentation snapshot.",

                        "backup-summary.txt",
                        "Snapshot status: Available.",

                        "retention-policy.txt",
                        "Fictional document retention period: 30 days."
                )
        );

        // APPLICATION STATE

        addDirectory(
                files,
                "/var/lib",
                "root",
                false
        );

        addDirectory(
                files,
                "/var/lib/novatech",
                "root",
                false
        );

        addFileGroup(
                files,
                "/var/lib/novatech",
                "root",
                false,
                Map.of(
                        "state.json",
                        "{\"status\":\"READY\",\"mode\":\"SIMULATION\"}",

                        "version.txt",
                        "1.0.0",

                        "inventory.txt",
                        "Virtual training components registered."
                )
        );
    }

    // ==================================================
    // SRV - VIRTUAL SERVICE WORKSPACE
    // ==================================================

    private static void populateServiceWorkspace(
            Map<String, VirtualFile> files
    ) {

        addDirectory(files, "/srv", "root", false);

        addDirectory(
                files,
                "/srv/training",
                "root",
                false
        );

        addFileGroup(
                files,
                "/srv/training",
                "root",
                false,
                Map.of(
                        "README.txt",
                        "NovaTech virtual training service.",

                        "status.txt",
                        "Service status: AVAILABLE",

                        "catalog.txt",
                        "Linux Fundamentals\nSecurity Awareness\nAccess Control",

                        "announcement.txt",
                        "Training materials are available."
                )
        );

        addDirectory(
                files,
                "/srv/training/resources",
                "root",
                false
        );

        addNumberedDocuments(
                files,
                "/srv/training/resources",
                "root",
                false,
                "lesson",
                8,
                "NovaTech training reference material"
        );

        addDirectory(
                files,
                "/srv/training/reports",
                "root",
                false
        );

        addFileGroup(
                files,
                "/srv/training/reports",
                "root",
                false,
                Map.of(
                        "monthly-summary.txt",
                        "Monthly training activity summary.",

                        "course-review.txt",
                        "Training material review completed.",

                        "service-inventory.txt",
                        "Training service resources registered."
                )
        );
    }

    // ==================================================
    // TMP - TEMPORARY VIRTUAL WORKSPACE
    // ==================================================

    private static void populateTemporaryWorkspace(
            Map<String, VirtualFile> files
    ) {

        addDirectory(files, "/tmp", "root", false);

        addFileGroup(
                files,
                "/tmp",
                "root",
                false,
                Map.of(
                        "workspace.tmp",
                        "Temporary virtual workspace metadata.",

                        "document-index.tmp",
                        "Temporary document index.",

                        "session-note.txt",
                        "Training workspace initialized.",

                        "review-draft.txt",
                        "Temporary documentation review.",

                        "cache-status.txt",
                        "Virtual cache status: READY"
                )
        );

        addDirectory(
                files,
                "/tmp/novatech",
                "root",
                false
        );

        addFileGroup(
                files,
                "/tmp/novatech",
                "root",
                false,
                Map.of(
                        "processing.txt",
                        "Temporary document processing record.",

                        "preview.txt",
                        "Training document preview.",

                        "summary.tmp",
                        "Temporary workspace summary."
                )
        );
    }

    // ==================================================
    // USR - SHARED VIRTUAL DOCUMENTATION
    // ==================================================

    private static void populateSharedDocuments(
            Map<String, VirtualFile> files
    ) {

        addDirectory(files, "/usr", "root", false);

        addDirectory(
                files,
                "/usr/share",
                "root",
                false
        );

        addDirectory(
                files,
                "/usr/share/doc",
                "root",
                false
        );

        addDirectory(
                files,
                "/usr/share/doc/novatech",
                "root",
                false
        );

        addFileGroup(
                files,
                "/usr/share/doc/novatech",
                "root",
                false,
                Map.of(
                        "README.txt",
                        "Shared NovaTech training documentation.",

                        "license.txt",
                        "Fictional educational simulation content.",

                        "help.txt",
                        "Use the workspace interface to explore virtual documents.",

                        "version.txt",
                        "Documentation version: 1.0"
                )
        );
    }

    // ==================================================
    // FILE GROUP GENERATION
    // ==================================================

    private static void addFileGroup(
            Map<String, VirtualFile> files,
            String directory,
            String owner,
            boolean rootOnly,
            Map<String, String> documents
    ) {

        documents.forEach((name, content) -> {

            String path = "/".equals(directory)
                    ? "/" + name
                    : directory + "/" + name;

            addFile(
                    files,
                    path,
                    owner,
                    rootOnly,
                    content
            );
        });
    }

    // ==================================================
    // NUMBERED DOCUMENT GENERATION
    // ==================================================

    private static void addNumberedDocuments(
            Map<String, VirtualFile> files,
            String directory,
            String owner,
            boolean rootOnly,
            String prefix,
            int count,
            String description
    ) {

        for (int index = 1; index <= count; index++) {

            String number =
                    "%02d".formatted(index);

            String filename =
                    prefix + "-" + number + ".txt";

            String content = """
                    NovaTech Training Environment

                    Document: %s
                    Reference: NT-2026-%s
                    Description: %s
                    Status: Archived
                    Classification: Simulated Training Data
                    """.formatted(
                    filename,
                    number,
                    description
            );

            addFile(
                    files,
                    directory + "/" + filename,
                    owner,
                    rootOnly,
                    content
            );
        }
    }

    // ==================================================
    // FILE SYSTEM INTEGRITY VALIDATION
    // ==================================================

    private static void validateFileSystem(
            Map<String, VirtualFile> files
    ) {

        VirtualFile root = files.get("/");

        if (root == null || !root.directory()) {

            throw new IllegalStateException(
                    "Virtual root directory is missing."
            );
        }

        for (VirtualFile file : files.values()) {

            if ("/".equals(file.path())) {
                continue;
            }

            String parentPath =
                    parentOf(file.path());

            VirtualFile parent =
                    files.get(parentPath);

            if (parent == null || !parent.directory()) {

                throw new IllegalStateException(
                        "Invalid virtual parent directory: "
                                + file.path()
                );
            }

            if (parent.rootOnly() && !file.rootOnly()) {

                throw new IllegalStateException(
                        "Inconsistent virtual permissions: "
                                + file.path()
                );
            }
        }
    }

    // ==================================================
    // ADD DIRECTORY
    // ==================================================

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

    // ==================================================
    // ADD FILE
    // ==================================================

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

    // ==================================================
    // ADD ENTRY
    // ==================================================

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

    // ==================================================
    // FIND ENTRY
    // ==================================================

    public static Optional<VirtualFile> find(
            String path
    ) {

        if (path == null) {
            return Optional.empty();
        }

        return Optional.ofNullable(
                FILES.get(path)
        );
    }

    // ==================================================
    // CHECK EXISTENCE
    // ==================================================

    public static boolean exists(
            String path
    ) {

        return path != null
                && FILES.containsKey(path);
    }

    // ==================================================
    // CHECK VIRTUAL ACCESS
    // ==================================================

    public static boolean canAccess(
            String path,
            VirtualPrivilege privilege
    ) {

        if (path == null || privilege == null) {
            return false;
        }

        String currentPath = path;

        while (true) {

            VirtualFile entry =
                    FILES.get(currentPath);

            if (entry == null
                    || !entry.canAccess(privilege)) {

                return false;
            }

            if ("/".equals(currentPath)) {
                return true;
            }

            currentPath =
                    parentOf(currentPath);
        }
    }

    // ==================================================
    // LIST DIRECTORY CHILDREN
    // ==================================================

    public static List<VirtualFile> listChildren(
            String directory
    ) {

        VirtualFile entry =
                FILES.get(directory);

        if (entry == null || !entry.directory()) {

            return List.of();
        }

        return FILES.values()
                .stream()
                .filter(file ->
                        !file.path().equals(directory)
                )
                .filter(file ->
                        parentOf(file.path()).equals(directory)
                )
                .sorted((first, second) ->
                        first.path().compareTo(second.path())
                )
                .toList();
    }

    // ==================================================
    // RESOLVE PARENT DIRECTORY
    // ==================================================

    public static String parentOf(
            String path
    ) {

        if ("/".equals(path)) {
            return "/";
        }

        int separator =
                path.lastIndexOf('/');

        return separator <= 0
                ? "/"
                : path.substring(0, separator);
    }

    // ==================================================
    // RESOLVE ENTRY NAME
    // ==================================================

    public static String nameOf(
            String path
    ) {

        if ("/".equals(path)) {
            return "/";
        }

        return path.substring(
                path.lastIndexOf('/') + 1
        );
    }
}
