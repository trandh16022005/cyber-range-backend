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

    OSIVaultFinalPhase,
    OSIVaultFinalVaultStatusResponse,
    OSIVaultFinalContentResponse,

    OSIVaultFinalPhaseSubmissionRequest,
    OSIVaultFinalSubmissionResult,

    OSIVaultFinalHintRequest,
    OSIVaultFinalHintResponse,

    OSIVaultFinalArtifactCollection,

    OSIVaultFinalFlagIssueRequest,
    OSIVaultFinalFlagIssueResponse,

    OSIVaultFinalFlagSubmissionRequest,
    OSIVaultFinalFlagSubmissionResult,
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
// FINAL PHASE PATH
// ==================================================

function finalPhasePath(
    phase: OSIVaultFinalPhase,
): string {

    return `${OSIVAULT_API_PATH}/final/phases/${
        encodeURIComponent(phase)
    }`
}

// ==================================================
// API CLIENT
// ==================================================

export const osivaultApi = {

    // ==================================================
    // WORKSPACE
    // ==================================================

    async getWorkspace(): Promise<OSIVaultWorkspace> {

        const response = await api.get<
            OSIVaultApiResponse<OSIVaultWorkspace>
        >(`${OSIVAULT_API_PATH}/workspace`)

        return unwrapResponse(response.data)
    },

    // ==================================================
    // SESSION
    // ==================================================

    async getSession(): Promise<OSIVaultSessionResponse | null> {

        const response = await api.get<
            OSIVaultApiResponse<OSIVaultSessionResponse | null>
        >(`${OSIVAULT_API_PATH}/session`)

        return unwrapResponse(response.data)
    },

    // ==================================================
    // START
    // ==================================================

    async start(): Promise<OSIVaultSessionResponse> {

        const response = await api.post<
            OSIVaultApiResponse<OSIVaultSessionResponse>
        >(`${OSIVAULT_API_PATH}/start`)

        return unwrapResponse(response.data)
    },

    // ==================================================
    // RESET
    // ==================================================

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

    // ==================================================
    // MISSION CONTENT
    // ==================================================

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

    // ==================================================
    // MISSION SUBMISSION
    // ==================================================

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

    // ==================================================
    // MISSION HINT
    // ==================================================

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

    // ==================================================
    // MISSION ARTIFACT COLLECTION
    // ==================================================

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

    // ==================================================
    // LAYER KEY COLLECTION
    // ==================================================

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

    // ==================================================
    // FINAL VAULT STATUS
    // ==================================================

    async getFinalStatus(
        attemptId: number,
    ): Promise<OSIVaultFinalVaultStatusResponse> {

        const response = await api.get<
            OSIVaultApiResponse<OSIVaultFinalVaultStatusResponse>
        >(
            `${OSIVAULT_API_PATH}/final/status`,
            {
                params: { attemptId },
            },
        )

        return unwrapResponse(response.data)
    },

    // ==================================================
    // FINAL PHASE CONTENT
    // ==================================================

    async getFinalContent(
        attemptId: number,
        phase: OSIVaultFinalPhase,
    ): Promise<OSIVaultFinalContentResponse> {

        const response = await api.get<
            OSIVaultApiResponse<OSIVaultFinalContentResponse>
        >(
            `${finalPhasePath(phase)}/content`,
            {
                params: { attemptId },
            },
        )

        return unwrapResponse(response.data)
    },

    // ==================================================
    // FINAL PHASE SUBMISSION
    // ==================================================

    async submitFinalPhase(
        phase: OSIVaultFinalPhase,
        request: OSIVaultFinalPhaseSubmissionRequest,
    ): Promise<OSIVaultFinalSubmissionResult> {

        const response = await api.post<
            OSIVaultApiResponse<OSIVaultFinalSubmissionResult>
        >(
            `${finalPhasePath(phase)}/submit`,
            request,
        )

        return unwrapResponse(response.data)
    },

    // ==================================================
    // FINAL PHASE HINT
    // ==================================================

    async revealFinalHint(
        phase: OSIVaultFinalPhase,
        request: OSIVaultFinalHintRequest,
    ): Promise<OSIVaultFinalHintResponse> {

        const response = await api.post<
            OSIVaultApiResponse<OSIVaultFinalHintResponse>
        >(
            `${finalPhasePath(phase)}/hint`,
            request,
        )

        return unwrapResponse(response.data)
    },

    // ==================================================
    // FINAL ARTIFACT COLLECTION
    // ==================================================

    async getFinalArtifacts(
        attemptId: number,
    ): Promise<OSIVaultFinalArtifactCollection> {

        const response = await api.get<
            OSIVaultApiResponse<OSIVaultFinalArtifactCollection>
        >(
            `${OSIVAULT_API_PATH}/final/artifacts`,
            {
                params: { attemptId },
            },
        )

        return unwrapResponse(response.data)
    },

    // ==================================================
    // FINAL FLAG ISSUANCE
    // ==================================================

    async issueFinalFlag(
        request: OSIVaultFinalFlagIssueRequest,
    ): Promise<OSIVaultFinalFlagIssueResponse> {

        const response = await api.post<
            OSIVaultApiResponse<OSIVaultFinalFlagIssueResponse>
        >(
            `${OSIVAULT_API_PATH}/final/flag/issue`,
            request,
        )

        return unwrapResponse(response.data)
    },

    // ==================================================
    // FINAL FLAG SUBMISSION
    // ==================================================

    async submitFinalFlag(
        request: OSIVaultFinalFlagSubmissionRequest,
    ): Promise<OSIVaultFinalFlagSubmissionResult> {

        const response = await api.post<
            OSIVaultApiResponse<OSIVaultFinalFlagSubmissionResult>
        >(
            `${OSIVAULT_API_PATH}/final/flag/submit`,
            request,
        )

        return unwrapResponse(response.data)
    },
}
