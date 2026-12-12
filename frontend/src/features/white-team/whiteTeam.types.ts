export type MatchStatus =
    | 'CREATED'
    | 'PREPARING'
    | 'READY'
    | 'RUNNING'
    | 'PAUSED'
    | 'FINISHED'
    | 'REVIEWED'
    | 'CANCELLED'

export type MatchDurationMode = 'FIXED' | 'UNLIMITED'

export type MatchAction =
    | 'PREPARE'
    | 'START'
    | 'PAUSE'
    | 'RESUME'
    | 'FINISH'
    | 'REVIEW'
    | 'CANCEL'

export type CompetitionSide = 'RED' | 'BLUE'

export interface Match {
    id: number
    exerciseId: number
    exerciseName: string
    status: MatchStatus
    accessRole: string
    durationMode: MatchDurationMode
    durationSeconds: number | null
    elapsedMillis: number
    remainingMillis: number | null
    clockRunning: boolean
    arenaReserved: boolean
    startedAt: string | null
    finishedAt: string | null
    reviewedAt: string | null
    finishReason: string | null
    revision: number
    createdAt: string
    updatedAt: string
    serverTime: string
    archived: boolean
    archivedAt: string | null
    archivedBy: number | null
    archiveReason: string | null
}

export interface CreateMatchRequest {
    exerciseId: number
    durationMode: MatchDurationMode
    durationSeconds: number | null
}

export interface MatchLifecycleRequest {
    action: MatchAction
    expectedRevision: number
    reason?: string
}

export interface MatchClock {
    matchId: number
    status: MatchStatus
    revision: number
    elapsedMillis: number
    remainingMillis: number | null
    running: boolean
    serverTime: string
}

export interface MatchHistory {
    id: number
    matchId: number
    previousStatus: MatchStatus | null
    newStatus: MatchStatus
    action: string
    performedBy: number | null
    reason: string | null
    matchRevision: number
    createdAt: string
}

export interface MatchResult {
    matchId: number
    redFinalScore: number
    blueFinalScore: number
    outcome: 'RED_WIN' | 'BLUE_WIN' | 'DRAW' | 'CANCELLED'
    finishReason: string
    totalTransactions: number
    matchElapsedMillis: number
    finalizedAt: string
}

export interface ScoreTransaction {
    id: number
    matchId: number
    matchRuleId: number
    sequenceNumber: number
    sourceEventId: string
    idempotencyKey: string
    beneficiarySide: CompetitionSide
    requestedPoints: number
    transferredPoints: number
    redScoreBefore: number
    blueScoreBefore: number
    redScoreAfter: number
    blueScoreAfter: number
    matchElapsedMillis: number
    reason: string
    createdAt: string
    replayed: boolean
}

export interface MatchQuery {
    page?: number
    size?: number
    status?: MatchStatus
    archived?: boolean
}
export interface CompetitionScore {
    matchId: number
    redScore: number
    blueScore: number
    revision: number
    initializedAt: string
    updatedAt: string
    frozenAt: string | null
}

export interface CompetitionRule {
    id: number
    matchId: number
    sourceRuleId: number
    sourceRuleRevision: number
    ruleCode: string
    name: string
    description: string | null
    eventType: string
    beneficiarySide: CompetitionSide
    points: number
    maxAwards: number | null
    createdAt: string
}
