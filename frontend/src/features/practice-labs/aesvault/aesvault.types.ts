// ==================================================
// CRYPTOGRAPHIC CONFIGURATION
// ==================================================

export interface AESVaultCryptoInfo {
    algorithm: string
    mode: string
    padding: string
    encoding: string
    keyEncoding: string
    ivEncoding: string
    keyLengthBytes: number
    ivLengthBytes: number
}

// ==================================================
// WORKSPACE
// ==================================================

export interface AESVaultWorkspaceInfo {
    labSlug: string
    workspaceType: string
    version: number
    challengeName: string
    briefing: string
    estimatedMinutes: number
    maxScore: number
    objectives: string[]
    cryptoInfo: AESVaultCryptoInfo
    totalHints: number
    resetSupported: boolean
}

// ==================================================
// CHALLENGE RESOURCES
// ==================================================

export interface AESVaultResource {
    id: string
    filename: string
    description: string
    contentType: string
    content: string
}

// ==================================================
// HINT
// ==================================================

export interface AESVaultHint {
    revealed: boolean
    content: string | null
}

// ==================================================
// SESSION
// ==================================================

export interface AESVaultSession {
    attemptId: number | null
    revision: number
    status: string
    score: number
    maxScore: number
    hintRevealed: boolean
    messageRecovered: boolean
    decryptionAttempts: number
    flagAttempts: number
    startedAt: string | null
    completedAt: string | null
    hint: AESVaultHint
    resources: AESVaultResource[]
}

// ==================================================
// REQUESTS
// ==================================================

export interface AttemptRequest {
    attemptId: number
    revision: number
}

export interface DecryptRequest extends AttemptRequest {
    ciphertext: string
    key: string
    iv: string
}

export interface FlagRequest extends AttemptRequest {
    flag: string
}

// ==================================================
// RESPONSES
// ==================================================

export interface DecryptResponse {
    successful: boolean
    message: string
    plaintext: string | null
    session: AESVaultSession
}

export interface SubmissionResponse {
    correct: boolean
    message: string
    session: AESVaultSession
}

// ==================================================
// API RESPONSE
// ==================================================

export interface AESVaultApiResponse<T> {
    success: boolean
    message: string
    data: T
    timestamp: string
}

// ==================================================
// FRONTEND FORM DATA
// ==================================================

export interface DecryptionFormData {
    ciphertext: string
    key: string
    iv: string
}

// ==================================================
// SESSION STATUS
// ==================================================

export const AESVAULT_STATUS = {
    NOT_STARTED: 'NOT_STARTED',
    IN_PROGRESS: 'IN_PROGRESS',
    COMPLETED: 'COMPLETED',
    FAILED: 'FAILED',
    ABANDONED: 'ABANDONED',
} as const

// ==================================================
// RESOURCE IDENTIFIERS
// ==================================================

export const AESVAULT_RESOURCE_IDS = {
    ENCRYPTED_MESSAGE: 'encrypted-message',
    CRYPTO_CONFIG: 'crypto-config',
    CLUE: 'clue',
} as const

// ==================================================
// INPUT CONSTRAINTS
// ==================================================

export const AESVAULT_LIMITS = {
    KEY_LENGTH_BYTES: 16,
    IV_LENGTH_BYTES: 16,
    IV_HEX_LENGTH: 32,
    MAX_CIPHERTEXT_LENGTH: 4096,
    MAX_KEY_LENGTH: 64,
    MAX_IV_LENGTH: 64,
    MAX_FLAG_LENGTH: 256,
} as const