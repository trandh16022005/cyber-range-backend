import api from '../../services/api'

import type {
    ApiResponse,
    PageResponse,
} from '../exercises/exercise.types'

import type {
    Match,
    MatchClock,
    CompetitionScore,
    MatchResult,
} from '../white-team/whiteTeam.types'

import type { TeamObjective } from './blueTeam.types'

export const blueTeamService = {
    async getMatches(signal?: AbortSignal): Promise<Match[]> {
        const matches: Match[] = []
        let page = 0

        while (true) {
            const response = await api.get<
                ApiResponse<PageResponse<Match>>
            >('/matches/my', {
                params: { page, size: 100 },
                signal,
            })

            const data = response.data.data

            matches.push(
                ...data.content.filter(
                    match =>
                        match.accessRole === 'BLUE' &&
                        !match.archived,
                ),
            )

            if (!data.hasNext) break
            page++
        }

        return matches
    },

    async getMatch(id: number, signal?: AbortSignal) {
        const response = await api.get<ApiResponse<Match>>(
            `/matches/${id}`, { signal },
        )
        return response.data.data
    },

    async getClock(id: number, signal?: AbortSignal) {
        const response = await api.get<ApiResponse<MatchClock>>(
            `/matches/${id}/clock`, { signal },
        )
        return response.data.data
    },

    async getScore(id: number, signal?: AbortSignal) {
        const response = await api.get<ApiResponse<CompetitionScore>>(
            `/matches/${id}/competition/score`, { signal },
        )
        return response.data.data
    },

    async getObjectives(id: number, signal?: AbortSignal) {
        const response = await api.get<ApiResponse<TeamObjective[]>>(
            `/matches/${id}/competition/my-objectives`, { signal },
        )
        return response.data.data
    },

    async getResult(id: number, signal?: AbortSignal) {
        const response = await api.get<ApiResponse<MatchResult>>(
            `/matches/${id}/competition/result`, { signal },
        )
        return response.data.data
    },
}