import { useEffect, useState } from 'react'

import { arenaService } from './arenaService'

import type { ArenaEvidence } from './arena.types'

interface Props {
    matchId: number
    role: 'RED' | 'BLUE' | 'WHITE'
    selectedId?: string
    onSelect?: (id: string) => void
}

export default function ArenaEvidenceBrowser(props: Props) {
    return (
        <EvidenceBrowser
            key={`${props.matchId}:${props.role}`}
            {...props}
        />
    )
}

function EvidenceBrowser({
    matchId,
    role,
    selectedId,
    onSelect,
}: Props) {

    const [items, setItems] = useState<ArenaEvidence[]>([])
    const [loading, setLoading] = useState(true)
    const [busy, setBusy] = useState(false)
    const [error, setError] = useState('')
    const [revision, setRevision] = useState(0)

    const [reviewId, setReviewId] = useState('')
    const [comment, setComment] = useState('')

    const [filter, setFilter] = useState('ALL')

    useEffect(() => {
        const controller = new AbortController()

        setLoading(true)
        setError('')

        arenaService
            .getEvidence(matchId, controller.signal)
            .then(data => {
                if (!controller.signal.aborted) {
                    setItems(data ?? [])
                }
            })
            .catch(() => {
                if (!controller.signal.aborted) {
                    setItems([])
                    setError('Unable to load Arena evidence.')
                }
            })
            .finally(() => {
                if (!controller.signal.aborted) {
                    setLoading(false)
                }
            })

        return () => controller.abort()
    }, [matchId, revision])

    const visible = items.filter(item =>
        filter === 'ALL'
        || item.verificationStatus === filter,
    )

    const pending = items.filter(item =>
        item.verificationStatus === 'PENDING',
    )

    const reviewable = pending.some(item =>
        String(item.evidenceId) === reviewId,
    )

    const inputClass =
        'w-full rounded-lg border border-slate-700 '
        + 'bg-slate-950 px-3 py-2 text-sm text-slate-100'

    const buttonClass =
        'rounded-lg border border-slate-700 px-3 py-2 '
        + 'text-sm disabled:cursor-not-allowed disabled:opacity-40'

    async function verify(
        status: 'VERIFIED' | 'REJECTED',
    ) {
        if (
            role !== 'WHITE'
            || busy
            || loading
            || !reviewable
            || !comment.trim()
        ) {
            return
        }

        setBusy(true)
        setError('')

        try {
            await arenaService.verifyEvidence(
                matchId,
                Number(reviewId),
                {
                    verificationStatus: status,
                    verificationComment: comment.trim(),
                },
            )

            setReviewId('')
            setComment('')
            setRevision(value => value + 1)
        } catch {
            setError(
                'Verification failed. Refresh evidence and try again.',
            )
        } finally {
            setBusy(false)
        }
    }

    return (
        <section className="space-y-4 rounded-xl border border-slate-700 bg-slate-900 p-4">

            <div className="flex flex-wrap items-center justify-between gap-3">
                <div>
                    <h3 className="font-semibold text-slate-100">
                        Arena Evidence Browser
                    </h3>

                    <p className="mt-1 text-xs text-slate-400">
                        Match #{matchId} - simulated incident evidence
                    </p>
                </div>

                <button
                    type="button"
                    className={buttonClass}
                    disabled={loading || busy}
                    onClick={() =>
                        setRevision(value => value + 1)}
                >
                    Refresh
                </button>
            </div>

            <div className="grid grid-cols-3 gap-2 text-center text-sm">
                {['PENDING', 'VERIFIED', 'REJECTED'].map(status => (
                    <div
                        key={status}
                        className="rounded-lg border border-slate-700 p-2"
                    >
                        <div className="font-bold">
                            {items.filter(item =>
                                item.verificationStatus === status,
                            ).length}
                        </div>

                        <div className="text-xs text-slate-400">
                            {status}
                        </div>
                    </div>
                ))}
            </div>

            <select
                className={inputClass}
                value={filter}
                onChange={event =>
                    setFilter(event.target.value)}
            >
                <option value="ALL">All evidence</option>
                <option value="PENDING">Pending</option>
                <option value="VERIFIED">Verified</option>
                <option value="REJECTED">Rejected</option>
            </select>

            {error && (
                <p role="alert" className="text-sm text-red-300">
                    {error}
                </p>
            )}

            {loading && (
                <p className="text-sm text-slate-400">
                    Loading evidence...
                </p>
            )}

            {!loading && !error && visible.length === 0 && (
                <p className="text-sm text-slate-400">
                    No matching evidence available.
                </p>
            )}

            {!loading && (
                <div className="max-h-80 space-y-2 overflow-y-auto">
                    {visible.map(item => (
                        <article
                            key={item.evidenceId}
                            className={
                                'rounded-lg border p-3 '
                                + (
                                    selectedId === String(item.evidenceId)
                                    ? 'border-sky-500 bg-sky-950/30'
                                    : 'border-slate-700'
                                )
                            }
                        >
                            <div className="flex flex-wrap justify-between gap-2">
                                <span className="text-sm font-semibold">
                                    Evidence #{item.evidenceId}
                                </span>

                                <span className="text-xs text-slate-300">
                                    {item.verificationStatus}
                                </span>
                            </div>

                            <p className="mt-2 break-words text-sm">
                                {item.eventType}
                            </p>

                            <p className="mt-1 text-xs text-slate-400">
                                Event #{item.eventId}
                                {' | '}
                                {item.severity}
                                {' | '}
                                {new Date(
                                    item.eventTimestamp,
                                ).toLocaleString()}
                            </p>

                            {role !== 'WHITE' && onSelect && (
                                <button
                                    type="button"
                                    className={buttonClass + ' mt-3'}
                                    disabled={
                                        item.verificationStatus === 'REJECTED'
                                        || busy
                                        || loading
                                    }
                                    onClick={() =>
                                        onSelect(String(item.evidenceId))}
                                >
                                    {selectedId === String(item.evidenceId)
                                        ? 'Selected'
                                        : 'Select evidence'}
                                </button>
                            )}

                            {role === 'WHITE'
                                && item.verificationStatus === 'PENDING' && (
                                    <button
                                        type="button"
                                        className={buttonClass + ' mt-3'}
                                        disabled={busy}
                                        onClick={() =>
                                            setReviewId(
                                                String(item.evidenceId),
                                            )}
                                    >
                                        Review evidence
                                    </button>
                            )}
                        </article>
                    ))}
                </div>
            )}

            {role === 'WHITE' && reviewId && (
                <div className="space-y-3 border-t border-slate-700 pt-4">

                    <p className="text-sm font-semibold">
                        Reviewing Evidence #{reviewId}
                    </p>

                    <textarea
                        className={inputClass}
                        rows={3}
                        maxLength={1000}
                        disabled={busy}
                        value={comment}
                        onChange={event =>
                            setComment(event.target.value)}
                        placeholder="Verification comment"
                    />

                    <p className="text-xs text-slate-400">
                        {comment.length}/1000
                    </p>

                    <div className="flex flex-wrap gap-2">

                        <button
                            type="button"
                            className={buttonClass + ' text-emerald-300'}
                            disabled={
                                busy || loading
                                || !reviewable
                                || !comment.trim()
                            }
                            onClick={() => void verify('VERIFIED')}
                        >
                            Verify
                        </button>

                        <button
                            type="button"
                            className={buttonClass + ' text-red-300'}
                            disabled={
                                busy || loading
                                || !reviewable
                                || !comment.trim()
                            }
                            onClick={() => void verify('REJECTED')}
                        >
                            Reject
                        </button>

                        <button
                            type="button"
                            className={buttonClass}
                            disabled={busy}
                            onClick={() => {
                                setReviewId('')
                                setComment('')
                            }}
                        >
                            Cancel
                        </button>

                    </div>
                </div>
            )}

        </section>
    )
}
