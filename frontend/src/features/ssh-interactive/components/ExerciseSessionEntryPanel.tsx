import { useEffect, useRef, useState } from 'react'

import { Link } from 'react-router'

import { isAxiosError } from 'axios'

import {
    ArrowRight,
    Clock,
    History,
    LoaderCircle,
    RefreshCw,
    ShieldCheck,
} from 'lucide-react'

import {
    createSshSession,
    getSshExerciseSessions,
} from '../sshInteractiveService'

import type {
    SshSession,
    SshSessionStatus,
} from '../sshInteractive.types'

interface ExerciseSessionEntryPanelProps {
    exerciseId: number
    enabled?: boolean
    allowCreate?: boolean
}

type DiscoveryState =
    | {
        requestKey: string
        status: 'AVAILABLE'
        sessions: SshSession[]
    }
    | {
        requestKey: string
        status: 'ERROR'
        message: string
    }

const statusStyles: Record<SshSessionStatus, string> = {
    CREATED: 'bg-slate-100 text-slate-700',
    READY: 'bg-blue-100 text-blue-700',
    RUNNING: 'bg-emerald-100 text-emerald-700',
    FINISHED: 'bg-indigo-100 text-indigo-700',
    CANCELLED: 'bg-red-100 text-red-700',
}

function formatTimestamp(value: string | null): string {
    if (!value) return 'Not available'

    const timestamp = new Date(value)

    if (!Number.isFinite(timestamp.getTime())) {
        return 'Not available'
    }

    return timestamp.toLocaleString()
}

function isActive(session: SshSession): boolean {
    return (
        session.status === 'CREATED' ||
        session.status === 'READY' ||
        session.status === 'RUNNING'
    )
}

function discoveryError(cause: unknown): string {
    if (isAxiosError(cause)) {
        const status = cause.response?.status

        if (status === 401) {
            return 'Authentication is required.'
        }

        if (status === 403) {
            return 'You do not have access to these sessions.'
        }

        if (status === 404) {
            return 'Interactive sessions are unavailable for this exercise.'
        }
    }

    return 'Unable to load interactive sessions. Please try again.'
}

export default function ExerciseSessionEntryPanel({
    exerciseId,
    enabled = true,
    allowCreate = false,
}: ExerciseSessionEntryPanelProps) {
    const allowed =
        enabled &&
        Number.isSafeInteger(exerciseId) &&
        exerciseId > 0

    const creationLock = useRef(false)

    const [creating, setCreating] = useState(false)
    const [creationError, setCreationError] = useState('')
    const [creationNotice, setCreationNotice] = useState('')

    const [refreshVersion, setRefreshVersion] = useState(0)

    const [state, setState] =
        useState<DiscoveryState | null>(null)

    const requestKey =
        `${exerciseId}:${refreshVersion}:${allowed}`

    useEffect(() => {
        if (!allowed) return

        let disposed = false

        const controller = new AbortController()

        async function loadSessions() {
            try {
                const sessions = await getSshExerciseSessions(
                    exerciseId,
                    controller.signal,
                )

                if (disposed || controller.signal.aborted) {
                    return
                }

                if (
                    sessions.some(
                        session =>
                            session.exerciseId !== exerciseId ||
                            session.simulated !== true,
                    )
                ) {
                    throw new Error('Invalid session scope.')
                }

                setState({
                    requestKey,
                    status: 'AVAILABLE',
                    sessions,
                })
            } catch (cause) {
                if (disposed || controller.signal.aborted) {
                    return
                }

                setState({
                    requestKey,
                    status: 'ERROR',
                    message: discoveryError(cause),
                })
            }
        }

        void loadSessions()

        return () => {
            disposed = true
            controller.abort()
        }
    }, [allowed, exerciseId, requestKey])

    if (!allowed) return null

    const current =
        state?.requestKey === requestKey
            ? state
            : null

    const loading = current === null

    const sessions =
        current?.status === 'AVAILABLE'
            ? current.sessions
            : []

    const activeSessions = sessions.filter(isActive)

    const historicalSessions = sessions.filter(
        session => !isActive(session),
    )

    const finishedCount = sessions.filter(
        session => session.status === 'FINISHED',
    ).length

    const refresh = () => {
        setRefreshVersion(value => value + 1)
    }

    const canCreate =
        allowed &&
        allowCreate &&
        !creating &&
        current?.status === 'AVAILABLE' &&
        activeSessions.length === 0 &&
        sessions.every(
            session => session.accessRole === 'MANAGER',
        )

    async function handleCreate() {
        if (!canCreate || creationLock.current) {
            return
        }

        if (
            !window.confirm(
                'Create a new 20-minute simulated training session?',
            )
        ) {
            return
        }

        creationLock.current = true
        setCreating(true)
        setCreationError('')
        setCreationNotice('')

        try {
            const created = await createSshSession(exerciseId)

            if (
                created.exerciseId !== exerciseId ||
                created.accessRole !== 'MANAGER' ||
                created.simulated !== true ||
                created.status !== 'CREATED'
            ) {
                throw new Error('Unexpected created session scope.')
            }

            setCreationNotice(
                'Session created. Select Open Workspace to continue.',
            )
        } catch (cause) {
            const status = isAxiosError(cause)
                ? cause.response?.status
                : undefined

            switch (status) {
                case 401:
                    setCreationError(
                        'Authentication expired. Please sign in again.',
                    )
                    break

                case 403:
                    setCreationError(
                        'You are not authorized to create this session.',
                    )
                    break

                case 404:
                    setCreationError(
                        'Interactive session creation is unavailable.',
                    )
                    break

                case 409:
                    setCreationError(
                        'An active session exists or the exercise state has changed.',
                    )
                    break

                default:
                    setCreationError(
                        'Creation could not be confirmed. Review the refreshed session list before retrying.',
                    )
            }
        } finally {
            refresh()
            creationLock.current = false
            setCreating(false)
        }
    }

    function renderSession(session: SshSession) {
        const terminal =
            session.status === 'FINISHED' ||
            session.status === 'CANCELLED'

        const sessionUrl =
            `/ssh-interactive/sessions/${encodeURIComponent(
                session.sessionId.toLowerCase(),
            )}`

        return (
            <article
                key={session.sessionId}
                className="rounded-xl border border-slate-200 bg-white p-4"
            >
                <div className="flex flex-wrap items-start justify-between gap-3">
                    <div className="min-w-0">
                        <h4 className="font-semibold text-slate-800">
                            Interactive Session
                        </h4>

                        <p className="mt-1 break-all font-mono text-xs text-slate-500">
                            {session.sessionId}
                        </p>
                    </div>

                    <span
                        className={`rounded-full px-3 py-1 text-xs font-semibold ${statusStyles[session.status]}`}
                    >
                        {session.status}
                    </span>
                </div>

                <dl className="mt-4 grid grid-cols-2 gap-3 text-sm sm:grid-cols-3">
                    <div>
                        <dt className="text-xs text-slate-500">
                            Access role
                        </dt>
                        <dd className="mt-1 font-medium text-slate-800">
                            {session.accessRole}
                        </dd>
                    </div>

                    <div>
                        <dt className="text-xs text-slate-500">
                            Duration
                        </dt>
                        <dd className="mt-1 font-medium text-slate-800">
                            {session.durationSeconds / 60} min
                        </dd>
                    </div>

                    <div>
                        <dt className="text-xs text-slate-500">
                            Revision
                        </dt>
                        <dd className="mt-1 font-medium text-slate-800">
                            {session.revision}
                        </dd>
                    </div>

                    <div>
                        <dt className="text-xs text-slate-500">
                            Started at
                        </dt>
                        <dd className="mt-1 text-slate-700">
                            {formatTimestamp(session.startedAt)}
                        </dd>
                    </div>

                    <div>
                        <dt className="text-xs text-slate-500">
                            Deadline
                        </dt>
                        <dd className="mt-1 text-slate-700">
                            {formatTimestamp(session.deadlineAt)}
                        </dd>
                    </div>

                    <div>
                        <dt className="text-xs text-slate-500">
                            Finished at
                        </dt>
                        <dd className="mt-1 text-slate-700">
                            {formatTimestamp(session.finishedAt)}
                        </dd>
                    </div>
                </dl>

                <div className="mt-4 flex flex-wrap items-center justify-between gap-3 border-t border-slate-100 pt-4">
                    <span className="text-xs text-slate-500">
                        Simulated training session
                    </span>

                    <Link
                        to={sessionUrl}
                        className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white hover:bg-blue-700"
                    >
                        {terminal
                            ? 'View Session'
                            : 'Open Workspace'}

                        <ArrowRight size={16} />
                    </Link>
                </div>
            </article>
        )
    }

    return (
        <section
            aria-busy={loading}
            className="space-y-5 rounded-2xl border border-slate-200 bg-white p-5"
        >
            {allowCreate && (
                <div className="space-y-3 rounded-xl border border-blue-200 bg-blue-50 p-4">
                    <div className="flex flex-wrap items-center justify-between gap-3">
                        <div>
                            <h4 className="font-semibold text-slate-900">
                                Create Interactive Session
                            </h4>

                            <p className="mt-1 text-xs text-slate-600">
                                Create a 20-minute simulated training session.
                            </p>
                        </div>

                        <button
                            type="button"
                            disabled={!canCreate}
                            onClick={() => void handleCreate()}
                            className="flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white disabled:cursor-not-allowed disabled:opacity-40"
                        >
                            {creating && (
                                <LoaderCircle
                                    size={16}
                                    className="animate-spin"
                                />
                            )}

                            {creating
                                ? 'Creating...'
                                : 'Create Session'}
                        </button>
                    </div>

                    {activeSessions.length > 0 && (
                        <p className="text-xs text-slate-600">
                            An active session already exists.
                            Open or complete that session first.
                        </p>
                    )}

                    {creationError && (
                        <p
                            role="alert"
                            className="text-sm text-red-700"
                        >
                            {creationError}
                        </p>
                    )}

                    {creationNotice && (
                        <p
                            role="status"
                            className="text-sm text-emerald-700"
                        >
                            {creationNotice}
                        </p>
                    )}
                </div>
            )}

            <header className="flex flex-wrap items-center justify-between gap-3">
                <div className="flex items-center gap-3">
                    <div className="rounded-xl bg-blue-50 p-3 text-blue-600">
                        <ShieldCheck size={24} />
                    </div>

                    <div>
                        <h2 className="text-lg font-bold text-slate-800">
                            SSH Interactive Exercise
                        </h2>

                        <p className="text-sm text-slate-500">
                            Simulated Training Environment
                        </p>
                    </div>
                </div>

                <button
                    type="button"
                    onClick={refresh}
                    disabled={loading}
                    className="inline-flex items-center gap-2 rounded-lg border border-slate-200 px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
                >
                    <RefreshCw size={16} />
                    Refresh
                </button>
            </header>

            {loading && (
                <div
                    role="status"
                    className="flex items-center justify-center gap-2 rounded-xl bg-slate-50 p-8 text-sm text-slate-500"
                >
                    <LoaderCircle
                        size={20}
                        className="animate-spin"
                    />

                    Loading interactive sessions...
                </div>
            )}

            {current?.status === 'ERROR' && (
                <div
                    role="alert"
                    className="rounded-xl border border-red-200 bg-red-50 p-4"
                >
                    <p className="font-medium text-red-800">
                        Session discovery unavailable
                    </p>

                    <p className="mt-1 text-sm text-red-700">
                        {current.message}
                    </p>

                    <button
                        type="button"
                        onClick={refresh}
                        className="mt-3 text-sm font-semibold text-red-800 underline"
                    >
                        Try again
                    </button>
                </div>
            )}

            {current?.status === 'AVAILABLE' && (
                <>
                    <div className="grid grid-cols-3 gap-3">
                        {[
                            {
                                label: 'Total sessions',
                                value: sessions.length,
                            },
                            {
                                label: 'Active',
                                value: activeSessions.length,
                            },
                            {
                                label: 'Finished',
                                value: finishedCount,
                            },
                        ].map(item => (
                            <div
                                key={item.label}
                                className="rounded-xl border border-slate-200 bg-slate-50 p-3"
                            >
                                <p className="text-xs text-slate-500">
                                    {item.label}
                                </p>

                                <p className="mt-1 text-2xl font-bold text-slate-800">
                                    {item.value}
                                </p>
                            </div>
                        ))}
                    </div>

                    {sessions.length === 0 && (
                        <div className="rounded-xl border border-dashed border-slate-300 p-8 text-center">
                            <History
                                size={28}
                                className="mx-auto text-slate-400"
                            />

                            <p className="mt-3 font-medium text-slate-700">
                                No interactive sessions
                            </p>

                            <p className="mt-1 text-sm text-slate-500">
                                No sessions are currently available for this exercise.
                            </p>
                        </div>
                    )}

                    {activeSessions.length > 0 && (
                        <div className="space-y-3">
                            <h3 className="flex items-center gap-2 font-semibold text-slate-800">
                                <Clock size={18} />
                                Active Sessions
                            </h3>

                            {activeSessions.map(renderSession)}
                        </div>
                    )}

                    {historicalSessions.length > 0 && (
                        <div className="space-y-3">
                            <h3 className="flex items-center gap-2 font-semibold text-slate-800">
                                <History size={18} />
                                Session History
                            </h3>

                            {historicalSessions.map(renderSession)}
                        </div>
                    )}

                    <p className="text-xs text-slate-500">
                        Session status reflects the latest loaded
                        server response. Workspace access is
                        verified by the backend.
                    </p>
                </>
            )}
        </section>
    )
}
