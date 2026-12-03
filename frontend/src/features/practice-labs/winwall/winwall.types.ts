export type FirewallProfile = 'DOMAIN' | 'PRIVATE' | 'PUBLIC'

export type FirewallProtocol = 'TCP' | 'UDP'

export type FirewallAction = 'ALLOW' | 'BLOCK'

export type FirewallProfiles = Record<FirewallProfile, boolean>

export interface FirewallRule {
    id: string
    name: string
    protocol: FirewallProtocol
    localPort: number
    action: FirewallAction
    profiles: FirewallProfile[]
    enabled: boolean
}

export interface WinWallWorkspaceInfo {
    labSlug: string
    workspaceType: string
    workspaceVersion: number
    challengeName: string
    estimatedMinutes: number
    maxScore: number
    simulated: boolean
    objectives: string[]
}

export interface WinWallSession {
    attemptId?: number | null
    status: string
    revision: number
    started: boolean
    active: boolean
    completed: boolean
    profiles: FirewallProfiles
    rules: FirewallRule[]
    configurationChecked: boolean
    hintRevealed: boolean
    hint?: string | null
    score: number
    maxScore: number
}

export interface AttemptRequest {
    attemptId: number
    revision: number
}

export interface ProfileRequest extends AttemptRequest {
    profile: FirewallProfile
    enabled: boolean
}

export interface RuleFormData {
    name: string
    protocol: FirewallProtocol
    localPort: number
    action: FirewallAction
    profiles: FirewallProfile[]
    enabled: boolean
}

export interface RuleRequest
    extends AttemptRequest, RuleFormData {}

export interface RuleStatusRequest extends AttemptRequest {
    enabled: boolean
}

export interface FlagRequest extends AttemptRequest {
    flag: string
}

export interface ConfigurationCheck {
    code: string
    title: string
    passed: boolean
}

export interface ConfigurationResponse {
    passed: boolean
    checks: ConfigurationCheck[]
    session: WinWallSession
}

export interface FlagResponse {
    flag: string
}

export interface SubmissionResponse {
    successful: boolean
    message: string
    session: WinWallSession
}

export interface WinWallApiResponse<T> {
    success: boolean
    message: string
    data: T
    timestamp: string
}

export type WinWallTab =
    | 'overview'
    | 'inbound'
    | 'challenge'

export const FIREWALL_PROFILES: FirewallProfile[] = [
    'DOMAIN',
    'PRIVATE',
    'PUBLIC',
]