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
// REQUESTS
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
// FINAL PHASE PROGRESS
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
}

// ==================================================
// HINT RESPONSE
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
