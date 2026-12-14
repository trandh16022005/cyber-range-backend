import { useEffect, useState } from 'react'

import { isAxiosError } from 'axios'

import {
    Clock,
    Database,
    Eye,
    LoaderCircle,
    Lock,
    RefreshCw,
    ShieldCheck,
} from 'lucide-react'

import { getSshWhiteWorkspace } from '../sshInteractiveService'
import WhiteProgressPanel from '../components/WhiteProgressPanel'

import type {
    SshSession,
    SshWhiteWorkspace,
    SshObservationStatistics,
} from '../sshInteractive.types'

interface Props {
    session: SshSession
}

type WorkspaceState =
    | {
        key: string
        status: 'AVAILABLE'
        workspace: SshWhiteWorkspace
        synchronizedAt: number
    }
    | {
        key: string
        status: 'ERROR'
        message: string
    }

const numberFormat = new Intl.NumberFormat('vi-VN')

const dateFormat = new Intl.DateTimeFormat('vi-VN', {
    dateStyle: 'medium',
    timeStyle: 'medium',
})

function formatTimestamp(value: string | null): string {
    if (value === null) {
        return 'Not available'
    }

    const timestamp = Date.parse(value)

    return Number.isFinite(timestamp)
        ? dateFormat.format(timestamp)
        : 'Unavailable'
}

function formatCountdown(milliseconds: number): string {
    const seconds = Math.max(
        0,
        Math.ceil(milliseconds / 1000),
    )

    const minutes = Math.floor(seconds / 60)

    return [
        String(minutes).padStart(2, '0'),
        String(seconds % 60).padStart(2, '0'),
    ].join(':')
}

function getErrorMessage(error: unknown): string {

    if (isAxiosError(error)) {

        switch (error.response?.status) {

            case 401:
                return 'Authentication expired. Please sign in again.'

            case 403:
                return 'WHITE workspace access is not permitted.'

            case 404:
                return 'The WHITE workspace is unavailable.'

            case 409:
                return 'The session state changed. Refresh to load the latest snapshot.'
        }
    }

    return 'Unable to load the WHITE workspace. Please refresh.'
}

function validateStatistics(
    statistics: SshObservationStatistics,
): void {

    const counts = [
        statistics.totalObservations,
        statistics.accepted,
        statistics.failed,
        statistics.disconnected,
        statistics.denied,
        statistics.distinctAccounts,
        statistics.distinctSources,
    ]

    if (
        counts.some(
            count =>
                !Number.isSafeInteger(count) ||
                count < 0,
        )
    ) {
        throw new Error('Invalid observation counters.')
    }

    const outcomeTotal =
        statistics.accepted +
        statistics.failed +
        statistics.disconnected +
        statistics.denied

    if (
        !Number.isSafeInteger(outcomeTotal) ||
        outcomeTotal !== statistics.totalObservations ||
        statistics.distinctAccounts >
            statistics.totalObservations ||
        statistics.distinctSources >
            statistics.totalObservations
    ) {
        throw new Error('Inconsistent observation statistics.')
    }

    const first = statistics.firstObservationAt
    const last = statistics.lastObservationAt

    if (statistics.totalObservations === 0) {

        if (first !== null || last !== null) {
            throw new Error('Invalid empty observation interval.')
        }

        return
    }

    if (
        typeof first !== 'string' ||
        typeof last !== 'string' ||
        !Number.isFinite(Date.parse(first)) ||
        !Number.isFinite(Date.parse(last)) ||
        Date.parse(first) > Date.parse(last)
    ) {
        throw new Error('Invalid observation interval.')
    }
}

function MetricCard({
    label,
    value,
}: {
    label: string
    value: number
}) {
    return (
        <div className="rounded-xl border border-slate-200 bg-white p-4">
            <p className="text-sm font-medium text-slate-500">
                {label}
            </p>

            <p className="mt-2 text-2xl font-bold tabular-nums text-slate-900">
                {numberFormat.format(value)}
            </p>
        </div>
    )
}

function ObservationOverview({
    statistics,
}: {
    statistics: SshObservationStatistics
}) {

    const outcomes = [
        {
            label: 'Accepted',
            value: statistics.accepted,
            color: 'bg-emerald-500',
        },
        {
            label: 'Failed',
            value: statistics.failed,
            color: 'bg-amber-500',
        },
        {
            label: 'Disconnected',
            value: statistics.disconnected,
            color: 'bg-slate-400',
        },
        {
            label: 'Denied',
            value: statistics.denied,
            color: 'bg-rose-500',
        },
    ]

    return (
        <section
            aria-labelledby="white-observation-title"
            className="space-y-4 rounded-2xl border border-slate-200 bg-white p-5"
        >
            <div>
                <h2
                    id="white-observation-title"
                    className="flex items-center gap-2 text-lg font-semibold text-slate-900"
                >
                    <Database size={20} />
                    Observation Overview
                </h2>

                <p className="mt-1 text-sm text-slate-500">
                    Aggregate statistics from simulated
                    session observations.
                </p>
            </div>

            <div className="grid gap-3 sm:grid-cols-3">
                <MetricCard
                    label="Total observations"
                    value={statistics.totalObservations}
                />

                <MetricCard
                    label="Distinct accounts"
                    value={statistics.distinctAccounts}
                />

                <MetricCard
                    label="Distinct sources"
                    value={statistics.distinctSources}
                />
            </div>

            {statistics.totalObservations === 0 ? (

                <div className="rounded-xl border border-dashed border-slate-300 p-6 text-center text-sm text-slate-500">
                    No observations are currently available.
                </div>

            ) : (

                <div className="space-y-4 rounded-xl bg-slate-50 p-4">

                    <h3 className="font-semibold text-slate-800">
                        Authentication outcomes
                    </h3>

                    {outcomes.map(outcome => {

                        const percentage =
                            outcome.value /
                            statistics.totalObservations *
                            100

                        return (
                            <div
                                key={outcome.label}
                                className="space-y-2"
                            >
                                <div className="flex flex-wrap items-center justify-between gap-2 text-sm">
                                    <span className="font-medium text-slate-700">
                                        {outcome.label}
                                    </span>

                                    <span className="tabular-nums text-slate-600">
                                        {numberFormat.format(outcome.value)}
                                        {' '}
                                        ({percentage.toFixed(1)}%)
                                    </span>
                                </div>

                                <div
                                    role="progressbar"
                                    aria-label={outcome.label}
                                    aria-valuemin={0}
                                    aria-valuemax={100}
                                    aria-valuenow={percentage}
                                    className="h-2 overflow-hidden rounded-full bg-slate-200"
                                >
                                    <div
                                        className={`h-full rounded-full ${outcome.color}`}
                                        style={{
                                            width: `${percentage}%`,
                                        }}
                                    />
                                </div>
                            </div>
                        )
                    })}

                    <p className="text-xs text-slate-500">
                        Authentication outcomes are descriptive
                        statistics, not incident classifications
                        or assessment scores.
                    </p>
                </div>
            )}

            <dl className="grid gap-3 text-sm sm:grid-cols-2">
                <div className="rounded-xl bg-slate-50 p-3">
                    <dt className="text-slate-500">
                        First observation
                    </dt>
                    <dd className="mt-1 font-medium text-slate-800">
                        {formatTimestamp(statistics.firstObservationAt)}
                    </dd>
                </div>

                <div className="rounded-xl bg-slate-50 p-3">
                    <dt className="text-slate-500">
                        Last observation
                    </dt>
                    <dd className="mt-1 font-medium text-slate-800">
                        {formatTimestamp(statistics.lastObservationAt)}
                    </dd>
                </div>
            </dl>
        </section>
    )
}

function SessionCountdown({
    session,
    synchronizedAt,
}: {
    session: SshSession
    synchronizedAt: number
}) {

    const [now, setNow] = useState(
        () => performance.now(),
    )

    useEffect(() => {

        if (session.status !== 'RUNNING') {
            return
        }

        const timer = window.setInterval(
            () => setNow(performance.now()),
            250,
        )

        return () => window.clearInterval(timer)

    }, [session.status])

    const elapsed = Math.max(
        0,
        now - synchronizedAt,
    )

    const remaining =
        session.status === 'RUNNING'
            ? Math.max(
                0,
                session.remainingMillis - elapsed,
            )
            : session.status === 'FINISHED'
                ? 0
                : session.remainingMillis

    return (
        <div className="rounded-xl border border-slate-200 bg-white p-4">
            <p className="flex items-center gap-2 text-sm font-medium text-slate-500">
                <Clock size={16} />
                Remaining time
            </p>

            <p className="mt-2 text-3xl font-bold tabular-nums text-slate-900">
                {formatCountdown(remaining)}
            </p>

            <p className="mt-1 text-xs text-slate-500">
                {session.status === 'RUNNING' && remaining === 0
                    ? 'Awaiting server status confirmation.'
                    : 'Based on the latest server snapshot.'}
            </p>
        </div>
    )
}

function WhiteWorkspaceContent({
    session,
}: Props) {

    const sessionId = session.sessionId.toLowerCase()

    const exerciseId = session.exerciseId
    const revision = session.revision
    const sessionStatus = session.status

    const [refreshVersion, setRefreshVersion] =
        useState(0)

    const [state, setState] =
        useState<WorkspaceState | null>(null)

    const requestKey = [
        sessionId,
        exerciseId,
        revision,
        sessionStatus,
        refreshVersion,
    ].join(':')

    useEffect(() => {

        const controller = new AbortController()

        let disposed = false

        async function loadWorkspace() {

            try {

                const workspace =
                    await getSshWhiteWorkspace(
                        sessionId,
                        controller.signal,
                    )

                if (disposed || controller.signal.aborted) {
                    return
                }

                if (
                    workspace.session.sessionId.toLowerCase() !== sessionId ||
                    workspace.session.exerciseId !== exerciseId ||
                    workspace.session.accessRole !== 'WHITE' ||
                    workspace.session.revision !== revision ||
                    workspace.session.status !== sessionStatus ||
                    workspace.statistics.sessionId.toLowerCase() !== sessionId ||
                    workspace.readOnly !== true ||
                    workspace.simulated !== true ||
                    workspace.session.simulated !== true ||
                    workspace.statistics.simulated !== true
                ) {
                    throw new Error('WHITE workspace scope changed.')
                }

                validateStatistics(workspace.statistics)

                setState({
                    key: requestKey,
                    status: 'AVAILABLE',
                    workspace,
                    synchronizedAt: performance.now(),
                })

            } catch (error) {

                if (disposed || controller.signal.aborted) {
                    return
                }

                setState({
                    key: requestKey,
                    status: 'ERROR',
                    message: getErrorMessage(error),
                })
            }
        }

        void loadWorkspace()

        return () => {

            disposed = true

            controller.abort()
        }

    }, [
        requestKey,
        sessionId,
        exerciseId,
        revision,
        sessionStatus,
    ])

    const current =
        state?.key === requestKey
            ? state
            : null

    const loading = current === null

    function refresh() {
        setRefreshVersion(value => value + 1)
    }

    return (
        <section
            aria-labelledby="white-workspace-title"
            aria-busy={loading}
            className="min-w-0 space-y-5"
        >
            <header className="rounded-2xl border border-slate-200 bg-white p-5">

                <div className="flex flex-wrap items-start justify-between gap-4">

                    <div className="flex items-start gap-3">

                        <div className="rounded-xl bg-slate-100 p-3 text-slate-700">
                            <ShieldCheck size={26} />
                        </div>

                        <div>
                            <h1
                                id="white-workspace-title"
                                className="text-xl font-bold text-slate-900"
                            >
                                WHITE Team Workspace
                            </h1>

                            <p className="mt-1 text-sm text-slate-500">
                                SSH Security Incident Response
                            </p>

                            <div className="mt-3 flex flex-wrap gap-2">
                                <span className="rounded-full bg-slate-100 px-3 py-1 text-xs font-semibold text-slate-700">
                                    READ ONLY
                                </span>

                                <span className="rounded-full bg-blue-50 px-3 py-1 text-xs font-semibold text-blue-700">
                                    SIMULATED
                                </span>
                            </div>
                        </div>
                    </div>

                    <button
                        type="button"
                        disabled={loading}
                        onClick={refresh}
                        className="inline-flex items-center gap-2 rounded-lg border border-slate-300 px-4 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
                    >
                        <RefreshCw
                            size={16}
                            className={loading ? 'animate-spin' : ''}
                        />
                        Refresh
                    </button>
                </div>

                <div className="mt-5 grid gap-3 sm:grid-cols-2">

                    <div className="rounded-xl bg-slate-50 p-3">
                        <p className="text-xs text-slate-500">
                            Exercise
                        </p>
                        <p className="font-semibold text-slate-800">
                            #{exerciseId}
                        </p>
                    </div>

                    <div className="min-w-0 rounded-xl bg-slate-50 p-3">
                        <p className="text-xs text-slate-500">
                            Session ID
                        </p>
                        <p className="break-all font-mono text-xs text-slate-700">
                            {sessionId}
                        </p>
                    </div>
                </div>
            </header>

            {loading && (
                <div
                    role="status"
                    className="flex items-center justify-center gap-3 rounded-xl border border-slate-200 bg-white p-8 text-sm text-slate-600"
                >
                    <LoaderCircle
                        size={20}
                        className="animate-spin"
                    />
                    Loading WHITE workspace...
                </div>
            )}

            {current?.status === 'ERROR' && (
                <div
                    role="alert"
                    className="rounded-xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-900"
                >
                    {current.message}
                </div>
            )}

            {current?.status === 'AVAILABLE' && (

                <>

                    <div className="grid gap-3 md:grid-cols-3">

                        <div className="rounded-xl border border-slate-200 bg-white p-4">
                            <p className="text-sm font-medium text-slate-500">
                                Session status
                            </p>

                            <p className="mt-2 text-xl font-bold text-slate-900">
                                {current.workspace.session.status}
                            </p>

                            <p className="mt-1 text-xs text-slate-500">
                                Revision {current.workspace.session.revision}
                            </p>
                        </div>

                        <SessionCountdown
                            key={requestKey}
                            session={current.workspace.session}
                            synchronizedAt={current.synchronizedAt}
                        />

                        <div className="rounded-xl border border-slate-200 bg-white p-4">
                            <p className="flex items-center gap-2 text-sm font-medium text-slate-500">
                                <Eye size={16} />
                                Access mode
                            </p>

                            <p className="mt-2 text-xl font-bold text-slate-900">
                                Observation
                            </p>

                            <p className="mt-1 text-xs text-slate-500">
                                WHITE participant
                            </p>
                        </div>
                    </div>

                    <ObservationOverview
                        statistics={current.workspace.statistics}
                    />

                    <WhiteProgressPanel
                        session={session}
                    />

                    <p className="text-xs text-slate-500">
                        Server snapshot:
                        {' '}
                        {formatTimestamp(
                            current.workspace.session.serverTime,
                        )}
                    </p>

                </>
            )}

            <aside className="flex items-start gap-3 rounded-xl border border-slate-200 bg-slate-50 p-4">

                <Lock
                    size={20}
                    className="shrink-0 text-slate-500"
                />

                <div className="space-y-1">

                    <h2 className="text-sm font-semibold text-slate-800">
                        Observation-only permissions
                    </h2>

                    <p className="text-sm text-slate-600">
                        WHITE participants can observe aggregate
                        simulated session statistics. Session
                        management, individual reports, assessment
                        truth and grading are not available here.
                    </p>
                </div>
            </aside>
        </section>
    )
}

export default function SshWhiteWorkspacePage({
    session,
}: Props) {

    if (
        session.accessRole !== 'WHITE' ||
        session.simulated !== true ||
        session.status === 'CANCELLED'
    ) {
        return (
            <div
                role="alert"
                className="rounded-xl border border-slate-200 bg-white p-5 text-sm text-slate-600"
            >
                WHITE workspace is unavailable for this session.
            </div>
        )
    }

    return (
        <WhiteWorkspaceContent
            key={`${session.sessionId}:${session.exerciseId}`}
            session={session}
        />
    )
}
