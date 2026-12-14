import { useEffect, useState } from 'react'

import {
    Database,
    ClipboardCheck,
    RefreshCw,
    ShieldCheck,
} from 'lucide-react'

import type {
    SshSession,
    SshDatasetStatus,
    SshObservationStatistics,
    SshInteractiveResult,
} from '../sshInteractive.types'

import {
    getSshDatasetStatus,
    getSshObservationStatistics,
    getSshSessionResults,
} from '../sshInteractiveService'

import BlueStatisticsCards from '../blue/BlueStatisticsCards'
import ManagerLifecyclePanel from '../components/ManagerLifecyclePanel'
import ManagerParticipantPanel from '../components/ManagerParticipantPanel'

import {
    ManagerAssessmentProvider,
    validateManagerResults,
} from '../components/ManagerAssessmentContext'

interface Props {
    session: SshSession
    onSessionRefresh: () => void
}

function formatDate(value: string | null): string {
    if (!value) return 'Not available'

    const date = new Date(value)

    return Number.isNaN(date.getTime())
        ? 'Invalid timestamp'
        : date.toLocaleString()
}

function formatNumber(value: number): string {
    return value.toLocaleString()
}

export default function SshManagerWorkspacePage({
    session,
    onSessionRefresh,
}: Props) {
    const sessionId = session.sessionId

    const [dataset, setDataset] =
        useState<SshDatasetStatus | null>(null)

    const [statistics, setStatistics] =
        useState<SshObservationStatistics | null>(null)

    const [resultState, setResultState] = useState<{
        requestKey: string
        results: SshInteractiveResult[]
        error: string | null
    } | null>(null)

    const [loading, setLoading] = useState(false)

    const [datasetError, setDatasetError] = useState('')
    const [statisticsError, setStatisticsError] = useState('')

    const [refreshVersion, setRefreshVersion] = useState(0)

    const allowed =
        session.accessRole === 'MANAGER' &&
        session.simulated &&
        session.status !== 'CANCELLED'

    const finished = session.status === 'FINISHED'

    const resultRequestKey =
        `${sessionId}:${session.revision}:${session.status}:${refreshVersion}`

    const resultsReady =
        allowed &&
        finished &&
        resultState?.requestKey === resultRequestKey

    const results = resultsReady
        ? resultState.results
        : []

    const resultsError = resultsReady
        ? resultState.error
        : null

    const resultsLoading =
        allowed && finished && !resultsReady

    const refreshAssessment = () =>
        setRefreshVersion(value => value + 1)

    useEffect(() => {
        const controller = new AbortController()

        setDataset(null)
        setStatistics(null)
        setResultState(null)

        setDatasetError('')
        setStatisticsError('')

        if (!allowed) {
            setLoading(false)
            return () => controller.abort()
        }

        async function loadDataset() {
            try {
                const response = await getSshDatasetStatus(
                    sessionId,
                    controller.signal,
                )

                if (controller.signal.aborted) return

                if (
                    response.sessionId !== sessionId ||
                    !response.simulated
                ) {
                    throw new Error('Unexpected dataset scope.')
                }

                setDataset(response)

            } catch {
                if (!controller.signal.aborted) {
                    setDatasetError(
                        'Unable to retrieve dataset status.',
                    )
                }
            }
        }

        async function loadStatistics() {
            try {
                const response =
                    await getSshObservationStatistics(
                        sessionId,
                        controller.signal,
                    )

                if (controller.signal.aborted) return

                if (
                    response.sessionId !== sessionId ||
                    !response.simulated
                ) {
                    throw new Error('Unexpected statistics scope.')
                }

                setStatistics(response)

            } catch {
                if (!controller.signal.aborted) {
                    setStatisticsError(
                        'Unable to retrieve observation statistics.',
                    )
                }
            }
        }

        async function loadResults() {
            if (!finished) return

            try {
                const response = await getSshSessionResults(
                    sessionId,
                    controller.signal,
                )

                if (controller.signal.aborted) return

                if (!validateManagerResults(response, sessionId)) {
                    throw new Error('Invalid assessment result contract.')
                }

                setResultState({
                    requestKey: resultRequestKey,
                    results: response,
                    error: null,
                })

            } catch {
                if (!controller.signal.aborted) {
                    setResultState({
                        requestKey: resultRequestKey,
                        results: [],
                        error: 'Unable to retrieve assessment results.',
                    })
                }
            }
        }

        async function load() {
            setLoading(true)

            try {
                await Promise.all([
                    loadDataset(),
                    loadStatistics(),
                    loadResults(),
                ])
            } finally {
                if (!controller.signal.aborted) {
                    setLoading(false)
                }
            }
        }

        void load()

        return () => controller.abort()

    }, [
        sessionId,
        allowed,
        finished,
        session.status,
        session.revision,
        refreshVersion,
        resultRequestKey,
    ])

    if (!allowed) {
        return (
            <section className="rounded-xl border bg-white p-5">
                <p className="text-sm text-slate-600">
                    Manager workspace unavailable.
                </p>
            </section>
        )
    }

    const datasetPercentage =
        dataset && dataset.expectedObservationCount > 0
            ? Math.min(
                100,
                Math.max(
                    0,
                    dataset.observationCount /
                    dataset.expectedObservationCount * 100,
                ),
            )
            : 0

    const finalizedCount = results.filter(
        result => result.status === 'FINALIZED',
    ).length

    return (
        <section className="space-y-5">
            <header className="rounded-xl border bg-white p-5">
                <div className="flex flex-wrap items-center justify-between gap-3">
                    <div className="flex items-center gap-3">
                        <div className="rounded-lg bg-blue-50 p-3 text-blue-600">
                            <ShieldCheck size={24} />
                        </div>

                        <div>
                            <h2 className="text-lg font-bold text-slate-900">
                                Manager Assessment Console
                            </h2>

                            <p className="text-sm text-slate-500">
                                Session monitoring and assessment overview
                            </p>
                        </div>
                    </div>

                    <button
                        type="button"
                        disabled={loading}
                        onClick={onSessionRefresh}
                        className="flex items-center gap-2 rounded-lg border px-3 py-2 text-sm disabled:opacity-40"
                    >
                        <RefreshCw
                            size={16}
                            className={loading ? 'animate-spin' : ''}
                        />

                        {loading ? 'Loading...' : 'Refresh dashboard'}
                    </button>
                </div>

                <p className="mt-4 rounded-lg bg-slate-50 p-3 text-sm text-slate-600">
                    Manage the simulated session lifecycle and monitor
                    participant progress. Grading and result finalization
                    controls require a finished session and server authorization.
                </p>
            </header>

            <section className="rounded-xl border bg-white p-5">
                <h3 className="font-semibold text-slate-900">
                    Session Overview
                </h3>

                <dl className="mt-4 grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
                    {[
                        ['Exercise', `#${session.exerciseId}`],
                        ['Status', session.status],
                        ['Duration', `${session.durationSeconds / 60} minutes`],
                        ['Revision', String(session.revision)],
                        ['Started at', formatDate(session.startedAt)],
                        ['Deadline', formatDate(session.deadlineAt)],
                        ['Finished at', formatDate(session.finishedAt)],
                        ['Server time', formatDate(session.serverTime)],
                        ['Environment', 'Synthetic training simulation'],
                    ].map(([label, value]) => (
                        <div
                            key={label}
                            className="rounded-lg bg-slate-50 p-3"
                        >
                            <dt className="text-xs text-slate-500">
                                {label}
                            </dt>

                            <dd className="mt-1 break-words text-sm font-semibold">
                                {value}
                            </dd>
                        </div>
                    ))}
                </dl>

                <p className="mt-4 break-all font-mono text-xs text-slate-500">
                    Session ID: {sessionId}
                </p>
            </section>

            <section className="rounded-xl border bg-white p-5">
                <div className="flex items-center gap-2">
                    <Database size={20} className="text-blue-600" />

                    <h3 className="font-semibold text-slate-900">
                        Dataset Status
                    </h3>
                </div>

                {datasetError && (
                    <p role="alert" className="mt-4 text-sm text-red-700">
                        {datasetError}
                    </p>
                )}

                {loading && !dataset && !datasetError && (
                    <p className="mt-4 text-sm text-slate-500">
                        Loading dataset status...
                    </p>
                )}

                {dataset && (
                    <>
                        <div className="mt-5 grid gap-4 sm:grid-cols-3">
                            <div className="rounded-lg bg-slate-50 p-4">
                                <p className="text-xs text-slate-500">
                                    Observations
                                </p>

                                <p className="mt-2 text-2xl font-bold">
                                    {formatNumber(dataset.observationCount)}
                                </p>
                            </div>

                            <div className="rounded-lg bg-slate-50 p-4">
                                <p className="text-xs text-slate-500">
                                    Expected baseline
                                </p>

                                <p className="mt-2 text-2xl font-bold">
                                    {formatNumber(dataset.expectedObservationCount)}
                                </p>
                            </div>

                            <div className="rounded-lg bg-slate-50 p-4">
                                <p className="text-xs text-slate-500">
                                    Initialization
                                </p>

                                <p className="mt-2 text-lg font-bold">
                                    {dataset.initialized
                                        ? 'Initialized'
                                        : 'Not confirmed'}
                                </p>
                            </div>
                        </div>

                        <div className="mt-5">
                            <div className="mb-2 flex justify-between text-xs text-slate-500">
                                <span>Baseline count progress</span>
                                <span>{datasetPercentage.toFixed(1)}%</span>
                            </div>

                            <div
                                role="progressbar"
                                aria-label="Baseline observation count"
                                aria-valuemin={0}
                                aria-valuemax={100}
                                aria-valuenow={datasetPercentage}
                                className="h-2 overflow-hidden rounded-full bg-slate-200"
                            >
                                <div
                                    className="h-full rounded-full bg-blue-600"
                                    style={{
                                        width: `${datasetPercentage}%`,
                                    }}
                                />
                            </div>
                        </div>

                        <p className="mt-3 text-xs text-slate-500">
                            Dataset status: {dataset.sessionStatus}.
                            Count progress alone does not verify dataset integrity.
                        </p>
                    </>
                )}
            </section>

            <ManagerLifecyclePanel
                session={session}
                dataset={dataset}
                loading={loading}
                onRefresh={onSessionRefresh}
            />

            <ManagerAssessmentProvider
                value={{
                    sessionId,
                    sessionRevision: session.revision,
                    results,
                    loading: resultsLoading,
                    error: resultsError,
                    refresh: refreshAssessment,
                }}
            >
                <ManagerParticipantPanel
                    key={`participants-${sessionId}`}
                    session={session}
                />
            </ManagerAssessmentProvider>

            <section className="space-y-3">
                <h3 className="font-semibold text-slate-900">
                    Observation Statistics
                </h3>

                {statisticsError && (
                    <p role="alert" className="text-sm text-red-700">
                        {statisticsError}
                    </p>
                )}

                {statistics ? (
                    <BlueStatisticsCards statistics={statistics} />
                ) : (
                    <p className="rounded-xl border bg-white p-4 text-sm text-slate-500">
                        {loading
                            ? 'Loading statistics...'
                            : 'Statistics unavailable.'}
                    </p>
                )}
            </section>

            <section className="rounded-xl border bg-white p-5">
                <div className="flex items-center gap-2">
                    <ClipboardCheck
                        size={20}
                        className="text-blue-600"
                    />

                    <h3 className="font-semibold text-slate-900">
                        Assessment Results
                    </h3>
                </div>

                {!finished ? (
                    <p className="mt-4 text-sm text-slate-500">
                        Results become available after the session finishes.
                    </p>
                ) : (
                    <>
                        {resultsError && (
                            <p role="alert" className="mt-4 text-sm text-red-700">
                                {resultsError}
                            </p>
                        )}

                        {resultsLoading && (
                            <p className="mt-4 text-sm text-slate-500">
                                Loading assessment results...
                            </p>
                        )}

                        {resultsReady && !resultsError && (
                            <>
                                <div className="mt-4 grid gap-3 sm:grid-cols-3">
                                    {[
                                        ['Stored results', results.length],
                                        ['Finalized', finalizedCount],
                                        ['Not finalized', results.length - finalizedCount],
                                    ].map(([label, count]) => (
                                        <div
                                            key={label}
                                            className="rounded-lg bg-slate-50 p-4"
                                        >
                                            <p className="text-xs text-slate-500">
                                                {label}
                                            </p>

                                            <p className="mt-2 text-xl font-bold">
                                                {count}
                                            </p>
                                        </div>
                                    ))}
                                </div>

                                {results.length === 0 ? (
                                    <p className="mt-4 text-sm text-slate-500">
                                        No stored assessment results.
                                    </p>
                                ) : (
                                    <div className="mt-5 overflow-x-auto">
                                        <table className="w-full text-left text-sm">
                                            <thead className="bg-slate-50 text-xs text-slate-600">
                                                <tr>
                                                    {[
                                                        'Participant',
                                                        'Role',
                                                        'Status',
                                                        'Score',
                                                        'Rubric',
                                                        'Evaluated at',
                                                    ].map(label => (
                                                        <th
                                                            key={label}
                                                            className="px-4 py-3"
                                                        >
                                                            {label}
                                                        </th>
                                                    ))}
                                                </tr>
                                            </thead>

                                            <tbody className="divide-y">
                                                {results.map(result => (
                                                    <tr key={result.id}>
                                                        <td className="px-4 py-3">
                                                            #{result.actorId}
                                                        </td>

                                                        <td className="px-4 py-3">
                                                            {result.participantRole}
                                                        </td>

                                                        <td className="px-4 py-3">
                                                            <span className={
                                                                result.status === 'FINALIZED'
                                                                    ? 'font-semibold text-emerald-700'
                                                                    : 'font-semibold text-amber-700'
                                                            }>
                                                                {result.status.replace(/_/g, ' ')}
                                                            </span>
                                                        </td>

                                                        <td className="whitespace-nowrap px-4 py-3">
                                                            {result.score.toFixed(2)}
                                                            {result.maxScore !== null
                                                                ? ` / ${result.maxScore}`
                                                                : ' (raw)'}
                                                        </td>

                                                        <td className="px-4 py-3">
                                                            v{result.rubricVersion}
                                                        </td>

                                                        <td className="whitespace-nowrap px-4 py-3">
                                                            {formatDate(result.evaluatedAt)}
                                                        </td>
                                                    </tr>
                                                ))}
                                            </tbody>
                                        </table>
                                    </div>
                                )}

                                <p className="mt-4 text-xs text-slate-500">
                                    Only stored results are counted.
                                    Provisional scores are not final grades.
                                    BLUE scores are normalized to 100 and remain provisional.
                                </p>
                            </>
                        )}
                    </>
                )}
            </section>
        </section>
    )
}
