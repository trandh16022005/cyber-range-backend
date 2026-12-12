export interface TeamObjective {
    id: number
    ruleCode: string
    name: string
    points: number
    maxAwards: number | null
    approvedAwards: number
}