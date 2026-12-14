package com.cyberrange.backend.exercise.sshinteractive;

record SshRedCaseAssessment(

        String caseCode,

        String title,

        SshRedAssessmentStatus assessmentStatus,

        boolean submitted,

        int completionPoints,

        int maxCompletionPoints,

        int pendingManualPoints,

        int maxPoints

) {
}
