import {
    useCallback,
    useEffect,
    useRef,
    useState,
} from 'react'

import { osivaultApi } from '../osivault.api'

import {
    createEmptyAnswer,
    getOSIVaultErrorMessage,
    isMissionAccessible,
    isMissionSubmittable,
} from '../osivault.utils'

import type {
    OSIVaultWorkspace,
    OSIVaultSessionResponse,
    OSIVaultMissionContent,
    OSIVaultMissionAnswer,
    OSIVaultMissionSubmissionResult,
    OSIVaultHintResponse,
    OSIVaultHintLevel,
    OSIVaultArtifactCollection,
    OSIVaultLayerKeyCollection,
    OSIVaultLoadingAction,
    OSIVaultWorkspaceTab,
} from '../osivault.types'

// ==================================================
// HINT CACHE
// ==================================================

type HintCache = Record<
    string,
    OSIVaultHintResponse[]
>

// ==================================================
// SESSION MANAGEMENT HOOK
// ==================================================

export function useOSIVaultSession() {

    // ==============================================
    // WORKSPACE STATE
    // ==============================================

    const [workspace, setWorkspace] =
        useState<OSIVaultWorkspace | null>(null)

    const [session, setSession] =
        useState<OSIVaultSessionResponse | null>(null)

    const [activeTab, setActiveTab] =
        useState<OSIVaultWorkspaceTab>('INVESTIGATION')

    // ==============================================
    // MISSION STATE
    // ==============================================

    const [selectedMissionId, setSelectedMissionId] =
        useState<string | null>(null)

    const [missionContent, setMissionContent] =
        useState<OSIVaultMissionContent | null>(null)

    const [answer, setAnswer] =
        useState<OSIVaultMissionAnswer>(
            createEmptyAnswer,
        )

    const [submissionResult, setSubmissionResult] =
        useState<OSIVaultMissionSubmissionResult | null>(
            null,
        )

    // ==============================================
    // COLLECTION STATE
    // ==============================================

    const [artifacts, setArtifacts] =
        useState<OSIVaultArtifactCollection | null>(null)

    const [layerKeys, setLayerKeys] =
        useState<OSIVaultLayerKeyCollection | null>(null)

    const [hintCache, setHintCache] =
        useState<HintCache>({})

    // ==============================================
    // REQUEST STATE
    // ==============================================

    const [loadingAction, setLoadingAction] =
        useState<OSIVaultLoadingAction | null>(null)

    const [error, setError] =
        useState<string | null>(null)

    const mountedRef = useRef(false)

    const busyRef = useRef(false)

    const requestVersionRef = useRef(0)

    const sessionRef =
        useRef<OSIVaultSessionResponse | null>(null)

    // ==============================================
    // DERIVED STATE
    // ==============================================

    const busy = loadingAction !== null

    const hasAttempt =
        session?.attemptId != null

    const selectedMission =
        session?.missions.find(
            mission =>
                mission.missionId === selectedMissionId,
        ) ?? null

    const revealedHints =
        selectedMissionId
            ? hintCache[selectedMissionId] ?? []
            : []

    const canSubmit =
        !busy &&
        hasAttempt &&
        session?.status === 'IN_PROGRESS' &&
        !session.completed &&
        selectedMission !== null &&
        missionContent?.missionId === selectedMissionId &&
        isMissionSubmittable(selectedMission.status)

    const canRevealHint =
        !busy &&
        hasAttempt &&
        session?.status === 'IN_PROGRESS' &&
        !session.completed &&
        selectedMission !== null &&
        isMissionSubmittable(selectedMission.status) &&
        selectedMission.hintsUsed < 3

    // ==============================================
    // SESSION SYNCHRONIZATION
    // ==============================================

    const applySession = useCallback(
        (nextSession: OSIVaultSessionResponse | null) => {

            const previousAttemptId =
                sessionRef.current?.attemptId ?? null

            const nextAttemptId =
                nextSession?.attemptId ?? null

            if (previousAttemptId !== nextAttemptId) {

                setHintCache({})
                setArtifacts(null)
                setLayerKeys(null)
                setMissionContent(null)
                setSubmissionResult(null)
                setSelectedMissionId(null)
                setAnswer(createEmptyAnswer())
            }

            sessionRef.current = nextSession

            setSession(nextSession)
        },
        [],
    )

    // ==============================================
    // REQUEST EXECUTION
    // ==============================================

    const runAction = useCallback(

        async function execute<T>(
            action: OSIVaultLoadingAction,
            operation: (
                isCurrent: () => boolean,
            ) => Promise<T>,
        ): Promise<T | undefined> {

            if (!mountedRef.current || busyRef.current) {
                return undefined
            }

            busyRef.current = true

            const version =
                ++requestVersionRef.current

            const isCurrent = () =>
                mountedRef.current &&
                requestVersionRef.current === version

            setLoadingAction(action)
            setError(null)

            try {

                const result =
                    await operation(isCurrent)

                return isCurrent()
                    ? result
                    : undefined

            } catch (requestError) {

                if (isCurrent()) {

                    if (['SUBMIT', 'HINT', 'RESET', 'START'].includes(action)) {
                        applySession(null)
                    }

                    setError(
                        getOSIVaultErrorMessage(
                            requestError,
                        ),
                    )
                }

                return undefined

            } finally {

                if (isCurrent()) {

                    busyRef.current = false

                    setLoadingAction(null)
                }
            }
        },
        [applySession],
    )

    // ==============================================
    // LOAD COLLECTIONS
    // ==============================================

    const loadCollections = useCallback(

        async (
            attemptId: number,
            revision: number,
            isCurrent: () => boolean,
        ) => {

            const [
                artifactResponse,
                keyResponse,
            ] = await Promise.all([

                osivaultApi.getArtifacts(attemptId),

                osivaultApi.getLayerKeys(attemptId),
            ])

            if (!isCurrent()) {
                return
            }

            if (
                artifactResponse.attemptId !== attemptId ||
                keyResponse.attemptId !== attemptId ||
                artifactResponse.revision !== revision ||
                keyResponse.revision !== revision
            ) {

                setArtifacts(null)
                setLayerKeys(null)

                throw new Error(
                    'Phiên đã thay đổi. Vui lòng tải lại.',
                )
            }

            setArtifacts(artifactResponse)

            setLayerKeys(keyResponse)
        },
        [],
    )

    // ==============================================
    // LOAD MISSION CONTENT
    // ==============================================

    const loadMission = useCallback(

        async (
            currentSession: OSIVaultSessionResponse,
            missionId: string,
            isCurrent: () => boolean,
        ) => {

            if (currentSession.attemptId == null) {
                return
            }

            const mission =
                currentSession.missions.find(
                    item => item.missionId === missionId,
                )

            if (
                !mission ||
                !isMissionAccessible(mission.status)
            ) {

                throw new Error(
                    'Mission chưa được mở khóa.',
                )
            }

            if (isCurrent()) {

                setSelectedMissionId(missionId)

                setMissionContent(null)

                setAnswer(createEmptyAnswer())

                setSubmissionResult(null)
            }

            const content =
                await osivaultApi.getMissionContent(
                    currentSession.attemptId,
                    missionId,
                )

            if (!isCurrent()) {
                return
            }

            if (content.missionId !== missionId) {

                throw new Error(
                    'Mission Content không khớp.',
                )
            }

            setMissionContent(content)
        },
        [],
    )

    // ==============================================
    // RESTORE REVEALED HINTS
    // ==============================================

    const restoreMissionHints = useCallback(

        async (
            currentSession: OSIVaultSessionResponse,
            missionId: string,
            isCurrent: () => boolean,
        ) => {

            if (
                currentSession.attemptId == null ||
                currentSession.completed ||
                currentSession.status !== 'IN_PROGRESS'
            ) {
                return
            }

            const mission =
                currentSession.missions.find(
                    item => item.missionId === missionId,
                )

            if (!mission || mission.hintsUsed === 0) {
                return
            }

            const hints: OSIVaultHintResponse[] = []

            for (
                let level = 1;
                level <= Math.min(3, mission.hintsUsed);
                level++
            ) {

                if (!isCurrent()) {
                    return
                }

                const response =
                    await osivaultApi.revealHint(
                        missionId,
                        {
                            attemptId:
                            currentSession.attemptId,

                            revision:
                            currentSession.revision,

                            level:
                                level as OSIVaultHintLevel,
                        },
                    )

                if (
                    !response.alreadyRevealed ||
                    response.session.revision !==
                    currentSession.revision
                ) {

                    throw new Error(
                        'Hint state không còn đồng bộ.',
                    )
                }

                hints.push(response)
            }

            if (isCurrent()) {

                setHintCache(previous => ({
                    ...previous,
                    [missionId]: hints,
                }))
            }
        },
        [],
    )

    // ==============================================
    // HYDRATE WORKSPACE
    // ==============================================

    const hydrateSession = useCallback(

        async (
            nextSession: OSIVaultSessionResponse | null,
            isCurrent: () => boolean,
        ) => {

            if (!isCurrent()) {
                return
            }

            applySession(nextSession)

            setMissionContent(null)
            setSelectedMissionId(null)
            setAnswer(createEmptyAnswer())
            setSubmissionResult(null)
            setArtifacts(null)
            setLayerKeys(null)
            setHintCache({})

            if (
                !nextSession ||
                nextSession.attemptId == null
            ) {
                return
            }

            await loadCollections(
                nextSession.attemptId,
                nextSession.revision,
                isCurrent,
            )

            if (
                nextSession.currentMissionId &&
                !nextSession.completed
            ) {

                await loadMission(
                    nextSession,
                    nextSession.currentMissionId,
                    isCurrent,
                )

                await restoreMissionHints(
                    nextSession,
                    nextSession.currentMissionId,
                    isCurrent,
                )
            }
        },

        [
            applySession,
            loadCollections,
            loadMission,
            restoreMissionHints,
        ],
    )

    // ==============================================
    // INITIAL LOAD / REFRESH
    // ==============================================

    const refresh = useCallback(

        async () => {

            await runAction(
                'WORKSPACE',

                async isCurrent => {

                    const [
                        workspaceResponse,
                        sessionResponse,
                    ] = await Promise.all([

                        osivaultApi.getWorkspace(),

                        osivaultApi.getSession(),
                    ])

                    if (!isCurrent()) {
                        return
                    }

                    setWorkspace(workspaceResponse)

                    await hydrateSession(
                        sessionResponse,
                        isCurrent,
                    )
                },
            )
        },

        [runAction, hydrateSession],
    )

    useEffect(() => {

        mountedRef.current = true

        void refresh()

        return () => {

            mountedRef.current = false

            busyRef.current = false

            requestVersionRef.current++
        }

    }, [refresh])

    // ==============================================
    // START ATTEMPT
    // ==============================================

    const start = useCallback(

        async () => {

            await runAction(

                'START',

                async isCurrent => {

                    const response =
                        await osivaultApi.start()

                    if (!isCurrent()) {
                        return
                    }

                    setActiveTab('INVESTIGATION')

                    await hydrateSession(
                        response,
                        isCurrent,
                    )
                },
            )
        },

        [runAction, hydrateSession],
    )

    // ==============================================
    // RESET ATTEMPT
    // ==============================================

    const reset = useCallback(

        async () => {

            const currentSession =
                sessionRef.current

            if (currentSession?.attemptId == null) {
                return
            }

            await runAction(

                'RESET',

                async isCurrent => {

                    const response =
                        await osivaultApi.reset({

                            attemptId:
                                currentSession.attemptId!,

                            revision:
                            currentSession.revision,
                        })

                    if (!isCurrent()) {
                        return
                    }

                    setActiveTab('INVESTIGATION')

                    await hydrateSession(
                        response,
                        isCurrent,
                    )
                },
            )
        },

        [runAction, hydrateSession],
    )

    // ==============================================
    // SELECT MISSION
    // ==============================================

    const selectMission = useCallback(

        async (missionId: string) => {

            const currentSession =
                sessionRef.current

            if (currentSession?.attemptId == null) {
                return
            }

            await runAction(

                'CONTENT',

                async isCurrent => {

                    setActiveTab('INVESTIGATION')

                    await loadMission(
                        currentSession,
                        missionId,
                        isCurrent,
                    )

                    await restoreMissionHints(
                        currentSession,
                        missionId,
                        isCurrent,
                    )
                },
            )
        },

        [
            runAction,
            loadMission,
            restoreMissionHints,
        ],
    )

    // ==============================================
    // SUBMIT MISSION
    // ==============================================

    const submitMission = useCallback(

        async () => {

            const currentSession =
                sessionRef.current

            if (
                currentSession?.attemptId == null ||
                !selectedMissionId ||
                currentSession.status !== 'IN_PROGRESS' ||
                currentSession.completed ||
                missionContent?.missionId !==
                selectedMissionId
            ) {
                return
            }

            const mission =
                currentSession.missions.find(
                    item =>
                        item.missionId === selectedMissionId,
                )

            if (
                !mission ||
                !isMissionSubmittable(mission.status)
            ) {
                return
            }

            await runAction(

                'SUBMIT',

                async isCurrent => {

                    const result =
                        await osivaultApi.submitMission(

                            selectedMissionId,

                            {
                                attemptId:
                                    currentSession.attemptId!,

                                revision:
                                currentSession.revision,

                                answer,
                            },
                        )

                    if (!isCurrent()) {
                        return
                    }

                    try {
                        const updatedSession = await osivaultApi.getSession()

                        if (!isCurrent()) return

                        if (
                            !updatedSession ||
                            updatedSession.attemptId !== currentSession.attemptId ||
                            updatedSession.attemptId !== result.attemptId ||
                            updatedSession.revision !== result.revision ||
                            result.missionId !== selectedMissionId
                        ) {
                            throw new Error('Không thể đồng bộ kết quả. Hãy tải lại.')
                        }

                        applySession(updatedSession)
                        setSubmissionResult(result)
                        setArtifacts(null)
                        setLayerKeys(null)

                        await loadCollections(
                            result.attemptId,
                            updatedSession.revision,
                            isCurrent,
                        )
                    } catch (syncError) {
                        if (isCurrent()) applySession(null)
                        throw syncError
                    }
                },
            )
        },

        [
            selectedMissionId,
            missionContent,
            answer,
            runAction,
            applySession,
            loadCollections,
        ],
    )

    // ==============================================
    // REVEAL HINT
    // ==============================================

    const revealHint = useCallback(

        async (level: OSIVaultHintLevel) => {

            const currentSession =
                sessionRef.current

            if (
                currentSession?.attemptId == null ||
                !selectedMissionId ||
                currentSession.status !== 'IN_PROGRESS' ||
                currentSession.completed
            ) {
                return
            }

            const mission =
                currentSession.missions.find(
                    item =>
                        item.missionId === selectedMissionId,
                )

            if (
                !mission ||
                mission.status === 'LOCKED'
            ) {
                return
            }

            if (
                level > mission.hintsUsed &&
                (
                    !isMissionSubmittable(mission.status) ||
                    level !== mission.hintsUsed + 1
                )
            ) {
                return
            }

            await runAction(

                'HINT',

                async isCurrent => {

                    const response =
                        await osivaultApi.revealHint(

                            selectedMissionId,

                            {
                                attemptId:
                                    currentSession.attemptId!,

                                revision:
                                currentSession.revision,

                                level,
                            },
                        )

                    if (!isCurrent()) {
                        return
                    }

                    applySession(response.session)

                    setHintCache(previous => {

                        const existing =
                            previous[selectedMissionId] ?? []

                        const updated = [

                            ...existing.filter(
                                hint =>
                                    hint.level !== response.level,
                            ),

                            response,

                        ].sort(
                            (first, second) =>
                                first.level - second.level,
                        )

                        return {

                            ...previous,

                            [selectedMissionId]: updated,
                        }
                    })

                    await loadCollections(
                        currentSession.attemptId!,
                        response.session.revision,
                        isCurrent,
                    )
                },
            )
        },

        [
            selectedMissionId,
            runAction,
            applySession,
            loadCollections,
        ],
    )

    // ==============================================
    // NAVIGATE TO NEXT MISSION
    // ==============================================

    const continueMission = useCallback(

        async () => {

            const currentSession =
                sessionRef.current

            if (!currentSession) {
                return
            }

            if (currentSession.currentMissionId) {

                await selectMission(
                    currentSession.currentMissionId,
                )

                return
            }

            if (currentSession.finalChallengeUnlocked) {

                setActiveTab('FINAL_VAULT')
            }
        },

        [selectMission],
    )

    // ==============================================
    // LOCAL UTILITIES
    // ==============================================

    const clearError = useCallback(() => {

        setError(null)

    }, [])

    const resetAnswer = useCallback(() => {

        if (!busyRef.current) {

            setAnswer(createEmptyAnswer())

            setSubmissionResult(null)
        }

    }, [])

    // ==============================================
    // PUBLIC HOOK API
    // ==============================================

    return {

        // Workspace

        workspace,
        session,
        activeTab,
        setActiveTab,

        // Mission

        selectedMissionId,
        selectedMission,
        missionContent,

        answer,
        setAnswer,
        submissionResult,

        // Collections

        artifacts,
        layerKeys,
        revealedHints,

        // Request state

        busy,
        loadingAction,
        error,

        // Derived state

        hasAttempt,
        canSubmit,
        canRevealHint,

        // Actions

        refresh,
        start,
        reset,
        selectMission,
        submitMission,
        revealHint,
        continueMission,
        resetAnswer,
        clearError,
    }
}

export default useOSIVaultSession
