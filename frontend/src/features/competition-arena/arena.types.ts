export type ArenaRole = 'RED' | 'BLUE' | 'WHITE'

export type ArenaStatus =
    | 'NOT_PREPARED'
    | 'PREPARING'
    | 'READY'
    | 'DEGRADED'
    | 'RELEASING'
    | 'RELEASED'
    | 'ERROR'

export interface ArenaComponentHealth {
    component: string
    status: string
    required: boolean
    checkedAt: string
    message: string | null
}

export interface ArenaStatusResponse {
    matchId: number
    exerciseId: number
    arenaType: 'SSH' | 'WEB' | null
    status: ArenaStatus
    reserved: boolean
    ready: boolean
    checkedAt: string | null
    components: ArenaComponentHealth[]
    message: string | null
}

export interface ArenaScenario {
    code: string
    name: string
    category: string
    description: string
    defensiveObjectives: string[]
    simulated: boolean
}

export interface ArenaObjective {
    id: string
    matchId: number
    sessionId: string
    ruleId: number
    evidenceId: number
    submittedBy: number
    side: 'RED' | 'BLUE'
    report: string
    status: 'PENDING' | 'APPROVED' | 'REJECTED'
    reviewedBy: number | null
    reviewComment: string | null
    scoreLedgerId: number | null
    createdAt: string
    reviewedAt: string | null
}

export interface ArenaTelemetryReceipt {
    telemetryId: string
    eventId: number
    evidenceId: number | null
    duplicate: boolean
}

export interface ArenaObjectiveSubmitRequest {
    ruleId: number
    evidenceId: number
    report: string
}

export interface ArenaObjectiveReviewRequest {
    approved: boolean
    comment: string
}


export interface ArenaObjectiveOption {
    id: number
    name: string
    description: string | null
    points: number
    maxAwards: number | null
}


export interface ArenaEvidence {
    evidenceId: number
    eventId: number
    eventType: string
    severity: string
    verificationStatus: 'PENDING' | 'VERIFIED' | 'REJECTED'
    eventTimestamp: string
}

export interface ArenaEvidenceVerifyRequest {
    verificationStatus: 'VERIFIED' | 'REJECTED'
    verificationComment: string
}
