import {
    useCallback,
    useEffect,
    useRef,
    useState,
} from 'react'

import { isAxiosError } from 'axios'

import { tlsvaultService } from '../tlsvaultService'

import type {
    Workspace,
    Session,
    MissionId,
    MissionAnswer,
    AttemptRequest,
    SubmissionResponse,
} from '../tlsvault.types'

function errorMessage(error: unknown): string {
    if (isAxiosError(error)) {
        const message = error.response?.data?.message

        if (typeof message === 'string') {
            return message
        }
    }

    return error instanceof Error
        ? error.message
        : 'Unable to complete the request.'
}

export function useTLSVaultSession() {
    const [workspace, setWorkspace] =
        useState<Workspace | null>(null)

    const [session, setSession] =
        useState<Session | null>(null)

    const [busy, setBusy] = useState(false)
    const [loading, setLoading] = useState(true)

    const [error, setError] =
        useState<string | null>(null)

    const [feedback, setFeedback] =
        useState<SubmissionResponse | null>(null)

    const pending = useRef(false)
    const mounted = useRef(false)
    const loadVersion = useRef(0)

    const reload = useCallback(async () => {
        if (pending.current) return

        const version = ++loadVersion.current

        setLoading(true)
        setError(null)

        try {
            const [nextWorkspace, nextSession] =
                await Promise.all([
                    tlsvaultService.getWorkspace(),
                    tlsvaultService.getSession(),
                ])

            if (
                mounted.current &&
                version === loadVersion.current
            ) {
                setWorkspace(nextWorkspace)
                setSession(nextSession)
                setFeedback(null)
            }
        } catch (cause) {
            if (
                mounted.current &&
                version === loadVersion.current
            ) {
                setError(errorMessage(cause))
            }
        } finally {
            if (
                mounted.current &&
                version === loadVersion.current
            ) {
                setLoading(false)
            }
        }
    }, [])

    useEffect(() => {
        mounted.current = true
        void reload()

        return () => {
            mounted.current = false
            loadVersion.current++
        }
    }, [reload])

    function attemptRequest(): AttemptRequest {
        if (
            session?.attemptId == null ||
            session.revision == null
        ) {
            throw new Error(
                'Start a TLSVault session first.',
            )
        }

        return {
            attemptId: session.attemptId,
            revision: session.revision,
        }
    }

    async function execute(
        operation: () => Promise<Session>,
    ) {
        if (pending.current || loading) return

        pending.current = true
        setBusy(true)
        setError(null)
        setFeedback(null)

        try {
            const next = await operation()

            if (mounted.current) {
                setSession(next)
            }
        } catch (cause) {
            if (mounted.current) {
                setError(errorMessage(cause))
            }
        } finally {
            pending.current = false

            if (mounted.current) {
                setBusy(false)
            }
        }
    }

    function start() {
        return execute(() =>
            tlsvaultService.start(),
        )
    }

    function reset() {
        return execute(() =>
            tlsvaultService.reset(attemptRequest()),
        )
    }

    function hint(mission: MissionId, level: number) {
        return execute(() =>
            tlsvaultService.hint(mission, {
                ...attemptRequest(),
                level,
            }),
        )
    }

    function submit(
        mission: MissionId,
        answer: MissionAnswer,
    ) {
        return execute(async () => {
            const result =
                await tlsvaultService.submit(
                    mission,
                    {
                        ...attemptRequest(),
                        answer,
                    },
                )

            if (mounted.current) {
                setFeedback(result)
            }

            return result.session
        })
    }

    return {
        workspace,
        session,
        loading,
        busy,
        error,
        feedback,
        reload,
        start,
        reset,
        hint,
        submit,
    }
}
