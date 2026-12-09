import api from '../../../services/api'

import { OSIVAULT_API_PATH } from './osivault.utils'

import type {
    OSIVaultApiResponse,
    OSIVaultWorkspace,
    OSIVaultSessionResponse,
    OSIVaultAttemptRequest,
    OSIVaultMissionContent,
    OSIVaultMissionSubmissionRequest,
    OSIVaultMissionSubmissionResult,
    OSIVaultHintRequest,
    OSIVaultHintResponse,
    OSIVaultArtifactCollection,
    OSIVaultLayerKeyCollection,
} from './osivault.types'

// ==================================================
// RESPONSE HANDLING
// ==================================================

function unwrapResponse<T>(
    response: OSIVaultApiResponse<T>,
): T {

    if (!response.success) {

        throw new Error(
            response.message || 'OSIVault request failed.',
        )
    }

    return response.data
}

// ==================================================
// API CLIENT
// ==================================================

export const osivaultApi = {

    async getWorkspace(): Promise<OSIVaultWorkspace> {

        const response = await api.get<
            OSIVaultApiResponse<OSIVaultWorkspace>
        >(`${OSIVAULT_API_PATH}/workspace`)

        return unwrapResponse(response.data)
    },

    async getSession(): Promise<OSIVaultSessionResponse | null> {

        const response = await api.get<
            OSIVaultApiResponse<OSIVaultSessionResponse | null>
        >(`${OSIVAULT_API_PATH}/session`)

        return unwrapResponse(response.data)
    },

    async start(): Promise<OSIVaultSessionResponse> {

        const response = await api.post<
            OSIVaultApiResponse<OSIVaultSessionResponse>
        >(`${OSIVAULT_API_PATH}/start`)

        return unwrapResponse(response.data)
    },

    async reset(
        request: OSIVaultAttemptRequest,
    ): Promise<OSIVaultSessionResponse> {

        const response = await api.post<
            OSIVaultApiResponse<OSIVaultSessionResponse>
        >(
            `${OSIVAULT_API_PATH}/reset`,
            request,
        )

        return unwrapResponse(response.data)
    },

    async getMissionContent(
        attemptId: number,
        missionId: string,
    ): Promise<OSIVaultMissionContent> {

        const response = await api.get<
            OSIVaultApiResponse<OSIVaultMissionContent>
        >(
            `${OSIVAULT_API_PATH}/missions/${
                encodeURIComponent(missionId)
            }/content`,
            {
                params: { attemptId },
            },
        )

        return unwrapResponse(response.data)
    },

    async submitMission(
        missionId: string,
        request: OSIVaultMissionSubmissionRequest,
    ): Promise<OSIVaultMissionSubmissionResult> {

        const response = await api.post<
            OSIVaultApiResponse<OSIVaultMissionSubmissionResult>
        >(
            `${OSIVAULT_API_PATH}/missions/${
                encodeURIComponent(missionId)
            }/submit`,
            request,
        )

        return unwrapResponse(response.data)
    },

    async revealHint(
        missionId: string,
        request: OSIVaultHintRequest,
    ): Promise<OSIVaultHintResponse> {

        const response = await api.post<
            OSIVaultApiResponse<OSIVaultHintResponse>
        >(
            `${OSIVAULT_API_PATH}/missions/${
                encodeURIComponent(missionId)
            }/hint`,
            request,
        )

        return unwrapResponse(response.data)
    },

    async getArtifacts(
        attemptId: number,
    ): Promise<OSIVaultArtifactCollection> {

        const response = await api.get<
            OSIVaultApiResponse<OSIVaultArtifactCollection>
        >(
            `${OSIVAULT_API_PATH}/artifacts`,
            {
                params: { attemptId },
            },
        )

        return unwrapResponse(response.data)
    },

    async getLayerKeys(
        attemptId: number,
    ): Promise<OSIVaultLayerKeyCollection> {

        const response = await api.get<
            OSIVaultApiResponse<OSIVaultLayerKeyCollection>
        >(
            `${OSIVAULT_API_PATH}/layer-keys`,
            {
                params: { attemptId },
            },
        )

        return unwrapResponse(response.data)
    },
}
