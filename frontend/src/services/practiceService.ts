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

import type {
    RootQuestResponse,
    RootQuestSessionResponse,
    ExecutionRequest as RootQuestExecutionRequest,
    ExecutionResponse as RootQuestExecutionResponse,
    TerminalRequest as RootQuestTerminalRequest,
    TerminalResponse as RootQuestTerminalResponse,
    HintRequest as RootQuestHintRequest,
    HintResponse as RootQuestHintResponse,
    FlagSubmissionRequest as RootQuestFlagSubmissionRequest,
    FlagSubmissionResponse as RootQuestFlagSubmissionResponse,
    ResetRequest as RootQuestResetRequest,
} from '../features/practice-labs/rootquest/rootquest.types'

interface ApiResponse<T> {
    success: boolean
    message: string
    data: T
    timestamp: string
}

const TECHSTORE_BASE_URL = '/practice/xss/techstore'

const NETWATCH_BASE_URL = '/practice/network/netwatch'

const ROOTQUEST_BASE_URL = '/practice/linux/rootquest'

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

    // ==================================================
    // ROOTQUEST - GET CHALLENGE
    // ==================================================

    async getRootQuestChallenge(): Promise<RootQuestResponse> {

        const response = await api.get<
            ApiResponse<RootQuestResponse>
        >(ROOTQUEST_BASE_URL)

        return response.data.data
    },

    // ==================================================
    // ROOTQUEST - GET SESSION
    // ==================================================

    async getRootQuestSession(): Promise<RootQuestSessionResponse> {

        const response = await api.get<
            ApiResponse<RootQuestSessionResponse>
        >(
            `${ROOTQUEST_BASE_URL}/session`
        )

        return response.data.data
    },

    // ==================================================
    // ROOTQUEST - START SESSION
    // ==================================================

    async startRootQuest(): Promise<RootQuestSessionResponse> {

        const response = await api.post<
            ApiResponse<RootQuestSessionResponse>
        >(
            `${ROOTQUEST_BASE_URL}/start`
        )

        return response.data.data
    },

    // ==================================================
    // ROOTQUEST - EXECUTE SIMULATION ACTION
    // ==================================================

    async executeRootQuestAction(
        request: RootQuestExecutionRequest
    ): Promise<RootQuestExecutionResponse> {

        const response = await api.post<
            ApiResponse<RootQuestExecutionResponse>
        >(
            `${ROOTQUEST_BASE_URL}/execute`,
            request
        )

        return response.data.data
    },

    // ==================================================
    // ROOTQUEST - VIRTUAL TERMINAL
    // ==================================================

    async executeRootQuestTerminal(
        request: RootQuestTerminalRequest
    ): Promise<RootQuestTerminalResponse> {

        const response = await api.post<
            ApiResponse<RootQuestTerminalResponse>
        >(
            `${ROOTQUEST_BASE_URL}/terminal`,
            request
        )

        return response.data.data
    },

    // ==================================================
    // ROOTQUEST - REVEAL HINT
    // ==================================================

    async revealRootQuestHint(
        number: number,
        request: RootQuestHintRequest
    ): Promise<RootQuestHintResponse> {

        const response = await api.post<
            ApiResponse<RootQuestHintResponse>
        >(
            `${ROOTQUEST_BASE_URL}/hints/${number}`,
            request
        )

        return response.data.data
    },

    // ==================================================
    // ROOTQUEST - FLAG SUBMISSION
    // ==================================================

    async submitRootQuestFlag(
        request: RootQuestFlagSubmissionRequest
    ): Promise<RootQuestFlagSubmissionResponse> {

        const response = await api.post<
            ApiResponse<RootQuestFlagSubmissionResponse>
        >(
            `${ROOTQUEST_BASE_URL}/submit`,
            request
        )

        return response.data.data
    },

    // ==================================================
    // ROOTQUEST - RESET SESSION
    // ==================================================

    async resetRootQuest(
        request: RootQuestResetRequest
    ): Promise<RootQuestSessionResponse> {

        const response = await api.post<
            ApiResponse<RootQuestSessionResponse>
        >(
            `${ROOTQUEST_BASE_URL}/reset`,
            request
        )

        return response.data.data
    },
}