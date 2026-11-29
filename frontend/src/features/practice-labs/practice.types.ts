export type PracticeCategoryStatus = 'ACTIVE' | 'INACTIVE'

export interface PracticeCategory {
    id: number
    name: string
    slug: string
    description: string | null
    icon: string | null
    displayOrder: number
    status: PracticeCategoryStatus
}