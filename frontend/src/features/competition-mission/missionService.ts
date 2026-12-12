import api from '../../services/api'

import type {
    MatchMission,
    MissionDataset,
    MissionAnswer,
    MissionValidationResult,
    MissionInitializationResult,
    MissionApiResponse,
} from './mission.types'

function base(matchId: number) {
    return `/matches/${matchId}/missions`
}

function unwrap<T>(response: MissionApiResponse<T>): T {
    if (!response.success) {
        throw new Error(response.message)
    }

    return response.data
}

export const missionService = {

    async initialize(matchId: number) {
        const response = await api.post<
            MissionApiResponse<MissionInitializationResult>
        >(`${base(matchId)}/initialize`)

        return unwrap(response.data)
    },

    async list(
        matchId: number,
        signal?: AbortSignal,
    ) {
        const response = await api.get<
            MissionApiResponse<MatchMission[]>
        >(base(matchId), { signal })

        return unwrap(response.data)
    },

    async dataset(
        matchId: number,
        missionId: number,
        signal?: AbortSignal,
    ) {
        const response = await api.get<
            MissionApiResponse<MissionDataset>
        >(
            `${base(matchId)}/${missionId}/dataset`,
            { signal },
        )

        return unwrap(response.data)
    },

    async start(
        matchId: number,
        missionId: number,
    ) {
        const response = await api.post<
            MissionApiResponse<{
                missionId: number
                status: string
            }>
        >(`${base(matchId)}/${missionId}/start`)

        return unwrap(response.data)
    },

    async submit(
        matchId: number,
        missionId: number,
        answer: MissionAnswer,
    ) {
        const response = await api.post<
            MissionApiResponse<MissionValidationResult>
        >(
            `${base(matchId)}/${missionId}/submit`,
            answer,
        )

        return unwrap(response.data)
    },
}