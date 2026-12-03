import api from '../../../services/api'

import type {
    EduVaultWorkspaceResponse,
    EduVaultMissionResponse,
    EduVaultSessionResponse,
    EduVaultScoreResponse,
    EduVaultTableSchema,
    EduVaultTablePage,
    EduVaultDatabaseRecord,
    EduVaultInvestigationResult,
    EduVaultRemediationAction,
    EduVaultValidationResult,
    EduVaultAuditResponse,
    EduVaultAttemptRequest,
    EduVaultEvidenceRequest,
    EduVaultRemediationRequest,
    EduVaultFlagRequest,
    EduVaultFlagIssueResponse,
    EduVaultFlagSubmissionResponse,
} from './eduvault.types'

interface ApiResponse<T> {
    success: boolean
    message: string
    data: T
    timestamp: string
}

const BASE_URL =
    '/practice/database-security/eduvault'

async function get<T>(path: string): Promise<T> {
    const response = await api.get<ApiResponse<T>>(
        `${BASE_URL}${path}`
    )

    return response.data.data
}

async function post<T>(
    path: string,
    request?: unknown
): Promise<T> {
    const response = await api.post<ApiResponse<T>>(
        `${BASE_URL}${path}`,
        request
    )

    return response.data.data
}

export const eduVaultService = {

    // WORKSPACE AND SESSION

    getWorkspace() {
        return get<EduVaultWorkspaceResponse>(
            '/workspace'
        )
    },

    getSession() {
        return get<EduVaultSessionResponse>(
            '/session'
        )
    },

    start() {
        return post<EduVaultSessionResponse>(
            '/start'
        )
    },

    reset(request: EduVaultAttemptRequest) {
        return post<EduVaultSessionResponse>(
            '/reset',
            request
        )
    },

    // MISSIONS

    getMissions() {
        return get<EduVaultMissionResponse[]>(
            '/missions'
        )
    },

    getMission(missionNumber: number) {
        return get<EduVaultMissionResponse>(
            `/missions/${missionNumber}`
        )
    },

    // SCORE

    getScore() {
        return get<EduVaultScoreResponse>(
            '/score'
        )
    },

    // DATABASE EXPLORER

    getTables() {
        return get<EduVaultTableSchema[]>(
            '/database/tables'
        )
    },

    getTable(tableName: string) {
        return get<EduVaultTableSchema>(
            `/database/tables/${encodeURIComponent(tableName)}`
        )
    },

    async getRecords(
        tableName: string,
        page = 0,
        size = 20,
        search = ''
    ): Promise<EduVaultTablePage> {

        const response = await api.get<
            ApiResponse<EduVaultTablePage>
        >(
            `${BASE_URL}/database/tables/${encodeURIComponent(tableName)}/records`,
            {
                params: {
                    page,
                    size,
                    search,
                },
            }
        )

        return response.data.data
    },

    getRecord(
        tableName: string,
        recordId: number
    ) {
        return get<EduVaultDatabaseRecord>(
            `/database/tables/${encodeURIComponent(tableName)}/records/${recordId}`
        )
    },

    // EVIDENCE

    collectEvidence(request: EduVaultEvidenceRequest) {
        return post<EduVaultSessionResponse>(
            '/evidence',
            request
        )
    },

    removeEvidence(
        evidenceId: string,
        request: EduVaultAttemptRequest
    ) {
        return post<EduVaultSessionResponse>(
            `/evidence/${encodeURIComponent(evidenceId)}/remove`,
            request
        )
    },

    // INVESTIGATION

    getInvestigation(missionNumber: number) {
        return get<EduVaultInvestigationResult>(
            `/missions/${missionNumber}/investigation`
        )
    },

    // REMEDIATION

    getRemediation(missionNumber: number) {
        return get<EduVaultRemediationAction[]>(
            `/missions/${missionNumber}/remediation`
        )
    },

    applyRemediation(request: EduVaultRemediationRequest) {
        return post<EduVaultSessionResponse>(
            '/remediation/apply',
            request
        )
    },

    revertRemediation(request: EduVaultRemediationRequest) {
        return post<EduVaultSessionResponse>(
            '/remediation/revert',
            request
        )
    },

    // VALIDATION

    getValidation(missionNumber: number) {
        return get<EduVaultValidationResult>(
            `/missions/${missionNumber}/validation`
        )
    },

    validateMission(
        missionNumber: number,
        request: EduVaultAttemptRequest
    ) {
        return post<EduVaultSessionResponse>(
            `/missions/${missionNumber}/validate`,
            request
        )
    },

    // FLAG

    issueFlag(
        missionNumber: number,
        request: EduVaultAttemptRequest
    ) {
        return post<EduVaultFlagIssueResponse>(
            `/missions/${missionNumber}/flag/issue`,
            request
        )
    },

    submitFlag(
        missionNumber: number,
        request: EduVaultFlagRequest
    ) {
        return post<EduVaultFlagSubmissionResponse>(
            `/missions/${missionNumber}/flag/submit`,
            request
        )
    },

    // MISSION RESET

    resetMission(
        missionNumber: number,
        request: EduVaultAttemptRequest
    ) {
        return post<EduVaultSessionResponse>(
            `/missions/${missionNumber}/reset`,
            request
        )
    },

    // HINTS

    revealHint(
        hintNumber: number,
        request: EduVaultAttemptRequest
    ) {
        return post<EduVaultSessionResponse>(
            `/hints/${hintNumber}`,
            request
        )
    },

    // AUDIT

    getAudit() {
        return get<EduVaultAuditResponse[]>(
            '/audit'
        )
    },
}
