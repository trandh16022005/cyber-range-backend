export interface CompetitionAssessmentSummary {
    match_id: number
    exercise_id: number
    total_missions: number
    completed_missions: number
    average_completion_seconds: number | null
    completion_percentage: number | null
}