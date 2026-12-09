export type OSIVaultMissionStatus =
    | 'LOCKED'
    | 'AVAILABLE'
    | 'IN_PROGRESS'
    | 'COMPLETED'

export type OSIVaultMissionType =
    | 'INVESTIGATION'
    | 'ANALYSIS'
    | 'RECONSTRUCTION'

export type OSIVaultInteractionType =
    | 'SINGLE_SELECTION'
    | 'MULTIPLE_SELECTION'
    | 'CLASSIFICATION'
    | 'ORDERING'
    | 'RECORD_MATCHING'
    | 'TEXT_RECONSTRUCTION'
    | 'BINARY_RECONSTRUCTION'
    | 'STRUCTURED_RECONSTRUCTION'
    | 'INTEGRITY_VERIFICATION'

export type OSIVaultFinalPhase =
    | 'CROSS_LAYER_INTEGRITY'
    | 'FINAL_MESSAGE_RECONSTRUCTION'
    | 'VAULT_AUTHORIZATION'

export type OSIVaultFinalInteractionType =
    | 'ARTIFACT_CORRELATION'
    | 'MANIFEST_RECONSTRUCTION'
    | 'KEY_ASSOCIATION'

export type OSIVaultFinalToolId =
    | 'artifact-correlation-workspace'
    | 'recovery-manifest-workspace'
    | 'vault-authorization-workspace'

export type OSIVaultFinalVaultStatus =
    | 'LOCKED'
    | 'AVAILABLE'
    | 'IN_PROGRESS'
    | 'ARTIFACT_CHAIN_VERIFIED'
    | 'MANIFEST_VERIFIED'
    | 'VAULT_AUTHORIZED'
    | 'COMPLETED'

export type OSIVaultFinalPhaseStatus =
    | 'LOCKED'
    | 'AVAILABLE'
    | 'IN_PROGRESS'
    | 'COMPLETED'

export type OSIVaultFinalArtifactType =
    | 'VERIFIED_ARTIFACT_CHAIN'
    | 'FINAL_RECOVERY_MANIFEST'
    | 'VAULT_AUTHORIZATION'

export type OSIVaultHintLevel = 1 | 2 | 3

export type OSIVaultLayerNumber =
    | 1 | 2 | 3 | 4 | 5 | 6 | 7

export type OSIVaultRecord = Record<string, unknown>

// ==================================================
// API RESPONSE
// ==================================================

export interface OSIVaultApiResponse<T> {
    success: boolean
    message: string
    data: T
    timestamp?: string
}

// ==================================================
// WORKSPACE DEFINITION
// ==================================================

export interface OSIVaultMissionDefinition {
    missionId: string
    sequence: number
    title: string
    description: string
    type: OSIVaultMissionType
    toolId: string
    maxScore: number
}

export interface OSIVaultLayerDefinition {
    layerNumber: OSIVaultLayerNumber
    layerName: string
    chapterName: string
    totalMissions: number
    maxScore: number
    missions: OSIVaultMissionDefinition[]
}

export interface OSIVaultHintDefinition {
    level: OSIVaultHintLevel
    title: string
    penaltyPercent: number
    cumulativePenaltyPercent: number
}

export interface OSIVaultFinalPhaseDefinition {
    phaseId: OSIVaultFinalPhase
    sequence: number
    title: string
    maxScore: number
}

export interface OSIVaultFinalVaultDefinition {
    title: string
    requiredCompletedMissions: number
    requiredLayerKeys: number
    maxScore: number
    phases: OSIVaultFinalPhaseDefinition[]
}

export interface OSIVaultWorkspace {
    labSlug: string
    workspaceType: string
    workspaceVersion: number

    title: string
    subtitle: string

    category: string
    difficulty: string
    labType: string

    operation: string
    organization: string
    station: string
    year: number

    briefing: string
    objectives: string[]

    totalLayers: number
    totalMissions: number
    totalFinalPhases: number

    maxScore: number

    estimatedMinutes: number
    timeLimitEnabled: boolean
    resetSupported: boolean

    layers: OSIVaultLayerDefinition[]
    hints: OSIVaultHintDefinition[]

    finalVault: OSIVaultFinalVaultDefinition
}

// ==================================================
// MISSION CONTENT
// ==================================================

export interface OSIVaultMissionContent {
    missionId: string
    instruction: string
    toolId: string
    interactionType: OSIVaultInteractionType
    records: OSIVaultRecord[]
    metadata: OSIVaultRecord
}

// ==================================================
// CORE REQUESTS
// ==================================================

export interface OSIVaultAttemptRequest {
    attemptId: number
    revision: number
}

export interface OSIVaultMissionAnswer {
    selectedIds: string[]
    orderedIds: string[]
    text: string
    fields: Record<string, string>
}

export interface OSIVaultMissionSubmissionRequest
    extends OSIVaultAttemptRequest {

    answer: OSIVaultMissionAnswer
}

export interface OSIVaultHintRequest
    extends OSIVaultAttemptRequest {

    level: OSIVaultHintLevel
}

// ==================================================
// MISSION SUBMISSION RESPONSE
// ==================================================

export interface OSIVaultMissionSubmissionResult {
    attemptId: number
    missionId: string

    correct: boolean
    message: string

    revision: number
    totalScore: number

    completedMissions: number
    recoveredLayerKeys: number

    nextMissionId: string | null
    finalChallengeUnlocked: boolean
}

// ==================================================
// ARTIFACT COLLECTION
// ==================================================

export interface OSIVaultArtifact {
    artifactId: string
    missionId: string
    layerNumber: OSIVaultLayerNumber

    artifactType: string
    name: string
    contentType: string

    checksum: string
    parentArtifactId: string | null

    verified: boolean
}

export interface OSIVaultArtifactCollection {
    attemptId: number
    revision: number

    collectedArtifacts: number
    totalArtifacts: number

    artifacts: OSIVaultArtifact[]
}

// ==================================================
// LAYER KEY COLLECTION
// ==================================================

export interface OSIVaultLayerKey {
    layerNumber: OSIVaultLayerNumber
    layerName: string
    chapterName: string

    status: 'LOCKED' | 'RECOVERED'

    key: string | null
    sourceArtifactId: string | null
    sourceArtifactType: string | null
}

export interface OSIVaultLayerKeyCollection {
    attemptId: number
    revision: number

    recoveredKeys: number
    totalKeys: number

    keys: OSIVaultLayerKey[]
}

// ==================================================
// WORKSPACE UI STATE
// ==================================================

export type OSIVaultWorkspaceTab =
    | 'INVESTIGATION'
    | 'ARTIFACTS'
    | 'LAYER_KEYS'
    | 'MISSION_LOG'
    | 'FINAL_VAULT'

export type OSIVaultLoadingAction =
    | 'WORKSPACE'
    | 'SESSION'
    | 'START'
    | 'RESET'
    | 'CONTENT'
    | 'SUBMIT'
    | 'HINT'
    | 'ARTIFACTS'
    | 'LAYER_KEYS'
    | 'FINAL_STATUS'
    | 'FINAL_CONTENT'
    | 'FINAL_SUBMIT'
    | 'FINAL_HINT'
    | 'FINAL_ARTIFACTS'
    | 'FINAL_FLAG_ISSUE'
    | 'FINAL_FLAG_SUBMIT'

// ==================================================
// MISSION PROGRESS
// ==================================================

export interface OSIVaultMissionProgress {
    missionId: string
    layerNumber: OSIVaultLayerNumber
    sequence: number

    title: string
    type: OSIVaultMissionType
    status: OSIVaultMissionStatus

    attempts: number
    hintsUsed: number

    maxScore: number
    hintPenalty: number
    availableScore: number
    awardedScore: number
}

// ==================================================
// LAYER PROGRESS
// ==================================================

export interface OSIVaultLayerProgress {
    layerNumber: OSIVaultLayerNumber
    layerName: string
    chapterName: string

    completedMissions: number
    totalMissions: number

    awardedScore: number
    maxScore: number

    keyRecovered: boolean
    completed: boolean
}

// ==================================================
// LEGACY FINAL PHASE PROGRESS
// ==================================================

export interface OSIVaultFinalPhaseProgress {
    phaseId: OSIVaultFinalPhase
    sequence: number
    title: string

    status: string

    attempts: number
    hintsUsed: number

    maxScore: number
    hintPenalty: number
    availableScore: number
    awardedScore: number
}

// ==================================================
// ADVANCED FINAL PHASE PROGRESS
// ==================================================

export interface OSIVaultFinalPhaseProgressView {
    phase: OSIVaultFinalPhase
    sequence: number
    title: string

    status: OSIVaultFinalPhaseStatus

    toolId: OSIVaultFinalToolId
    interactionType: OSIVaultFinalInteractionType

    accessible: boolean
    completed: boolean

    attempts: number
    hintsUsed: number
    maxHints: number

    hintPenalty: number
    availableScore: number
    awardedScore: number
    maxScore: number

    artifactRecovered: boolean
    artifactId: string | null
}

// ==================================================
// FINAL VAULT STATUS
// ==================================================

export interface OSIVaultFinalVaultStatusResponse {
    attemptId: number | null
    revision: number

    status: OSIVaultFinalVaultStatus

    unlocked: boolean
    started: boolean

    integrityVerified: boolean
    messageReconstructed: boolean
    vaultAuthorized: boolean

    finalFlagIssued: boolean
    finalFlagVerified: boolean

    completed: boolean

    currentPhase: OSIVaultFinalPhase | null

    completedPhases: number
    totalPhases: number

    recoveredArtifacts: number
    totalArtifacts: number

    attempts: number
    hintsUsed: number
    maxHints: number

    hintPenalty: number
    awardedScore: number
    maxScore: number

    totalScore: number
    challengeMaxScore: number

    phases: OSIVaultFinalPhaseProgressView[]
}

// ==================================================
// SESSION RESPONSE
// ==================================================

export interface OSIVaultSessionResponse {
    attemptId: number | null
    status: string
    revision: number

    totalScore: number
    maxScore: number

    completedMissions: number
    totalMissions: number

    recoveredLayerKeys: number
    totalLayers: number

    currentMissionId: string | null

    finalChallengeUnlocked: boolean
    completed: boolean

    startedAt: string | null
    completedAt: string | null

    missions: OSIVaultMissionProgress[]
    layers: OSIVaultLayerProgress[]

    layerKeys: Record<string, string>

    finalPhases: OSIVaultFinalPhaseProgress[]

    finalVault: OSIVaultFinalVaultStatusResponse
}

// ==================================================
// MISSION HINT RESPONSE
// ==================================================

export interface OSIVaultHintResponse {
    missionId: string

    level: OSIVaultHintLevel
    title: string
    content: string

    alreadyRevealed: boolean

    hintsUsed: number

    totalPenalty: number
    availableScore: number

    session: OSIVaultSessionResponse
}

// ==================================================
// FINAL PHASE CONTENT
// ==================================================

export interface OSIVaultFinalContentResponse {
    attemptId: number
    revision: number

    phase: OSIVaultFinalPhase
    sequence: number
    title: string

    instruction: string

    toolId: OSIVaultFinalToolId
    interactionType: OSIVaultFinalInteractionType

    records: OSIVaultRecord[]
    metadata: OSIVaultRecord
}

// ==================================================
// FINAL PHASE REQUESTS
// ==================================================

export type OSIVaultFinalAnswer =
    OSIVaultMissionAnswer

export interface OSIVaultFinalPhaseSubmissionRequest
    extends OSIVaultAttemptRequest {

    answer: OSIVaultFinalAnswer
}

export type OSIVaultFinalHintRequest =
    OSIVaultHintRequest

export type OSIVaultFinalFlagIssueRequest =
    OSIVaultAttemptRequest

export interface OSIVaultFinalFlagSubmissionRequest
    extends OSIVaultAttemptRequest {

    flag: string
}

// ==================================================
// FINAL PHASE SUBMISSION RESPONSE
// ==================================================

export interface OSIVaultFinalSubmissionResult {
    attemptId: number
    phase: OSIVaultFinalPhase

    correct: boolean
    message: string

    revision: number

    attempts: number
    hintsUsed: number

    hintPenalty: number
    awardedScore: number
    phaseMaxScore: number

    finalScore: number
    finalMaxScore: number

    totalScore: number
    maxScore: number

    completedFinalPhases: number
    totalFinalPhases: number

    nextPhase: OSIVaultFinalPhase | null

    integrityVerified: boolean
    messageReconstructed: boolean
    vaultAuthorized: boolean

    finalFlagIssued: boolean
    finalFlagVerified: boolean

    completed: boolean
}

// ==================================================
// FINAL HINT RESPONSE
// ==================================================

export interface OSIVaultFinalHintResponse {
    phaseId: OSIVaultFinalPhase

    level: OSIVaultHintLevel
    title: string
    content: string

    alreadyRevealed: boolean

    hintsUsed: number

    totalPenalty: number
    availableScore: number

    session: OSIVaultSessionResponse
}

// ==================================================
// FINAL ARTIFACT COLLECTION
// ==================================================

export interface OSIVaultFinalArtifact {
    artifactId: string

    phase: OSIVaultFinalPhase
    phaseSequence: number

    artifactType: OSIVaultFinalArtifactType
    name: string
    contentType: string

    checksum: string
    parentArtifactId: string | null

    verified: boolean
}

export interface OSIVaultFinalArtifactCollection {
    attemptId: number
    revision: number

    recoveredArtifacts: number
    totalArtifacts: number

    chainComplete: boolean
    chainVerified: boolean

    artifacts: OSIVaultFinalArtifact[]
}

// ==================================================
// FINAL FLAG ISSUE RESPONSE
// ==================================================

export interface OSIVaultFinalFlagIssueResponse {
    attemptId: number
    revision: number

    flag: string
    alreadyIssued: boolean

    totalScore: number
    maxScore: number

    vaultAuthorized: boolean
    completed: boolean
}

// ==================================================
// FINAL FLAG SUBMISSION RESPONSE
// ==================================================

export interface OSIVaultFinalFlagSubmissionResult {
    attemptId: number

    correct: boolean
    message: string

    status: string
    revision: number

    missionScore: number
    missionMaxScore: number

    finalScore: number
    finalMaxScore: number

    totalScore: number
    maxScore: number

    totalHintPenalty: number

    completedMissions: number
    totalMissions: number

    recoveredLayerKeys: number
    totalLayers: number

    completedFinalPhases: number
    totalFinalPhases: number

    totalAttempts: number
    totalHintsUsed: number

    integrityVerified: boolean
    messageReconstructed: boolean
    vaultAuthorized: boolean

    finalFlagIssued: boolean
    finalFlagVerified: boolean

    completed: boolean

    startedAt: string
    completedAt: string | null
}
