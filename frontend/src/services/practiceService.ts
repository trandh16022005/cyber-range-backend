import api from './api'

import type {
    PracticeCategory,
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

}