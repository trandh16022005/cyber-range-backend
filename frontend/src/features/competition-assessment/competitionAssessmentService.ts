import api from '../../services/api'

import type {
    CompetitionAssessmentSummary,
} from './competitionAssessment.types'

interface ApiResponse<T> {
    success: boolean
    message: string
    data: T
}

export async function getCompetitionAssessment(
    matchId: number,
): Promise<CompetitionAssessmentSummary | null> {
    const response = await api.get<
        ApiResponse<CompetitionAssessmentSummary[]>
    >(`/matches/${matchId}/defensive-assessment`)

    return response.data.data[0] ?? null
}