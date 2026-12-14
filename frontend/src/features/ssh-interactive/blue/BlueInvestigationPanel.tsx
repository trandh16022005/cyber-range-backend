import { useEffect, useRef, useState } from 'react'

import type {
    SshBlueClassification,
    SshInvestigation,
    SshObservation,
} from '../sshInteractive.types'

import {
    submitSshInvestigation,
    getSshInvestigations,
} from '../sshInteractiveService'

interface Props {
    sessionId: string
    canRead: boolean
    canSubmit: boolean
    selectedEvidence: SshObservation[]
    onRemoveEvidence: (recordKey: string) => void
    onClearEvidence: () => void
}

const classifications: SshBlueClassification[] = [
    'NORMAL',
    'SUSPICIOUS',
    'INSUFFICIENT_EVIDENCE',
]

const PAGE_SIZE = 25

export default function BlueInvestigationPanel({
    sessionId,
    canRead,
    canSubmit,
    selectedEvidence,
    onRemoveEvidence,
    onClearEvidence,
}: Props) {
    const [classification, setClassification] =
        useState<SshBlueClassification>('INSUFFICIENT_EVIDENCE')

    const [reasoning, setReasoning] = useState('')
    const [reports, setReports] = useState<SshInvestigation[]>([])
    const [page, setPage] = useState(0)
    const [refresh, setRefresh] = useState(0)
    const [loading, setLoading] = useState(false)
    const [submitting, setSubmitting] = useState(false)

    const [historyError, setHistoryError] = useState('')
    const [submitError, setSubmitError] = useState('')
    const [success, setSuccess] = useState('')

    const submissionLock = useRef(false)

    useEffect(() => {
        const controller = new AbortController()

        if (!canRead) {
            setReports([])
            setLoading(false)
            setHistoryError('')
            return () => controller.abort()
        }

        async function load() {
            setLoading(true)
            setHistoryError('')
            setReports([])

            try {
                const result = await getSshInvestigations(
                    sessionId,
                    page,
                    PAGE_SIZE,
                    controller.signal,
                )

                if (controller.signal.aborted) return

                if (result.some(report =>
                    report.sessionId !== sessionId ||
                    !report.simulated
                )) {
                    throw new Error('Unexpected report scope.')
                }

                setReports(result)
            } catch {
                if (!controller.signal.aborted) {
                    setHistoryError('Unable to load reports.')
                }
            } finally {
                if (!controller.signal.aborted) {
                    setLoading(false)
                }
            }
        }

        void load()

        return () => controller.abort()
    }, [sessionId, canRead, page, refresh])

    const valid =
        canRead &&
        canSubmit &&
        !submitting &&
        selectedEvidence.length >= 1 &&
        selectedEvidence.length <= 50 &&
        reasoning.trim().length >= 1 &&
        reasoning.trim().length <= 4000

    async function submit() {
        if (!valid || submissionLock.current) return

        const evidenceKeys = selectedEvidence.map(
            item => item.recordKey,
        )

        if (
            new Set(evidenceKeys).size !== evidenceKeys.length ||
            selectedEvidence.some(
                item => item.sessionId !== sessionId,
            )
        ) {
            setSubmitError('Invalid evidence selection.')
            return
        }

        if (!window.confirm(
            'Submit this investigation report? Submitted reports cannot be edited here.',
        )) {
            return
        }

        submissionLock.current = true
        setSubmitting(true)
        setSubmitError('')
        setSuccess('')

        try {
            const result = await submitSshInvestigation(
                sessionId,
                {
                    classification,
                    evidenceKeys,
                    reasoning: reasoning.trim(),
                },
            )

            if (
                result.sessionId !== sessionId ||
                !result.simulated
            ) {
                throw new Error('Unexpected report response.')
            }

            setSuccess('Investigation report submitted.')
            setReasoning('')
            setClassification('INSUFFICIENT_EVIDENCE')
            onClearEvidence()
            setPage(0)
            setRefresh(value => value + 1)

        } catch {
            setSubmitError(
                'Submission could not be confirmed. Refresh report history before retrying.',
            )
        } finally {
            submissionLock.current = false
            setSubmitting(false)
        }
    }

    if (!canRead) {
        return (
            <section className="rounded-xl border bg-white p-5">
                <h3 className="font-semibold">
                    Investigation reports
                </h3>

                <p className="mt-2 text-sm text-slate-500">
                    Report access is currently unavailable.
                </p>
            </section>
        )
    }

    return (
        <section className="space-y-5">
            <div className="rounded-xl border bg-white p-5">
                <h3 className="text-lg font-bold text-slate-900">
                    Investigation Report
                </h3>

                <p className="mt-2 text-sm text-slate-500">
                    Document findings from synthetic training records.
                    Explain the evidence supporting your classification.
                </p>

                {!canSubmit && (
                    <p className="mt-4 rounded-lg bg-slate-100 p-3 text-sm">
                        Read-only mode. New submissions are unavailable.
                    </p>
                )}

                <div className="mt-5 flex items-center justify-between">
                    <h4 className="text-sm font-semibold">
                        Selected evidence ({selectedEvidence.length}/50)
                    </h4>

                    <button
                        type="button"
                        disabled={
                            !canSubmit ||
                            submitting ||
                            !selectedEvidence.length
                        }
                        onClick={onClearEvidence}
                        className="rounded-lg border px-3 py-2 text-xs disabled:opacity-40"
                    >
                        Clear selection
                    </button>
                </div>

                <div className="mt-3 max-h-72 space-y-2 overflow-y-auto">
                    {selectedEvidence.length === 0 && (
                        <p className="rounded-lg bg-slate-50 p-4 text-sm text-slate-500">
                            Select evidence from the authentication observations table.
                        </p>
                    )}

                    {selectedEvidence.map(item => (
                        <div
                            key={item.recordKey}
                            className="flex items-center justify-between gap-3 rounded-lg border p-3"
                        >
                            <div className="min-w-0">
                                <p className="break-all font-mono text-xs text-slate-500">
                                    {item.recordKey}
                                </p>

                                <p className="mt-1 text-sm font-medium">
                                    {item.accountLabel} | {item.sourceLabel}
                                </p>

                                <p className="text-xs text-slate-500">
                                    {item.outcome}
                                    {' | '}
                                    {new Date(item.observedAt).toLocaleString()}
                                </p>
                            </div>

                            <button
                                type="button"
                                disabled={!canSubmit || submitting}
                                onClick={() =>
                                    onRemoveEvidence(item.recordKey)
                                }
                                className="rounded-lg border px-3 py-2 text-xs disabled:opacity-40"
                            >
                                Remove
                            </button>
                        </div>
                    ))}
                </div>

                <form
                    className="mt-5 space-y-4"
                    onSubmit={event => {
                        event.preventDefault()
                        void submit()
                    }}
                >
                    <label className="block space-y-2">
                        <span className="text-sm font-semibold">
                            Classification
                        </span>

                        <select
                            value={classification}
                            disabled={!canSubmit || submitting}
                            onChange={event =>
                                setClassification(
                                    event.target.value as SshBlueClassification,
                                )
                            }
                            className="w-full rounded-lg border px-3 py-2 text-sm"
                        >
                            {classifications.map(value => (
                                <option key={value} value={value}>
                                    {value.replace(/_/g, ' ')}
                                </option>
                            ))}
                        </select>
                    </label>

                    <label className="block space-y-2">
                        <span className="text-sm font-semibold">
                            Investigation reasoning
                        </span>

                        <textarea
                            value={reasoning}
                            disabled={!canSubmit || submitting}
                            maxLength={4000}
                            rows={6}
                            onChange={event =>
                                setReasoning(event.target.value)
                            }
                            placeholder="Explain your observations, supporting evidence, and conclusion."
                            className="w-full resize-y rounded-lg border p-3 text-sm"
                        />

                        <span className="block text-right text-xs text-slate-500">
                            {reasoning.length}/4000
                        </span>
                    </label>

                    {submitError && (
                        <p
                            role="alert"
                            className="rounded-lg bg-red-50 p-3 text-sm text-red-700"
                        >
                            {submitError}
                        </p>
                    )}

                    {success && (
                        <p
                            role="status"
                            className="rounded-lg bg-emerald-50 p-3 text-sm text-emerald-700"
                        >
                            {success}
                        </p>
                    )}

                    <button
                        type="submit"
                        disabled={!valid}
                        className="rounded-lg bg-blue-600 px-5 py-3 text-sm font-semibold text-white disabled:opacity-40"
                    >
                        {submitting
                            ? 'Submitting...'
                            : 'Submit investigation'}
                    </button>
                </form>
            </div>

            <div className="rounded-xl border bg-white p-5">
                <header className="flex flex-wrap items-center justify-between gap-3">
                    <h3 className="text-lg font-semibold">
                        My Investigation Reports
                    </h3>

                    <button
                        type="button"
                        disabled={loading}
                        onClick={() =>
                            setRefresh(value => value + 1)
                        }
                        className="rounded-lg border px-3 py-2 text-sm disabled:opacity-40"
                    >
                        Refresh
                    </button>
                </header>

                {loading && (
                    <p className="mt-4 text-sm text-slate-500">
                        Loading reports...
                    </p>
                )}

                {historyError && (
                    <p
                        role="alert"
                        className="mt-4 text-sm text-red-700"
                    >
                        {historyError}
                    </p>
                )}

                {!loading && !historyError && reports.length === 0 && (
                    <p className="mt-4 text-sm text-slate-500">
                        No reports on this page.
                    </p>
                )}

                <div className="mt-4 space-y-3">
                    {reports.map(report => (
                        <article
                            key={report.id}
                            className="rounded-lg border p-4"
                        >
                            <div className="flex flex-wrap justify-between gap-2">
                                <span className="rounded-full bg-blue-50 px-3 py-1 text-xs font-semibold text-blue-700">
                                    {report.classification.replace(/_/g, ' ')}
                                </span>

                                <span className="text-xs text-slate-500">
                                    {new Date(report.createdAt).toLocaleString()}
                                </span>
                            </div>

                            <p className="mt-3 whitespace-pre-wrap break-words text-sm text-slate-700">
                                {report.reasoning}
                            </p>

                            <details className="mt-3 text-xs text-slate-500">
                                <summary className="cursor-pointer">
                                    Evidence references ({report.evidenceKeys.length})
                                </summary>

                                <div className="mt-2 space-y-1">
                                    {report.evidenceKeys.map(key => (
                                        <p
                                            key={key}
                                            className="break-all font-mono"
                                        >
                                            {key}
                                        </p>
                                    ))}
                                </div>
                            </details>
                        </article>
                    ))}
                </div>

                <footer className="mt-5 flex items-center justify-end gap-3">
                    <button
                        type="button"
                        disabled={loading || page === 0}
                        onClick={() =>
                            setPage(value => value - 1)
                        }
                        className="rounded-lg border px-3 py-2 text-sm disabled:opacity-40"
                    >
                        Previous
                    </button>

                    <span className="text-xs text-slate-500">
                        Page {page + 1}
                    </span>

                    <button
                        type="button"
                        disabled={
                            loading ||
                            !!historyError ||
                            reports.length < PAGE_SIZE
                        }
                        onClick={() =>
                            setPage(value => value + 1)
                        }
                        className="rounded-lg border px-3 py-2 text-sm disabled:opacity-40"
                    >
                        Next
                    </button>
                </footer>
            </div>
        </section>
    )
}
