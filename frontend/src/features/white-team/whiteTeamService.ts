import api from '../../services/api'

import type {
    ApiResponse,
    PageResponse,
} from '../exercises/exercise.types'

import type {
    Match,
    MatchClock,
    MatchHistory,
    MatchResult,
    MatchQuery,
    CreateMatchRequest,
    MatchLifecycleRequest,
    CompetitionScore,
    CompetitionRule,
    ScoreTransaction,
} from './whiteTeam.types'

export const whiteTeamService = {
    async getMatches(
        params: MatchQuery = {},
        signal?: AbortSignal,
    ): Promise<PageResponse<Match>> {
        const response = await api.get<
            ApiResponse<PageResponse<Match>>
        >('/matches', { params, signal })

        return response.data.data
    },

    async getMatch(
        id: number,
        signal?: AbortSignal,
    ): Promise<Match> {
        const response = await api.get<ApiResponse<Match>>(
            `/matches/${id}`,
            { signal },
        )

        return response.data.data
    },

    async createMatch(
        request: CreateMatchRequest,
    ): Promise<Match> {
        const response = await api.post<ApiResponse<Match>>(
            '/matches',
            request,
        )

        return response.data.data
    },

    async getClock(
        id: number,
        signal?: AbortSignal,
    ): Promise<MatchClock> {
        const response = await api.get<ApiResponse<MatchClock>>(
            `/matches/${id}/clock`,
            { signal },
        )

        return response.data.data
    },

    async getHistory(
        id: number,
        page = 0,
        size = 20,
        signal?: AbortSignal,
    ): Promise<PageResponse<MatchHistory>> {
        const response = await api.get<
            ApiResponse<PageResponse<MatchHistory>>
        >(`/matches/${id}/history`, {
            params: { page, size },
            signal,
        })

        return response.data.data
    },

    async changeLifecycle(
        id: number,
        request: MatchLifecycleRequest,
    ): Promise<Match> {
        const response = await api.post<ApiResponse<Match>>(
            `/matches/${id}/lifecycle`,
            request,
        )

        return response.data.data
    },

    async getResult(
        id: number,
        signal?: AbortSignal,
    ): Promise<MatchResult> {
        const response = await api.get<ApiResponse<MatchResult>>(
            `/matches/${id}/competition/result`,
            { signal },
        )

        return response.data.data
    },

    async getScore(
        id: number,
        signal?: AbortSignal,
    ): Promise<CompetitionScore> {
        const response = await api.get<
            ApiResponse<CompetitionScore>
        >(`/matches/${id}/competition/score`, { signal })

        return response.data.data
    },

    async getRules(
        id: number,
        signal?: AbortSignal,
    ): Promise<CompetitionRule[]> {
        const response = await api.get<
            ApiResponse<CompetitionRule[]>
        >(`/matches/${id}/competition/rules`, { signal })

        return response.data.data
    },

    async getLedger(
        id: number,
        page = 0,
        size = 20,
        signal?: AbortSignal,
    ): Promise<PageResponse<ScoreTransaction>> {
        const response = await api.get<
            ApiResponse<PageResponse<ScoreTransaction>>
        >(`/matches/${id}/competition/ledger`, {
            params: { page, size },
            signal,
        })

        return response.data.data
    },

    async confirmArena(
        matchId: number,
        ready: boolean,
        expectedRevision: number,
        reason: string,
    ): Promise<Match> {
        const action = ready
            ? 'confirm-ready'
            : 'confirm-release'

        const response = await api.post<ApiResponse<Match>>(
            `/matches/${matchId}/arena/${action}`,
            {
                expectedRevision,
                confirmed: true,
                reason,
            },
        )

        return response.data.data
    },

    async applyEvent(
        matchId: number,
        ruleId: number,
        eventId: number,
    ): Promise<ScoreTransaction> {
        const response = await api.post<
            ApiResponse<ScoreTransaction>
        >(
            `/matches/${matchId}/competition/rules/${ruleId}/events/${eventId}`,
        )

        return response.data.data
    },
}