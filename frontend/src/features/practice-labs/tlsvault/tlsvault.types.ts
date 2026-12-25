export type MissionId =
    | 'HTTPS_ANALYSIS'
    | 'CRYPTOGRAPHIC_RECOVERY'
    | 'SECURE_COMMUNICATION'

export interface ApiResponse<T> {
    success: boolean
    message: string
    data: T
}

export interface Workspace {
    title: string
    theme: 'LIGHT'
    simulated: boolean
    totalMissions: number
    maxScore: number
    estimatedMinutes: number
    timeLimitEnabled: boolean
}

export interface RevealedHint {
    level: number
    penalty: number
    text: string
}

export interface MissionProgress {
    mission: MissionId
    status: string
    maxScore: number
    awardedScore: number
    attempts: number
    hintPenalty: number
    hintsUsed: number
    revealedHints: RevealedHint[]
    missionKey: string | null
    content: Record<string, unknown> | null
}

export interface Session {
    attemptId?: number
    status: string
    revision?: number
    incidentId?: string
    totalScore: number
    maxScore: number
    totalMissions: number
    completedMissions: number
    recoveredMissionKeys?: number
    completed?: boolean
    simulated: boolean
    theme: 'LIGHT'
    startedAt?: string | null
    completedAt?: string | null
    missions?: MissionProgress[]
    finalFlag?: string | null
}

export interface AttemptRequest {
    attemptId: number
    revision: number
}

export interface HintRequest extends AttemptRequest {
    level: number
}

export interface ProtocolAnswer {
    insecureHttpSessions: string[]
    legacyTlsSessions: string[]
    downgradeEvidenceIdentified: boolean
}

export interface CryptoAnswer {
    n: string
    phi: string
    d: string
    ciphertext: string
    recoveredMessage: string
    recoveredPlaintext: string
    sha256: string
}

export interface PolicyAnswer {
    certificateId: string
    enforceHttps: boolean
    enableHsts: boolean
    requireTls13: boolean
    disableLegacyRsaTransport: boolean
    validateCertificateChain: boolean
    verifyHostname: boolean
}

export type MissionAnswer =
    | ProtocolAnswer
    | CryptoAnswer
    | PolicyAnswer

export interface SubmissionResponse {
    correct: boolean
    message: string
    session: Session
}

export const MISSION_INFO: Record<
    MissionId,
    {
        number: string
        title: string
        description: string
        maxScore: number
    }
> = {
    HTTPS_ANALYSIS: {
        number: '01',
        title: 'The Broken Connection',
        description:
            'Review simulated connection records and identify insecure communication.',
        maxScore: 25,
    },
    CRYPTOGRAPHIC_RECOVERY: {
        number: '02',
        title: 'The RSA Secret',
        description:
            'Explore educational RSA calculations, AES and SHA-256 integrity verification.',
        maxScore: 45,
    },
    SECURE_COMMUNICATION: {
        number: '03',
        title: 'Restore the Trust',
        description:
            'Inspect certificate records and evaluate a secure communication policy.',
        maxScore: 30,
    },
}
