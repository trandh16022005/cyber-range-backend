import api from '../../../services/api'

import type {
    AttemptRequest,
    ConfigurationResponse,
    FlagRequest,
    FlagResponse,
    ProfileRequest,
    RuleRequest,
    RuleStatusRequest,
    SubmissionResponse,
    WinWallApiResponse,
    WinWallSession,
    WinWallWorkspaceInfo,
} from './winwall.types'

const BASE_URL = '/practice/windows-security/winwall'

export const winwallService = {

    async getWorkspace(): Promise<WinWallWorkspaceInfo> {
        const response = await api.get<
            WinWallApiResponse<WinWallWorkspaceInfo>
        >(`${BASE_URL}/workspace`)

        return response.data.data
    },

    async getSession(): Promise<WinWallSession> {
        const response = await api.get<
            WinWallApiResponse<WinWallSession>
        >(`${BASE_URL}/session`)

        return response.data.data
    },

    async start(): Promise<WinWallSession> {
        const response = await api.post<
            WinWallApiResponse<WinWallSession>
        >(`${BASE_URL}/start`)

        return response.data.data
    },

    async reset(
        request: AttemptRequest,
    ): Promise<WinWallSession> {
        const response = await api.post<
            WinWallApiResponse<WinWallSession>
        >(`${BASE_URL}/reset`, request)

        return response.data.data
    },

    async updateProfile(
        request: ProfileRequest,
    ): Promise<WinWallSession> {
        const response = await api.post<
            WinWallApiResponse<WinWallSession>
        >(`${BASE_URL}/profiles`, request)

        return response.data.data
    },

    async createRule(
        request: RuleRequest,
    ): Promise<WinWallSession> {
        const response = await api.post<
            WinWallApiResponse<WinWallSession>
        >(`${BASE_URL}/rules`, request)

        return response.data.data
    },

    async updateRule(
        ruleId: string,
        request: RuleRequest,
    ): Promise<WinWallSession> {
        const response = await api.put<
            WinWallApiResponse<WinWallSession>
        >(
            `${BASE_URL}/rules/${encodeURIComponent(ruleId)}`,
            request,
        )

        return response.data.data
    },

    async updateRuleStatus(
        ruleId: string,
        request: RuleStatusRequest,
    ): Promise<WinWallSession> {
        const response = await api.post<
            WinWallApiResponse<WinWallSession>
        >(
            `${BASE_URL}/rules/${encodeURIComponent(ruleId)}/status`,
            request,
        )

        return response.data.data
    },

    async removeRule(
        ruleId: string,
        request: AttemptRequest,
    ): Promise<WinWallSession> {
        const response = await api.post<
            WinWallApiResponse<WinWallSession>
        >(
            `${BASE_URL}/rules/${encodeURIComponent(ruleId)}/remove`,
            request,
        )

        return response.data.data
    },

    async checkConfiguration(
        request: AttemptRequest,
    ): Promise<ConfigurationResponse> {
        const response = await api.post<
            WinWallApiResponse<ConfigurationResponse>
        >(`${BASE_URL}/check`, request)

        return response.data.data
    },

    async issueFlag(
        request: AttemptRequest,
    ): Promise<FlagResponse> {
        const response = await api.post<
            WinWallApiResponse<FlagResponse>
        >(`${BASE_URL}/flag`, request)

        return response.data.data
    },

    async submitFlag(
        request: FlagRequest,
    ): Promise<SubmissionResponse> {
        const response = await api.post<
            WinWallApiResponse<SubmissionResponse>
        >(`${BASE_URL}/submit`, request)

        return response.data.data
    },

    async revealHint(
        request: AttemptRequest,
    ): Promise<WinWallSession> {
        const response = await api.post<
            WinWallApiResponse<WinWallSession>
        >(`${BASE_URL}/hint`, request)

        return response.data.data
    },
}