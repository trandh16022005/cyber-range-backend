import api from '../../services/api'

import type { ApiResponse } from '../exercises/exercise.types'

import type {
    ArenaStatusResponse,
    ArenaScenario,
    ArenaObjective,
    ArenaTelemetryReceipt,
    ArenaEvidence,
    ArenaEvidenceVerifyRequest,
    ArenaObjectiveOption,
    ArenaObjectiveSubmitRequest,
    ArenaObjectiveReviewRequest,
} from './arena.types'

export const arenaService = {

    async getEvidence(
        matchId: number,
        signal?: AbortSignal,
    ) {
        const response = await api.get<
            ApiResponse<ArenaEvidence[]>
        >(`/matches/${matchId}/arena/evidence`, {
            signal,
        })

        return response.data.data
    },

    async verifyEvidence(
        matchId: number,
        evidenceId: number,
        request: ArenaEvidenceVerifyRequest,
    ) {
        const response = await api.post<
            ApiResponse<string>
        >(
            `/matches/${matchId}/arena/evidence/${evidenceId}/verify`,
            request,
        )

        return response.data.data
    },
    async getMyObjectiveOptions(
        matchId: number,
        signal?: AbortSignal,
    ) {
        const response = await api.get<
            ApiResponse<ArenaObjectiveOption[]>
        >(`/matches/${matchId}/competition/my-objectives`, {
            signal,
        })

        return response.data.data
    },
    async getStatus(matchId: number, signal?: AbortSignal) {
        const response = await api.get<
            ApiResponse<ArenaStatusResponse>
        >(`/matches/${matchId}/arena`, { signal })

        return response.data.data
    },

    async getScenarios(matchId: number, signal?: AbortSignal) {
        const response = await api.get<
            ApiResponse<ArenaScenario[]>
        >(`/matches/${matchId}/arena/scenarios`, { signal })

        return response.data.data
    },

    async getObjectives(matchId: number, signal?: AbortSignal) {
        const response = await api.get<
            ApiResponse<ArenaObjective[]>
        >(`/matches/${matchId}/arena/objectives`, { signal })

        return response.data.data
    },

    async dispatch(
        matchId: number,
        scenarioCode: string,
        sequence: number,
    ) {
        const response = await api.post<
            ApiResponse<ArenaTelemetryReceipt[]>
        >(`/matches/${matchId}/arena/scenarios/dispatch`, {
            scenarioCode,
            sequence,
        })

        return response.data.data
    },

    async submit(
        matchId: number,
        request: ArenaObjectiveSubmitRequest,
    ) {
        const response = await api.post<
            ApiResponse<ArenaObjective>
        >(`/matches/${matchId}/arena/objectives`, request)

        return response.data.data
    },

    async review(
        matchId: number,
        objectiveId: string,
        request: ArenaObjectiveReviewRequest,
    ) {
        const response = await api.post<
            ApiResponse<ArenaObjective>
        >(
            `/matches/${matchId}/arena/objectives/${objectiveId}/review`,
            request,
        )

        return response.data.data
    },
}
