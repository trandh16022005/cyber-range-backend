import api from '../../services/api'
import type {
    DefensiveCompetency,
    DefensiveMissionResult,
} from './defensiveCompetency.types'

interface ApiResponse<T> {
    success: boolean
    message: string
    data: T
}

export async function getDefensiveCompetencies(
    matchId: number,
): Promise<DefensiveCompetency[]> {
    const response = await api.get<
        ApiResponse<DefensiveCompetency[]>
    >(
        `/matches/${matchId}/defensive-assessment/competencies`,
    )

    return response.data.data ?? []
}

export async function getDefensiveMissionResults(
    matchId: number,
): Promise<DefensiveMissionResult[]> {
    const response = await api.get<
        ApiResponse<DefensiveMissionResult[]>
    >(
        `/matches/${matchId}/defensive-assessment/mission-results`,
    )

    return response.data.data ?? []
}