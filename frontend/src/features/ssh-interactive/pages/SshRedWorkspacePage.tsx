import { useEffect, useRef, useState } from 'react'
import { isAxiosError } from 'axios'

import {
    ClipboardCheck,
    FileText,
    LoaderCircle,
    RefreshCw,
} from 'lucide-react'

import type {
    SshSession,
    SshRedWorkspace,
    SshRedReview,
    SshRedDraftRequest,
    SshRedEvaluationSummary,
} from '../sshInteractive.types'

import {
    getSshRedWorkspace,
    getSshRedReviews,
    getSshRedEvaluation,
    initializeSshRedReviews,
    saveSshRedDraft,
    submitSshRedReview,
} from '../sshInteractiveService'

import { useSessionCountdown } from '../hooks/useSessionCountdown'

import RedCaseEditor from '../red/RedCaseEditor'
import ParticipantResultPanel from '../components/ParticipantResultPanel'

interface Props {
    session: SshSession
    synchronizedAt: number | null
}

function errorMessage(error: unknown): string {
    if (isAxiosError<{ message?: string }>(error)) {
        return error.response?.data?.message ??
            'Unable to communicate with the server.'
    }

    return 'Unable to complete the requested operation.'
}

export default function SshRedWorkspacePage({
    session,
    synchronizedAt,
}: Props) {
    const sessionId = session.sessionId

    const countdown = useSessionCountdown(
        session,
        synchronizedAt,
    )

    const [workspace, setWorkspace] =
        useState<SshRedWorkspace | null>(null)

    const [reviews, setReviews] =
        useState<SshRedReview[]>([])

    const [evaluation, setEvaluation] =
        useState<SshRedEvaluationSummary | null>(null)

    const [selectedCode, setSelectedCode] = useState('')

    const [loading, setLoading] = useState(true)

    const [busy, setBusy] = useState(false)

    const [error, setError] =
        useState<string | null>(null)

    const [notice, setNotice] =
        useState<string | null>(null)

    const [refreshVersion, setRefreshVersion] =
        useState(0)

    const operationLock = useRef(false)

    const mounted = useRef(false)

    useEffect(() => {
        mounted.current = true

        return () => {
            mounted.current = false
        }
    }, [])

    const canRead =
        session.status === 'RUNNING' ||
        session.status === 'FINISHED'

    useEffect(() => {
        const controller = new AbortController()

        async function load() {
            setLoading(true)
            setError(null)

            try {
                const data = await getSshRedWorkspace(
                    sessionId,
                    controller.signal,
                )

                if (controller.signal.aborted) return

                setWorkspace(data)

                setSelectedCode(current =>
                    data.cases.some(item => item.code === current)
                        ? current
                        : data.cases[0]?.code ?? '',
                )

                if (canRead) {
                    const [reviewData, evaluationData] =
                        await Promise.all([
                            getSshRedReviews(
                                sessionId,
                                controller.signal,
                            ),
                            getSshRedEvaluation(
                                sessionId,
                                controller.signal,
                            ),
                        ])

                    if (controller.signal.aborted) return

                    setReviews(reviewData)
                    setEvaluation(evaluationData)
                } else {
                    setReviews([])
                    setEvaluation(null)
                }
            } catch (cause) {
                if (!controller.signal.aborted) {
                    setError(errorMessage(cause))
                }
            } finally {
                if (!controller.signal.aborted) {
                    setLoading(false)
                }
            }
        }

        void load()

        return () => controller.abort()

    }, [sessionId, canRead, refreshVersion])

    const editable =
        session.accessRole === 'RED' &&
        session.status === 'RUNNING' &&
        countdown.remainingMillis > 0 &&
        workspace?.reviewAvailable === true &&
        !loading

    const selectedCase = workspace?.cases.find(
        item => item.code === selectedCode,
    )

    const selectedReview = reviews.find(
        item => item.caseCode === selectedCode,
    ) ?? null

    const completed = reviews.filter(
        item =>
            item.status === 'SUBMITTED' ||
            item.status === 'REVIEWED',
    ).length

    const total = workspace?.totalCases ?? 0

    const completion = total > 0
        ? Math.min(100, Math.round(completed / total * 100))
        : 0

    async function execute(
        action: () => Promise<void>,
        successMessage: string,
    ) {
        if (!editable || operationLock.current) return

        operationLock.current = true

        setBusy(true)
        setError(null)
        setNotice(null)

        try {
            await action()

            if (!mounted.current) return

            setNotice(successMessage)

            try {
                const summary = await getSshRedEvaluation(
                    sessionId,
                )

                if (mounted.current) {
                    setEvaluation(summary)
                }
            } catch {
                if (mounted.current) {
                    setEvaluation(null)
                    setNotice(
                        successMessage +
                        ' Progress summary requires refresh.',
                    )
                }
            }
        } catch (cause) {
            if (mounted.current) {
                setError(errorMessage(cause))
            }
        } finally {
            operationLock.current = false

            if (mounted.current) {
                setBusy(false)
            }
        }
    }

    async function initialize() {
        await execute(async () => {
            const result = await initializeSshRedReviews(
                sessionId,
            )

            if (mounted.current) {
                setReviews(result)
            }
        }, 'Review cases initialized.')
    }

    async function save(request: SshRedDraftRequest) {
        const caseCode = selectedCode

        await execute(async () => {
            const result = await saveSshRedDraft(
                sessionId,
                caseCode,
                request,
            )

            if (mounted.current) {
                setReviews(previous =>
                    previous.map(item =>
                        item.caseCode === result.caseCode
                            ? result
                            : item,
                    ),
                )
            }
        }, 'Draft saved.')
    }

    async function submit(revision: number) {
        const caseCode = selectedCode

        await execute(async () => {
            const result = await submitSshRedReview(
                sessionId,
                caseCode,
                { expectedRevision: revision },
            )

            if (mounted.current) {
                setReviews(previous =>
                    previous.map(item =>
                        item.caseCode === result.caseCode
                            ? result
                            : item,
                    ),
                )
            }
        }, 'Security review submitted.')
    }

    function refresh() {
        if (busy) return

        if (!window.confirm(
            'Refresh saved review data? Unsaved text may be lost.',
        )) return

        setRefreshVersion(value => value + 1)
    }

    function selectCase(code: string) {
        if (busy || code === selectedCode) return

        if (editable && !window.confirm(
            'Switch case? Save your current draft first if needed.',
        )) return

        setSelectedCode(code)
    }

    if (session.accessRole !== 'RED') {
        return (
            <p role="alert" className="text-sm text-red-700">
                RED participant access required.
            </p>
        )
    }

    if (loading) {
        return (
            <div className="flex items-center justify-center gap-2 rounded-xl border bg-white p-10 text-slate-500">
                <LoaderCircle
                    size={20}
                    className="animate-spin"
                />
                Loading RED workspace...
            </div>
        )
    }

    if (!workspace) {
        return (
            <div className="rounded-xl border bg-white p-6">
                <p role="alert" className="text-sm text-red-700">
                    {error ?? 'RED workspace unavailable.'}
                </p>

                <button
                    type="button"
                    onClick={() =>
                        setRefreshVersion(value => value + 1)
                    }
                    className="mt-3 rounded-lg border px-4 py-2 text-sm"
                >
                    Retry
                </button>
            </div>
        )
    }

    return (
        <section className="space-y-5">
            <header className="rounded-xl border bg-white p-5">
                <div className="flex flex-wrap items-center justify-between gap-3">
                    <div className="flex items-center gap-3">
                        <div className="rounded-xl bg-red-50 p-3 text-red-700">
                            <ClipboardCheck size={26} />
                        </div>

                        <div>
                            <h2 className="text-lg font-bold text-slate-900">
                                RED Security Review
                            </h2>

                            <p className="text-sm text-slate-500">
                                Educational security assessment
                            </p>
                        </div>
                    </div>

                    <button
                        type="button"
                        disabled={busy}
                        onClick={refresh}
                        className="inline-flex items-center gap-2 rounded-lg border px-3 py-2 text-sm text-slate-700 disabled:opacity-40"
                    >
                        <RefreshCw size={15} />
                        Refresh
                    </button>
                </div>

                <div className="mt-5 grid grid-cols-2 gap-3 md:grid-cols-4">
                    {[
                        {
                            label: 'Total cases',
                            value: total,
                        },
                        {
                            label: 'Initialized',
                            value: reviews.length,
                        },
                        {
                            label: 'Submitted',
                            value: completed,
                        },
                        {
                            label: 'Completion',
                            value: `${completion}%`,
                        },
                    ].map(item => (
                        <div
                            key={item.label}
                            className="rounded-lg border bg-slate-50 p-4"
                        >
                            <p className="text-xs text-slate-500">
                                {item.label}
                            </p>

                            <p className="mt-2 text-2xl font-bold text-slate-900">
                                {item.value}
                            </p>
                        </div>
                    ))}
                </div>

                <div
                    role="progressbar"
                    aria-label="Review completion"
                    aria-valuemin={0}
                    aria-valuemax={100}
                    aria-valuenow={completion}
                    className="mt-4 h-2 overflow-hidden rounded-full bg-slate-100"
                >
                    <div
                        className="h-full rounded-full bg-red-700 transition-all"
                        style={{ width: `${completion}%` }}
                    />
                </div>

                {evaluation && (
                    <p className="mt-3 text-xs text-slate-500">
                        Server-confirmed progress:
                        {' '}
                        {evaluation.completedCases}/
                        {evaluation.totalCases}
                    </p>
                )}
            </header>

            {session.accessRole === 'RED' &&
                session.status === 'FINISHED' &&
                session.simulated && (
                <ParticipantResultPanel
                    key={`${sessionId}:RED`}
                    session={session}
                />
            )}

            {error && (
                <div
                    role="alert"
                    className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700"
                >
                    {error}
                </div>
            )}

            {notice && (
                <div
                    role="status"
                    className="rounded-lg border border-emerald-200 bg-emerald-50 p-4 text-sm text-emerald-700"
                >
                    {notice}
                </div>
            )}

            {!editable && (
                <div className="rounded-lg border bg-slate-50 p-4 text-sm text-slate-600">
                    {session.status === 'FINISHED'
                        ? 'Session finished. Reports are read-only.'
                        : session.status === 'RUNNING'
                            ? 'Review actions are currently unavailable.'
                            : 'Waiting for the session to start.'}
                </div>
            )}

            {editable && reviews.length < total && (
                <button
                    type="button"
                    disabled={busy}
                    onClick={() => void initialize()}
                    className="rounded-lg bg-red-700 px-4 py-2 text-sm font-medium text-white disabled:opacity-40"
                >
                    Initialize review cases
                </button>
            )}

            <div className="grid items-start gap-5 lg:grid-cols-[280px_minmax(0,1fr)]">
                <aside className="rounded-xl border bg-white p-4">
                    <h3 className="mb-4 font-semibold text-slate-900">
                        Security cases
                    </h3>

                    <div className="space-y-2">
                        {workspace.cases.map(item => {
                            const review = reviews.find(
                                value =>
                                    value.caseCode === item.code,
                            )

                            const status =
                                review?.status ?? 'NOT_STARTED'

                            const active =
                                selectedCode === item.code

                            return (
                                <button
                                    key={item.code}
                                    type="button"
                                    disabled={busy}
                                    aria-pressed={active}
                                    onClick={() =>
                                        selectCase(item.code)
                                    }
                                    className={
                                        'w-full rounded-lg border p-3 text-left disabled:opacity-60 ' +
                                        (active
                                            ? 'border-red-400 bg-red-50'
                                            : 'border-slate-200 hover:bg-slate-50')
                                    }
                                >
                                    <div className="flex items-center gap-2 text-xs text-slate-500">
                                        <FileText size={14} />
                                        {item.code}
                                    </div>

                                    <p className="mt-1 text-sm font-semibold text-slate-800">
                                        {item.title}
                                    </p>

                                    <p className={
                                        'mt-2 text-xs ' +
                                        (status === 'SUBMITTED' ||
                                        status === 'REVIEWED'
                                            ? 'text-emerald-700'
                                            : 'text-slate-500')
                                    }>
                                        {status}
                                    </p>
                                </button>
                            )
                        })}
                    </div>
                </aside>

                {selectedCase ? (
                    <RedCaseEditor
                        key={
                            selectedCase.code +
                            ':' +
                            (selectedReview?.revision ?? -1)
                        }
                        definition={selectedCase}
                        review={selectedReview}
                        editable={editable}
                        busy={busy}
                        onSave={save}
                        onSubmit={submit}
                    />
                ) : (
                    <div className="rounded-xl border bg-white p-6 text-sm text-slate-500">
                        No security case selected.
                    </div>
                )}
            </div>
        </section>
    )
}
