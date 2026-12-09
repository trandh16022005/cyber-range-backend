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
    OSIVaultFinalPhase,
    OSIVaultFinalContentResponse,
    OSIVaultFinalSubmissionResult,
    OSIVaultFinalHintResponse,
    OSIVaultFinalArtifactCollection,
    OSIVaultFinalFlagIssueResponse,
    OSIVaultFinalFlagSubmissionResult,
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

    const [finalContent, setFinalContent] = useState<OSIVaultFinalContentResponse | null>(null)
    const [finalAnswer, setFinalAnswer] = useState(createEmptyAnswer)
    const [finalSubmissionResult, setFinalSubmissionResult] = useState<OSIVaultFinalSubmissionResult | null>(null)
    const [finalArtifacts, setFinalArtifacts] = useState<OSIVaultFinalArtifactCollection | null>(null)
    const [finalHintCache, setFinalHintCache] = useState<Partial<Record<OSIVaultFinalPhase, OSIVaultFinalHintResponse[]>>>({})
    const [finalFlag, setFinalFlag] = useState<OSIVaultFinalFlagIssueResponse | null>(null)
    const [finalFlagInput, setFinalFlagInput] = useState('')
    const [finalFlagSubmissionResult, setFinalFlagSubmissionResult] = useState<OSIVaultFinalFlagSubmissionResult | null>(null)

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

    const finalVault = session?.finalVault ?? null
    const currentFinalPhase = finalVault?.currentPhase ?? null
    const selectedFinalPhase = finalVault?.phases.find(p => p.phase === currentFinalPhase) ?? null
    const revealedFinalHints = currentFinalPhase ? finalHintCache[currentFinalPhase] ?? [] : []
    const finalActive = !busy && hasAttempt && session?.status === 'IN_PROGRESS' && !session.completed && finalVault?.unlocked === true
    const canSubmitFinalPhase = finalActive && selectedFinalPhase?.accessible === true && !selectedFinalPhase.completed && finalContent !== null && finalContent.phase === currentFinalPhase && finalContent.attemptId === session?.attemptId && finalContent.revision === session?.revision
    const canRevealFinalHint = finalActive && selectedFinalPhase?.accessible === true && !selectedFinalPhase.completed && selectedFinalPhase.hintsUsed < selectedFinalPhase.maxHints
    const canIssueFinalFlag = finalActive && finalVault?.vaultAuthorized === true && !finalVault.finalFlagVerified
    const canSubmitFinalFlag = canIssueFinalFlag && finalVault?.finalFlagIssued === true && finalFlagInput.trim().length > 0

    const clearFinalState = useCallback(() => {
        setFinalContent(null)
        setFinalAnswer(createEmptyAnswer())
        setFinalSubmissionResult(null)
        setFinalArtifacts(null)
        setFinalHintCache({})
        setFinalFlag(null)
        setFinalFlagInput('')
        setFinalFlagSubmissionResult(null)
    }, [])

    const applySession = useCallback(
        (nextSession: OSIVaultSessionResponse | null) => {

            const previousAttemptId =
                sessionRef.current?.attemptId ?? null

            const nextAttemptId =
                nextSession?.attemptId ?? null

            if (previousAttemptId !== nextAttemptId || nextSession === null) {
                clearFinalState()

                setHintCache({})
                setArtifacts(null)
                setLayerKeys(null)
                setMissionContent(null)
                setSubmissionResult(null)
                setSelectedMissionId(null)
                setAnswer(createEmptyAnswer())
            }

            if (sessionRef.current?.finalVault.currentPhase !== nextSession?.finalVault.currentPhase) {
                setFinalContent(null)
                setFinalAnswer(createEmptyAnswer())
            }

            sessionRef.current = nextSession

            setSession(nextSession)
        },
        [clearFinalState],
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

                    if (['SUBMIT', 'HINT', 'RESET', 'START', 'FINAL_SUBMIT', 'FINAL_HINT', 'FINAL_FLAG_ISSUE', 'FINAL_FLAG_SUBMIT'].includes(action)) {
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

    const validateFinalResponse = useCallback((attemptId: number, revision: number, response: { attemptId: number | null; revision: number }) => {
        if (response.attemptId !== attemptId || response.revision !== revision) {
            throw new Error('Phiên Final Vault đã thay đổi. Vui lòng tải lại.')
        }
    }, [])

    const fetchFinalArtifacts = useCallback(async (current: OSIVaultSessionResponse, isCurrent: () => boolean) => {
        if (!isCurrent() || current.attemptId == null || !current.finalVault.unlocked) return
        const result = await osivaultApi.getFinalArtifacts(current.attemptId)
        if (!isCurrent()) return
        validateFinalResponse(current.attemptId, current.revision, result)
        setFinalArtifacts(result)
    }, [validateFinalResponse])

    const fetchFinalContent = useCallback(async (current: OSIVaultSessionResponse, phase: OSIVaultFinalPhase, isCurrent: () => boolean) => {
        if (!isCurrent() || current.attemptId == null || current.completed || current.status !== 'IN_PROGRESS') return
        const progress = current.finalVault.phases.find(p => p.phase === phase)
        if (!progress?.accessible || progress.completed || current.finalVault.currentPhase !== phase) throw new Error('Final Phase chưa khả dụng.')
        const result = await osivaultApi.getFinalContent(current.attemptId, phase)
        if (!isCurrent()) return
        validateFinalResponse(current.attemptId, current.revision, result)
        if (result.phase !== phase || result.toolId !== progress.toolId || result.interactionType !== progress.interactionType) throw new Error('Final Content không khớp.')
        setFinalContent(result)
    }, [validateFinalResponse])

    const restoreFinalHints = useCallback(async (current: OSIVaultSessionResponse, phase: OSIVaultFinalPhase, isCurrent: () => boolean) => {
        if (current.attemptId == null || current.completed || current.status !== 'IN_PROGRESS') return
        const progress = current.finalVault.phases.find(p => p.phase === phase)
        if (!progress?.accessible || progress.completed) return
        const hints: OSIVaultFinalHintResponse[] = []
        for (let level = 1; level <= Math.min(3, progress.hintsUsed); level++) {
            if (!isCurrent()) return
            const result = await osivaultApi.revealFinalHint(phase, { attemptId: current.attemptId, revision: current.revision, level: level as OSIVaultHintLevel })
            if (!isCurrent()) return
            validateFinalResponse(current.attemptId, current.revision, result.session)
            if (!result.alreadyRevealed || result.phaseId !== phase || result.level !== level) throw new Error('Final Hint không đồng bộ.')
            hints.push(result)
        }
        if (isCurrent()) setFinalHintCache(previous => ({ ...previous, [phase]: hints }))
    }, [validateFinalResponse])

    const hydrateFinalVault = useCallback(async (current: OSIVaultSessionResponse, isCurrent: () => boolean) => {
        if (!isCurrent() || !current.finalVault.unlocked) return
        await fetchFinalArtifacts(current, isCurrent)
        const phase = current.finalVault.currentPhase
        if (phase && !current.completed && isCurrent()) {
            await fetchFinalContent(current, phase, isCurrent)
            await restoreFinalHints(current, phase, isCurrent)
        }
    }, [fetchFinalArtifacts, fetchFinalContent, restoreFinalHints])

    const synchronizeFinalSession = useCallback(async (attemptId: number, revision: number, isCurrent: () => boolean) => {
        const updated = await osivaultApi.getSession()
        if (!isCurrent()) return null
        if (!updated) throw new Error('Không thể đồng bộ Final Vault.')
        validateFinalResponse(attemptId, revision, updated)
        validateFinalResponse(attemptId, revision, updated.finalVault)
        applySession(updated)
        await loadCollections(attemptId, revision, isCurrent)
        await fetchFinalArtifacts(updated, isCurrent)
        return isCurrent() ? updated : null
    }, [applySession, validateFinalResponse, loadCollections, fetchFinalArtifacts])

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
            clearFinalState()

            if (
                !nextSession ||
                nextSession.attemptId == null
            ) {
                setActiveTab('INVESTIGATION')
                return
            }

            await loadCollections(
                nextSession.attemptId,
                nextSession.revision,
                isCurrent,
            )

            if (!isCurrent()) return

            if (
                nextSession.currentMissionId &&
                !nextSession.completed
            ) {

                setActiveTab('INVESTIGATION')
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
            } else if (nextSession.finalVault.unlocked && isCurrent()) {
                setActiveTab('FINAL_VAULT')
                await hydrateFinalVault(nextSession, isCurrent)
            }
        },

        [
            applySession,
            clearFinalState,
            hydrateFinalVault,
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

    // Final Vault public actions
    const loadFinalStatus = useCallback(async () => {
        await runAction('FINAL_STATUS', async isCurrent => {
            const current = sessionRef.current
            if (current?.attemptId == null) return
            const result = await osivaultApi.getFinalStatus(current.attemptId)
            if (!isCurrent()) return
            validateFinalResponse(current.attemptId, current.revision, result)
            applySession({ ...current, finalVault: result })
        })
    }, [runAction, validateFinalResponse, applySession])

    const loadFinalContent = useCallback(async (phase?: OSIVaultFinalPhase) => {
        await runAction('FINAL_CONTENT', async isCurrent => {
            const current = sessionRef.current
            const target = phase ?? current?.finalVault.currentPhase
            if (!current || !target) return
            setActiveTab('FINAL_VAULT')
            setFinalContent(null)
            setFinalAnswer(createEmptyAnswer())
            setFinalSubmissionResult(null)
            await fetchFinalContent(current, target, isCurrent)
            await restoreFinalHints(current, target, isCurrent)
        })
    }, [runAction, fetchFinalContent, restoreFinalHints])

    const loadFinalArtifacts = useCallback(async () => {
        await runAction('FINAL_ARTIFACTS', async isCurrent => {
            const current = sessionRef.current
            if (current) await fetchFinalArtifacts(current, isCurrent)
        })
    }, [runAction, fetchFinalArtifacts])

    const openFinalVault = useCallback(async () => {
        await runAction('FINAL_CONTENT', async isCurrent => {
            const current = sessionRef.current
            if (!current?.finalVault.unlocked) return
            setActiveTab('FINAL_VAULT')
            await hydrateFinalVault(current, isCurrent)
        })
    }, [runAction, hydrateFinalVault])

    const submitFinalPhase = useCallback(async () => {
        if (!canSubmitFinalPhase) return
        await runAction('FINAL_SUBMIT', async isCurrent => {
            const current = sessionRef.current
            const phase = current?.finalVault.currentPhase
            if (current?.attemptId == null || !phase || finalContent?.phase !== phase || finalContent.revision !== current.revision) return
            const result = await osivaultApi.submitFinalPhase(phase, { attemptId: current.attemptId, revision: current.revision, answer: finalAnswer })
            if (!isCurrent()) return
            validateFinalResponse(current.attemptId, current.revision + 1, result)
            if (result.phase !== phase) throw new Error('Final Phase không khớp.')
            const updated = await synchronizeFinalSession(result.attemptId, result.revision, isCurrent)
            if (!updated) return
            setFinalSubmissionResult(result)
            if (result.correct) {
                setFinalAnswer(createEmptyAnswer())
                setFinalContent(null)
            }
            const next = updated.finalVault.currentPhase
            if (next) await fetchFinalContent(updated, next, isCurrent)
        })
    }, [canSubmitFinalPhase, runAction, finalContent, finalAnswer, validateFinalResponse, synchronizeFinalSession, fetchFinalContent])

    const revealFinalHint = useCallback(async (level: OSIVaultHintLevel) => {
        await runAction('FINAL_HINT', async isCurrent => {
            const current = sessionRef.current
            const phase = current?.finalVault.currentPhase
            if (current?.attemptId == null || !phase || current.completed || current.status !== 'IN_PROGRESS') return
            const progress = current.finalVault.phases.find(p => p.phase === phase)
            if (!progress?.accessible || progress.completed || level > progress.maxHints || level > progress.hintsUsed + 1) return
            const result = await osivaultApi.revealFinalHint(phase, { attemptId: current.attemptId, revision: current.revision, level })
            if (!isCurrent()) return
            const revision = current.revision + (result.alreadyRevealed ? 0 : 1)
            validateFinalResponse(current.attemptId, revision, result.session)
            if (result.phaseId !== phase || result.level !== level) throw new Error('Final Hint không khớp.')
            applySession(result.session)
            setFinalHintCache(previous => ({ ...previous, [phase]: [...(previous[phase] ?? []).filter(h => h.level !== level), result].sort((a, b) => a.level - b.level) }))
            await loadCollections(current.attemptId, revision, isCurrent)
            await fetchFinalArtifacts(result.session, isCurrent)
            await fetchFinalContent(result.session, phase, isCurrent)
        })
    }, [runAction, validateFinalResponse, applySession, loadCollections, fetchFinalArtifacts, fetchFinalContent])

    const issueFinalFlag = useCallback(async () => {
        if (!canIssueFinalFlag) return
        await runAction('FINAL_FLAG_ISSUE', async isCurrent => {
            const current = sessionRef.current
            if (current?.attemptId == null || !current.finalVault.vaultAuthorized || current.completed) return
            const result = await osivaultApi.issueFinalFlag({ attemptId: current.attemptId, revision: current.revision })
            if (!isCurrent()) return
            validateFinalResponse(current.attemptId, current.revision + (result.alreadyIssued ? 0 : 1), result)
            const updated = await synchronizeFinalSession(result.attemptId, result.revision, isCurrent)
            if (!updated) return
            if (!updated.finalVault.finalFlagIssued) throw new Error('Final Flag không đồng bộ.')
            setFinalFlag(result)
        })
    }, [canIssueFinalFlag, runAction, validateFinalResponse, synchronizeFinalSession])

    const submitFinalFlag = useCallback(async () => {
        if (!canSubmitFinalFlag) return
        await runAction('FINAL_FLAG_SUBMIT', async isCurrent => {
            const current = sessionRef.current
            if (current?.attemptId == null || !current.finalVault.finalFlagIssued || current.completed) return
            const result = await osivaultApi.submitFinalFlag({ attemptId: current.attemptId, revision: current.revision, flag: finalFlagInput })
            if (!isCurrent()) return
            validateFinalResponse(current.attemptId, current.revision + (result.correct ? 1 : 0), result)
            const updated = await synchronizeFinalSession(result.attemptId, result.revision, isCurrent)
            if (!updated) return
            if (updated.completed !== result.completed) throw new Error('Trạng thái hoàn thành không đồng bộ.')
            setFinalFlagSubmissionResult(result)
            if (result.correct) {
                setFinalFlag(null)
                setFinalFlagInput('')
                setFinalContent(null)
                setFinalAnswer(createEmptyAnswer())
            }
        })
    }, [canSubmitFinalFlag, runAction, finalFlagInput, validateFinalResponse, synchronizeFinalSession])

    const resetFinalAnswer = useCallback(() => {
        if (!busyRef.current) {
            setFinalAnswer(createEmptyAnswer())
            setFinalSubmissionResult(null)
        }
    }, [])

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

                await openFinalVault()
            }
        },

        [selectMission, openFinalVault],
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
        finalVault,
        currentFinalPhase,
        selectedFinalPhase,
        finalContent,
        finalAnswer,
        setFinalAnswer,
        finalSubmissionResult,
        finalArtifacts,
        revealedFinalHints,
        finalFlag,
        finalFlagInput,
        setFinalFlagInput,
        finalFlagSubmissionResult,
        canSubmitFinalPhase,
        canRevealFinalHint,
        canIssueFinalFlag,
        canSubmitFinalFlag,
        openFinalVault,
        loadFinalStatus,
        loadFinalContent,
        loadFinalArtifacts,
        submitFinalPhase,
        revealFinalHint,
        resetFinalAnswer,
        issueFinalFlag,
        submitFinalFlag,
    }
}

export default useOSIVaultSession
