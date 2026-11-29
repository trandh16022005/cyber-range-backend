import api from './api'

import type {
    PracticeCategory,
    PracticeLab,
} from '../features/practice-labs/practice.types'

interface ApiResponse<T> {
    success: boolean
    message: string
    data: T
    timestamp: string
}

export const practiceService = {

    async getCategories(): Promise<PracticeCategory[]> {
        const response = await api.get<
            ApiResponse<PracticeCategory[]>
        >('/practice/categories')

        return response.data.data
    },

    async getLabsByCategory(
        categorySlug: string
    ): Promise<PracticeLab[]> {

        const response = await api.get<
            ApiResponse<PracticeLab[]>
        >(
            `/practice/categories/${encodeURIComponent(categorySlug)}/labs`
        )

        return response.data.data
    },
}