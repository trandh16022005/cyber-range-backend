export type MissionSide = 'RED' | 'BLUE' | 'WHITE'

export type MissionStatus =
    | 'LOCKED'
    | 'AVAILABLE'
    | 'IN_PROGRESS'
    | 'SUBMITTED'
    | 'COMPLETED'

export interface MissionDefinition {
    id: number
    mission_code: string
    side: 'RED' | 'BLUE'
    title: string
    phase: number
    sequence_order: number
    rule_code: string
    briefing: string
    required_task: string
    dataset_type: string
    points: number
}

export interface MatchMission {
    id: number
    mission_code: string
    side: 'RED' | 'BLUE'
    definition: MissionDefinition
    status: MissionStatus
    revision: number
    started_at: string | null
    completed_at: string | null
}

export interface MissionDataset {
    missionCode: string
    datasetType: string
    instructions: string
    records: Record<string, unknown>[]
    requiredFields: string[]
}

export interface MissionAnswer {
    recordId: string
    category: string
    justification: string
}

export interface MissionValidationResult {
    accepted: boolean
    message: string
}

export interface MissionInitializationResult {
    matchId: number
    created: number
    total: number
}

export interface MissionApiResponse<T> {
    success: boolean
    message: string
    data: T
}