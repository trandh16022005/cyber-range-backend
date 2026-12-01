// ==================================================
// ROOTQUEST - SESSION STAGE
// ==================================================

export type RootQuestStage =
    | 'NOT_STARTED'
    | 'IN_PROGRESS'
    | 'ROOT_ACCESS'
    | 'FLAG_DISCOVERED'
    | 'COMPLETED'

// ==================================================
// ROOTQUEST - CHALLENGE METADATA
// ==================================================

export interface RootQuestResponse {
    challengeName: string
    objective: string
    missionBriefing: string
    hostname: string
    operatingSystem: string
    vulnerabilityType: string
    totalSteps: number
    totalHints: number
    maxScore: number
    simulated: boolean
}

// ==================================================
// ROOTQUEST - SIMULATION ACTION
// ==================================================

export interface RootQuestAction {
    id: string
    label: string
}

// ==================================================
// ROOTQUEST - TERMINAL HISTORY
// ==================================================

export interface TerminalHistoryEntry {
    sequence: number
    prompt: string
    command: string
    output: string
    successful: boolean
    timestamp: string
}

// ==================================================
// ROOTQUEST - REVEALED HINT
// ==================================================

export interface RevealedHint {
    number: number
    content: string
}

// ==================================================
// ROOTQUEST - SESSION RESPONSE
// ==================================================

export interface RootQuestSessionResponse {
    attemptId: number | null
    revision: number
    stage: RootQuestStage
    currentUser: string
    uid: number
    privilege: string
    currentDirectory: string
    prompt: string
    currentStep: number
    totalSteps: number
    stepTitle: string | null
    stepDescription: string | null
    availableActions: RootQuestAction[]
    history: TerminalHistoryEntry[]
    revealedHints: number[]
    flagSubmissionEnabled: boolean
    score: number
    maxScore: number
    hintContents: RevealedHint[]
    writeup: string | null
}

// ==================================================
// ROOTQUEST - SESSION MUTATION
// ==================================================

export interface RootQuestSessionRequest {
    attemptId: number
    revision: number
}

// ==================================================
// ROOTQUEST - SIMULATION EXECUTION
// ==================================================

export interface ExecutionRequest
    extends RootQuestSessionRequest {

    actionId: string
}

export interface ExecutionResponse {
    successful: boolean
    message: string
    session: RootQuestSessionResponse
}

// ==================================================
// ROOTQUEST - VIRTUAL TERMINAL
// ==================================================

export interface TerminalRequest
    extends RootQuestSessionRequest {

    command: string
}

export interface TerminalResponse {
    successful: boolean
    output: string
    session: RootQuestSessionResponse
}

// ==================================================
// ROOTQUEST - HINT
// ==================================================

export type HintRequest = RootQuestSessionRequest

export interface HintResponse {
    number: number
    content: string
    session: RootQuestSessionResponse
}

// ==================================================
// ROOTQUEST - FLAG SUBMISSION
// ==================================================

export interface FlagSubmissionRequest
    extends RootQuestSessionRequest {

    flag: string
}

export interface FlagSubmissionResponse {
    correct: boolean
    status: string
    message: string
    score: number
    maxScore: number
    writeup: string | null
}

// ==================================================
// ROOTQUEST - RESET
// ==================================================

export type ResetRequest = RootQuestSessionRequest