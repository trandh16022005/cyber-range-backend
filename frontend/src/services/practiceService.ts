import api from './api'

import type {
    PracticeCategory,
    PracticeLab,
    PracticeLabDetail,
} from '../features/practice-labs/practice.types'

import type {
    TechStoreResponse,
    InvestigationRequest,
    InvestigationResponse,
    FlagSubmissionRequest,
    FlagSubmissionResponse,
} from '../features/practice-labs/xss/xss.types'

import type {
    NetWatchResponse,
    InvestigationRequest as NetWatchInvestigationRequest,
    InvestigationResponse as NetWatchInvestigationResponse,
    FlagSubmissionRequest as NetWatchFlagSubmissionRequest,
    FlagSubmissionResponse as NetWatchFlagSubmissionResponse,
} from '../features/practice-labs/netwatch/netwatch.types'

interface ApiResponse<T> {
    success: boolean
    message: string
    data: T
    timestamp: string
}

const TECHSTORE_BASE_URL = '/practice/xss/techstore'

const NETWATCH_BASE_URL = '/practice/network/netwatch'

export const practiceService = {

    // ==================================================
    // PRACTICE CATEGORIES
    // ==================================================

    async getCategories(): Promise<PracticeCategory[]> {

        const response = await api.get<
            ApiResponse<PracticeCategory[]>
        >('/practice/categories')

        return response.data.data
    },

    // ==================================================
    // PRACTICE LAB CATALOG
    // ==================================================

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

    // ==================================================
    // PRACTICE LAB DETAILS
    // ==================================================

    async getLabBySlug(
        slug: string
    ): Promise<PracticeLabDetail> {

        const response = await api.get<
            ApiResponse<PracticeLabDetail>
        >(
            `/practice/labs/${encodeURIComponent(slug)}`
        )

        return response.data.data
    },

    // ==================================================
    // TECHSTORE - GET CHALLENGE
    // ==================================================

    async getTechStoreChallenge(): Promise<TechStoreResponse> {

        const response = await api.get<
            ApiResponse<TechStoreResponse>
        >(TECHSTORE_BASE_URL)

        return response.data.data
    },

    // ==================================================
    // TECHSTORE - GET HINT
    // ==================================================

    async getTechStoreHint(
        number: number
    ): Promise<string> {

        const response = await api.get<
            ApiResponse<string>
        >(
            `${TECHSTORE_BASE_URL}/hints/${number}`
        )

        return response.data.data
    },

    // ==================================================
    // TECHSTORE - INVESTIGATION
    // ==================================================

    async investigateTechStore(
        request: InvestigationRequest
    ): Promise<InvestigationResponse> {

        const response = await api.post<
            ApiResponse<InvestigationResponse>
        >(
            `${TECHSTORE_BASE_URL}/investigate`,
            request
        )

        return response.data.data
    },

    // ==================================================
    // TECHSTORE - FLAG SUBMISSION
    // ==================================================

    async submitTechStoreFlag(
        request: FlagSubmissionRequest
    ): Promise<FlagSubmissionResponse> {

        const response = await api.post<
            ApiResponse<FlagSubmissionResponse>
        >(
            `${TECHSTORE_BASE_URL}/submit`,
            request
        )

        return response.data.data
    },

    // ==================================================
    // NETWATCH - GET CHALLENGE
    // ==================================================

    async getNetWatchChallenge(): Promise<NetWatchResponse> {

        const response = await api.get<
            ApiResponse<NetWatchResponse>
        >(NETWATCH_BASE_URL)

        return response.data.data
    },

    // ==================================================
    // NETWATCH - GET HINT
    // ==================================================

    async getNetWatchHint(
        number: number
    ): Promise<string> {

        const response = await api.get<
            ApiResponse<string>
        >(
            `${NETWATCH_BASE_URL}/hints/${number}`
        )

        return response.data.data
    },

    // ==================================================
    // NETWATCH - INVESTIGATION
    // ==================================================

    async investigateNetWatch(
        request: NetWatchInvestigationRequest
    ): Promise<NetWatchInvestigationResponse> {

        const response = await api.post<
            ApiResponse<NetWatchInvestigationResponse>
        >(
            `${NETWATCH_BASE_URL}/investigate`,
            request
        )

        return response.data.data
    },

    // ==================================================
    // NETWATCH - FLAG SUBMISSION
    // ==================================================

    async submitNetWatchFlag(
        request: NetWatchFlagSubmissionRequest
    ): Promise<NetWatchFlagSubmissionResponse> {

        const response = await api.post<
            ApiResponse<NetWatchFlagSubmissionResponse>
        >(
            `${NETWATCH_BASE_URL}/submit`,
            request
        )

        return response.data.data
    },
}