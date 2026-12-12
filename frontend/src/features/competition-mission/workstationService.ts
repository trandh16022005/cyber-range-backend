import api from '../../services/api'

export interface WorkstationSnapshot {
    sessionId: string
    revision: number
    state: {
        schemaVersion: number
        simulated: boolean
        services: Record<string, string>
        securityPolicy: Record<string, unknown>
        investigation: Record<string, unknown>
        recovery: Record<string, unknown>
    }
}

export const workstationService = {
    async get(matchId: number) {
        const response = await api.get<WorkstationSnapshot>(
            `/matches/${matchId}/workstation`,
        )

        return response.data
    },

    async initialize(matchId: number) {
        const response = await api.post<WorkstationSnapshot>(
            `/matches/${matchId}/workstation/initialize`,
        )

        return response.data
    },

    async execute(
        matchId: number,
        action: string,
        value: string,
        expectedRevision: number,
    ) {
        const response = await api.post<WorkstationSnapshot>(
            `/matches/${matchId}/workstation/actions`,
            { action, value, expectedRevision },
        )

        return response.data
    },
}