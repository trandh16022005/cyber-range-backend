import api from '../../services/api'

import type { ApiResponse } from '../exercises/exercise.types'

import type {
    SshSession,
    SshStudentExerciseSessions,
    SshManagerParticipant,
    SshRevisionRequest,
    SshDatasetStatus,
    SshObservationQuery,
    SshObservationPage,
    SshObservationStatistics,
    SshWhiteWorkspace,
    SshWhiteProgress,
    SshRedWorkspace,
    SshRedReview,
    SshRedDraftRequest,
    SshRedEvaluationSummary,
    SshBlueWorkspace,
    SshAnalysisQuery,
    SshAnalysisResponse,
    SshInvestigationRequest,
    SshInvestigation,
    SshPolicyState,
    SshServiceImpact,
    SshInteractiveResult,
    SshRedGradeRequest,
    SshRedGrade,
    SshResultFinalizeRequest,
} from './sshInteractive.types'

const sessionPath = (sessionId: string): string =>
    `/ssh-interactive/sessions/${encodeURIComponent(sessionId)}`

const redPath = (sessionId: string): string =>
    `${sessionPath(sessionId)}/red`

const bluePath = (sessionId: string): string =>
    `${sessionPath(sessionId)}/blue`

// ==========================================
// SESSION API
// ==========================================

export async function createSshSession(
    exerciseId: number,
): Promise<SshSession> {
    if (
        !Number.isSafeInteger(exerciseId) ||
        exerciseId <= 0
    ) {
        throw new Error('Invalid exercise identifier.')
    }

    const response = await api.post<ApiResponse<SshSession>>(
        `/exercises/${encodeURIComponent(String(exerciseId))}/ssh-interactive/sessions`,
    )

    const session = response.data.data

    const uuidPattern =
        /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i

    if (
        response.status !== 201 ||
        response.data.success !== true ||
        !session ||
        typeof session.sessionId !== 'string' ||
        !uuidPattern.test(session.sessionId) ||
        session.exerciseId !== exerciseId ||
        session.accessRole !== 'MANAGER' ||
        session.simulated !== true ||
        session.status !== 'CREATED' ||
        session.revision !== 0 ||
        session.durationSeconds !== 1200 ||
        session.remainingMillis !== 1200000 ||
        session.startedAt !== null ||
        session.deadlineAt !== null ||
        session.finishedAt !== null ||
        typeof session.serverTime !== 'string' ||
        !Number.isFinite(Date.parse(session.serverTime))
    ) {
        throw new Error('Invalid session creation response.')
    }

    return session
}

export async function getSshExerciseSessions(
    exerciseId: number,
    signal?: AbortSignal,
): Promise<SshSession[]> {
    if (
        !Number.isSafeInteger(exerciseId) ||
        exerciseId <= 0
    ) {
        throw new Error('Invalid exercise identifier.')
    }

    const response = await api.get<ApiResponse<SshSession[]>>(
        `/exercises/${encodeURIComponent(String(exerciseId))}/ssh-interactive/sessions`,
        { signal },
    )

    const sessions = response.data.data

    if (
        response.data.success !== true ||
        !Array.isArray(sessions)
    ) {
        throw new Error('Invalid exercise session response.')
    }

    const uniqueIds = new Set<string>()

    const uuidPattern =
        /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i

    const allowedStatuses = new Set<string>([
        'CREATED',
        'READY',
        'RUNNING',
        'FINISHED',
        'CANCELLED',
    ])

    const allowedRoles = new Set<string>([
        'MANAGER',
        'RED',
        'BLUE',
        'WHITE',
    ])

    let resolvedRole: SshSession['accessRole'] | null = null

    for (const session of sessions) {
        if (
            !session ||
            typeof session !== 'object' ||
            typeof session.sessionId !== 'string' ||
            !uuidPattern.test(session.sessionId) ||
            session.exerciseId !== exerciseId ||
            session.simulated !== true ||
            !allowedStatuses.has(session.status) ||
            !allowedRoles.has(session.accessRole) ||
            !Number.isSafeInteger(session.revision) ||
            session.revision < 0 ||
            !Number.isSafeInteger(session.durationSeconds) ||
            session.durationSeconds <= 0 ||
            !Number.isSafeInteger(session.remainingMillis) ||
            session.remainingMillis < 0 ||
            session.remainingMillis >
                session.durationSeconds * 1000 ||
            typeof session.serverTime !== 'string' ||
            !Number.isFinite(Date.parse(session.serverTime))
        ) {
            throw new Error('Invalid exercise session contract.')
        }

        const normalizedId = session.sessionId.toLowerCase()

        if (uniqueIds.has(normalizedId)) {
            throw new Error('Duplicate exercise session identifier.')
        }

        uniqueIds.add(normalizedId)

        if (
            resolvedRole !== null &&
            resolvedRole !== session.accessRole
        ) {
            throw new Error('Inconsistent exercise access role.')
        }

        resolvedRole = session.accessRole

        for (const timestamp of [
            session.startedAt,
            session.deadlineAt,
            session.finishedAt,
        ]) {
            if (
                timestamp !== null &&
                (
                    typeof timestamp !== 'string' ||
                    !Number.isFinite(Date.parse(timestamp))
                )
            ) {
                throw new Error('Invalid session timestamp.')
            }
        }
    }

    return sessions
}

export async function getSshMySessions(
    signal?: AbortSignal,
): Promise<SshStudentExerciseSessions[]> {

    const response = await api.get<
        ApiResponse<SshStudentExerciseSessions[]>
    >(
        '/ssh-interactive/sessions/my',
        { signal },
    )

    const exercises = response.data?.data

    if (
        response.status !== 200 ||
        response.data?.success !== true ||
        !Array.isArray(exercises)
    ) {
        throw new Error(
            'Invalid student session discovery response.',
        )
    }

    const allowedRoles = new Set<string>([
        'RED',
        'BLUE',
        'WHITE',
    ])

    const allowedStatuses = new Set<string>([
        'CREATED',
        'READY',
        'RUNNING',
        'FINISHED',
        'CANCELLED',
    ])

    const uuidPattern =
        /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i

    const exerciseIds = new Set<number>()
    const sessionIds = new Set<string>()

    for (const exercise of exercises) {

        if (
            !exercise ||
            typeof exercise !== 'object' ||
            !Number.isSafeInteger(exercise.exerciseId) ||
            exercise.exerciseId <= 0 ||
            typeof exercise.exerciseName !== 'string' ||
            exercise.exerciseName.trim().length === 0 ||
            !allowedRoles.has(exercise.accessRole) ||
            !Array.isArray(exercise.sessions) ||
            exercise.sessions.length === 0
        ) {
            throw new Error(
                'Invalid student exercise discovery contract.',
            )
        }

        if (exerciseIds.has(exercise.exerciseId)) {
            throw new Error(
                'Duplicate student exercise identifier.',
            )
        }

        exerciseIds.add(exercise.exerciseId)

        for (const session of exercise.sessions) {

            if (
                !session ||
                typeof session !== 'object' ||
                typeof session.sessionId !== 'string' ||
                !uuidPattern.test(session.sessionId) ||
                session.exerciseId !== exercise.exerciseId ||
                session.accessRole !== exercise.accessRole ||
                !allowedRoles.has(session.accessRole) ||
                session.simulated !== true ||
                !allowedStatuses.has(session.status) ||
                !Number.isSafeInteger(session.revision) ||
                session.revision < 0 ||
                session.durationSeconds !== 1200 ||
                !Number.isSafeInteger(session.remainingMillis) ||
                session.remainingMillis < 0 ||
                session.remainingMillis > 1200000 ||
                typeof session.serverTime !== 'string' ||
                !Number.isFinite(Date.parse(session.serverTime))
            ) {
                throw new Error(
                    'Invalid student session discovery contract.',
                )
            }

            const normalizedId =
                session.sessionId.toLowerCase()

            if (sessionIds.has(normalizedId)) {
                throw new Error(
                    'Duplicate student session identifier.',
                )
            }

            sessionIds.add(normalizedId)

            for (const timestamp of [
                session.startedAt,
                session.deadlineAt,
                session.finishedAt,
            ]) {

                if (
                    timestamp !== null &&
                    (
                        typeof timestamp !== 'string' ||
                        !Number.isFinite(Date.parse(timestamp))
                    )
                ) {
                    throw new Error(
                        'Invalid student session timestamp.',
                    )
                }
            }
        }
    }

    return exercises
}

export async function getSshSession(
    sessionId: string,
    signal?: AbortSignal,
): Promise<SshSession> {
    const response = await api.get<ApiResponse<SshSession>>(
        sessionPath(sessionId),
        { signal },
    )

    return response.data.data
}

export async function cancelSshSession(
    sessionId: string,
    request: SshRevisionRequest,
): Promise<SshSession> {
    const response = await api.post<ApiResponse<SshSession>>(
        `${sessionPath(sessionId)}/cancel`,
        request,
    )

    return response.data.data
}

async function transitionSshManagerSession(
    sessionId: string,
    request: SshRevisionRequest,
    action: 'ready' | 'start',
    expectedStatus: 'READY' | 'RUNNING',
): Promise<SshSession> {
    const uuidPattern =
        /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i

    if (
        typeof sessionId !== 'string' ||
        !uuidPattern.test(sessionId)
    ) {
        throw new Error('Invalid session identifier.')
    }

    if (
        !Number.isSafeInteger(request.expectedRevision) ||
        request.expectedRevision < 0 ||
        request.expectedRevision >= Number.MAX_SAFE_INTEGER
    ) {
        throw new Error('Invalid session revision.')
    }

    const normalizedId = sessionId.toLowerCase()
    const expectedRevision = request.expectedRevision

    const response = await api.post<ApiResponse<SshSession>>(
        `${sessionPath(normalizedId)}/${action}`,
        { expectedRevision },
    )

    const session = response.data.data

    if (
        response.data.success !== true ||
        !session ||
        session.sessionId !== normalizedId ||
        session.simulated !== true ||
        session.accessRole !== 'MANAGER' ||
        session.status !== expectedStatus ||
        !Number.isSafeInteger(session.exerciseId) ||
        session.exerciseId <= 0 ||
        !Number.isSafeInteger(session.revision) ||
        session.revision !== expectedRevision + 1 ||
        session.durationSeconds !== 1200 ||
        !Number.isSafeInteger(session.remainingMillis) ||
        session.remainingMillis < 0 ||
        session.remainingMillis > session.durationSeconds * 1000 ||
        typeof session.serverTime !== 'string' ||
        !Number.isFinite(Date.parse(session.serverTime))
    ) {
        throw new Error('Invalid lifecycle transition response.')
    }

    if (
        expectedStatus === 'READY' &&
        (
            session.startedAt !== null ||
            session.deadlineAt !== null ||
            session.finishedAt !== null
        )
    ) {
        throw new Error('Invalid READY session timestamps.')
    }

    if (expectedStatus === 'RUNNING') {
        if (
            typeof session.startedAt !== 'string' ||
            typeof session.deadlineAt !== 'string' ||
            session.finishedAt !== null
        ) {
            throw new Error('Invalid RUNNING session timestamps.')
        }

        const startedAt = Date.parse(session.startedAt)
        const deadlineAt = Date.parse(session.deadlineAt)

        if (
            !Number.isFinite(startedAt) ||
            !Number.isFinite(deadlineAt) ||
            deadlineAt - startedAt !==
                session.durationSeconds * 1000
        ) {
            throw new Error('Invalid session deadline.')
        }
    }

    return session
}

export async function markSshSessionReady(
    sessionId: string,
    request: SshRevisionRequest,
): Promise<SshSession> {
    return transitionSshManagerSession(
        sessionId,
        request,
        'ready',
        'READY',
    )
}

export async function startSshSession(
    sessionId: string,
    request: SshRevisionRequest,
): Promise<SshSession> {
    return transitionSshManagerSession(
        sessionId,
        request,
        'start',
        'RUNNING',
    )
}

// ==========================================
// DATASET API
// ==========================================

export async function initializeSshDataset(
    sessionId: string,
): Promise<SshDatasetStatus> {
    const response = await api.post<ApiResponse<SshDatasetStatus>>(
        `${sessionPath(sessionId)}/dataset/initialize`,
    )

    return response.data.data
}

export async function getSshDatasetStatus(
    sessionId: string,
    signal?: AbortSignal,
): Promise<SshDatasetStatus> {
    const response = await api.get<ApiResponse<SshDatasetStatus>>(
        `${sessionPath(sessionId)}/dataset/status`,
        { signal },
    )

    return response.data.data
}

// ==========================================
// OBSERVATION API
// ==========================================

export async function getSshObservations(
    sessionId: string,
    params: SshObservationQuery = {},
    signal?: AbortSignal,
): Promise<SshObservationPage> {
    const response = await api.get<ApiResponse<SshObservationPage>>(
        `${sessionPath(sessionId)}/observations`,
        { params, signal },
    )

    return response.data.data
}

export async function getSshObservationStatistics(
    sessionId: string,
    signal?: AbortSignal,
): Promise<SshObservationStatistics> {
    const response = await api.get<
        ApiResponse<SshObservationStatistics>
    >(
        `${sessionPath(sessionId)}/observations/statistics`,
        { signal },
    )

    return response.data.data
}

// ==========================================
// RED WORKSPACE API
// ==========================================

export async function getSshRedWorkspace(
    sessionId: string,
    signal?: AbortSignal,
): Promise<SshRedWorkspace> {
    const response = await api.get<ApiResponse<SshRedWorkspace>>(
        `${redPath(sessionId)}/workspace`,
        { signal },
    )

    return response.data.data
}

export async function initializeSshRedReviews(
    sessionId: string,
): Promise<SshRedReview[]> {
    const response = await api.post<ApiResponse<SshRedReview[]>>(
        `${redPath(sessionId)}/reviews/initialize`,
    )

    return response.data.data
}

export async function getSshRedReviews(
    sessionId: string,
    signal?: AbortSignal,
): Promise<SshRedReview[]> {
    const response = await api.get<ApiResponse<SshRedReview[]>>(
        `${redPath(sessionId)}/reviews`,
        { signal },
    )

    return response.data.data
}

export async function saveSshRedDraft(
    sessionId: string,
    caseCode: string,
    request: SshRedDraftRequest,
): Promise<SshRedReview> {
    const response = await api.put<ApiResponse<SshRedReview>>(
        `${redPath(sessionId)}/reviews/${encodeURIComponent(caseCode)}/draft`,
        request,
    )

    return response.data.data
}

export async function submitSshRedReview(
    sessionId: string,
    caseCode: string,
    request: SshRevisionRequest,
): Promise<SshRedReview> {
    const response = await api.post<ApiResponse<SshRedReview>>(
        `${redPath(sessionId)}/reviews/${encodeURIComponent(caseCode)}/submit`,
        request,
    )

    return response.data.data
}

export async function getSshRedEvaluation(
    sessionId: string,
    signal?: AbortSignal,
): Promise<SshRedEvaluationSummary> {
    const response = await api.get<
        ApiResponse<SshRedEvaluationSummary>
    >(
        `${redPath(sessionId)}/evaluation`,
        { signal },
    )

    return response.data.data
}

// ==========================================
// BLUE WORKSPACE API
// ==========================================

export async function getSshBlueWorkspace(
    sessionId: string,
    signal?: AbortSignal,
): Promise<SshBlueWorkspace> {
    const response = await api.get<ApiResponse<SshBlueWorkspace>>(
        `${bluePath(sessionId)}/workspace`,
        { signal },
    )

    return response.data.data
}

export async function getSshAccountAnalysis(
    sessionId: string,
    params: SshAnalysisQuery = {},
    signal?: AbortSignal,
): Promise<SshAnalysisResponse> {
    const response = await api.get<ApiResponse<SshAnalysisResponse>>(
        `${bluePath(sessionId)}/analysis/accounts`,
        { params, signal },
    )

    return response.data.data
}

export async function getSshSourceAnalysis(
    sessionId: string,
    params: SshAnalysisQuery = {},
    signal?: AbortSignal,
): Promise<SshAnalysisResponse> {
    const response = await api.get<ApiResponse<SshAnalysisResponse>>(
        `${bluePath(sessionId)}/analysis/sources`,
        { params, signal },
    )

    return response.data.data
}

// ==========================================
// BLUE INVESTIGATION API
// ==========================================

export async function submitSshInvestigation(
    sessionId: string,
    request: SshInvestigationRequest,
): Promise<SshInvestigation> {
    const response = await api.post<ApiResponse<SshInvestigation>>(
        `${bluePath(sessionId)}/investigations`,
        request,
    )

    return response.data.data
}

export async function getSshInvestigations(
    sessionId: string,
    page = 0,
    size = 50,
    signal?: AbortSignal,
): Promise<SshInvestigation[]> {
    const response = await api.get<ApiResponse<SshInvestigation[]>>(
        `${bluePath(sessionId)}/investigations`,
        { params: { page, size }, signal },
    )

    return response.data.data
}

// ==========================================
// SIMULATED POLICY AND SERVICE IMPACT
// ==========================================

export async function getSshPolicyState(
    sessionId: string,
    signal?: AbortSignal,
): Promise<SshPolicyState> {
    const response = await api.get<ApiResponse<SshPolicyState>>(
        `${bluePath(sessionId)}/policy-state`,
        { signal },
    )

    return response.data.data
}

export async function getSshServiceImpact(
    sessionId: string,
    signal?: AbortSignal,
): Promise<SshServiceImpact> {
    const response = await api.get<ApiResponse<SshServiceImpact>>(
        `${bluePath(sessionId)}/service-impact`,
        { signal },
    )

    return response.data.data
}


// ==========================================
// MANAGER ASSESSMENT QUERIES
// ==========================================

export async function getSshSessionResults(
    sessionId: string,
    signal?: AbortSignal,
): Promise<SshInteractiveResult[]> {
    const response = await api.get<
        ApiResponse<SshInteractiveResult[]>
    >(
        `${sessionPath(sessionId)}/results`,
        { signal },
    )

    return response.data.data
}


// ==========================================
// MANAGER PARTICIPANT & REPORT QUERIES
// ==========================================

export async function getSshManagerParticipants(
    sessionId: string,
    signal?: AbortSignal,
): Promise<SshManagerParticipant[]> {
    const response = await api.get<
        ApiResponse<SshManagerParticipant[]>
    >(
        `${sessionPath(sessionId)}/participants`,
        { signal },
    )

    return response.data.data
}

export async function getSshManagerRedReports(
    sessionId: string,
    actorId: number,
    signal?: AbortSignal,
): Promise<SshRedReview[]> {
    const response = await api.get<
        ApiResponse<SshRedReview[]>
    >(
        `${redPath(sessionId)}/participants/${encodeURIComponent(String(actorId))}/reviews`,
        { signal },
    )

    return response.data.data
}

export async function getSshManagerBlueInvestigations(
    sessionId: string,
    actorId: number,
    page = 0,
    size = 50,
    signal?: AbortSignal,
): Promise<SshInvestigation[]> {
    const response = await api.get<
        ApiResponse<SshInvestigation[]>
    >(
        `${bluePath(sessionId)}/participants/${encodeURIComponent(String(actorId))}/investigations`,
        {
            params: { page, size },
            signal,
        },
    )

    return response.data.data
}

// ==========================================
// MANAGER ASSESSMENT API
// ==========================================

function assessmentActorPath(actorId: number): string {
    if (!Number.isSafeInteger(actorId) || actorId <= 0) {
        throw new Error('Invalid participant identity.')
    }

    return encodeURIComponent(String(actorId))
}

function validateRedGradeRequest(
    request: SshRedGradeRequest,
): void {
    const validPoints = (
        value: number,
        maximum: number,
    ): boolean =>
        Number.isInteger(value) &&
        value >= 0 &&
        value <= maximum

    if (
        !validPoints(request.findingsPoints, 30) ||
        !validPoints(request.riskPoints, 25) ||
        !validPoints(request.recommendationPoints, 25)
    ) {
        throw new Error('Invalid RED assessment points.')
    }

    if (
        typeof request.comment !== 'string' ||
        request.comment.trim().length === 0 ||
        request.comment.length > 4000
    ) {
        throw new Error('A valid reviewer comment is required.')
    }
}

// ==========================================
// GRADE RED REPORT
// ==========================================

export async function gradeSshRedReport(
    sessionId: string,
    reviewId: string,
    request: SshRedGradeRequest,
): Promise<SshRedGrade> {
    validateRedGradeRequest(request)

    const response = await api.post<ApiResponse<SshRedGrade>>(
        `${redPath(sessionId)}/reviews/${encodeURIComponent(reviewId)}/grade`,
        {
            findingsPoints: request.findingsPoints,
            riskPoints: request.riskPoints,
            recommendationPoints: request.recommendationPoints,
            comment: request.comment.trim(),
        },
    )

    const grade = response.data.data

    if (
        grade.sessionId !== sessionId ||
        grade.reviewId !== reviewId
    ) {
        throw new Error('Unexpected RED grade response scope.')
    }

    return grade
}

// ==========================================
// GET PARTICIPANT RED GRADES
// ==========================================

export async function getSshManagerRedGrades(
    sessionId: string,
    actorId: number,
    signal?: AbortSignal,
): Promise<SshRedGrade[]> {
    const actor = assessmentActorPath(actorId)

    const response = await api.get<ApiResponse<SshRedGrade[]>>(
        `${redPath(sessionId)}/participants/${actor}/grades`,
        { signal },
    )

    const grades = response.data.data

    if (!grades.every(grade =>
        grade.sessionId === sessionId &&
        grade.actorId === actorId
    )) {
        throw new Error('Unexpected participant grade scope.')
    }

    return grades
}

// ==========================================
// AGGREGATE PARTICIPANT RESULT
// ==========================================

export async function aggregateSshParticipantResult(
    sessionId: string,
    actorId: number,
): Promise<SshInteractiveResult> {
    const actor = assessmentActorPath(actorId)

    const response =
        await api.post<ApiResponse<SshInteractiveResult>>(
            `${sessionPath(sessionId)}/results/${actor}/aggregate`,
        )

    const result = response.data.data

    if (
        result.sessionId !== sessionId ||
        result.actorId !== actorId ||
        (
            result.participantRole !== 'RED' &&
            result.participantRole !== 'BLUE'
        )
    ) {
        throw new Error('Unexpected aggregated result scope.')
    }

    return result
}

// ==========================================
// FINALIZE PARTICIPANT RESULT
// ==========================================

export async function finalizeSshParticipantResult(
    sessionId: string,
    actorId: number,
    request: SshResultFinalizeRequest,
): Promise<SshInteractiveResult> {
    const actor = assessmentActorPath(actorId)

    if (
        !Number.isSafeInteger(request.expectedRevision) ||
        request.expectedRevision < 0
    ) {
        throw new Error('Invalid result revision.')
    }

    const response =
        await api.post<ApiResponse<SshInteractiveResult>>(
            `${sessionPath(sessionId)}/results/${actor}/finalize`,
            {
                expectedRevision: request.expectedRevision,
            },
        )

    const result = response.data.data

    if (
        result.sessionId !== sessionId ||
        result.actorId !== actorId ||
        result.participantRole !== 'RED' ||
        result.status !== 'FINALIZED'
    ) {
        throw new Error('Unexpected finalized result response.')
    }

    return result
}

// ==========================================
// GET PERSONAL ASSESSMENT RESULT
// ==========================================

export async function getSshMyResult(
    sessionId: string,
    signal?: AbortSignal,
): Promise<SshInteractiveResult> {
    const response =
        await api.get<ApiResponse<SshInteractiveResult>>(
            `${sessionPath(sessionId)}/results/my`,
            { signal },
        )

    const result = response.data.data

    if (
        result.sessionId !== sessionId ||
        (
            result.participantRole !== 'RED' &&
            result.participantRole !== 'BLUE'
        )
    ) {
        throw new Error('Unexpected personal result scope.')
    }

    return result
}



// ==========================================
// WHITE WORKSPACE API
// ==========================================

export async function getSshWhiteWorkspace(
    sessionId: string,
    signal?: AbortSignal,
): Promise<SshWhiteWorkspace> {

    const uuidPattern =
        /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i

    if (
        typeof sessionId !== 'string' ||
        !uuidPattern.test(sessionId)
    ) {
        throw new Error('Invalid session identifier.')
    }

    const normalizedId = sessionId.toLowerCase()

    const response = await api.get<
        ApiResponse<SshWhiteWorkspace>
    >(
        `${sessionPath(normalizedId)}/white/workspace`,
        { signal },
    )

    const workspace = response.data?.data

    if (
        response.status !== 200 ||
        response.data?.success !== true ||
        !workspace ||
        typeof workspace !== 'object' ||
        workspace.readOnly !== true ||
        workspace.simulated !== true
    ) {
        throw new Error('Invalid WHITE workspace response.')
    }

    const session = workspace.session
    const statistics = workspace.statistics

    if (
        !session ||
        typeof session !== 'object' ||
        !statistics ||
        typeof statistics !== 'object'
    ) {
        throw new Error('Incomplete WHITE workspace response.')
    }

    const allowedStatuses = new Set<string>([
        'CREATED',
        'READY',
        'RUNNING',
        'FINISHED',
    ])

    if (
        typeof session.sessionId !== 'string' ||
        !uuidPattern.test(session.sessionId) ||
        session.sessionId.toLowerCase() !== normalizedId ||
        !Number.isSafeInteger(session.exerciseId) ||
        session.exerciseId <= 0 ||
        session.accessRole !== 'WHITE' ||
        session.simulated !== true ||
        !allowedStatuses.has(session.status) ||
        !Number.isSafeInteger(session.revision) ||
        session.revision < 0 ||
        session.durationSeconds !== 1200 ||
        !Number.isSafeInteger(session.remainingMillis) ||
        session.remainingMillis < 0 ||
        session.remainingMillis > 1200000 ||
        typeof session.serverTime !== 'string' ||
        !Number.isFinite(Date.parse(session.serverTime))
    ) {
        throw new Error('Invalid WHITE session scope.')
    }

    const timestamps = [
        session.startedAt,
        session.deadlineAt,
        session.finishedAt,
    ]

    for (const timestamp of timestamps) {

        if (
            timestamp !== null &&
            (
                typeof timestamp !== 'string' ||
                !Number.isFinite(Date.parse(timestamp))
            )
        ) {
            throw new Error('Invalid WHITE session timestamp.')
        }
    }

    if (
        typeof statistics.sessionId !== 'string' ||
        !uuidPattern.test(statistics.sessionId) ||
        statistics.sessionId.toLowerCase() !== normalizedId ||
        statistics.simulated !== true ||
        !Number.isSafeInteger(statistics.totalObservations) ||
        statistics.totalObservations < 0
    ) {
        throw new Error('Invalid WHITE observation statistics.')
    }

    return workspace
}


// ==========================================
// WHITE PROGRESS API
// ==========================================

function whiteProgressIsObject(
    value: unknown,
): value is Record<string, unknown> {
    return (
        typeof value === 'object' &&
        value !== null &&
        !Array.isArray(value)
    )
}

function whiteProgressRequireCounts(
    values: readonly unknown[],
): void {
    if (
        values.some(value =>
            typeof value !== 'number' ||
            !Number.isSafeInteger(value) ||
            value < 0,
        )
    ) {
        throw new Error('Invalid WHITE progress counters.')
    }
}

function whiteProgressSafeSum(
    values: readonly number[],
): number {
    whiteProgressRequireCounts(values)

    const total = values.reduce(
        (sum, value) => sum + value,
        0,
    )

    if (!Number.isSafeInteger(total)) {
        throw new Error('WHITE progress counter overflow.')
    }

    return total
}

function whiteProgressValidTimestamp(
    value: unknown,
): value is string {
    return (
        typeof value === 'string' &&
        Number.isFinite(Date.parse(value))
    )
}

export async function getSshWhiteProgress(
    sessionId: string,
    signal?: AbortSignal,
): Promise<SshWhiteProgress> {

    const uuidPattern =
        /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i

    if (
        typeof sessionId !== 'string' ||
        !uuidPattern.test(sessionId)
    ) {
        throw new Error('Invalid session identifier.')
    }

    const normalizedId = sessionId.toLowerCase()

    const response = await api.get<
        ApiResponse<SshWhiteProgress>
    >(
        `${sessionPath(normalizedId)}/white/progress`,
        { signal },
    )

    const progress = response.data?.data

    // ======================================
    // RESPONSE ENVELOPE
    // ======================================

    if (
        response.status !== 200 ||
        response.data?.success !== true ||
        !whiteProgressIsObject(progress) ||
        progress.readOnly !== true ||
        progress.simulated !== true ||
        !whiteProgressValidTimestamp(progress.observedAt)
    ) {
        throw new Error('Invalid WHITE progress response.')
    }

    const {
        session,
        participants,
        redProgress,
        blueProgress,
        assessment,
    } = progress

    if (
        !whiteProgressIsObject(session) ||
        !whiteProgressIsObject(participants) ||
        !whiteProgressIsObject(redProgress) ||
        !whiteProgressIsObject(blueProgress) ||
        !whiteProgressIsObject(assessment)
    ) {
        throw new Error('Incomplete WHITE progress response.')
    }

    // ======================================
    // SESSION SCOPE
    // ======================================

    const allowedStatuses = new Set<string>([
        'CREATED',
        'READY',
        'RUNNING',
        'FINISHED',
    ])

    if (
        typeof session.sessionId !== 'string' ||
        !uuidPattern.test(session.sessionId) ||
        session.sessionId.toLowerCase() !== normalizedId ||
        !Number.isSafeInteger(session.exerciseId) ||
        session.exerciseId <= 0 ||
        session.accessRole !== 'WHITE' ||
        session.simulated !== true ||
        !allowedStatuses.has(session.status) ||
        !Number.isSafeInteger(session.revision) ||
        session.revision < 0 ||
        session.durationSeconds !== 1200 ||
        !Number.isSafeInteger(session.remainingMillis) ||
        session.remainingMillis < 0 ||
        session.remainingMillis > 1200000 ||
        !whiteProgressValidTimestamp(session.serverTime)
    ) {
        throw new Error('Invalid WHITE progress session scope.')
    }

    for (const timestamp of [
        session.startedAt,
        session.deadlineAt,
        session.finishedAt,
    ]) {
        if (
            timestamp !== null &&
            !whiteProgressValidTimestamp(timestamp)
        ) {
            throw new Error('Invalid WHITE session timestamp.')
        }
    }

    if (
        Date.parse(progress.observedAt) !==
        Date.parse(session.serverTime)
    ) {
        throw new Error('Inconsistent WHITE snapshot time.')
    }

    const preStart =
        session.status === 'CREATED' ||
        session.status === 'READY'

    if (preStart) {
        if (
            session.startedAt !== null ||
            session.deadlineAt !== null ||
            session.finishedAt !== null
        ) {
            throw new Error('Invalid pre-start session timestamps.')
        }
    } else {
        if (
            !whiteProgressValidTimestamp(session.startedAt) ||
            !whiteProgressValidTimestamp(session.deadlineAt) ||
            Date.parse(session.deadlineAt) -
                Date.parse(session.startedAt) !== 1200000
        ) {
            throw new Error('Invalid WHITE session interval.')
        }

        if (
            session.status === 'RUNNING' &&
            session.finishedAt !== null
        ) {
            throw new Error('Invalid running session timestamps.')
        }

        if (
            session.status === 'FINISHED' &&
            (
                !whiteProgressValidTimestamp(session.finishedAt) ||
                session.remainingMillis !== 0 ||
                Date.parse(session.finishedAt) <
                    Date.parse(session.startedAt)
            )
        ) {
            throw new Error('Invalid finished session timestamps.')
        }
    }

    // ======================================
    // PARTICIPANT SUMMARY
    // ======================================

    whiteProgressRequireCounts([
        participants.totalParticipants,
        participants.redParticipants,
        participants.blueParticipants,
        participants.whiteParticipants,
    ])

    const participantTotal = whiteProgressSafeSum([
        participants.redParticipants,
        participants.blueParticipants,
        participants.whiteParticipants,
    ])

    if (
        participants.totalParticipants !== participantTotal ||
        participants.whiteParticipants < 1
    ) {
        throw new Error('Inconsistent WHITE participant totals.')
    }

    // ======================================
    // RED PROGRESS
    // ======================================

    whiteProgressRequireCounts([
        redProgress.expectedReports,
        redProgress.initializedReports,
        redProgress.notStartedReports,
        redProgress.inReviewReports,
        redProgress.submittedReports,
        redProgress.reviewedReports,
    ])

    const expectedReports =
        participants.redParticipants * 6

    const accountedReports = whiteProgressSafeSum([
        redProgress.notStartedReports,
        redProgress.inReviewReports,
        redProgress.submittedReports,
    ])

    if (
        !Number.isSafeInteger(expectedReports) ||
        redProgress.expectedReports !== expectedReports ||
        redProgress.initializedReports >
            redProgress.expectedReports ||
        redProgress.reviewedReports >
            redProgress.submittedReports ||
        redProgress.initializedReports !== accountedReports
    ) {
        throw new Error('Inconsistent RED report progress.')
    }

    // ======================================
    // BLUE PROGRESS
    // ======================================

    whiteProgressRequireCounts([
        blueProgress.participantsWithInvestigations,
        blueProgress.submittedInvestigations,
        blueProgress.participantsWithDecisions,
        blueProgress.submittedDefensiveDecisions,
    ])

    if (
        blueProgress.participantsWithInvestigations >
            participants.blueParticipants ||
        blueProgress.participantsWithDecisions >
            participants.blueParticipants ||
        blueProgress.participantsWithInvestigations >
            blueProgress.submittedInvestigations ||
        blueProgress.participantsWithDecisions >
            blueProgress.submittedDefensiveDecisions ||
        (
            (blueProgress.participantsWithInvestigations === 0) !==
            (blueProgress.submittedInvestigations === 0)
        ) ||
        (
            (blueProgress.participantsWithDecisions === 0) !==
            (blueProgress.submittedDefensiveDecisions === 0)
        )
    ) {
        throw new Error('Inconsistent BLUE activity progress.')
    }

    // ======================================
    // ASSESSMENT SUMMARY
    // ======================================

    whiteProgressRequireCounts([
        assessment.eligibleParticipants,
        assessment.pendingResults,
        assessment.provisionalResults,
        assessment.pendingReviewResults,
        assessment.readyResults,
        assessment.finalizedResults,
    ])

    const eligibleParticipants = whiteProgressSafeSum([
        participants.redParticipants,
        participants.blueParticipants,
    ])

    const storedResults = whiteProgressSafeSum([
        assessment.pendingResults,
        assessment.provisionalResults,
        assessment.pendingReviewResults,
        assessment.readyResults,
        assessment.finalizedResults,
    ])

    const redResults = whiteProgressSafeSum([
        assessment.pendingReviewResults,
        assessment.readyResults,
        assessment.finalizedResults,
    ])

    if (
        typeof assessment.available !== 'boolean' ||
        assessment.available !==
            (session.status === 'FINISHED') ||
        assessment.eligibleParticipants !==
            eligibleParticipants ||
        storedResults > eligibleParticipants ||
        (!assessment.available && storedResults !== 0) ||
        assessment.provisionalResults >
            participants.blueParticipants ||
        redResults > participants.redParticipants ||
        assessment.pendingResults !== 0
    ) {
        throw new Error('Inconsistent WHITE assessment summary.')
    }

    // Return only the declared aggregate fields.
    // Do not forward unexpected response properties.

    return {
        session: {
            sessionId: session.sessionId,
            exerciseId: session.exerciseId,
            status: session.status,
            accessRole: session.accessRole,
            durationSeconds: session.durationSeconds,
            remainingMillis: session.remainingMillis,
            serverTime: session.serverTime,
            startedAt: session.startedAt,
            deadlineAt: session.deadlineAt,
            finishedAt: session.finishedAt,
            revision: session.revision,
            simulated: true,
        },
        participants: {
            totalParticipants: participants.totalParticipants,
            redParticipants: participants.redParticipants,
            blueParticipants: participants.blueParticipants,
            whiteParticipants: participants.whiteParticipants,
        },
        redProgress: {
            expectedReports: redProgress.expectedReports,
            initializedReports: redProgress.initializedReports,
            notStartedReports: redProgress.notStartedReports,
            inReviewReports: redProgress.inReviewReports,
            submittedReports: redProgress.submittedReports,
            reviewedReports: redProgress.reviewedReports,
        },
        blueProgress: {
            participantsWithInvestigations:
                blueProgress.participantsWithInvestigations,
            submittedInvestigations:
                blueProgress.submittedInvestigations,
            participantsWithDecisions:
                blueProgress.participantsWithDecisions,
            submittedDefensiveDecisions:
                blueProgress.submittedDefensiveDecisions,
        },
        assessment: {
            available: assessment.available,
            eligibleParticipants: assessment.eligibleParticipants,
            pendingResults: assessment.pendingResults,
            provisionalResults: assessment.provisionalResults,
            pendingReviewResults: assessment.pendingReviewResults,
            readyResults: assessment.readyResults,
            finalizedResults: assessment.finalizedResults,
        },
        observedAt: progress.observedAt,
        readOnly: true,
        simulated: true,
    }
}
