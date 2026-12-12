export interface DefensiveCompetency {
    match_id: number
    competency: string
    total_missions: number
    max_score: number
    awarded_score: number
    score_percentage: number
    average_completion_seconds: number | null
}

export interface DefensiveMissionResult {
    match_id: number
    match_mission_id: number
    mission_code: string
    competency: string
    max_score: number
    status: string | null
    awarded_score: number
    completion_seconds: number | null
}