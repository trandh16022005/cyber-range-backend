export type RuntimeStatus =
    | 'STARTING'
    | 'READY'
    | 'DEGRADED'
    | 'STOPPING'
    | 'STOPPED'
    | 'FAILED'

export type TrainingEnvironmentStatus =
    | 'CHECKING'
    | 'AVAILABLE'
    | 'UNAVAILABLE'

export interface RuntimeStatusResponse {
    managed: boolean
    runtimeStatus?: RuntimeStatus | null
    trainingEnvironmentStatus: TrainingEnvironmentStatus
    trainingEnvironmentCheckedAt?: string | null
    trainingEnvironmentMessage: string
    monitoringIntervalSeconds: number
    manualRefreshAvailable: boolean
}

export interface RuntimeApiResponse<T> {
    success: boolean
    message: string
    data?: T
    timestamp: string
}