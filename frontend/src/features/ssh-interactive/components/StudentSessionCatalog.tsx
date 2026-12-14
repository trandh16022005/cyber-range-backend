import { useEffect, useState } from 'react'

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

import { useAuth } from '../../auth/AuthContext'

import { getSshMySessions } from '../sshInteractiveService'

import type {
    SshSession,
    SshSessionStatus,
    SshParticipantRole,
    SshStudentExerciseSessions,
} from '../sshInteractive.types'

// ==========================================
// CATALOG STATE
// ==========================================

type CatalogState =
    | {
        version: number
        status: 'AVAILABLE'
        exercises: SshStudentExerciseSessions[]
    }
    | {
        version: number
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

const roleStyles: Record<SshParticipantRole, string> = {
    RED: 'bg-red-100 text-red-700',
    BLUE: 'bg-blue-100 text-blue-700',
    WHITE: 'bg-slate-100 text-slate-700',
}

const roleLabels: Record<SshParticipantRole, string> = {
    RED: 'RED TEAM',
    BLUE: 'BLUE TEAM',
    WHITE: 'WHITE TEAM',
}

// ==========================================
// DISPLAY HELPERS
// ==========================================

function isActive(session: SshSession): boolean {
    return (
        session.status === 'CREATED' ||
        session.status === 'READY' ||
        session.status === 'RUNNING'
    )
}

function formatTimestamp(value: string | null): string {
    if (value === null) {
        return 'Not available'
    }

    const timestamp = new Date(value)

    return Number.isFinite(timestamp.getTime())
        ? timestamp.toLocaleString('vi-VN')
        : 'Not available'
}

function catalogError(cause: unknown): string {

    if (isAxiosError(cause)) {

        switch (cause.response?.status) {

            case 401:
                return 'Authentication expired. Please sign in again.'

            case 403:
                return 'You are not authorized to access these sessions.'

            case 404:
                return 'Interactive session discovery is currently unavailable.'
        }
    }

    return 'Unable to load interactive sessions. Please try again.'
}

// ==========================================
// AUTHENTICATION BOUNDARY
// ==========================================

export default function StudentSessionCatalog() {

    const { token, role } = useAuth()

    if (!token || role !== 'STUDENT') {
        return null
    }

    return <StudentSessionCatalogContent key={token} />
}

// ==========================================
// CATALOG CONTENT
// ==========================================

function StudentSessionCatalogContent() {

    const [refreshVersion, setRefreshVersion] =
        useState(0)

    const [state, setState] =
        useState<CatalogState | null>(null)

    useEffect(() => {

        const controller = new AbortController()

        let disposed = false

        async function loadCatalog() {

            try {

                const exercises = await getSshMySessions(
                    controller.signal,
                )

                if (disposed || controller.signal.aborted) {
                    return
                }

                setState({
                    version: refreshVersion,
                    status: 'AVAILABLE',
                    exercises,
                })

            } catch (cause) {

                if (disposed || controller.signal.aborted) {
                    return
                }

                setState({
                    version: refreshVersion,
                    status: 'ERROR',
                    message: catalogError(cause),
                })
            }
        }

        void loadCatalog()

        return () => {
            disposed = true
            controller.abort()
        }

    }, [refreshVersion])

    const current =
        state?.version === refreshVersion
            ? state
            : null

    const loading = current === null

    const exercises =
        current?.status === 'AVAILABLE'
            ? current.exercises
            : []

    const allSessions = exercises.flatMap(
        exercise => exercise.sessions,
    )

    const activeCount = allSessions.filter(
        isActive,
    ).length

    const historicalCount =
        allSessions.length - activeCount

    const refresh = () => {
        setRefreshVersion(value => value + 1)
    }

    return (
        <section
            aria-label="SSH Interactive Sessions"
            aria-busy={loading}
            className="min-w-0 space-y-5 rounded-2xl border border-slate-200 bg-white p-5"
        >
            <header className="flex flex-wrap items-start justify-between gap-4">
                <div className="flex min-w-0 items-start gap-3">
                    <div className="rounded-xl bg-blue-50 p-3 text-blue-700">
                        <ShieldCheck size={24} />
                    </div>

                    <div className="min-w-0">
                        <h2 className="text-lg font-semibold text-slate-900">
                            SSH Interactive Sessions
                        </h2>

                        <p className="mt-1 text-sm text-slate-500">
                            Authorized simulated training sessions assigned to you.
                        </p>
                    </div>
                </div>

                <button
                    type="button"
                    disabled={loading}
                    onClick={refresh}
                    className="inline-flex items-center gap-2 rounded-lg border border-slate-200 px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
                >
                    <RefreshCw
                        size={16}
                        className={loading ? 'animate-spin' : ''}
                    />

                    Refresh
                </button>
            </header>

            {loading && (
                <div
                    role="status"
                    className="flex items-center justify-center gap-3 rounded-xl border border-dashed border-slate-200 py-10 text-sm text-slate-500"
                >
                    <LoaderCircle
                        size={20}
                        className="animate-spin"
                    />

                    Loading assigned sessions...
                </div>
            )}

            {current?.status === 'ERROR' && (
                <div
                    role="alert"
                    className="space-y-3 rounded-xl border border-red-200 bg-red-50 p-4"
                >
                    <p className="text-sm text-red-700">
                        {current.message}
                    </p>

                    <button
                        type="button"
                        onClick={refresh}
                        className="rounded-lg border border-red-200 bg-white px-3 py-2 text-sm font-medium text-red-700"
                    >
                        Try again
                    </button>
                </div>
            )}

            {current?.status === 'AVAILABLE' && (
                <>
                    <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
                        {[
                            {
                                label: 'Exercises',
                                value: exercises.length,
                            },
                            {
                                label: 'Active sessions',
                                value: activeCount,
                            },
                            {
                                label: 'Session history',
                                value: historicalCount,
                            },
                        ].map(item => (
                            <div
                                key={item.label}
                                className="rounded-xl border border-slate-200 bg-slate-50 p-4"
                            >
                                <p className="text-xs font-medium text-slate-500">
                                    {item.label}
                                </p>

                                <p className="mt-2 text-2xl font-bold text-slate-900">
                                    {item.value}
                                </p>
                            </div>
                        ))}
                    </div>

                    {exercises.length === 0 ? (
                        <div className="rounded-xl border border-dashed border-slate-200 p-8 text-center">
                            <ShieldCheck
                                size={32}
                                className="mx-auto text-slate-400"
                            />

                            <h3 className="mt-3 font-semibold text-slate-800">
                                No assigned interactive sessions
                            </h3>

                            <p className="mt-2 text-sm text-slate-500">
                                Sessions will appear here when they are available
                                for your assigned exercises.
                            </p>
                        </div>
                    ) : (
                        <div className="space-y-4">
                            {exercises.map(exercise => (
                                <ExerciseSessionGroup
                                    key={exercise.exerciseId}
                                    exercise={exercise}
                                />
                            ))}
                        </div>
                    )}

                    <p className="text-xs text-slate-500">
                        Session status reflects the latest loaded server
                        response. Workspace access is verified by the backend.
                    </p>
                </>
            )}
        </section>
    )
}

// ==========================================
// EXERCISE GROUP
// ==========================================

function ExerciseSessionGroup({
    exercise,
}: {
    exercise: SshStudentExerciseSessions
}) {

    const activeSessions =
        exercise.sessions.filter(isActive)

    const historicalSessions =
        exercise.sessions.filter(
            session => !isActive(session),
        )

    return (
        <article className="min-w-0 space-y-5 rounded-xl border border-slate-200 p-4">
            <header className="flex flex-wrap items-start justify-between gap-3">
                <div className="min-w-0">
                    <h3 className="break-words font-semibold text-slate-900">
                        {exercise.exerciseName}
                    </h3>

                    <p className="mt-1 text-xs text-slate-500">
                        Exercise #{exercise.exerciseId}
                    </p>
                </div>

                <span
                    className={`rounded-full px-3 py-1 text-xs font-semibold ${roleStyles[exercise.accessRole]}`}
                >
                    {roleLabels[exercise.accessRole]}
                </span>
            </header>

            {activeSessions.length > 0 && (
                <section className="space-y-3">
                    <h4 className="flex items-center gap-2 text-sm font-semibold text-slate-700">
                        <Clock size={16} />

                        Active sessions ({activeSessions.length})
                    </h4>

                    <div className="grid grid-cols-1 gap-3 xl:grid-cols-2">
                        {activeSessions.map(session => (
                            <StudentSessionCard
                                key={session.sessionId}
                                session={session}
                            />
                        ))}
                    </div>
                </section>
            )}

            {historicalSessions.length > 0 && (
                <section className="space-y-3">
                    <h4 className="flex items-center gap-2 text-sm font-semibold text-slate-700">
                        <History size={16} />

                        Session history ({historicalSessions.length})
                    </h4>

                    <div className="grid grid-cols-1 gap-3 xl:grid-cols-2">
                        {historicalSessions.map(session => (
                            <StudentSessionCard
                                key={session.sessionId}
                                session={session}
                            />
                        ))}
                    </div>
                </section>
            )}
        </article>
    )
}

// ==========================================
// READ-ONLY SESSION CARD
// ==========================================

function StudentSessionCard({
    session,
}: {
    session: SshSession
}) {

    const terminal =
        session.status === 'FINISHED' ||
        session.status === 'CANCELLED'

    const sessionUrl =
        `/ssh-interactive/sessions/${encodeURIComponent(
            session.sessionId.toLowerCase(),
        )}`

    return (
        <article className="min-w-0 space-y-4 rounded-xl border border-slate-200 bg-white p-4">
            <div className="flex flex-wrap items-start justify-between gap-3">
                <div className="min-w-0">
                    <h5 className="font-semibold text-slate-800">
                        Interactive Session
                    </h5>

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

            <dl className="grid grid-cols-1 gap-3 text-sm sm:grid-cols-2">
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
                        Access role
                    </dt>

                    <dd className="mt-1 font-medium text-slate-800">
                        {session.accessRole}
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

                {terminal && (
                    <div>
                        <dt className="text-xs text-slate-500">
                            Finished at
                        </dt>

                        <dd className="mt-1 text-slate-700">
                            {formatTimestamp(session.finishedAt)}
                        </dd>
                    </div>
                )}
            </dl>

            <div className="flex flex-wrap items-center justify-between gap-3 border-t border-slate-100 pt-4">
                <span className="text-xs text-slate-500">
                    Simulated training session
                </span>

                <Link
                    to={sessionUrl}
                    className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2 text-sm font-medium text-white hover:bg-blue-700"
                >
                    {terminal ? 'View Session' : 'Open Workspace'}

                    <ArrowRight size={16} />
                </Link>
            </div>
        </article>
    )
}
