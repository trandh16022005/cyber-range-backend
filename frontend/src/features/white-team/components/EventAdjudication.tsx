import { useEffect, useRef, useState } from 'react'

import api from '../../../services/api'

import type {
    ApiResponse,
} from '../../exercises/exercise.types'

import type {
    Match,
    CompetitionRule,
    CompetitionScore,
    ScoreTransaction,
} from '../whiteTeam.types'

import { whiteTeamService } from '../whiteTeamService'
import { getWhiteTeamError } from '../useWhiteTeamSession'

interface ExerciseEvent {
    id: number
    exerciseId: number
    eventType: string
    eventTimestamp: string
    source: string | null
    severity: string | null
    data: unknown
}

interface Props {
    match: Match
    rules: CompetitionRule[]
    score: CompetitionScore | null
    ledger: ScoreTransaction[]
    disabled: boolean
    onApplied: () => void
}

const buttonClass =
    'rounded-lg border border-slate-600 px-3 py-2 ' +
    'text-sm transition hover:bg-slate-700 ' +
    'disabled:cursor-not-allowed disabled:opacity-40'

const inputClass =
    'w-full rounded-lg border border-slate-600 ' +
    'bg-slate-950 px-3 py-2 text-sm text-slate-100'

export default function EventAdjudication({
    match,
    rules,
    score,
    ledger,
    disabled,
    onApplied,
}: Props) {
    const [events, setEvents] = useState<ExerciseEvent[]>([])
    const [eventId, setEventId] = useState('')
    const [ruleId, setRuleId] = useState('')

    const [loading, setLoading] = useState(false)
    const [submitting, setSubmitting] = useState(false)

    const [loadError, setLoadError] = useState<string | null>(null)
    const [actionError, setActionError] = useState<string | null>(null)
    const [receipt, setReceipt] = useState<ScoreTransaction | null>(null)

    const [refreshVersion, setRefreshVersion] = useState(0)
    const [localReceipts, setLocalReceipts] =
        useState<ScoreTransaction[]>([])

    const submissionLock = useRef(false)

    useEffect(() => {
        const controller = new AbortController()

        setLoading(true)
        setLoadError(null)

        async function load() {
            try {
                const response = await api.get<
                    ApiResponse<ExerciseEvent[]>
                >('/events', {
                    params: {
                        exerciseId: match.exerciseId,
                    },
                    signal: controller.signal,
                })

                if (!controller.signal.aborted) {
                    setEvents(response.data.data)
                }
            } catch (error) {
                if (!controller.signal.aborted) {
                    setLoadError(getWhiteTeamError(error))
                    setEvents([])
                }
            } finally {
                if (!controller.signal.aborted) {
                    setLoading(false)
                }
            }
        }

        void load()

        return () => controller.abort()
    }, [match.exerciseId, refreshVersion])

    const defensiveRules = rules.filter(
        rule => rule.beneficiarySide === 'BLUE',
    )

    const candidates = events.filter(event => {
        if (event.exerciseId !== match.exerciseId) {
            return false
        }

        if (!match.startedAt) return false

        const timestamp = Date.parse(event.eventTimestamp)
        const start = Date.parse(match.startedAt)

        if (!Number.isFinite(timestamp)) return false
        if (timestamp < start) return false

        if (
            match.finishedAt &&
            timestamp > Date.parse(match.finishedAt)
        ) return false

        return defensiveRules.some(
            rule => rule.eventType === event.eventType,
        )
    })

    const selectedEvent = candidates.find(
        event => String(event.id) === eventId,
    )

    const matchingRules = defensiveRules.filter(
        rule => rule.eventType === selectedEvent?.eventType,
    )

    const selectedRule = matchingRules.find(
        rule => String(rule.id) === ruleId,
    )

    const alreadyApplied = [...ledger, ...localReceipts].some(
        transaction =>
            String(transaction.sourceEventId) === eventId &&
            String(transaction.matchRuleId) === ruleId,
    )

    const canApply = Boolean(
        selectedEvent &&
        selectedRule &&
        score &&
        !score.frozenAt &&
        match.status === 'RUNNING' &&
        !match.archived &&
        !disabled &&
        !loading &&
        !loadError &&
        !submitting &&
        !alreadyApplied,
    )

    async function applyEvent() {
        if (
            !canApply ||
            !selectedEvent ||
            !selectedRule ||
            submissionLock.current
        ) return

        if (!window.confirm(
            `Approve defensive event #${selectedEvent.id} ` +
            `under rule ${selectedRule.ruleCode}?`,
        )) return

        submissionLock.current = true
        setSubmitting(true)
        setActionError(null)
        setReceipt(null)

        try {
            const result = await whiteTeamService.applyEvent(
                match.id,
                selectedRule.id,
                selectedEvent.id,
            )

            setReceipt(result)

            setLocalReceipts(previous => [
                ...previous.filter(item => item.id !== result.id),
                result,
            ])
        } catch (error) {
            setActionError(getWhiteTeamError(error))
        } finally {
            onApplied()
            submissionLock.current = false
            setSubmitting(false)
        }
    }

    return (
        <div className="space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
                <p className="text-sm text-slate-400">
                    Defensive event review and scoring approval
                </p>

                <button
                    className={buttonClass}
                    disabled={loading || submitting}
                    onClick={() => setRefreshVersion(value => value + 1)}
                >
                    Refresh Events
                </button>
            </div>

            {loadError && (
                <p role="alert" className="rounded-lg bg-red-950 p-3 text-sm text-red-200">
                    {loadError}
                </p>
            )}

            {match.status !== 'RUNNING' && (
                <p className="rounded-lg bg-amber-950 p-3 text-sm text-amber-200">
                    New scoring approvals require a running match.
                </p>
            )}

            <label className="block space-y-2 text-sm">
                <span>Defensive Event</span>

                <select
                    className={inputClass}
                    value={eventId}
                    disabled={loading || submitting || disabled}
                    onChange={event => {
                        setEventId(event.target.value)
                        setRuleId('')
                        setReceipt(null)
                        setActionError(null)
                    }}
                >
                    <option value="">
                        {loading
                            ? 'Loading events...'
                            : 'Select a defensive event'}
                    </option>

                    {candidates.map(event => (
                        <option key={event.id} value={event.id}>
                            #{event.id} - {event.eventType}
                        </option>
                    ))}
                </select>
            </label>

            {selectedEvent && (
                <div className="space-y-2 rounded-lg border border-slate-700 p-3 text-sm">
                    <p>Event #{selectedEvent.id}</p>
                    <p>Type: {selectedEvent.eventType}</p>
                    <p>Source: {selectedEvent.source ?? '-'}</p>
                    <p>Severity: {selectedEvent.severity ?? '-'}</p>
                    <p>
                        Time: {new Date(
                            selectedEvent.eventTimestamp,
                        ).toLocaleString('vi-VN')}
                    </p>

                    <details>
                        <summary className="cursor-pointer text-cyan-300">
                            Event details
                        </summary>

                        <pre className="mt-2 max-h-48 overflow-auto whitespace-pre-wrap break-all rounded bg-slate-950 p-3 text-xs">
                            {JSON.stringify(
                                selectedEvent.data,
                                null,
                                2,
                            )}
                        </pre>
                    </details>
                </div>
            )}

            <label className="block space-y-2 text-sm">
                <span>Matching Scoring Rule</span>

                <select
                    className={inputClass}
                    value={ruleId}
                    disabled={
                        !selectedEvent ||
                        submitting ||
                        disabled
                    }
                    onChange={event => {
                        setRuleId(event.target.value)
                        setReceipt(null)
                        setActionError(null)
                    }}
                >
                    <option value="">Select scoring rule</option>

                    {matchingRules.map(rule => (
                        <option key={rule.id} value={rule.id}>
                            {rule.name} - {rule.points} pts
                        </option>
                    ))}
                </select>
            </label>

            {selectedRule && (
                <div className="rounded-lg border border-blue-800 bg-blue-950/40 p-4">
                    <p className="font-semibold text-blue-300">
                        BLUE TEAM
                    </p>

                    <p className="mt-2 text-sm">
                        Rule: {selectedRule.ruleCode}
                    </p>

                    <p className="text-sm">
                        Requested points: {selectedRule.points}
                    </p>

                    <p className="text-sm">
                        Max awards: {selectedRule.maxAwards ?? 'Unlimited'}
                    </p>
                </div>
            )}

            {alreadyApplied && (
                <p className="text-sm text-emerald-300">
                    This event-rule combination has already been scored.
                </p>
            )}

            <button
                className={buttonClass}
                disabled={!canApply}
                onClick={() => void applyEvent()}
            >
                {submitting
                    ? 'Submitting approval...'
                    : 'Approve & Apply Score'}
            </button>

            {actionError && (
                <p role="alert" className="rounded-lg bg-red-950 p-3 text-sm text-red-200">
                    {actionError}
                </p>
            )}

            {receipt && (
                <div role="status" className="space-y-2 rounded-lg border border-emerald-800 bg-emerald-950/50 p-4 text-sm">
                    <p className="font-semibold text-emerald-300">
                        {receipt.replayed
                            ? 'Existing transaction returned'
                            : 'Score transaction recorded'}
                    </p>

                    <p>Transaction #{receipt.id}</p>
                    <p>Transferred: {receipt.transferredPoints} pts</p>
                    <p>RED: {receipt.redScoreAfter}</p>
                    <p>BLUE: {receipt.blueScoreAfter}</p>
                </div>
            )}

            <p className="text-xs text-slate-500">
                Candidate filtering is advisory. The backend validates
                scoring eligibility, running interval, award limits
                and duplicate transactions.
            </p>
        </div>
    )
}