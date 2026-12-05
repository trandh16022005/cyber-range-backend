import api from '../../../services/api'

import type {
    AESVaultApiResponse,
    AESVaultResource,
    AESVaultSession,
    AESVaultWorkspaceInfo,
    AttemptRequest,
    DecryptRequest,
    DecryptResponse,
    FlagRequest,
    SubmissionResponse,
} from './aesvault.types'

const BASE_URL = '/practice/cryptography/aesvault'

export const aesvaultService = {

    // ==================================================
    // WORKSPACE
    // ==================================================

    async getWorkspace(): Promise<AESVaultWorkspaceInfo> {

        const response = await api.get<
            AESVaultApiResponse<AESVaultWorkspaceInfo>
        >(`${BASE_URL}/workspace`)

        return response.data.data
    },

    // ==================================================
    // SESSION
    // ==================================================

    async getSession(): Promise<AESVaultSession> {

        const response = await api.get<
            AESVaultApiResponse<AESVaultSession>
        >(`${BASE_URL}/session`)

        return response.data.data
    },

    // ==================================================
    // START
    // ==================================================

    async start(): Promise<AESVaultSession> {

        const response = await api.post<
            AESVaultApiResponse<AESVaultSession>
        >(`${BASE_URL}/start`)

        return response.data.data
    },

    // ==================================================
    // RESET
    // ==================================================

    async reset(
        request: AttemptRequest,
    ): Promise<AESVaultSession> {

        const response = await api.post<
            AESVaultApiResponse<AESVaultSession>
        >(`${BASE_URL}/reset`, request)

        return response.data.data
    },

    // ==================================================
    // RESOURCES
    // ==================================================

    async getResources(): Promise<AESVaultResource[]> {

        const response = await api.get<
            AESVaultApiResponse<AESVaultResource[]>
        >(`${BASE_URL}/resources`)

        return response.data.data
    },

    async getResource(
        resourceId: string,
    ): Promise<AESVaultResource> {

        const response = await api.get<
            AESVaultApiResponse<AESVaultResource>
        >(
            `${BASE_URL}/resources/${encodeURIComponent(resourceId)}`,
        )

        return response.data.data
    },

    // ==================================================
    // DECRYPTION
    // ==================================================

    async decrypt(
        request: DecryptRequest,
    ): Promise<DecryptResponse> {

        const response = await api.post<
            AESVaultApiResponse<DecryptResponse>
        >(`${BASE_URL}/decrypt`, request)

        return response.data.data
    },

    // ==================================================
    // HINT
    // ==================================================

    async revealHint(
        request: AttemptRequest,
    ): Promise<AESVaultSession> {

        const response = await api.post<
            AESVaultApiResponse<AESVaultSession>
        >(`${BASE_URL}/hint`, request)

        return response.data.data
    },

    // ==================================================
    // FLAG SUBMISSION
    // ==================================================

    async submitFlag(
        request: FlagRequest,
    ): Promise<SubmissionResponse> {

        const response = await api.post<
            AESVaultApiResponse<SubmissionResponse>
        >(`${BASE_URL}/submit`, request)

        return response.data.data
    },
}