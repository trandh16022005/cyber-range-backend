// ==================================================
// TECHSTORE PRODUCT
// ==================================================

export interface Product {
    id: string
    name: string
    category: string
    price: number
    description: string
    inStock: boolean
}

// ==================================================
// HTTP INVESTIGATION RECORD
// ==================================================

export interface HttpRecord {
    id: string
    timestamp: string
    method: string
    path: string
    statusCode: number
    request: string
    response: string
}

// ==================================================
// SOURCE FILE
// ==================================================

export interface SourceFile {
    id: string
    fileName: string
    language: string
    description: string
    content: string
}

// ==================================================
// INCIDENT REPORT
// ==================================================

export interface IncidentReport {
    id: string
    title: string
    timestamp: string
    severity: string
    description: string
    relatedRecords: string[]
}

// ==================================================
// TECHSTORE CHALLENGE RESPONSE
// ==================================================

export interface TechStoreResponse {
    challengeName: string
    objective: string
    products: Product[]
    httpRecords: HttpRecord[]
    sourceFiles: SourceFile[]
    incidentReports: IncidentReport[]
}

// ==================================================
// INVESTIGATION REQUEST
// ==================================================

export interface InvestigationRequest {
    incidentReportId: string
    httpRecordId: string
    sourceFileId: string
    rootCause: string
}

// ==================================================
// INVESTIGATION RESPONSE
// ==================================================

export type InvestigationStatus =
    | 'INCORRECT'
    | 'FLAG_UNLOCKED'

export interface InvestigationResponse {
    correct: boolean
    status: InvestigationStatus
    message: string
    flag?: string | null
}

// ==================================================
// FLAG SUBMISSION REQUEST
// ==================================================

export interface FlagSubmissionRequest {
    flag: string
}

// ==================================================
// FLAG SUBMISSION RESPONSE
// ==================================================

export type FlagSubmissionStatus =
    | 'INVALID_FLAG'
    | 'COMPLETED'

export interface FlagSubmissionResponse {
    correct: boolean
    status: FlagSubmissionStatus
    message: string
    score: number
    maxScore: number
    writeup?: string | null
}

// ==================================================
// WORKSPACE NAVIGATION
// ==================================================

export type TechStoreTab =
    | 'STORE'
    | 'HTTP_INSPECTOR'
    | 'SOURCE_VIEWER'
    | 'INCIDENT_REPORTS'

// ==================================================
// CLIENT-SIDE CHALLENGE STATUS
// ==================================================

export type ChallengeStatus =
    | 'NOT_STARTED'
    | 'IN_PROGRESS'
    | 'FLAG_UNLOCKED'
    | 'COMPLETED'

// ==================================================
// CHALLENGE HINT
// ==================================================

export interface ChallengeHint {
    number: number
    content: string
}