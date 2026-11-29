export type PracticeCategoryStatus =
    | 'ACTIVE'
    | 'INACTIVE'

export type PracticeLabStatus =
    | 'DRAFT'
    | 'PUBLISHED'
    | 'ARCHIVED'

export type PracticeLabDifficulty =
    | 'BEGINNER'
    | 'INTERMEDIATE'
    | 'ADVANCED'

export type PracticeLabType =
    | 'QUIZ'
    | 'SIMULATION'
    | 'ANALYSIS'

export interface PracticeCategory {
    id: number
    name: string
    slug: string
    description: string | null
    icon: string | null
    displayOrder: number
    status: PracticeCategoryStatus
}

export interface PracticeLab {
    id: number
    categoryId: number
    categoryName: string
    categorySlug: string
    title: string
    slug: string
    description: string
    difficulty: PracticeLabDifficulty
    estimatedMinutes: number
    maxScore: number
    labType: PracticeLabType
    displayOrder: number
    status: PracticeLabStatus
}

export interface PracticeLabDetail extends PracticeLab {
    objectives: string | null
    theory: string | null
    instructions: string | null
    workspaceType: string | null
    workspaceVersion: number | null
}