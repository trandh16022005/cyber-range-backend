import { useEffect, useState } from 'react'
import { isAxiosError } from 'axios'
import {
    Activity,
    ClipboardCheck,
    Eye,
    LoaderCircle,
    Lock,
    RefreshCw,
    Users,
} from 'lucide-react'

import { getSshWhiteProgress } from '../sshInteractiveService'

import type {
    SshSession,
    SshWhiteProgress,
} from '../sshInteractive.types'

interface Props {
    session: SshSession
}

type ProgressState =
    | {
        key: string
        status: 'AVAILABLE'
        progress: SshWhiteProgress
    }
    | {
        key: string
        status: 'ERROR'
        message: string
    }

interface Metric {
    label: string
    value: number
}

const numberFormat = new Intl.NumberFormat('vi-VN')

const dateFormat = new Intl.DateTimeFormat('vi-VN', {
    dateStyle: 'medium',
    timeStyle: 'medium',
})

function getProgressError(error: unknown): string {

    if (isAxiosError(error)) {

        switch (error.response?.status) {

            case 401:
                return 'Authentication expired. Please sign in again.'

            case 403:
                return 'WHITE progress access is not permitted.'

            case 404:
                return 'The progress snapshot is unavailable.'

            case 409:
                return 'Session state changed. Refresh the snapshot.'
        }
    }

    return 'Unable to load participant progress. Please refresh.'
}

function MetricGrid({
    metrics,
}: {
    metrics: readonly Metric[]
}) {

    return (
        <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">

            {metrics.map(metric => (

                <div
                    key={metric.label}
                    className="min-w-0 rounded-xl border border-slate-200 bg-white p-4"
                >
                    <p className="text-xs font-medium text-slate-500">
                        {metric.label}
                    </p>

                    <p className="mt-2 break-words text-2xl font-bold tabular-nums text-slate-900">
                        {numberFormat.format(metric.value)}
                    </p>
                </div>

            ))}

        </div>
    )
}

function MetricRows({
    metrics,
}: {
    metrics: readonly Metric[]
}) {

    return (
        <dl className="divide-y divide-slate-100">

            {metrics.map(metric => (

                <div
                    key={metric.label}
                    className="flex items-center justify-between gap-3 py-3 text-sm"
                >
                    <dt className="text-slate-600">
                        {metric.label}
                    </dt>

                    <dd className="font-semibold tabular-nums text-slate-900">
                        {numberFormat.format(metric.value)}
                    </dd>
                </div>

            ))}

        </dl>
    )
}

function ProgressBar({
    label,
    value,
    maximum,
}: {
    label: string
    value: number
    maximum: number
}) {

    if (maximum === 0) {

        return (
            <p className="rounded-lg bg-slate-50 p-3 text-xs text-slate-500">
                {label}: no eligible reports.
            </p>
        )
    }

    const percentage = value / maximum * 100

    return (
        <div className="space-y-2">

            <div className="flex flex-wrap items-center justify-between gap-2 text-xs">

                <span className="font-medium text-slate-600">
                    {label}
                </span>

                <span className="tabular-nums text-slate-600">
                    {numberFormat.format(value)}
                    {' / '}
                    {numberFormat.format(maximum)}
                    {' ('}
                    {percentage.toFixed(1)}
                    {'%)'}
                </span>
            </div>

            <div
                role="progressbar"
                aria-label={label}
                aria-valuemin={0}
                aria-valuemax={maximum}
                aria-valuenow={value}
                className="h-2 overflow-hidden rounded-full bg-slate-100"
            >
                <div
                    className="h-full rounded-full bg-rose-500 transition-all"
                    style={{ width: `${percentage}%` }}
                />
            </div>

        </div>
    )
}

function ParticipantOverview({
    progress,
}: {
    progress: SshWhiteProgress
}) {

    const participants = progress.participants

    return (
        <section className="space-y-3">

            <h3 className="flex items-center gap-2 font-semibold text-slate-800">
                <Users size={18} />
                Participant Overview
            </h3>

            <MetricGrid
                metrics={[
                    {
                        label: 'Total participants',
                        value: participants.totalParticipants,
                    },
                    {
                        label: 'RED participants',
                        value: participants.redParticipants,
                    },
                    {
                        label: 'BLUE participants',
                        value: participants.blueParticipants,
                    },
                    {
                        label: 'WHITE participants',
                        value: participants.whiteParticipants,
                    },
                ]}
            />

            <p className="text-xs text-slate-500">
                Counts reflect the current exercise participant roster.
            </p>

        </section>
    )
}

function RedProgress({
    progress,
}: {
    progress: SshWhiteProgress
}) {

    const red = progress.redProgress

    const uninitializedReports =
        red.expectedReports - red.initializedReports

    const pendingReviewReports =
        red.submittedReports - red.reviewedReports

    return (
        <section className="min-w-0 space-y-4 rounded-xl border border-rose-200 bg-white p-4">

            <div>

                <h3 className="font-semibold text-rose-800">
                    RED Report Progress
                </h3>

                <p className="mt-1 text-xs text-slate-500">
                    Aggregate simulated case report activity.
                </p>

            </div>

            <MetricRows
                metrics={[
                    {
                        label: 'Expected reports',
                        value: red.expectedReports,
                    },
                    {
                        label: 'Initialized reports',
                        value: red.initializedReports,
                    },
                    {
                        label: 'Not initialized',
                        value: uninitializedReports,
                    },
                    {
                        label: 'Not started',
                        value: red.notStartedReports,
                    },
                    {
                        label: 'In review',
                        value: red.inReviewReports,
                    },
                    {
                        label: 'Submitted (including reviewed)',
                        value: red.submittedReports,
                    },
                    {
                        label: 'Reviewed',
                        value: red.reviewedReports,
                    },
                    {
                        label: 'Pending review',
                        value: pendingReviewReports,
                    },
                ]}
            />

            <ProgressBar
                label="Report submission progress"
                value={red.submittedReports}
                maximum={red.expectedReports}
            />

            <ProgressBar
                label="Report review progress"
                value={red.reviewedReports}
                maximum={red.submittedReports}
            />

        </section>
    )
}

function BlueProgress({
    progress,
}: {
    progress: SshWhiteProgress
}) {

    const blue = progress.blueProgress

    return (
        <section className="min-w-0 space-y-4 rounded-xl border border-blue-200 bg-white p-4">

            <div>

                <h3 className="font-semibold text-blue-800">
                    BLUE Activity Progress
                </h3>

                <p className="mt-1 text-xs text-slate-500">
                    Aggregate defensive investigation activity.
                </p>

            </div>

            <MetricRows
                metrics={[
                    {
                        label: 'Participants with investigations',
                        value: blue.participantsWithInvestigations,
                    },
                    {
                        label: 'Submitted investigations',
                        value: blue.submittedInvestigations,
                    },
                    {
                        label: 'Participants with decisions',
                        value: blue.participantsWithDecisions,
                    },
                    {
                        label: 'Submitted defensive decisions',
                        value: blue.submittedDefensiveDecisions,
                    },
                    {
                        label: 'Without investigations',
                        value:
                            progress.participants.blueParticipants -
                            blue.participantsWithInvestigations,
                    },
                    {
                        label: 'Without defensive decisions',
                        value:
                            progress.participants.blueParticipants -
                            blue.participantsWithDecisions,
                    },
                ]}
            />

            <div className="rounded-lg bg-blue-50 p-3 text-xs text-blue-800">
                Activity counts do not represent correctness,
                assessment scores or final grades.
            </div>

        </section>
    )
}

function AssessmentSummary({
    progress,
}: {
    progress: SshWhiteProgress
}) {

    const assessment = progress.assessment

    const available =
        progress.session.status === 'FINISHED' &&
        assessment.available === true

    if (!available) {

        return (
            <section className="flex items-start gap-3 rounded-xl border border-slate-200 bg-slate-50 p-4">

                <Lock
                    size={20}
                    className="shrink-0 text-slate-500"
                />

                <div className="space-y-1">

                    <h3 className="font-semibold text-slate-800">
                        Assessment Summary
                    </h3>

                    <p className="text-sm text-slate-600">
                        Assessment summary becomes available
                        after session completion.
                    </p>

                </div>

            </section>
        )
    }

    const storedResults =
        assessment.pendingResults +
        assessment.provisionalResults +
        assessment.pendingReviewResults +
        assessment.readyResults +
        assessment.finalizedResults

    const participantsWithoutResult =
        assessment.eligibleParticipants - storedResults

    return (
        <section className="space-y-4 rounded-xl border border-slate-200 bg-slate-50 p-4">

            <div>

                <h3 className="flex items-center gap-2 font-semibold text-slate-800">

                    <ClipboardCheck size={18} />

                    Assessment Summary

                </h3>

                <p className="mt-1 text-xs text-slate-500">
                    Aggregate assessment status for the finished session.
                </p>

            </div>

            <MetricGrid
                metrics={[
                    {
                        label: 'Eligible participants',
                        value: assessment.eligibleParticipants,
                    },
                    {
                        label: 'Stored results',
                        value: storedResults,
                    },
                    {
                        label: 'Without result',
                        value: participantsWithoutResult,
                    },
                    {
                        label: 'Pending',
                        value: assessment.pendingResults,
                    },
                    {
                        label: 'Provisional',
                        value: assessment.provisionalResults,
                    },
                    {
                        label: 'Pending review',
                        value: assessment.pendingReviewResults,
                    },
                    {
                        label: 'Ready',
                        value: assessment.readyResults,
                    },
                    {
                        label: 'Finalized',
                        value: assessment.finalizedResults,
                    },
                ]}
            />

            {storedResults === 0 && (

                <p className="rounded-lg border border-dashed border-slate-300 p-3 text-sm text-slate-500">
                    No assessment results have been stored yet.
                </p>

            )}

            <p className="text-xs text-slate-500">
                Provisional results are not final grades.
                Individual scores and grading details are unavailable.
            </p>

        </section>
    )
}

function ProgressContent({
    progress,
}: {
    progress: SshWhiteProgress
}) {

    return (
        <div className="space-y-5">

            <ParticipantOverview progress={progress} />

            <div className="grid gap-4 xl:grid-cols-2">

                <RedProgress progress={progress} />

                <BlueProgress progress={progress} />

            </div>

            <AssessmentSummary progress={progress} />

            <p className="text-xs text-slate-500">

                Progress snapshot:
                {' '}
                {dateFormat.format(
                    Date.parse(progress.observedAt),
                )}

            </p>

        </div>
    )
}

function WhiteProgressContent({
    session,
}: Props) {

    const [refreshVersion, setRefreshVersion] = useState(0)

    const [state, setState] =
        useState<ProgressState | null>(null)

    const sessionId = session.sessionId.toLowerCase()
    const exerciseId = session.exerciseId
    const revision = session.revision
    const sessionStatus = session.status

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

        async function loadProgress() {

            try {

                const progress = await getSshWhiteProgress(
                    sessionId,
                    controller.signal,
                )

                if (disposed || controller.signal.aborted) {
                    return
                }

                if (
                    progress.session.sessionId.toLowerCase() !== sessionId ||
                    progress.session.exerciseId !== exerciseId ||
                    progress.session.revision !== revision ||
                    progress.session.status !== sessionStatus ||
                    progress.session.accessRole !== 'WHITE' ||
                    progress.session.simulated !== true ||
                    progress.readOnly !== true ||
                    progress.simulated !== true
                ) {
                    throw new Error('WHITE progress scope changed.')
                }

                setState({
                    key: requestKey,
                    status: 'AVAILABLE',
                    progress,
                })

            } catch (error) {

                if (disposed || controller.signal.aborted) {
                    return
                }

                setState({
                    key: requestKey,
                    status: 'ERROR',
                    message: getProgressError(error),
                })
            }
        }

        void loadProgress()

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

    return (
        <section
            aria-labelledby="white-progress-title"
            aria-busy={loading}
            className="min-w-0 space-y-5 rounded-2xl border border-slate-200 bg-white p-5"
        >

            <header className="flex flex-wrap items-start justify-between gap-3">

                <div className="flex items-start gap-3">

                    <div className="rounded-xl bg-slate-100 p-3 text-slate-700">
                        <Activity size={22} />
                    </div>

                    <div>

                        <h2
                            id="white-progress-title"
                            className="text-lg font-semibold text-slate-900"
                        >
                            WHITE Progress Monitor
                        </h2>

                        <p className="mt-1 flex items-center gap-1 text-xs text-slate-500">
                            <Eye size={14} />
                            Read-only aggregate snapshot
                        </p>

                    </div>

                </div>

                <button
                    type="button"
                    disabled={loading}
                    onClick={() =>
                        setRefreshVersion(value => value + 1)
                    }
                    className="inline-flex items-center gap-2 rounded-lg border border-slate-200 bg-white px-3 py-2 text-sm font-medium text-slate-700 hover:bg-slate-50 disabled:cursor-not-allowed disabled:opacity-50"
                >

                    <RefreshCw
                        size={16}
                        className={loading ? 'animate-spin' : ''}
                    />

                    Refresh progress

                </button>

            </header>

            {loading && (

                <div
                    role="status"
                    className="flex items-center justify-center gap-2 rounded-xl bg-slate-50 p-6 text-sm text-slate-600"
                >

                    <LoaderCircle
                        size={20}
                        className="animate-spin"
                    />

                    Loading participant progress...

                </div>

            )}

            {current?.status === 'ERROR' && (

                <div
                    role="alert"
                    className="rounded-xl border border-amber-200 bg-amber-50 p-4 text-sm text-amber-800"
                >
                    {current.message}
                </div>

            )}

            {current?.status === 'AVAILABLE' && (

                <ProgressContent
                    progress={current.progress}
                />

            )}

            <div className="flex items-start gap-2 border-t border-slate-100 pt-4 text-xs text-slate-500">

                <Lock size={16} className="shrink-0" />

                <p>
                    Observation only. This monitor does not modify
                    session state, reports, decisions or assessments.
                </p>

            </div>

        </section>
    )
}

export default function WhiteProgressPanel({
    session,
}: Props) {

    if (
        session.accessRole !== 'WHITE' ||
        session.simulated !== true ||
        session.status === 'CANCELLED'
    ) {
        return null
    }

    return (
        <WhiteProgressContent
            key={`${session.sessionId}:${session.exerciseId}`}
            session={session}
        />
    )
}
