export type SshSessionStatus =
    | 'CREATED'
    | 'READY'
    | 'RUNNING'
    | 'FINISHED'
    | 'CANCELLED'

export type SshAccessRole =
    | 'MANAGER'
    | 'WHITE'
    | 'RED'
    | 'BLUE'

export type SshAuthenticationOutcome =
    | 'ACCEPTED'
    | 'FAILED'
    | 'DISCONNECTED'
    | 'DENIED'

export type SshBlueClassification =
    | 'NORMAL'
    | 'SUSPICIOUS'
    | 'INSUFFICIENT_EVIDENCE'

export type SshAnalysisDimension =
    | 'ACCOUNT'
    | 'SOURCE'

export type SshRedReviewStatus =
    | 'NOT_STARTED'
    | 'IN_REVIEW'
    | 'SUBMITTED'
    | 'REVIEWED'

export type SshResultStatus =
    | 'PENDING'
    | 'PROVISIONAL'
    | 'PENDING_REVIEW'
    | 'READY'
    | 'FINALIZED'

// ==========================================
// SESSION
// ==========================================

export interface SshSession {
    sessionId: string
    exerciseId: number
    status: SshSessionStatus
    accessRole: SshAccessRole
    durationSeconds: number
    remainingMillis: number
    serverTime: string
    startedAt: string | null
    deadlineAt: string | null
    finishedAt: string | null
    revision: number
    simulated: boolean
}

export interface SshStudentExerciseSessions {
    exerciseId: number
    exerciseName: string
    accessRole: SshParticipantRole
    sessions: SshSession[]
}

export interface SshRevisionRequest {
    expectedRevision: number
}

// ==========================================
// DATASET
// ==========================================

export interface SshDatasetStatus {
    sessionId: string
    sessionStatus: SshSessionStatus
    observationCount: number
    expectedObservationCount: number
    initialized: boolean
    alreadyInitialized: boolean
    simulated: boolean
    revision: number
}

// ==========================================
// AUTHENTICATION OBSERVATIONS
// ==========================================

export interface SshObservation {
    recordKey: string
    sessionId: string
    observedAt: string
    sourceLabel: string
    accountLabel: string
    outcome: SshAuthenticationOutcome
}

export interface SshObservationQuery {
    source?: string
    account?: string
    outcome?: SshAuthenticationOutcome
    page?: number
    size?: number
}

export interface SshObservationPage {
    sessionId: string
    observations: SshObservation[]
    page: number
    size: number
    totalElements: number
    totalPages: number
    hasNext: boolean
    simulated: boolean
}

export interface SshObservationStatistics {
    sessionId: string
    totalObservations: number
    accepted: number
    failed: number
    disconnected: number
    denied: number
    distinctAccounts: number
    distinctSources: number
    firstObservationAt: string | null
    lastObservationAt: string | null
    simulated: boolean
}

// ==========================================
// RED SECURITY REVIEW
// ==========================================

export interface SshRedCase {
    code: string
    title: string
    category: string
    description: string
    learningObjectives: string[]
}

export interface SshRedWorkspace {
    sessionId: string
    exerciseId: number
    sessionStatus: SshSessionStatus
    accessRole: SshAccessRole
    durationSeconds: number
    remainingMillis: number
    serverTime: string
    deadlineAt: string | null
    revision: number
    totalCases: number
    reviewAvailable: boolean
    simulated: boolean
    cases: SshRedCase[]
}

export interface SshRedReview {
    id: string
    sessionId: string
    actorId: number
    caseCode: string
    status: SshRedReviewStatus
    findings: string | null
    recommendation: string | null
    revision: number
    createdAt: string
    updatedAt: string
    submittedAt: string | null
}

export interface SshRedDraftRequest {
    findings: string
    recommendation: string
    expectedRevision: number
}

export interface SshRedCaseProgress {
    caseCode: string
    title: string
    category: string
    status: SshRedReviewStatus
    initialized: boolean
    submitted: boolean
    revision: number
    updatedAt: string | null
    submittedAt: string | null
}

export interface SshRedEvaluationSummary {
    sessionId: string
    actorId: number
    sessionStatus: SshSessionStatus
    totalCases: number
    initializedCases: number
    notStartedCases: number
    inReviewCases: number
    submittedCases: number
    reviewedCases: number
    completedCases: number
    completionPercentage: number
    allSubmitted: boolean
    canContinue: boolean
    simulated: boolean
    remainingMillis: number
    serverTime: string
    cases: SshRedCaseProgress[]
}

// ==========================================
// BLUE WORKSPACE
// ==========================================

export interface SshBlueCapabilities {
    canViewObservations: boolean
    canInvestigate: boolean
    canSubmitReview: boolean
    canViewStatistics: boolean
    defensiveControlsAvailable: boolean
}

export interface SshBlueWorkspace {
    sessionId: string
    exerciseId: number
    sessionStatus: SshSessionStatus
    accessRole: SshAccessRole
    durationSeconds: number
    remainingMillis: number
    serverTime: string
    startedAt: string | null
    deadlineAt: string | null
    revision: number
    simulated: boolean
    capabilities: SshBlueCapabilities
    statistics: SshObservationStatistics | null
}

// ==========================================
// BLUE ANALYSIS
// ==========================================

export interface SshAnalysisQuery {
    search?: string
    page?: number
    size?: number
}

export interface SshAnalysisItem {
    label: string
    totalObservations: number
    accepted: number
    failed: number
    disconnected: number
    denied: number
    distinctRelatedIdentities: number
    firstObservedAt: string
    lastObservedAt: string
}

export interface SshAnalysisResponse {
    sessionId: string
    dimension: SshAnalysisDimension
    search: string | null
    page: number
    size: number
    totalElements: number
    totalPages: number
    hasNext: boolean
    simulated: boolean
    serverTime: string
    items: SshAnalysisItem[]
}

// ==========================================
// BLUE INVESTIGATION
// ==========================================

export interface SshInvestigationRequest {
    classification: SshBlueClassification
    evidenceKeys: string[]
    reasoning: string
}

export interface SshInvestigation {
    id: string
    sessionId: string
    actorId: number
    classification: SshBlueClassification
    evidenceKeys: string[]
    reasoning: string
    createdAt: string
    simulated: boolean
}

// ==========================================
// SIMULATED SERVICE IMPACT
// ==========================================

export interface SshPolicyState {
    sessionId: string
    restrictedAccounts: number
    restrictedSources: number
    totalDecisions: number
    evaluatedAt: string
    simulated: boolean
}

export type SshServiceImpactLevel =
    | 'NOT_EVALUATED'
    | 'NO_OBSERVED_IMPACT'
    | 'REVIEW_REQUIRED'

export interface SshServiceImpact {
    sessionId: string
    sessionStatus: SshSessionStatus
    totalAcceptedObservations: number
    potentiallyAffectedObservations: number
    unaffectedObservations: number
    potentialImpactPercentage: number
    impactLevel: SshServiceImpactLevel
    simulated: boolean
    evaluatedAt: string
}


// ==========================================
// ASSESSMENT RESULTS
// ==========================================

export interface SshInteractiveResult {
    id: string
    sessionId: string
    actorId: number
    participantRole: 'RED' | 'BLUE'
    status: SshResultStatus
    score: number
    maxScore: number | null
    rubricVersion: number
    revision: number
    evaluatedAt: string
    finalizedAt: string | null
    finalizedBy: number | null
}


// ==========================================
// MANAGER PARTICIPANT MANAGEMENT
// ==========================================

export type SshParticipantRole =
    | 'RED'
    | 'BLUE'
    | 'WHITE'

export interface SshManagerParticipant {
    sessionId: string
    exerciseId: number
    participantId: number
    actorId: number
    username: string
    fullName: string | null
    teamId: number | null
    teamName: string | null
    participantRole: SshParticipantRole
    joinedAt: string
    simulated: boolean
}

// ==========================================
// MANAGER ASSESSMENT CONTRACTS
// ==========================================

export interface SshRedGradeRequest {
    findingsPoints: number
    riskPoints: number
    recommendationPoints: number
    comment: string
}

export interface SshRedGrade {
    id: string
    sessionId: string
    reviewId: string
    actorId: number
    reviewerId: number
    caseCode: string
    completionPoints: number
    findingsPoints: number
    riskPoints: number
    recommendationPoints: number
    totalPoints: number
    rubricVersion: number
    comment: string
    reviewedAt: string
}

export interface SshResultFinalizeRequest {
    expectedRevision: number
}



// ==========================================
// WHITE WORKSPACE
// ==========================================

export interface SshWhiteWorkspace {
    session: SshSession
    statistics: SshObservationStatistics
    readOnly: boolean
    simulated: boolean
}


// ==========================================
// WHITE PROGRESS CONTRACTS
// ==========================================

export interface SshWhiteParticipantSummary {
    totalParticipants: number
    redParticipants: number
    blueParticipants: number
    whiteParticipants: number
}

export interface SshWhiteRedProgress {
    expectedReports: number
    initializedReports: number
    notStartedReports: number
    inReviewReports: number
    submittedReports: number
    reviewedReports: number
}

export interface SshWhiteBlueProgress {
    participantsWithInvestigations: number
    submittedInvestigations: number
    participantsWithDecisions: number
    submittedDefensiveDecisions: number
}

export interface SshWhiteAssessmentSummary {
    available: boolean
    eligibleParticipants: number
    pendingResults: number
    provisionalResults: number
    pendingReviewResults: number
    readyResults: number
    finalizedResults: number
}

export interface SshWhiteProgress {
    session: SshSession
    participants: SshWhiteParticipantSummary
    redProgress: SshWhiteRedProgress
    blueProgress: SshWhiteBlueProgress
    assessment: SshWhiteAssessmentSummary
    observedAt: string
    readOnly: boolean
    simulated: boolean
}
