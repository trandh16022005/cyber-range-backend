export type EduVaultSessionStage =
    | 'NOT_STARTED'
    | 'IN_PROGRESS'
    | 'COMPLETED'

export type EduVaultMissionStatus =
    | 'NOT_STARTED'
    | 'INVESTIGATING'
    | 'EVIDENCE_COLLECTED'
    | 'REMEDIATION_REQUIRED'
    | 'VALIDATED'
    | 'COMPLETED'

export type EduVaultRemediationStatus =
    | 'NOT_APPLIED'
    | 'APPLIED'
    | 'VALIDATED'
    | 'VALIDATION_FAILED'

export type EduVaultRemediationType =
    | 'SENSITIVE_DATA_CLASSIFICATION'
    | 'PERSONAL_DATA_MASKING'
    | 'STUDENT_DATA_ACCESS_SCOPE'
    | 'PRIVACY_AUDIT_MONITORING'
    | 'GRADE_CALCULATION_VALIDATION'
    | 'GRADE_CHANGE_APPROVAL'
    | 'GRADE_HISTORY_PROTECTION'
    | 'GRADE_AUDIT_MONITORING'
    | 'ROLE_BASED_ACCESS_CONTROL'
    | 'LEAST_PRIVILEGE_ENFORCEMENT'
    | 'SEPARATION_OF_DUTIES'
    | 'PERMISSION_AUDIT_MONITORING'

// ==================================================
// WORKSPACE
// ==================================================

export interface EduVaultWorkspaceResponse {
    labSlug: string
    categorySlug: string
    workspaceType: string
    workspaceVersion: number
    challengeName: string
    universityName: string
    systemName: string
    databaseName: string
    databaseEngine: string
    academicYear: string
    currentSemester: string
    difficulty: string
    estimatedMinutes: number
    totalMissions: number
    totalHints: number
    totalTables: number
    totalRecords: number
    maxScore: number
    simulated: boolean
}

// ==================================================
// MISSIONS
// ==================================================

export interface EduVaultMissionResponse {
    missionNumber: number
    missionType: string
    missionCode: string
    title: string
    description: string
    objective: string
    severity: string
    relatedTables: string[]
    investigationObjectives: string[]
    validationObjectives: string[]
}

// ==================================================
// DATABASE EXPLORER
// ==================================================

export interface EduVaultColumn {
    name: string
    dataType: string
    primaryKey: boolean
    classification: string
}

export interface EduVaultTableSchema {
    tableName: string
    displayName: string
    description: string
    primaryKey: string
    recordCount: number
    readOnly: boolean
    columns: EduVaultColumn[]
}

export type EduVaultDatabaseRecord =
    Record<string, unknown>

export interface EduVaultTablePage {
    tableName: string
    page: number
    size: number
    totalElements: number
    totalPages: number
    search: string
    records: EduVaultDatabaseRecord[]
}

// ==================================================
// EVIDENCE
// ==================================================

export interface EduVaultEvidenceResponse {
    evidenceId: string
    missionNumber: number
    tableName: string
    recordId: number
    observation: string
    collectedAt: string
}

// ==================================================
// INVESTIGATION
// ==================================================

export interface EduVaultFinding {
    findingCode: string
    title: string
    description: string
    satisfied: boolean
    evidenceIds: string[]
}

export interface EduVaultInvestigationResult {
    missionNumber: number
    missionCode: string
    missionTitle: string
    totalChecks: number
    passedChecks: number
    evidenceCount: number
    investigationCompleted: boolean
    findings: EduVaultFinding[]
}

// ==================================================
// REMEDIATION
// ==================================================

export interface EduVaultRemediationAction {
    actionCode: string
    missionNumber: number
    remediationType: EduVaultRemediationType
    title: string
    description: string
    affectedTables: string[]
}

export interface EduVaultRemediationStateResponse {
    actionCode: string
    missionNumber: number
    remediationType: EduVaultRemediationType
    status: EduVaultRemediationStatus
    appliedAt?: string | null
    validatedAt?: string | null
}

// ==================================================
// VALIDATION
// ==================================================

export interface EduVaultValidationCheck {
    checkCode: string
    actionCode: string
    title: string
    description: string
    passed: boolean
    message: string
}

export interface EduVaultValidationResult {
    missionNumber: number
    missionCode: string
    missionTitle: string
    investigationCompleted: boolean
    checks: EduVaultValidationCheck[]
    evaluatedAt: string
}

// ==================================================
// AUDIT
// ==================================================

export interface EduVaultAuditResponse {
    auditId: string
    missionNumber: number
    actionCode: string
    operation: string
    previousStatus: EduVaultRemediationStatus
    newStatus: EduVaultRemediationStatus
    occurredAt: string
}

// ==================================================
// SCORING
// ==================================================

export interface EduVaultMissionScoreResponse {
    missionNumber: number
    missionTitle: string
    investigationScore: number
    remediationScore: number
    validationScore: number
    flagScore: number
    totalScore: number
    maxScore: number
    fullScore: boolean
}

export interface EduVaultScoreResponse {
    totalScore: number
    maxScore: number
    progressPercentage: number
    fullScore: boolean
    missionScores: EduVaultMissionScoreResponse[]
}

// ==================================================
// HINTS
// ==================================================

export interface EduVaultHintResponse {
    hintNumber: number
    missionNumber: number
    title: string
    content: string
}

// ==================================================
// SESSION
// ==================================================

export interface EduVaultSessionResponse {
    attemptId?: number | null
    attemptStatus: string
    stage: EduVaultSessionStage
    revision: number
    started: boolean
    active: boolean
    completed: boolean
    evidenceCount: number
    appliedRemediationCount: number
    validatedRemediationCount: number
    verifiedMissionCount: number
    revealedHintCount: number
    verifiedMissions: number[]
    revealedHints: number[]
    unlockedHints: EduVaultHintResponse[]
    evidence: EduVaultEvidenceResponse[]
    remediationStates: EduVaultRemediationStateResponse[]
    remediationAudit: EduVaultAuditResponse[]
    score: EduVaultScoreResponse
}

// ==================================================
// REQUESTS
// ==================================================

export interface EduVaultAttemptRequest {
    attemptId: number
    revision: number
}

export interface EduVaultEvidenceRequest
    extends EduVaultAttemptRequest {

    missionNumber: number
    tableName: string
    recordId: number
    observation: string
}

export interface EduVaultRemediationRequest
    extends EduVaultAttemptRequest {

    actionCode: string
}

export interface EduVaultFlagRequest
    extends EduVaultAttemptRequest {

    flag: string
}

// ==================================================
// FLAG RESPONSES
// ==================================================

export interface EduVaultFlagIssueResponse {
    missionNumber: number
    flag: string
}

export interface EduVaultFlagSubmissionResponse {
    successful: boolean
    message: string
    session: EduVaultSessionResponse
}
