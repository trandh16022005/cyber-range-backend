
// ==================================================
// CAPTURE INFORMATION
// ==================================================

export interface CaptureInfo {
    id: string
    name: string
    startedAt: string
    endedAt: string
    monitoringAssetId: string
    description: string
    simulated: boolean
}

// ==================================================
// NETWORK ZONE
// ==================================================

export interface NetworkZone {
    id: string
    name: string
    subnet: string
    description: string
}

// ==================================================
// NETWORK ASSET
// ==================================================

export interface NetworkAssetResponse {
    id: string
    hostname: string
    ipAddress: string
    macAddress: string
    deviceType: string
    operatingSystem: string
    networkZone: string
    department: string
    description: string
    status: string
    services: string[]
}

// ==================================================
// PROTOCOL FIELD
// ==================================================

export interface ProtocolField {
    name: string
    value: string
}

// ==================================================
// PROTOCOL LAYER
// ==================================================

export interface ProtocolLayer {
    name: string
    fields: ProtocolField[]
}

// ==================================================
// NETWORK PACKET
// ==================================================

export interface NetworkPacketResponse {
    id: string
    frameNumber: number
    timestamp: string
    connectionId: string
    sourceIp: string
    destinationIp: string
    sourceMac: string
    destinationMac: string
    sourcePort?: number | null
    destinationPort?: number | null
    protocol: string
    transportProtocol: string
    length: number
    info: string
    protocolLayers: ProtocolLayer[]
    applicationData?: string | null
}

// ==================================================
// NETWORK CONNECTION
// ==================================================

export interface NetworkConnectionResponse {
    id: string
    sourceIp: string
    destinationIp: string
    sourcePort?: number | null
    destinationPort?: number | null
    protocol: string
    transportProtocol: string
    startedAt: string
    endedAt: string
    durationMillis: number
    packetCount: number
    bytesTransferred: number
    state: string
    packetIds: string[]
}

// ==================================================
// SECURITY ALERT
// ==================================================

export interface SecurityAlertResponse {
    id: string
    title: string
    severity: string
    timestamp: string
    description: string
    relatedAssetIds: string[]
    relatedConnectionIds: string[]
    relatedPacketIds: string[]
    relatedPolicyIds: string[]
}

// ==================================================
// NETWORK POLICY
// ==================================================

export interface NetworkPolicyResponse {
    id: string
    name: string
    description: string
    scope: string
    rules: string[]
    approvedServices: string[]
    status: string
}

// ==================================================
// NETWATCH CHALLENGE RESPONSE
// ==================================================

export interface NetWatchResponse {
    challengeName: string
    objective: string
    missionBriefing: string
    capture: CaptureInfo
    networkZones: NetworkZone[]
    assets: NetworkAssetResponse[]
    packets: NetworkPacketResponse[]
    connections: NetworkConnectionResponse[]
    securityAlerts: SecurityAlertResponse[]
    networkPolicies: NetworkPolicyResponse[]
}

// ==================================================
// INCIDENT CLASSIFICATION
// ==================================================

export type IncidentClassification =
    | 'NORMAL_NETWORK_ACTIVITY'
    | 'DNS_RESOLUTION_FAILURE'
    | 'NETWORK_PERFORMANCE_ISSUE'
    | 'INTERNAL_SERVICE_FAILURE'
    | 'UNAUTHORIZED_OUTBOUND_CONNECTION'
    | 'INSUFFICIENT_EVIDENCE'

// ==================================================
// INVESTIGATION REQUEST
// ==================================================

export interface InvestigationRequest {
    assetId: string
    connectionId: string
    packetId: string
    alertId: string
    incidentClassification: IncidentClassification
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

export type NetWatchTab =
    | 'OVERVIEW'
    | 'TOPOLOGY'
    | 'PACKETS'
    | 'CONNECTIONS'
    | 'ASSETS'
    | 'ALERTS'

// ==================================================
// SECURITY CENTER NAVIGATION
// ==================================================

export type SecurityCenterTab =
    | 'ALERTS'
    | 'POLICIES'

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

// ==================================================
// PACKET FILTER STATE
// ==================================================

export interface PacketFiltersState {
    search: string
    protocol: string
    endpointIp: string
    sourceIp: string
    destinationIp: string
    sourcePort: string
    destinationPort: string
    connectionId: string
    startTime: string
    endTime: string
}

// ==================================================
// CONNECTION FILTER STATE
// ==================================================

export interface ConnectionFiltersState {
    search: string
    protocol: string
    endpointIp: string
    state: string
}

// ==================================================
// ASSET FILTER STATE
// ==================================================

export interface AssetFiltersState {
    search: string
    networkZone: string
    deviceType: string
}

// ==================================================
// SECURITY ALERT FILTER STATE
// ==================================================

export interface AlertFiltersState {
    search: string
    severity: string
    relatedPolicyId: string
}

// ==================================================
// NETWORK POLICY FILTER STATE
// ==================================================

export interface PolicyFiltersState {
    search: string
    scope: string
}
