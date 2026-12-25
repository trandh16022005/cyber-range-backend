import api from '../../../services/api'

import type {
    ApiResponse,
    Workspace,
    Session,
    AttemptRequest,
    HintRequest,
    MissionId,
    MissionAnswer,
    SubmissionResponse,
} from './tlsvault.types'

const BASE_URL = '/practice/cryptography/tlsvault'

function unwrap<T>(response: ApiResponse<T>): T {
    if (!response.success) {
        throw new Error(
            response.message || 'TLSVault request failed.',
        )
    }

    return response.data
}

export const tlsvaultService = {
    async getWorkspace(): Promise<Workspace> {
        const response =
            await api.get<ApiResponse<Workspace>>(
                `${BASE_URL}/workspace`,
            )

        return unwrap(response.data)
    },

    async getSession(): Promise<Session> {
        const response =
            await api.get<ApiResponse<Session>>(
                `${BASE_URL}/session`,
            )

        return unwrap(response.data)
    },

    async start(): Promise<Session> {
        const response =
            await api.post<ApiResponse<Session>>(
                `${BASE_URL}/start`,
            )

        return unwrap(response.data)
    },

    async reset(
        request: AttemptRequest,
    ): Promise<Session> {
        const response =
            await api.post<ApiResponse<Session>>(
                `${BASE_URL}/reset`,
                request,
            )

        return unwrap(response.data)
    },

    async submit(
        mission: MissionId,
        request: AttemptRequest & {
            answer: MissionAnswer
        },
    ): Promise<SubmissionResponse> {
        const response =
            await api.post<ApiResponse<SubmissionResponse>>(
                `${BASE_URL}/missions/${mission}/submit`,
                request,
            )

        return unwrap(response.data)
    },

    async hint(
        mission: MissionId,
        request: HintRequest,
    ): Promise<Session> {
        const response =
            await api.post<ApiResponse<Session>>(
                `${BASE_URL}/missions/${mission}/hint`,
                request,
            )

        return unwrap(response.data)
    },
}
